package com.ferdidrgn.voltavia.kmp.core.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class VoltaviaIconKind { Home, MapPin, MyLocation, Bolt, Route, Car, Profile, Search, Filter, Close, Sun, Refresh, ChevronRight, Back, Fullscreen, Favorite, FavoriteSelected, Bell }

/** Small platform-independent outline icons for shared Android and Wasm UI. */
@Composable
fun VoltaviaIcon(
    kind: VoltaviaIconKind,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    contentDescription: String? = null,
) {
    Canvas(
        modifier = modifier.size(size).then(
            if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription }
            else Modifier,
        ),
    ) {
        val u = this.size.width / 24f
        val stroke = Stroke(width = 1.9f * u, cap = StrokeCap.Round)
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) = drawLine(tint, androidx.compose.ui.geometry.Offset(x1 * u, y1 * u), androidx.compose.ui.geometry.Offset(x2 * u, y2 * u), stroke.width, cap = StrokeCap.Round)
        fun circle(x: Float, y: Float, r: Float, style: Stroke = stroke) = drawCircle(tint, r * u, androidx.compose.ui.geometry.Offset(x * u, y * u), style = style)
        fun path(block: Path.() -> Unit) = drawPath(Path().apply { block() }, tint, style = stroke)
        when (kind) {
            VoltaviaIconKind.Home -> {
                path { moveTo(3f*u,10f*u); lineTo(12f*u,3f*u); lineTo(21f*u,10f*u) }
                path { moveTo(5.5f*u,9.5f*u); lineTo(5.5f*u,20f*u); lineTo(18.5f*u,20f*u); lineTo(18.5f*u,9.5f*u) }
                line(10f,20f,10f,14f); line(10f,14f,14f,14f); line(14f,14f,14f,20f)
            }
            VoltaviaIconKind.MapPin -> {
                path { moveTo(12f*u,22f*u); cubicTo(10f*u,19f*u,4f*u,13f*u,4f*u,9f*u); cubicTo(4f*u,4.5f*u,7.5f*u,2f*u,12f*u,2f*u); cubicTo(16.5f*u,2f*u,20f*u,4.5f*u,20f*u,9f*u); cubicTo(20f*u,13f*u,14f*u,19f*u,12f*u,22f*u) }
                circle(12f,9f,2.6f)
            }
            VoltaviaIconKind.MyLocation -> {
                circle(12f,12f,7.2f)
                circle(12f,12f,2.3f)
                line(12f,1.8f,12f,4.2f); line(12f,19.8f,12f,22.2f)
                line(1.8f,12f,4.2f,12f); line(19.8f,12f,22.2f,12f)
            }
            VoltaviaIconKind.Bolt -> path { moveTo(13.4f*u,1.8f*u); lineTo(5.7f*u,13.3f*u); lineTo(10.7f*u,13.3f*u); lineTo(9.8f*u,22.2f*u); lineTo(18.5f*u,9.7f*u); lineTo(13.2f*u,9.7f*u); close() }
            VoltaviaIconKind.Route -> {
                circle(6f,5f,2.4f); circle(18f,19f,2.4f)
                path { moveTo(6f*u,7.4f*u); lineTo(6f*u,11f*u); cubicTo(6f*u,15f*u,12f*u,12f*u,12f*u,16f*u); lineTo(12f*u,17f*u) }
            }
            VoltaviaIconKind.Car -> {
                path { moveTo(4f*u,14f*u); lineTo(5.5f*u,9f*u); lineTo(8f*u,6f*u); lineTo(16f*u,6f*u); lineTo(18.5f*u,9f*u); lineTo(20f*u,14f*u); lineTo(20f*u,18f*u); lineTo(4f*u,18f*u); close() }
                line(3f,12f,21f,12f); circle(7.5f,18f,1.3f); circle(16.5f,18f,1.3f)
            }
            VoltaviaIconKind.Profile -> { circle(12f,8f,4f); path { moveTo(4f*u,21f*u); cubicTo(4.5f*u,16f*u,8f*u,14f*u,12f*u,14f*u); cubicTo(16f*u,14f*u,19.5f*u,16f*u,20f*u,21f*u) } }
            VoltaviaIconKind.Search -> { circle(10.5f,10.5f,6.5f); line(15.3f,15.3f,21f,21f) }
            VoltaviaIconKind.Filter -> {
                line(4f,6f,20f,6f); circle(9f,6f,1.9f)
                line(4f,12f,20f,12f); circle(15f,12f,1.9f)
                line(4f,18f,20f,18f); circle(11f,18f,1.9f)
            }
            VoltaviaIconKind.Close -> { line(6f,6f,18f,18f); line(18f,6f,6f,18f) }
            VoltaviaIconKind.Sun -> { circle(12f,12f,4f); line(12f,1.8f,12f,4f); line(12f,20f,12f,22.2f); line(1.8f,12f,4f,12f); line(20f,12f,22.2f,12f); line(4.8f,4.8f,6.4f,6.4f); line(17.6f,17.6f,19.2f,19.2f); line(19.2f,4.8f,17.6f,6.4f); line(6.4f,17.6f,4.8f,19.2f) }
            VoltaviaIconKind.Refresh -> {
                path { moveTo(20f*u,7f*u); lineTo(20f*u,3f*u); lineTo(16f*u,3f*u) }
                path { moveTo(19.1f*u,10f*u); cubicTo(18.2f*u,6.4f*u,15f*u,4f*u,11.5f*u,4f*u); cubicTo(7.1f*u,4f*u,4f*u,7.4f*u,4f*u,12f*u); cubicTo(4f*u,16.6f*u,7.4f*u,20f*u,12f*u,20f*u); cubicTo(15.2f*u,20f*u,17.6f*u,18.2f*u,19f*u,15.5f*u) }
            }
            VoltaviaIconKind.ChevronRight -> { line(9f,5f,16f,12f); line(16f,12f,9f,19f) }
            VoltaviaIconKind.Back -> { line(19f,12f,5f,12f); line(5f,12f,11f,6f); line(5f,12f,11f,18f) }
            VoltaviaIconKind.Fullscreen -> {
                line(8f,3f,3f,3f); line(3f,3f,3f,8f)
                line(16f,3f,21f,3f); line(21f,3f,21f,8f)
                line(3f,16f,3f,21f); line(3f,21f,8f,21f)
                line(21f,16f,21f,21f); line(21f,21f,16f,21f)
            }
            VoltaviaIconKind.Favorite -> path { moveTo(12f*u,20f*u); cubicTo(10f*u,18f*u,3f*u,13f*u,3f*u,8f*u); cubicTo(3f*u,3f*u,9f*u,2f*u,12f*u,7f*u); cubicTo(15f*u,2f*u,21f*u,3f*u,21f*u,8f*u); cubicTo(21f*u,13f*u,14f*u,18f*u,12f*u,20f*u) }
            VoltaviaIconKind.FavoriteSelected -> {
                val heart = Path().apply { moveTo(12f*u,20f*u); cubicTo(10f*u,18f*u,3f*u,13f*u,3f*u,8f*u); cubicTo(3f*u,3f*u,9f*u,2f*u,12f*u,7f*u); cubicTo(15f*u,2f*u,21f*u,3f*u,21f*u,8f*u); cubicTo(21f*u,13f*u,14f*u,18f*u,12f*u,20f*u); close() }
                drawPath(heart, tint)
            }
            VoltaviaIconKind.Bell -> {
                path {
                    moveTo(5f*u,17f*u)
                    cubicTo(6.8f*u,15f*u,6.2f*u,12f*u,6.7f*u,8f*u)
                    cubicTo(7.1f*u,4.8f*u,9.1f*u,3f*u,12f*u,3f*u)
                    cubicTo(14.9f*u,3f*u,16.9f*u,4.8f*u,17.3f*u,8f*u)
                    cubicTo(17.8f*u,12f*u,17.2f*u,15f*u,19f*u,17f*u)
                    lineTo(5f*u,17f*u)
                }
                line(9f,19f,15f,19f)
                circle(12f,21f,1f)
            }
        }
    }
}
