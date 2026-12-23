package com.firebaseapp.controlefinanceiro.ui.screens.settings

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.firebaseapp.controlefinanceiro.R
import com.firebaseapp.controlefinanceiro.data.datastore.DataStoreViewModel
import com.firebaseapp.controlefinanceiro.defaults.paddingDefault
import com.firebaseapp.controlefinanceiro.defaults.paddingSmall
import com.firebaseapp.controlefinanceiro.defaults.paddingTiny
import com.firebaseapp.controlefinanceiro.ui.ViewModelProviders

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    navigateToCategories: () -> Unit,
    dataStoreViewModel: DataStoreViewModel = viewModel(factory = ViewModelProviders.Factory)
) {

    val hapticEnabled by dataStoreViewModel.isHapticEnabled.collectAsState()

    val currentCurrency by dataStoreViewModel.currentCurrency.collectAsState()

    var showCurrencyDialog by rememberSaveable { mutableStateOf(false) }

    val countries = stringArrayResource(R.array.reply_currency_entries)

    val values = stringArrayResource(R.array.reply_currency_values)

    val selectedIndex = values.indexOfFirst { it == currentCurrency }

    if (showCurrencyDialog) {


        BasicAlertDialog(onDismissRequest = { showCurrencyDialog = false }) {
            Column(
                Modifier
                    .background(
                        MaterialTheme.colorScheme.surface,
                        RoundedCornerShape(paddingDefault())
                    )
                    //.verticalScroll(rememberScrollState())
                    .fillMaxWidth()
                    .fillMaxHeight(0.9f)
                    .padding(vertical = paddingTiny())
            ) {

                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = paddingSmall()),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        stringResource(R.string.default_currency),
                        Modifier.padding(paddingSmall()),
                        fontWeight = FontWeight.Bold,
                    )
                }

                HorizontalDivider()

                val listState = rememberLazyListState(
                    initialFirstVisibleItemIndex = selectedIndex
                )

                LazyColumn(
                    modifier = Modifier
                        .weight(0.8f)
                        .padding(start = paddingSmall()),
                    state = listState
                ) {
                    itemsIndexed(countries.toList()) { index, country ->
                        val value = values[index]
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    dataStoreViewModel.updateCurrency(value)
                                    showCurrencyDialog = false
                                }
                                .padding(all = paddingSmall()),
                            verticalAlignment = Alignment.CenterVertically
                        ) {


                            if (value == currentCurrency) {
                                Icon(
                                    imageVector = Icons.Default.RadioButtonChecked,
                                    null,
                                    Modifier
                                        .padding(start = paddingTiny()),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.RadioButtonUnchecked,
                                    null,
                                    Modifier
                                        .padding(start = paddingTiny())
                                )
                            }
                            Spacer(Modifier.padding(end = paddingSmall()))
                            Text(
                                country,
                                //fontWeight = if (value == currentCurrency) FontWeight.Bold else FontWeight.Normal
                            )


                        }

                    }

                }

                HorizontalDivider()
                Spacer(Modifier.height(paddingSmall()))

                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = paddingSmall()),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Button(onClick = { showCurrencyDialog = false }) {
                        Text(stringResource(R.string.close))
                    }
                }

            }


        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            //.safeDrawingPadding()
            .padding(horizontal = paddingDefault())
            .verticalScroll(rememberScrollState()),
    ) {

        Text(
            stringResource(R.string.defaults),
            Modifier
                .padding(horizontal = paddingDefault())
                .padding(top = paddingDefault())
                .padding(bottom = paddingSmall()),
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.primary
        )

        Card(Modifier.fillMaxWidth()) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .clickable {
                        navigateToCategories()
                    }) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {

//                    Icon(
//                        imageVector = Icons.Outlined.Category,
//                        null,
//                        Modifier.padding(start = paddingSmall()).padding(top = paddingSmall()),
//                    )
//
//                    Spacer(Modifier.width(paddingSmall()))

                    Text(
                        stringResource(R.string.categories),
                        Modifier
                            .padding(paddingSmall())
                            .padding(top = paddingSmall())
                            .padding(start = paddingSmall())
                    )


//


                }
            }

            HorizontalDivider()
            Box(
                Modifier
                    .fillMaxWidth()
                    .clickable {
                        showCurrencyDialog = true
                    }) {
                Row(
                    Modifier
                        .padding(paddingSmall())
                        .padding(horizontal = paddingSmall())
                        //.padding(bottom = paddingSmall())
                        .fillMaxWidth()
                ) {
                    Text(
                        stringResource(R.string.default_currency),
                    )
                    Spacer(Modifier.weight(1f))
                    val index = values.indexOfFirst { it == currentCurrency }
                    val currency = countries[index]
                    Text(
                        currency,
                        fontSize = 14.sp
                    )
                }

            }

            HorizontalDivider()

            if (!dataStoreViewModel.loading) {
                Box(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            stringResource(R.string.vibrate),
                            Modifier
                                .padding(paddingSmall())
                                .padding(start = paddingSmall())
                                .padding(bottom = paddingSmall())


                        )
                        Spacer(Modifier.weight(1f))
                        Switch(
                            checked = hapticEnabled,
                            onCheckedChange = {
                                dataStoreViewModel.updateHaptic(it)
                            },
                            modifier = Modifier.padding(end = paddingSmall())
                        )
                    }
                }
            }
        }

    }
}