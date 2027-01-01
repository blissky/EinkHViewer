package com.ehviewer.core.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.toSize

@Composable
fun rememberTextStyleNumberMaxSize(textStyle: TextStyle): DpSize {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    return remember(textStyle, textMeasurer, density) {
        with(density) {
            "0123456789".maxOfWith({ (aw, _), (bw, _) -> aw - bw }) { char ->
                textMeasurer.measure("$char", textStyle).size
            }.toSize().toDpSize()
        }
    }
}

@Composable
fun RollingNumberPlaceholder(number: Int, style: TextStyle = LocalTextStyle.current) {
    val styleNoSpacing = style.copy(letterSpacing = TextUnit.Unspecified)
    val size = rememberTextStyleNumberMaxSize(style)
    Row(horizontalArrangement = Arrangement.Center) {
        "$number".forEach { char ->
            Text(
                text = "$char",
                style = styleNoSpacing,
                textAlign = TextAlign.Center,
                modifier = Modifier.size(size),
            )
        }
    }
}

@Composable
fun RollingNumber(
    number: Int,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = LocalTextStyle.current,
    separator: Boolean = false,
    length: Int? = null,
) {
    val digits = number.toString().removePrefix("-")
    val text = buildString {
        if (number < 0) append('-')
        digits.forEachIndexed { index, digit ->
            if (separator && index > 0 && (digits.length - index) % 3 == 0) append(',')
            append(digit)
        }
    }
    val size = rememberTextStyleNumberMaxSize(style)
    val styleNoSpacing = style.copy(letterSpacing = TextUnit.Unspecified)
    Row(modifier = modifier, horizontalArrangement = Arrangement.Center) {
        text.padStart(length ?: 0).forEach { char ->
            Text(
                text = "$char",
                color = color,
                style = styleNoSpacing,
                textAlign = TextAlign.Center,
                modifier = Modifier.size(size),
            )
        }
    }
}
