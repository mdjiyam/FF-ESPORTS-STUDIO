package com.ffesportsstudio.core.design.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ffesportsstudio.core.design.theme.FfBrushes
import com.ffesportsstudio.core.design.theme.FfColors

private val HexagonShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(w * 0.5f, 0f)
    lineTo(w, h * 0.25f)
    lineTo(w, h * 0.75f)
    lineTo(w * 0.5f, h)
    lineTo(0f, h * 0.75f)
    lineTo(0f, h * 0.25f)
    close()
}

/** The FF ESPORTS STUDIO hexagon mark, drawn in code (no image asset). */
@Composable
fun FfLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(HexagonShape)
            .background(FfBrushes.BrandDiagonal)
            .border(2.dp, FfColors.Amber.copy(alpha = 0.6f), HexagonShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "FF",
            color = FfColors.OnPrimary,
            fontWeight = FontWeight.Black,
            fontSize = (size.value * 0.34f).sp,
            letterSpacing = 1.sp,
        )
    }
}
