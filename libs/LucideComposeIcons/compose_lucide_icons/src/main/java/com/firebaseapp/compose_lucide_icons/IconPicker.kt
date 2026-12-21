package com.firebaseapp.compose_lucide_icons


import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.firebaseapp.compose_lucide_icons.defaults.paddingDefault
import com.firebaseapp.compose_lucide_icons.defaults.paddingExtraLarge
import com.firebaseapp.compose_lucide_icons.defaults.paddingLarge
import com.firebaseapp.compose_lucide_icons.helpers.IconsHelper


@Composable
fun IconPicker(modifier: Modifier = Modifier, onIconSelected: (Int) -> Unit) {

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {


        val listState = rememberLazyGridState()

        val list = IconsHelper.iconsByCategories

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 60.dp),
            Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(horizontal = paddingExtraLarge()),
            contentPadding = PaddingValues(bottom = 120.dp, start = paddingDefault()),
            state = listState
        ) {
            list.forEach { (category, icons) ->
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Spacer(Modifier.height(paddingDefault()))
                }


                items(icons.values.toList()) { image ->
                    Column() {
                        Image(
                            painter = painterResource(image),
                            contentDescription = "",
                            modifier = Modifier
                                .size(24.dp)
                                .clickable {
                                    onIconSelected(image)
                                },
                            //colorFilter = ColorFilter.tint(Color.Red)
                        )

                        Spacer(Modifier.padding(paddingLarge()))
                    }

                }
            }
        }
    }
}




