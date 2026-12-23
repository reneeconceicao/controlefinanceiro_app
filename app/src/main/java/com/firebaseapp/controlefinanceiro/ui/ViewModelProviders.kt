package com.firebaseapp.controlefinanceiro.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.firebaseapp.controlefinanceiro.MoneyManagerApplication
import com.firebaseapp.controlefinanceiro.data.datastore.DataStoreViewModel
import com.firebaseapp.controlefinanceiro.data.datastore.PreferencesDataStore
import com.firebaseapp.controlefinanceiro.ui.screens.budgets.BudgetViewModel
import com.firebaseapp.controlefinanceiro.ui.screens.categories.CategoriesViewModel
import com.firebaseapp.controlefinanceiro.ui.screens.categories.CategoryDetailsViewModel
import com.firebaseapp.controlefinanceiro.ui.screens.categories.EditCategoryViewModel
import com.firebaseapp.controlefinanceiro.ui.screens.categories.RegisterCategoryViewModel
import com.firebaseapp.controlefinanceiro.ui.screens.edit.EditViewModel
import com.firebaseapp.controlefinanceiro.ui.screens.graphics.GraphicsViewModel
import com.firebaseapp.controlefinanceiro.ui.screens.home.DetailsViewModel
import com.firebaseapp.controlefinanceiro.ui.screens.home.HomeViewModel
import com.firebaseapp.controlefinanceiro.ui.screens.register.RegisterViewModel
import com.firebaseapp.controlefinanceiro.ui.screens.reports.ReportViewModel


object ViewModelProviders {
    val Factory = viewModelFactory {

        initializer {
            HomeViewModel(getApplication().wordRepository)
        }

        initializer {
            ReportViewModel(getApplication().wordRepository)
        }

        initializer {
            GraphicsViewModel(getApplication().wordRepository)
        }

        initializer {
            RegisterViewModel(
                getApplication().wordRepository,
                getApplication().categoryRepository,
                createSavedStateHandle()
            )
        }

        initializer {
            EditViewModel(
                getApplication().wordRepository,
                getApplication().categoryRepository,
                createSavedStateHandle()
            )
        }

        initializer {
            RegisterCategoryViewModel(
                getApplication().categoryRepository,
                createSavedStateHandle()
            )
        }

        initializer {
            EditCategoryViewModel(
                getApplication().categoryRepository,
                createSavedStateHandle()
            )
        }

        initializer {
            CategoriesViewModel(
                getApplication().categoryRepository,
                getApplication().budgetRepository,
                getApplication().wordRepository,
                createSavedStateHandle()
            )
        }

        initializer {
            BudgetViewModel(getApplication().budgetRepository, getApplication().wordRepository)
        }

        initializer {
            val repository = PreferencesDataStore(getApplication())
            DataStoreViewModel(repository)
        }

        initializer {
            DetailsViewModel(getApplication().wordRepository)
        }

        initializer {
            CategoryDetailsViewModel(getApplication().categoryRepository)
        }

    }
}

fun CreationExtras.getApplication(): MoneyManagerApplication {
    return (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MoneyManagerApplication)
}

