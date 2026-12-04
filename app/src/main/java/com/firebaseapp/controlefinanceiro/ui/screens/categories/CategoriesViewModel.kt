package com.firebaseapp.controlefinanceiro.ui.screens.categories

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.firebaseapp.controlefinanceiro.data.entities.Category
import com.firebaseapp.controlefinanceiro.data.entities.CategoryType
import com.firebaseapp.controlefinanceiro.data.repositories.BudgetRepository
import com.firebaseapp.controlefinanceiro.data.repositories.CategoryRepository
import com.firebaseapp.controlefinanceiro.data.repositories.WordRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CategoriesViewModel(
    private val categoryRepository: CategoryRepository,
    private val budgetRepository: BudgetRepository,
    private val wordRepository: WordRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val initialOption = savedStateHandle.get<Int?>("categoryType")

    var loading by mutableStateOf(true)

    @OptIn(ExperimentalCoroutinesApi::class)
    val categoriesUiState: StateFlow<CategoriesUiState> = combine(
        categoryRepository.getCategoriesByTypeStream(CategoryType.Expense),
        categoryRepository.getCategoriesByTypeStream(CategoryType.Income)
    ) { expenses, incomes ->
        expenses to incomes
    }
        .map { (expenses, incomes) ->
            loading = false
            Log.d("TAG", "initial: $initialOption ")
            CategoriesUiState(expenseList = expenses, incomeList = incomes, initialOption = initialOption ?: 0)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
            initialValue = CategoriesUiState(initialOption = initialOption ?: 0)
        )

    fun updateCategory(category: Category) {
        viewModelScope.launch {
            categoryRepository.updateCategory(category)
            budgetRepository.updateBudgetsIcons(category.id)
        }
    }

    fun deleteCategory(category: Category) {
        viewModelScope.launch {
            categoryRepository.deleteCategory(category)
            //budgetRepository.updateBudgetsIcons(category.id)
            withContext(Dispatchers.IO) {
                val words = wordRepository.wordsByCategory(category.id)
                words.forEach {
                    val editWord = it.copy(categoryId = 0)
                    wordRepository.updateWord(editWord)
                }
                val exceptions = wordRepository.exceptionsByCategory(category.id)
                exceptions.forEach {
                    val editException = it.copy(categoryId = 0)
                    wordRepository.updateException(editException)
                }
            }
        }
    }

    fun onChangePosition(list: List<Category>) {
        viewModelScope.launch {
            categoryRepository.updatePositions(list)
        }
    }

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
    }

}

data class CategoriesUiState(
    val expenseList: List<Category> = listOf(),
    val incomeList: List<Category> = listOf(),
    val initialOption: Int = 0
)