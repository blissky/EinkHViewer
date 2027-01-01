package eu.kanade.tachiyomi.ui.reader

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.systemBarsIgnoringVisibility
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.BottomAppBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hippo.ehviewer.ui.main.NavigationIcon
import com.ramcosta.composedestinations.navigation.DestinationsNavigator

@Composable
context(navigator: DestinationsNavigator)
fun BoxScope.ReaderAppBars(
    visible: Boolean,
    title: String,
    isRtl: Boolean,
    showSeekBar: Boolean,
    currentPage: Int,
    totalPages: Int,
    onSliderValueChange: (Int) -> Unit,
    onClickSettings: () -> Unit,
) {
    if (!visible) return
    val backgroundColor = BottomAppBarDefaults.containerColor
    val insets = WindowInsets.systemBarsIgnoringVisibility.only(WindowInsetsSides.Horizontal)
    TopAppBar(
        modifier = Modifier.windowInsetsPadding(insets).align(Alignment.TopStart),
        title = { Text(text = title, maxLines = 2, overflow = TextOverflow.Ellipsis) },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = backgroundColor),
        navigationIcon = { NavigationIcon() },
    )

    Column(
        modifier = Modifier.windowInsetsPadding(insets).align(Alignment.BottomStart),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (showSeekBar && totalPages > 1) {
            ChapterNavigator(
                isRtl = isRtl,
                currentPage = currentPage,
                totalPages = totalPages,
                onSliderValueChange = onSliderValueChange,
                containerColor = backgroundColor,
            )
        }
        BottomReaderBar(onClickSettings = onClickSettings, containerColor = backgroundColor)
    }
}
