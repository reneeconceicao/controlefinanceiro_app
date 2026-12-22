package com.firebaseapp.controlefinanceiro.ui.screens.categories

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.firebaseapp.controlefinanceiro.R
import com.firebaseapp.controlefinanceiro.data.entities.Category
import com.firebaseapp.controlefinanceiro.data.entities.CategoryType
import com.firebaseapp.controlefinanceiro.defaults.paddingDefault
import com.firebaseapp.controlefinanceiro.defaults.paddingLarge
import com.firebaseapp.controlefinanceiro.defaults.paddingSmall
import com.firebaseapp.controlefinanceiro.defaults.paddingTiny
import com.firebaseapp.controlefinanceiro.helpers.ColorsHelper
import com.firebaseapp.controlefinanceiro.ui.ViewModelProviders
import com.firebaseapp.controlefinanceiro.ui.components.hapticClick
import com.firebaseapp.controlefinanceiro.ui.screens.home.CategoryContainer
import kotlinx.coroutines.launch
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(
    navigateAddCategory: (Int) -> Unit,
    navigateToEditCategory: (id: Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CategoriesViewModel = viewModel(factory = ViewModelProviders.Factory),
) {

    val homeUiState = viewModel.categoriesUiState.collectAsState()
    var currentOption by remember { mutableIntStateOf(0) }

    Scaffold(
        modifier = modifier
            .fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                windowInsets = TopAppBarDefaults.windowInsets,
                title = {
                    Text(
                        stringResource(R.string.categories),
                        color = MaterialTheme.colorScheme.background
                    )
                },
                navigationIcon = {
                    IconButton(onClick = navigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            stringResource(R.string.back),
                            tint = MaterialTheme.colorScheme.background
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = hapticClick {
                    navigateAddCategory(currentOption)
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(bottom = paddingLarge())
            ) {
                Row(
                    Modifier.padding(horizontal = paddingDefault(), vertical = paddingSmall()),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "")
                    Text(stringResource(R.string.add_category))
                }
            }


        }) { innerPadding ->
        AnimatedVisibility(visible = !viewModel.loading, enter = fadeIn()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .imePadding()
            ) {

                CategoriesList(
                    categoriesUiState = homeUiState.value,
                    onEditNavigate = { categoryId ->
                        navigateToEditCategory(categoryId.id)
                    },
                    onDelete = {
                        viewModel.deleteCategory(it)
                    },
                    onChangePage = { currentOption = it },
                    onChangePosition = { list ->
                        viewModel.onChangePosition(list)
                    }
                )
            }
        }
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesList(
    categoriesUiState: CategoriesUiState,
    onEditNavigate: (Category) -> Unit,
    onDelete: (Category) -> Unit,
    onChangePage: (Int) -> Unit,
    onChangePosition: (List<Category>) -> Unit
) {

    val context = LocalContext.current
    val expenseList = categoriesUiState.expenseList
    val incomeList = categoriesUiState.incomeList
    var currentCategory: Category? by remember { mutableStateOf(null) }
    var showDelete by rememberSaveable { mutableStateOf(false) }
    var showOptions by rememberSaveable { mutableStateOf(false) }

    if (showOptions) {
        BasicAlertDialog(onDismissRequest = { showOptions = false }) {
            Column(
                modifier = Modifier
                    .background(
                        MaterialTheme.colorScheme.surface,
                        RoundedCornerShape(paddingDefault())
                    )
                    .padding(vertical = paddingTiny(), horizontal = paddingDefault())
            ) {

                currentCategory?.let {

                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = paddingDefault()),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Box(Modifier.fillMaxWidth()) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                "",
                                Modifier
                                    .align(Alignment.TopEnd)
                                    .clickable(interactionSource = null, indication = null) {
                                        showOptions = false
                                    }
                            )
                        }

                        CategoryContainer(
                            categoryIcon = it.categoryIcon,
                            color = ColorsHelper(context).colorByName(it.categoryColor)
                        )

                        Text(
                            it.categoryName
                        )
                    }

                }

                Spacer(Modifier.height(paddingTiny()))

                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = paddingDefault()),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {

                    Button(
                        onClick = {
                            showOptions = false
                            showDelete = true
                        },
                        colors = ButtonColors(
                            containerColor = Color.Red,
                            contentColor = Color.White,
                            disabledContainerColor = Color.LightGray,
                            disabledContentColor = Color.Black
                        )
                    ) {
                        Text(stringResource(R.string.delete))
                    }

                    Button(onClick = {
                        showOptions = false
                        currentCategory?.let {
                            onEditNavigate(it)
                        }

                    }) {
                        Text(stringResource(R.string.edit))
                    }


                }
            }

        }
    }

    if (showDelete) {
        BasicAlertDialog(onDismissRequest = { showDelete = false }) {
            Column(
                modifier = Modifier
                    .background(
                        MaterialTheme.colorScheme.surface,
                        RoundedCornerShape(paddingDefault())
                    )
                    .padding(vertical = paddingTiny(), horizontal = paddingDefault())
            ) {
                Text(
                    stringResource(R.string.are_you_sure_you_want_to_delete), Modifier
                        .padding(paddingDefault())
                        .fillMaxWidth(), textAlign = TextAlign.Start
                )
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = paddingDefault()),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Button(onClick = {
                        showDelete = false
                    }) {
                        Text(stringResource(R.string.cancel))
                    }

                    Button(onClick = {
                        currentCategory?.let {
                            onDelete(it)
                        }
                        showDelete = false
                    }) {
                        Text(stringResource(R.string.delete))
                    }
                }
            }

        }
    }

    val options = listOf(
        stringResource(R.string.expenses),
        stringResource(R.string.incomes)
    )
    val pagerState = rememberPagerState(
        initialPage = categoriesUiState.initialOption,
        pageCount = { 2 })
    val scope = rememberCoroutineScope()

    LaunchedEffect(pagerState.currentPage) {
        onChangePage(pagerState.currentPage)
    }

    PrimaryTabRow(
        pagerState.currentPage,
        Modifier
            .background(Color.Transparent)
            .navigationBarsPadding(),
        //.padding(vertical = paddingDefault()),
        indicator = {
            TabRowDefaults.PrimaryIndicator(
                modifier = Modifier
                    .tabIndicatorOffset(
                        selectedTabIndex = pagerState.currentPage,
                        matchContentSize = false
                    ),
                width = Dp.Unspecified
            )
        },
        divider = {
        }
    ) {


        options.forEachIndexed { index, string ->
            val selected = pagerState.currentPage == index
            Tab(
                selected, onClick = {
                    scope.launch {
                        pagerState.animateScrollToPage(index)
                    }
                }, modifier = Modifier
                    .background(MaterialTheme.colorScheme.background)
                    .padding()
            ) {
                Text(
                    string,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.padding(vertical = paddingDefault())
                )
            }
        }
    }



    HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize(),
        verticalAlignment = Alignment.Top
    ) { page ->

//        var target = if (page == 0) expenseList else incomeList
        var target by remember { mutableStateOf(if (page == 0) expenseList else incomeList) }

        LaunchedEffect(expenseList, incomeList, page) {
            target = if (page == 0) expenseList else incomeList
        }

        if (target.isEmpty()) {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    stringResource(R.string.no_categories_found),
                    Modifier
                        .padding(paddingLarge())
                        .padding(top = paddingLarge())
                        .fillMaxWidth(),
                    fontSize = 24.sp,
                    textAlign = TextAlign.Center
                )
            }

        } else {
//            val draggableItems by remember {
//                derivedStateOf { target.size }
//            }
//            val stateList = rememberLazyListState()
//
//            val dragDropState =
//                rememberDragDropState(
//                    lazyListState = stateList,
//                    draggableItemsNum = draggableItems,
//                    onMove = { fromIndex, toIndex ->
//                        target = target.toMutableList().apply { add(toIndex, removeAt(fromIndex)) }
//                    },
//                    onDragEnd = {
//                        onChangePosition(target)
//                    })

            val lazyListState = rememberLazyListState()

            val reorderableLazyListState =
                rememberReorderableLazyListState(lazyListState) { from, to ->
                    target = target.toMutableList().apply { add(to.index, removeAt(from.index)) }
                }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = lazyListState,
                contentPadding = PaddingValues(bottom = 120.dp)
            ) {

                items(items = target, key = { it.id }) { category ->
                    ReorderableItem(reorderableLazyListState, key = category.id) { isDragging ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(interactionSource = null, indication = null) {
                                    currentCategory = category
                                    showOptions = true
                                }

                        ) {

                            val icon = category.categoryIcon

                            val color = ColorsHelper(context).colorByName(
                                category.categoryColor
                            )

                            Row(
                                Modifier.padding(start = paddingDefault()),
                                verticalAlignment = Alignment.CenterVertically
                            ) {


                                CategoryContainer(
                                    categoryIcon = icon,
                                    color = color,
                                    type = CategoryType.Income,
                                    hasPhotos = false
                                )


                                Text(
                                    category.categoryName,
                                    Modifier
                                        .padding(paddingDefault())
                                        .weight(1f)
                                        .padding(vertical = paddingSmall()),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,

                                    )

                                Icon(

                                    imageVector = Icons.Default.DragHandle,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .draggableHandle(
                                            onDragStarted = {

                                            },
                                            onDragStopped = {
                                                onChangePosition(target)
                                            },
                                        )
                                        .padding(all = paddingDefault()),

                                    )
                            }
                            HorizontalDivider(
                                Modifier,
                                DividerDefaults.Thickness,
                                DividerDefaults.color
                            )
                        }
                    }
                }
            }
        }

    }


}
