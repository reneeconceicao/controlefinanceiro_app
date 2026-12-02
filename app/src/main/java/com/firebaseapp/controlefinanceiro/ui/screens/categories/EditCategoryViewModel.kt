package com.firebaseapp.controlefinanceiro.ui.screens.categories

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.firebaseapp.controlefinanceiro.data.entities.Category
import com.firebaseapp.controlefinanceiro.data.repositories.CategoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EditCategoryViewModel(
    private val categoryRepository: CategoryRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val categoryId: Int = checkNotNull(savedStateHandle["categoryId"])

    private var currentCategory = MutableStateFlow<Category?>(null)

    var loading = MutableStateFlow<Boolean>(true)
    init {


        viewModelScope.launch {
            val category = categoryRepository.getCategoryAsync(categoryId)
            val details = category?.toDetails()
            details?.let {
                registerCategoryState.value = it
            }
            currentCategory.value = category
            loading.value = false
        }

    }


    var registerCategoryState =
        MutableStateFlow(RegisterCategoryDetails())


    var uiState: StateFlow<RegisterCategoryUiState> = combine(
        registerCategoryState, loading
    ) { state, loading ->

        RegisterCategoryUiState(details = state, isLoading = loading)

    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        RegisterCategoryUiState()
    )

    fun updateUiState(details: RegisterCategoryDetails) {
        this.registerCategoryState.value = details
    }

    fun updateCategory(details: RegisterCategoryDetails, onSuccess: () -> Unit, onError: (CategoryInsertError) -> Unit) {

        viewModelScope.launch {

            val allCategories = categoryRepository.getAllCategoryAsync("%%")

            currentCategory.value?.let { currentCategory ->
                val tempCategories = (allCategories - currentCategory)
                if (tempCategories.any { it.categoryName.trim() ==  details.categoryName.trim()} ) {
                    onError(CategoryInsertError.NAME_EXISTS_ERROR)
                    return@launch
                }
            }


            if (details.categoryName.isEmpty()) {
                onError(CategoryInsertError.EMPTY_NAME_ERROR)
                return@launch
            }

            categoryRepository.updateCategory(details.toCategory())
            onSuccess()
        }
    }

}
