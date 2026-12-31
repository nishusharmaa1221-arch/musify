// PremiumConfig.kt
//
// Musify Pro (v1.2.2) — the ONE place the payment details live.
// The owner supplies the real Fam UPI ID + payee name before public release;
// until then the placeholders below are what the payment screen shows.
// Swap ONLY these two values — nothing else in the app hardcodes them.

package com.mochyy.mochymusic.ui.premium

object PremiumConfig {
    /** Fam UPI ID the user pays to. PLACEHOLDER until the owner provides the real one. */
    const val UPI_ID = "PENDING_UPI_ID"

    /** Payee name shown next to the UPI ID. PLACEHOLDER until the owner provides the real one. */
    const val UPI_NAME = "PENDING_NAME"

    /** The exact notice shown on the payment screen and in the pending state. */
    const val ACTIVATION_NOTICE =
        "After successful payment, your Premium will be activated within 24 hours. Please don't worry."
}

/** One purchasable plan. [id] is what gets written to Firestore as premiumPlan. */
data class PremiumPlan(
    val id: String,
    val title: String,
    val priceRupees: Int,
    val durationLabel: String,
    val trial: Boolean = false,
)

val PremiumPlans: List<PremiumPlan> = listOf(
    PremiumPlan(id = "trial", title = "First-time Trial", priceRupees = 2, durationLabel = "1 month", trial = true),
    PremiumPlan(id = "1month", title = "1 Month", priceRupees = 45, durationLabel = "1 month"),
    PremiumPlan(id = "2months", title = "2 Months", priceRupees = 79, durationLabel = "2 months"),
    PremiumPlan(id = "1year", title = "1 Year", priceRupees = 399, durationLabel = "1 year"),
)
