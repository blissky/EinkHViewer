package com.hippo.ehviewer.ui.reader

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import com.hippo.ehviewer.gallery.PageLoader
import kotlinx.coroutines.flow.filterNotNull

@Stable
class SliderPagerDoubleSync(
    private val lazyListState: LazyListState,
    private val pagerState: PagerState,
    private val pageLoader: PageLoader,
) {
    var sliderValue by mutableIntStateOf(pageLoader.startPage + 1)
        private set

    suspend fun scrollTo(webtoon: Boolean, page: Int) {
        val index = page.coerceIn(1, pageLoader.size) - 1
        if (webtoon) lazyListState.scrollToItem(index) else pagerState.scrollToPage(index)
    }

    private fun currentPageFlow(webtoon: Boolean) = if (webtoon) {
        snapshotFlow {
            with(lazyListState.layoutInfo) {
                visibleItemsInfo.lastOrNull {
                    it.offset <= maxOf(viewportStartOffset, viewportEndOffset - it.size)
                }?.index
            }
        }.filterNotNull()
    } else {
        snapshotFlow { pagerState.settledPage }
    }

    @Composable
    fun Sync(webtoon: Boolean, onPageSelected: () -> Unit) {
        LaunchedEffect(this, webtoon) {
            val visible = if (webtoon) lazyListState.firstVisibleItemIndex else pagerState.settledPage
            if (visible != sliderValue - 1) scrollTo(webtoon, sliderValue)
            currentPageFlow(webtoon).collect { index ->
                if (sliderValue != index + 1) {
                    sliderValue = index + 1
                    pageLoader.startPage = index
                    onPageSelected()
                }
            }
        }
    }
}

@Stable
@Composable
fun rememberSliderPagerDoubleSyncState(
    lazyListState: LazyListState,
    pagerState: PagerState,
    pageLoader: PageLoader,
): SliderPagerDoubleSync = remember(lazyListState, pagerState, pageLoader) {
    SliderPagerDoubleSync(lazyListState, pagerState, pageLoader)
}
