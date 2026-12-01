package com.firebaseapp.controlefinanceiro.ui.screens.edit

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.firebaseapp.controlefinanceiro.R
import com.firebaseapp.controlefinanceiro.ui.ViewModelProviders
import com.firebaseapp.controlefinanceiro.ui.components.SaveOptionsDialog
import com.firebaseapp.controlefinanceiro.ui.screens.register.RegisterScreenBody


@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditScreen(
    modifier: Modifier = Modifier,
    navigateBack: () -> Unit,
    navigateCategories: (Int) -> Unit,
    navigateCamera: () -> Unit,
    resultForCamera: String?,
    viewModel: EditViewModel = viewModel(factory = ViewModelProviders.Factory)
) {

    val registerUiState by viewModel.uiState.collectAsState()



    AnimatedVisibility(viewModel.loading.value, enter = slideInHorizontally { it }) {

        Scaffold(
            modifier = modifier
                .fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                TopAppBar(
                    windowInsets = TopAppBarDefaults.windowInsets,
                    title = { Text(stringResource(R.string.register), color = MaterialTheme.colorScheme.background) },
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
            }
        ) { innerPadding ->

            var showSaveOptionsDialog by remember { mutableStateOf(false) }


            if (showSaveOptionsDialog) {
                SaveOptionsDialog(
                    thisMonthSelected = {
                        viewModel.updateRecurrencyWord(viewModel.recurrenceIndex ?: 0)
                        navigateBack()
                    },
                    thisMothAndNextSelected = {
                        viewModel.updateThisWordAndNext(viewModel.recurrenceIndex ?: 0)
                        navigateBack()
                    },
                    onDismissRequest = {
                        showSaveOptionsDialog = false
                    }
                )
            }

            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .imePadding(),
            ) {


                RegisterScreenBody(
                    registerUiState = registerUiState,
                    onUpdate = viewModel::updateUiState,
                    onSave = {
                        if (viewModel.isEditingRecurrency) {
                            if (viewModel.isDifferentMonths(
                                    viewModel.originalDate.value,
                                    registerUiState.details.date
                                )
                            ) {
                                viewModel.updateRecurrencyWord(viewModel.recurrenceIndex ?: 0)
                                navigateBack()
                            } else {
                                showSaveOptionsDialog = true
                            }
                        } else {
                            viewModel.updateOneTimeWord()
                            navigateBack()
                        }
                    },
                    categoriesExpense = registerUiState.details.categoriesExpense,
                    categoriesIncome = registerUiState.details.categoriesIncome,
                    images = registerUiState.details.images,
                    navigateCategories = navigateCategories,
                    navigateCamera = navigateCamera,
                    resultForCamera = resultForCamera,
                    isEditingDeletedCategoryFlag = true
                )


            }
        }
    }

}