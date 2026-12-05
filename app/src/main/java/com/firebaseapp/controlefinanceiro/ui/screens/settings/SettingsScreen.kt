package com.firebaseapp.controlefinanceiro.ui.screens.settings

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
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

    if (showCurrencyDialog) {
        val countries = stringArrayResource(R.array.reply_currency_entries)
        val values = stringArrayResource(R.array.reply_currency_values)

        BasicAlertDialog(onDismissRequest = { showCurrencyDialog = false }) {
            Column(
                Modifier
                    .background(
                        MaterialTheme.colorScheme.surface,
                        RoundedCornerShape(paddingDefault())
                    )
                    //.verticalScroll(rememberScrollState())
                    .fillMaxWidth()

                    .padding(vertical = paddingTiny())
                    .padding(start = paddingSmall())
            ) {

                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = paddingSmall()),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        "Select the default currency",
                        Modifier.padding(paddingSmall()),
                        fontWeight = FontWeight.Bold,
                    )
                }
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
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

                            Text(
                                country,
                                fontWeight = if (value == currentCurrency) FontWeight.Bold else FontWeight.Normal
                            )
                            Spacer(Modifier.weight(1f))
                            if (value == currentCurrency) {
                                Icon(imageVector = Icons.Default.Check, null)
                            }
                        }

                    }

                }

                Spacer(Modifier.height(paddingSmall()))

                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = paddingSmall()),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Button(onClick = { showCurrencyDialog = false }) {
                        Text(stringResource(R.string.cancel))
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
            "Categories",
            Modifier.padding(paddingDefault()),
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )

        Card(Modifier.fillMaxWidth()) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .clickable {
                        navigateToCategories()
                    }) {
                Text(
                    stringResource(R.string.categories),
                    Modifier
                        .padding(paddingSmall())
                        .padding(start = paddingSmall())
                        .padding(top = paddingSmall())
                        .fillMaxWidth()

                )
            }


            HorizontalDivider()
            Box(
                Modifier
                    .fillMaxWidth()
                    .clickable {
                        showCurrencyDialog = true
                    }) {
                Text(
                    "Edit currency",
                    Modifier
                        .padding(paddingSmall())
                        .padding(start = paddingSmall())
                        //.padding(bottom = paddingSmall())
                        .fillMaxWidth()
                )
            }

            HorizontalDivider()

            if (!dataStoreViewModel.loading) {
                Box(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Haptic",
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