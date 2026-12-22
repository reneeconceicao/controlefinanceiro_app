package com.firebaseapp.compose_lucide_icons


import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.firebaseapp.compose_lucide_icons.defaults.paddingDefault
import com.firebaseapp.compose_lucide_icons.defaults.paddingExtraLarge
import com.firebaseapp.compose_lucide_icons.defaults.paddingLarge
import com.firebaseapp.compose_lucide_icons.helpers.IconsHelper


@Composable
fun IconItemPicker(
    modifier: Modifier = Modifier,
    initialSelection: String = "",
    onIconSelected: (IconItem) -> Unit
) {

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {

        var firstScroll by remember { mutableStateOf(true) }

        val listState = rememberLazyGridState()

        val list = IconsHelper.iconItemsByCategory

        var currentSelection by rememberSaveable {
            mutableStateOf(initialSelection.ifEmpty {
                IconsHelper.iconItemsByCategory.values.first().first().iconName
            })
        }

        val context = LocalContext.current

        LaunchedEffect(currentSelection) {
            val index = list.values
                .flatten()
                .indexOfFirst { it.iconName == currentSelection }

            if (index < 0) return@LaunchedEffect

            if (firstScroll) {
                listState.scrollToItem(index)
                firstScroll = false
            }

            val item = listState.layoutInfo.visibleItemsInfo
                .firstOrNull { it.index == index }
                ?: return@LaunchedEffect

            val viewport = listState.layoutInfo.viewportSize.height
            val itemCenter = item.offset.y + item.size.height / 2
            val offset = itemCenter - viewport / 2

            listState.animateScrollBy(offset.toFloat())
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 60.dp),
            Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                //.fillMaxHeight()
                .padding(horizontal = paddingExtraLarge()),
            contentPadding = PaddingValues(bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(paddingDefault()),
            state = listState
        ) {
            list.forEach { (category, icons) ->
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Spacer(Modifier.height(paddingDefault()))
                    Text(
                        IconsHelper.getCategoryName(context, category).uppercase(),
                        Modifier.fillMaxWidth().padding(vertical = paddingDefault()),
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center
                    )
                }


                items(icons) { image ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(40.dp)) {
                            val color = if (image.iconName == currentSelection)
                                MaterialTheme.colorScheme.primaryContainer else Color.Transparent

                            Box(
                                Modifier
                                    .background(
                                        color = color, shape = CircleShape
                                    )
                                    .size(40.dp)
                                    .align(Alignment.Center)
                            )

                            Image(
                                painter = painterResource(image.iconId),
                                contentDescription = "",
                                modifier = Modifier
                                    .size(24.dp)
                                    .align(Alignment.Center)
                                    .clickable(indication = null, interactionSource = null) {
                                        onIconSelected(image)
                                        currentSelection = image.iconName
                                    },
                                colorFilter = if (image.iconName == currentSelection) ColorFilter.tint(
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                ) else ColorFilter.tint(MaterialTheme.colorScheme.onBackground)

                            )

                            Spacer(Modifier.padding(paddingLarge()))
                        }
                    }
                }
            }
        }
    }
}




