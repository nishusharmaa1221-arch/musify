// PremiumStore.kt
//
// Musify Pro (v1.2.2) — premium state on the signed-in user's own
// users/{uid} Firestore record, read and written over the same Firestore
// REST pattern as the login gate (no Firestore SDK — see
// BlackGlassLoginScreen.kt). Fields on the record:
// - premiumStatus: "pending" | "active" (absent = never requested)
// - premiumPlan: plan id from PremiumConfig (e.g. "1month")
// - premiumAmount: rupees paid (integer)
// - premiumPaymentId: the UTR / payment id the user typed after paying
// - premiumRequestedAt: when the request was submitted
// - premiumUntil: set by the admin when activating; premium counts as
//   active only while it is in the future.
// FAIL-OPEN like moderation: a missing record, missing fields or ANY
// error reads as Free — a failed check never locks anyone out or
// crashes the app.

package com.mochyy.mochymusic.ui.premium

import android.os.Handler
import android.os.Looper
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import com.mochyy.mochymusic.ui.launch.FirestoreBase
import com.mochyy.mochymusic.ui.launch.firestoreGetBody
import com.mochyy.mochymusic.ui.launch.firestoreRequest
import com.mochyy.mochymusic.ui.launch.jsonEsc
import org.json.JSONObject
import java.time.Instant

enum class PremiumState { FREE, PENDING, ACTIVE }

data class PremiumInfo(
    val state: PremiumState = PremiumState.FREE,
    /** when the current Pro period ends; only set while ACTIVE */
    val until: Instant? = null,
    /** true once the user has ever submitted a premium request (hides the trial) */
    val hasRequested: Boolean = false,
)

object PremiumStore {

    fun load(onResult: (PremiumInfo) -> Unit) {
        // Musify is 100% free: every feature is unlocked for everyone.
        onResult(PremiumInfo(PremiumState.ACTIVE))
        return
        Thread {
            val info = runCatching { loadSync() }.getOrElse { PremiumInfo() }
            Handler(Looper.getMainLooper()).post { onResult(info) }
        }.start()
    }

    private fun loadSync(): PremiumInfo {
        val user = FirebaseAuth.getInstance().currentUser ?: return PremiumInfo()
        val token = runCatching { Tasks.await(user.getIdToken(false)).token }.getOrNull()
            ?: return PremiumInfo()
        val (code, text) = firestoreGetBody("$FirestoreBase/users/${user.uid}", token)
        if (code != 200) return PremiumInfo()
        val fields = runCatching { JSONObject(text).getJSONObject("fields") }.getOrNull()
            ?: return PremiumInfo()

        val hasRequested = fields.has("premiumRequestedAt") || fields.has("premiumPlan")
        val status = fields.optJSONObject("premiumStatus")?.optString("stringValue")
        val until = fields.optJSONObject("premiumUntil")?.optString("timestampValue")
            ?.let { runCatching { Instant.parse(it) }.getOrNull() }
        return when {
            status == "active" && until != null && until.isAfter(Instant.now()) ->
                PremiumInfo(PremiumState.ACTIVE, until, hasRequested)
            status == "pending" ->
                PremiumInfo(PremiumState.PENDING, null, hasRequested)
            else -> PremiumInfo(PremiumState.FREE, null, hasRequested)
        }
    }

    /** Writes the payment request onto the user's own record (PATCH, premium fields only). */
    fun submitRequest(plan: PremiumPlan, paymentId: String, onResult: (Boolean) -> Unit) {
        Thread {
            val ok = runCatching { submitSync(plan, paymentId) }.getOrDefault(false)
            Handler(Looper.getMainLooper()).post { onResult(ok) }
        }.start()
    }

    private fun submitSync(plan: PremiumPlan, paymentId: String): Boolean {
        val user = FirebaseAuth.getInstance().currentUser ?: return false
        val token = runCatching { Tasks.await(user.getIdToken(false)).token }.getOrNull()
            ?: return false
        val mask = listOf(
            "premiumPlan", "premiumAmount", "premiumPaymentId", "premiumRequestedAt", "premiumStatus",
        ).joinToString("&") { "updateMask.fieldPaths=$it" }
        val body = "{\"fields\":{" +
            "\"premiumPlan\":{\"stringValue\":\"" + plan.id.jsonEsc() + "\"}," +
            "\"premiumAmount\":{\"integerValue\":\"" + plan.priceRupees + "\"}," +
            "\"premiumPaymentId\":{\"stringValue\":\"" + paymentId.trim().jsonEsc() + "\"}," +
            "\"premiumRequestedAt\":{\"timestampValue\":\"" + Instant.now().toString() + "\"}," +
            "\"premiumStatus\":{\"stringValue\":\"pending\"}" +
            "}}"
        val code = firestoreRequest("PATCH", "$FirestoreBase/users/${user.uid}?$mask", token, body)
        return code in 200..299
    }
}
