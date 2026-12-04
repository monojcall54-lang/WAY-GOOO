package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.MidnightIndigo
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.SaffronVermilion
import com.example.ui.theme.TealMeridian

/**
 * Original geometric WAY GOOO vector emblem: a forward-moving dual-ribbon "W"
 * fused with a directional highway arrow in Teal Meridian & Saffron Vermilion.
 */
@Composable
fun WayGoooEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    containerColor: Color = MidnightIndigo,
    cornerRadius: Dp = 18.dp,
) {
    val emblemDesc = stringResource(R.string.splash_logo_content_description)
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(containerColor)
            .semantics { contentDescription = emblemDesc },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size * 0.72f)) {
            val w = this.size.width
            val h = this.size.height
            val strokeWidth = w * 0.135f

            // Lower teal "W" foundation ribbon
            val tealPath = Path().apply {
                moveTo(w * 0.12f, h * 0.34f)
                lineTo(w * 0.30f, h * 0.76f)
                lineTo(w * 0.48f, h * 0.46f)
                lineTo(w * 0.65f, h * 0.76f)
                lineTo(w * 0.80f, h * 0.50f)
            }
            drawPath(
                path = tealPath,
                color = TealMeridian,
                style = Stroke(
                    width = strokeWidth,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )

            // Upper saffron forward-momentum chevron + arrowhead
            val saffronPath = Path().apply {
                moveTo(w * 0.34f, h * 0.50f)
                lineTo(w * 0.48f, h * 0.28f)
                lineTo(w * 0.64f, h * 0.54f)
                lineTo(w * 0.85f, h * 0.26f)
            }
            drawPath(
                path = saffronPath,
                color = SaffronVermilion,
                style = Stroke(
                    width = strokeWidth * 0.92f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )

            val arrowHead = Path().apply {
                moveTo(w * 0.90f, h * 0.19f)
                lineTo(w * 0.67f, h * 0.23f)
                lineTo(w * 0.86f, h * 0.43f)
                close()
            }
            drawPath(path = arrowHead, color = SaffronVermilion)

            // Subtle velocity spark dot
            drawCircle(
                color = Color.White.copy(alpha = 0.85f),
                radius = w * 0.032f,
                center = Offset(w * 0.14f, h * 0.22f),
            )
        }
    }
}

@Composable
fun WayGoooWordmark(
    modifier: Modifier = Modifier,
    lightContent: Boolean = false,
    showTagline: Boolean = false,
) {
    val primaryTextColor = if (lightContent) Color.White else MaterialTheme.colorScheme.onSurface
    val taglineColor = if (lightContent) {
        Color.White.copy(alpha = 0.76f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        WayGoooEmblem(size = 42.dp, cornerRadius = 12.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "WAY ",
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    letterSpacing = 1.2.sp,
                    color = primaryTextColor,
                )
                Text(
                    text = "GOOO",
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    letterSpacing = 1.2.sp,
                    color = SaffronVermilion,
                )
            }
            if (showTagline) {
                Text(
                    text = stringResource(R.string.brand_tagline),
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                    color = taglineColor,
                )
            }
        }
    }
}
