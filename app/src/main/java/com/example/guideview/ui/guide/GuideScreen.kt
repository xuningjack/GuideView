package com.example.guideview.ui.guide

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.guideview.R
import com.example.guideview.ui.theme.EntryRed

private data class GuidePage(
    @DrawableRes val imageRes: Int,
    @StringRes val descriptionRes: Int,
)

private val GuidePages = listOf(
    GuidePage(R.drawable.img_bootpage1, R.string.guide_page_record),
    GuidePage(R.drawable.img_bootpage2, R.string.guide_page_timeline),
    GuidePage(R.drawable.img_bootpage3, R.string.guide_page_share),
    GuidePage(R.drawable.img_bootpage4, R.string.guide_page_channels),
)

@Composable
fun GuideScreen(onEnter: () -> Unit) {
    val pagerState = rememberPagerState(pageCount = { GuidePages.size })
    val isLastPage = pagerState.currentPage == GuidePages.lastIndex

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .navigationBarsPadding(),
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            beyondViewportPageCount = 1,
        ) { page ->
            val item = GuidePages[page]
            Image(
                painter = painterResource(item.imageRes),
                contentDescription = stringResource(item.descriptionRes),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
                alignment = Alignment.Center,
            )
        }

        AnimatedVisibility(
            visible = isLastPage,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp),
            enter = fadeIn(tween(durationMillis = 300)),
            exit = fadeOut(tween(durationMillis = 150)),
        ) {
            EnterAppButton(onClick = onEnter)
        }
    }
}

@Composable
private fun EnterAppButton(onClick: () -> Unit) {
    var accepted by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(2.dp)
    Box(
        modifier = Modifier
            .testTag("guide_enter")
            .heightIn(min = 48.dp)
            .clip(shape)
            .border(width = 1.5.dp, color = EntryRed, shape = shape)
            .clickable(
                enabled = !accepted,
                role = Role.Button,
                onClick = {
                    accepted = true
                    onClick()
                },
            )
            .padding(PaddingValues(horizontal = 28.dp, vertical = 10.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.now_entry),
            color = EntryRed,
            fontSize = 20.sp,
            letterSpacing = 6.sp,
        )
    }
}
