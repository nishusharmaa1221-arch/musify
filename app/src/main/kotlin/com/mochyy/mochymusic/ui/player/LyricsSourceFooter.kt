// LyricsSourceFooter.kt

package com.mochyy.mochymusic.ui.player

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.mochyy.mochymusic.ui.theme.InterFontFamily
import com.mochyy.mochymusic.ui.component.RemoteFocus

private val LabelColor = Color.White.copy(alpha = 0.55f)
private val ValueColor = Color.White.copy(alpha = 0.38f)

private val FooterTextStyle = TextStyle(
    fontFamily = InterFontFamily,
    fontSize = 17.sp,
    letterSpacing = (-0.01).em,
    color = ValueColor,
)

private val ButtonTextStyle = TextStyle(
    fontFamily = InterFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 13.sp,
)

/**
 * The end of the lyrics page: a plain "Source" label and, when another source can be picked,
 * a button to switch to it. No provider names or outside links are shown here.
 */
@Composable
internal fun LyricsSourceFooter(
    provider: String,
    onSwitchSource: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LabeledText(label = "Source", value = null)
            if (onSwitchSource != null) {
                Spacer(modifier = Modifier.width(10.dp))
                SwitchSourceButton(onClick = onSwitchSource)
            }
        }
    }
}

@Composable
private fun LabeledText(label: String, value: String?) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = LabelColor)) { append(label) }
            if (value != null) append(" $value")
        },
        style = FooterTextStyle,
        maxLines = 1,
    )
}

@Composable
private fun SwitchSourceButton(onClick: () -> Unit) {
    FooterButton(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        background = Color.White.copy(alpha = 0.08f),
    ) {
        FooterIcon(Icons.Rounded.SwapVert, tint = LabelColor)
        Text(text = "Switch", style = ButtonTextStyle.copy(color = LabelColor))
    }
}

/** Shrinks a little while held, so a tap feels like pressing something. */
@Composable
private fun FooterButton(
    onClick: () -> Unit,
    shape: Shape,
    background: Color,
    content: @Composable () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 600f),
        label = "footerButtonScale",
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(background)
            .clickable(interactionSource = interaction, indication = RemoteFocus, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        content()
    }
}

@Composable
private fun FooterIcon(icon: ImageVector, tint: Color) {
    Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
}
