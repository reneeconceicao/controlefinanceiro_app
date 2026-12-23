package com.firebaseapp.controlefinanceiro.ui.screens.categories

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.viewmodel.compose.viewModel
import com.firebaseapp.controlefinanceiro.R
import com.firebaseapp.controlefinanceiro.data.entities.Category
import com.firebaseapp.controlefinanceiro.data.entities.CategoryType
import com.firebaseapp.controlefinanceiro.defaults.paddingDefault
import com.firebaseapp.controlefinanceiro.defaults.paddingSmall
import com.firebaseapp.controlefinanceiro.defaults.paddingTiny
import com.firebaseapp.controlefinanceiro.helpers.ColorsHelper
import com.firebaseapp.controlefinanceiro.ui.ViewModelProviders
import com.firebaseapp.controlefinanceiro.ui.screens.home.CategoryContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDetailsDialog(
    context: Context,
    categoryId: Int,
    onEdit: (Category) -> Unit,
    onDelete: (Category) -> Unit, // word, index, deleteNext, deleteAll
    onDismissRequest: () -> Unit,
    viewModel: CategoryDetailsViewModel = viewModel(factory = ViewModelProviders.Factory),
) {

    val category by viewModel.currentWordStateFlow.collectAsState()

    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    viewModel.updateCategoryId(categoryId)

    if (showDeleteDialog) {
        category?.let {
            DeleteDialog(
                category = it,
                onDelete = { word ->
                    onDelete(word)
                    onDismissRequest()
                },
                onDismissRequest = {
                    showDeleteDialog = false
                }
            )
        }
    }

    BasicAlertDialog(
        onDismissRequest = {
            viewModel.clearCategoryValue()
            onDismissRequest()
        }) {


        Column(
            modifier = Modifier
                .background(
                    MaterialTheme.colorScheme.surface,
                    RoundedCornerShape(paddingDefault())
                )
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
                .padding(vertical = paddingTiny())
                .padding(start = paddingSmall())
        ) {
            Box(Modifier.fillMaxWidth()) {
                Icon(
                    imageVector = Icons.Default.Close,
                    "",
                    Modifier
                        .align(Alignment.TopEnd)
                        .clickable(interactionSource = null, indication = null) {
                            onDismissRequest()
                        }
                        .padding(paddingDefault())
                )
            }



            category?.let { it ->
                val icon = it.categoryIcon

                val color = ColorsHelper(context).colorByName(
                    it.categoryColor
                )

                val type =
                    if (it.categoryType == CategoryType.Income) CategoryType.Income else CategoryType.Expense

                val typeLabel =
                    if (it.categoryType == CategoryType.Income) stringResource(R.string.income) else stringResource(
                        R.string.expense
                    )

                Column(
                    Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(paddingSmall())
                ) {

                    Text(typeLabel, fontWeight = FontWeight.SemiBold)

                    CategoryContainer(categoryIcon = icon, color = color, type = type)

                    Text(it.categoryName)

                    Spacer(Modifier.height(paddingSmall()))
                }







                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = paddingSmall()),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            showDeleteDialog = true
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
                    Spacer(Modifier.padding(horizontal = paddingDefault()))
                    Button(onClick = {
                        category?.let {
                            onEdit(it)
                        }
                        onDismissRequest()
                    }) {
                        Text(stringResource(R.string.edit))
                    }
                }

            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeleteDialog(
    category: Category,
    onDelete: (Category) -> Unit,
    onDismissRequest: () -> Unit,
) {

    BasicAlertDialog(onDismissRequest = onDismissRequest) {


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
                    onDismissRequest()
                }) {
                    Text(stringResource(R.string.cancel))
                }

                Button(onClick = {
                    onDelete(category)
                    onDismissRequest()
                }) {
                    Text(stringResource(R.string.delete))
                }
            }

        }
    }

}

