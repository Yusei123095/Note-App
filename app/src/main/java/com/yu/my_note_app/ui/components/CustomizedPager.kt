package com.yu.my_note_app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.yu.my_note_app.ui.editor.components.TypeToggleAnimationMillis
import kotlinx.coroutines.delay

@Composable
fun CustomizedPager(modifier: Modifier = Modifier,
                    pages: List<@Composable () -> Unit>,
                    pagerState: PagerState = rememberPagerState(pageCount = { pages.size }),
                    usePreload: Boolean = false){
    var preload by remember { mutableStateOf(false) }
    var maxHeightPx by rememberSaveable { mutableIntStateOf(0) }
    val density = LocalDensity.current

    LaunchedEffect(Unit) {
        if (!usePreload) return@LaunchedEffect
        delay(TypeToggleAnimationMillis.toLong())          // 画面遷移アニメーションが終わってから
        preload = true      // 2ページ目を裏で描画する
    }
    Column(modifier) {
        if (pages.count() > 1)
            Row(
                Modifier
                    .wrapContentHeight()
                    .fillMaxWidth()
                    .align(Alignment.CenterHorizontally),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(pagerState.pageCount){page ->
                    val col = if (pagerState.currentPage == page) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiary
                    Box(Modifier
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .clip(CircleShape)
                        .background(col)
                        .size(10.dp)) { }
                }
            }

        HorizontalPager(
            pagerState,
            Modifier.heightIn(min = with(density) { maxHeightPx.toDp() }),
            pageSpacing = 16.dp,
            beyondViewportPageCount = if (preload) 1 else 0,

        ) {
             page ->
            Box(modifier = Modifier
                .fillMaxWidth()
                .onSizeChanged {if(it.height > maxHeightPx) maxHeightPx = it.height})
            { pages[page]() }

        }
    }

}