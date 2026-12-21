package com.firebaseapp.controlefinanceiro.ui.screens.categories

import android.app.AlertDialog
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.firebaseapp.compose_lucide_icons.IconItemPicker
import com.firebaseapp.compose_lucide_icons.helpers.IconsHelper
import com.firebaseapp.controlefinanceiro.R
import com.firebaseapp.controlefinanceiro.defaults.paddingDefault
import com.firebaseapp.controlefinanceiro.defaults.paddingExtraLarge
import com.firebaseapp.controlefinanceiro.defaults.paddingLarge
import com.firebaseapp.controlefinanceiro.defaults.paddingSmall
import com.firebaseapp.controlefinanceiro.helpers.ColorsHelper
import com.firebaseapp.controlefinanceiro.ui.ViewModelProviders
import com.firebaseapp.controlefinanceiro.ui.components.hapticClick

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterCategoryScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegisterCategoryViewModel = viewModel(factory = ViewModelProviders.Factory),
) {

    val registerUiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val showError = rememberSaveable { mutableStateOf(false) }
    val messageError = rememberSaveable { mutableStateOf("") }
    val messageEmpty = stringResource(R.string.enter_the_category_name_please)
    val messageNameExists =
        stringResource(R.string.this_name_is_already_being_used_by_another_category)

    Scaffold(
        modifier = modifier
            .fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                windowInsets = TopAppBarDefaults.windowInsets,
                title = {
                    Text(
                        stringResource(R.string.add_category),
                        color = MaterialTheme.colorScheme.background
                    )
                },
                actions = {
                    TextButton(onClick = hapticClick {
                        viewModel.insertCategory(
                            registerUiState.details,
                            onSuccess = {
                                navigateBack()
                            },
                            onError = { error ->
                                val message = when (error) {
                                    CategoryInsertError.EMPTY_NAME_ERROR -> messageEmpty
                                    CategoryInsertError.NAME_EXISTS_ERROR -> messageNameExists
                                }
                                messageError.value = message
                                showError.value = true

                            })
                    }) {
                        Text(
                            stringResource(R.string.save),
                            color = MaterialTheme.colorScheme.background
                        )
                    }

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
        }) { innerPadding ->

        if (showError.value) {
            AlertDialog(
                onDismissRequest = { showError.value = false },
                confirmButton = {
                    Button(onClick = { showError.value = false }) {
                        Text(stringResource(R.string.ok))
                    }
                },
                text = {
                    Text(messageError.value, fontSize = 16.sp)
                })
        }

        if (!registerUiState.isLoading) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .imePadding()
            ) {
                RegisterCategoryBody(
                    registerUiState = registerUiState.details,
                    onUpdate = {
                        viewModel.updateUiState(it)
                    }
                )
            }
        }

    }

}

@Composable
fun RegisterCategoryBody(
    registerUiState: RegisterCategoryDetails,
    onUpdate: (RegisterCategoryDetails) -> Unit,
) {

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(),
        horizontalAlignment = Alignment.Start,
    ) {


        ExpenseTypeChips(
            details = registerUiState,
            onChangeToExpense = { details ->
                onUpdate(details)
            },
            onChangeToIncome = { details ->
                onUpdate(details)
            }
        )



        OutlinedTextField(
            value = registerUiState.categoryName,
            onValueChange = {
                onUpdate(registerUiState.copy(categoryName = it))
            },

            trailingIcon = {

            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = paddingSmall())
                .padding(top = paddingLarge())
                .padding(start = paddingLarge()),
            //label = { Text(stringResource(R.string.notes)) },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done
            ),
            placeholder = {
                Text(
                    "${stringResource(R.string.enter_the_category_name)}",
                    modifier = Modifier.padding(start = paddingSmall())
                )
            },
            leadingIcon = {

                Box(modifier = Modifier.padding(end = paddingDefault())) {
                    CategoryItemPreview(
                        categoryIcon = registerUiState.categoryIcon,
                        color = ColorsHelper(context).colorByName(registerUiState.categoryColor)
                    )
                }


            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.background,
                unfocusedContainerColor = MaterialTheme.colorScheme.background,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            )
        )


        val colors = ColorsHelper(context).colors.toList()
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = paddingExtraLarge())
                .padding(horizontal = paddingDefault()),
            horizontalArrangement = Arrangement.spacedBy(
                paddingDefault(),
                Alignment.CenterHorizontally
            ),
            verticalArrangement = Arrangement.spacedBy(paddingLarge())
        ) {
            colors.forEach { color ->
                Box(
                    modifier = Modifier
                        .size(paddingExtraLarge())
                        .aspectRatio(1f)
                        .clip(CircleShape)
                        .background(color.second)
                        .clickable(indication = null, interactionSource = null) {
                            onUpdate(registerUiState.copy(categoryColor = color.first))
                        }) {
                    if (registerUiState.categoryColor == color.first) {
                        Icon(
                            imageVector = Icons.Default.Check, null, modifier = Modifier.align(
                                Alignment.Center
                            )
                        )
                    }
                }
            }
        }

        Box(modifier = Modifier.fillMaxWidth()) {
            IconItemPicker(
                modifier = Modifier,
                initialSelection = registerUiState.categoryIcon,
                onIconSelected = { (iconId, iconName) ->
                    onUpdate(registerUiState.copy(categoryIcon = iconName))
                })
        }

    }
}


@Composable
fun ExpenseTypeChips(
    details: RegisterCategoryDetails,
    onChangeToExpense: (RegisterCategoryDetails) -> Unit,
    onChangeToIncome: (RegisterCategoryDetails) -> Unit,

    ) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = paddingDefault()),
        horizontalArrangement = Arrangement.spacedBy(paddingDefault()),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Spacer(Modifier.weight(1f))
        FilterChip(
            onClick = {
                //selected = 0
                onChangeToExpense(details.copy(selectedOption = 0))
            },
            label = {
                Text(
                    stringResource(R.string.expense),
                    Modifier.padding(vertical = paddingSmall()),
                    fontSize = 16.sp
                )
            },
            selected = details.selectedOption == 0,
            leadingIcon = if (details.selectedOption == 0) {
                {
                    Icon(
                        imageVector = Icons.Filled.Done,
                        contentDescription = "",
                        modifier = Modifier.size(FilterChipDefaults.IconSize)
                    )
                }
            } else {
                null
            },
            shape = RoundedCornerShape(paddingExtraLarge())
        )

        FilterChip(
            onClick = {
                //selected = 1
                onChangeToIncome(details.copy(selectedOption = 1))
            },
            label = {
                Text(
                    stringResource(R.string.income),
                    Modifier.padding(vertical = paddingSmall()),
                    fontSize = 16.sp
                )
            },
            selected = details.selectedOption == 1,
            leadingIcon = if (details.selectedOption == 1) {
                {
                    Icon(
                        imageVector = Icons.Filled.Done,
                        contentDescription = "",
                        modifier = Modifier.size(FilterChipDefaults.IconSize)
                    )
                }
            } else {
                null
            },
            shape = RoundedCornerShape(paddingExtraLarge())
        )
        Spacer(Modifier.weight(1f))
    }
}

@Composable
fun CategoryItemPreview(
    categoryIcon: String,
    color: Color,
) {
    Box(
        Modifier
            .size(54.dp)
    ) {

        Box(Modifier.size(54.dp)) {
            Box(
                Modifier
                    .background(
                        color = color, shape = CircleShape
                    )
                    .size(54.dp)
            )
            Icon(
                painter = IconsHelper.iconByName(categoryIcon),
                "",
                Modifier
                    .align(Alignment.Center)
                    .size(28.dp),
                tint = colorResource(R.color.dark_light_gray)
            )

        }


    }
}