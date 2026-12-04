package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.location.HomeServiceCategory
import com.example.ui.theme.MidnightIndigo
import com.example.ui.theme.SaffronVermilion
import com.example.ui.theme.SignalAmber
import com.example.ui.theme.TealMeridian

/**
 * Original geometric vehicle & mobility vector illustrations crafted exclusively for WAY GOOO
 * home category tiles — crisp at every density in both Light and Dark themes.
 */
@Composable
fun ServiceCategoryIllustration(
    category: HomeServiceCategory,
    modifier: Modifier = Modifier,
    size: Dp = 54.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        when (category) {
            HomeServiceCategory.BOOK_A_RIDE -> {
                // Soft saffron circular aura
                drawCircle(
                    color = SaffronVermilion.copy(alpha = 0.14f),
                    radius = w * 0.44f,
                    center = Offset(w * 0.50f, h * 0.50f),
                )
                // Sleek stylized cab silhouette
                val body = Path().apply {
                    moveTo(w * 0.16f, h * 0.62f)
                    lineTo(w * 0.24f, h * 0.42f)
                    lineTo(w * 0.40f, h * 0.34f)
                    lineTo(w * 0.66f, h * 0.34f)
                    lineTo(w * 0.78f, h * 0.46f)
                    lineTo(w * 0.86f, h * 0.50f)
                    lineTo(w * 0.86f, h * 0.66f)
                    lineTo(w * 0.16f, h * 0.66f)
                    close()
                }
                drawPath(body, color = SaffronVermilion)
                // Windshield
                val glass = Path().apply {
                    moveTo(w * 0.42f, h * 0.39f)
                    lineTo(w * 0.63f, h * 0.39f)
                    lineTo(w * 0.72f, h * 0.48f)
                    lineTo(w * 0.36f, h * 0.48f)
                    close()
                }
                drawPath(glass, color = Color.White.copy(alpha = 0.88f))
                // Wheels
                drawCircle(color = MidnightIndigo, radius = w * 0.085f, center = Offset(w * 0.30f, h * 0.67f))
                drawCircle(color = Color.White, radius = w * 0.036f, center = Offset(w * 0.30f, h * 0.67f))
                drawCircle(color = MidnightIndigo, radius = w * 0.085f, center = Offset(w * 0.72f, h * 0.67f))
                drawCircle(color = Color.White, radius = w * 0.036f, center = Offset(w * 0.72f, h * 0.67f))
                // Motion speed trail
                drawLine(
                    color = TealMeridian,
                    start = Offset(w * 0.08f, h * 0.54f),
                    end = Offset(w * 0.16f, h * 0.54f),
                    strokeWidth = w * 0.05f,
                    cap = StrokeCap.Round,
                )
            }

            HomeServiceCategory.SEND_A_PARCEL -> {
                drawCircle(
                    color = TealMeridian.copy(alpha = 0.15f),
                    radius = w * 0.44f,
                    center = Offset(w * 0.50f, h * 0.50f),
                )
                // Express parcel box
                drawRoundRect(
                    color = TealMeridian,
                    topLeft = Offset(w * 0.24f, h * 0.26f),
                    size = Size(w * 0.52f, h * 0.48f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                )
                // Center parcel tape
                drawRect(
                    color = SaffronVermilion,
                    topLeft = Offset(w * 0.45f, h * 0.26f),
                    size = Size(w * 0.10f, h * 0.22f),
                )
                // Express motion lines
                drawLine(
                    color = Color.White,
                    start = Offset(w * 0.33f, h * 0.59f),
                    end = Offset(w * 0.67f, h * 0.59f),
                    strokeWidth = w * 0.055f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = SaffronVermilion,
                    start = Offset(w * 0.10f, h * 0.40f),
                    end = Offset(w * 0.19f, h * 0.40f),
                    strokeWidth = w * 0.05f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = SaffronVermilion,
                    start = Offset(w * 0.13f, h * 0.52f),
                    end = Offset(w * 0.19f, h * 0.52f),
                    strokeWidth = w * 0.05f,
                    cap = StrokeCap.Round,
                )
            }

            HomeServiceCategory.GOODS_TRANSPORTATION -> {
                val cobalt = Color(0xFF2563EB)
                drawCircle(
                    color = cobalt.copy(alpha = 0.14f),
                    radius = w * 0.44f,
                    center = Offset(w * 0.50f, h * 0.50f),
                )
                // Cargo container box
                drawRoundRect(
                    color = cobalt,
                    topLeft = Offset(w * 0.14f, h * 0.30f),
                    size = Size(w * 0.46f, h * 0.36f),
                    cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
                )
                // Truck cabin
                val cabin = Path().apply {
                    moveTo(w * 0.62f, h * 0.40f)
                    lineTo(w * 0.78f, h * 0.40f)
                    lineTo(w * 0.86f, h * 0.52f)
                    lineTo(w * 0.86f, h * 0.66f)
                    lineTo(w * 0.62f, h * 0.66f)
                    close()
                }
                drawPath(cabin, color = SaffronVermilion)
                // Cabin window
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.90f),
                    topLeft = Offset(w * 0.66f, h * 0.44f),
                    size = Size(w * 0.12f, h * 0.09f),
                    cornerRadius = CornerRadius(w * 0.02f, w * 0.02f),
                )
                // Cargo stripe
                drawLine(
                    color = Color.White.copy(alpha = 0.7f),
                    start = Offset(w * 0.21f, h * 0.48f),
                    end = Offset(w * 0.52f, h * 0.48f),
                    strokeWidth = w * 0.045f,
                    cap = StrokeCap.Round,
                )
                // Heavy wheels
                drawCircle(color = MidnightIndigo, radius = w * 0.08f, center = Offset(w * 0.28f, h * 0.68f))
                drawCircle(color = Color.White, radius = w * 0.032f, center = Offset(w * 0.28f, h * 0.68f))
                drawCircle(color = MidnightIndigo, radius = w * 0.08f, center = Offset(w * 0.74f, h * 0.68f))
                drawCircle(color = Color.White, radius = w * 0.032f, center = Offset(w * 0.74f, h * 0.68f))
            }

            HomeServiceCategory.HOUSE_SHIFTING -> {
                val violet = Color(0xFF7C3AED)
                drawCircle(
                    color = violet.copy(alpha = 0.14f),
                    radius = w * 0.44f,
                    center = Offset(w * 0.50f, h * 0.50f),
                )
                // House roof
                val roof = Path().apply {
                    moveTo(w * 0.50f, h * 0.20f)
                    lineTo(w * 0.82f, h * 0.46f)
                    lineTo(w * 0.18f, h * 0.46f)
                    close()
                }
                drawPath(roof, color = violet)
                // House frame
                drawRoundRect(
                    color = violet.copy(alpha = 0.88f),
                    topLeft = Offset(w * 0.25f, h * 0.44f),
                    size = Size(w * 0.50f, h * 0.30f),
                    cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
                )
                // Moving carton inside doorway
                drawRoundRect(
                    color = SaffronVermilion,
                    topLeft = Offset(w * 0.40f, h * 0.52f),
                    size = Size(w * 0.20f, h * 0.22f),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
                )
                drawLine(
                    color = Color.White,
                    start = Offset(w * 0.40f, h * 0.60f),
                    end = Offset(w * 0.60f, h * 0.60f),
                    strokeWidth = w * 0.035f,
                )
            }

            HomeServiceCategory.OFFERS -> {
                drawCircle(
                    color = SignalAmber.copy(alpha = 0.16f),
                    radius = w * 0.44f,
                    center = Offset(w * 0.50f, h * 0.50f),
                )
                // Ticket body
                drawRoundRect(
                    color = SignalAmber,
                    topLeft = Offset(w * 0.18f, h * 0.30f),
                    size = Size(w * 0.64f, h * 0.40f),
                    cornerRadius = CornerRadius(w * 0.09f, w * 0.09f),
                )
                // Ticket percent slash + dots
                drawLine(
                    color = Color.White,
                    start = Offset(w * 0.39f, h * 0.60f),
                    end = Offset(w * 0.61f, h * 0.40f),
                    strokeWidth = w * 0.065f,
                    cap = StrokeCap.Round,
                )
                drawCircle(color = Color.White, radius = w * 0.05f, center = Offset(w * 0.39f, h * 0.42f))
                drawCircle(color = Color.White, radius = w * 0.05f, center = Offset(w * 0.61f, h * 0.58f))
            }

            HomeServiceCategory.REWARDS -> {
                drawCircle(
                    color = TealMeridian.copy(alpha = 0.15f),
                    radius = w * 0.44f,
                    center = Offset(w * 0.50f, h * 0.50f),
                )
                // Milestone progress ring
                drawCircle(
                    color = TealMeridian.copy(alpha = 0.30f),
                    radius = w * 0.30f,
                    center = Offset(w * 0.50f, h * 0.50f),
                    style = Stroke(width = w * 0.08f),
                )
                drawArc(
                    color = SaffronVermilion,
                    startAngle = -90f,
                    sweepAngle = 225f,
                    useCenter = false,
                    topLeft = Offset(w * 0.20f, h * 0.20f),
                    size = Size(w * 0.60f, h * 0.60f),
                    style = Stroke(width = w * 0.08f, cap = StrokeCap.Round),
                )
                // Center star diamond
                val diamond = Path().apply {
                    moveTo(w * 0.50f, h * 0.34f)
                    lineTo(w * 0.62f, h * 0.50f)
                    lineTo(w * 0.50f, h * 0.66f)
                    lineTo(w * 0.38f, h * 0.50f)
                    close()
                }
                drawPath(diamond, color = TealMeridian)
            }
        }
    }
}
