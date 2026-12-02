package com.firebaseapp.controlefinanceiro.ui.screens.categories

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.firebaseapp.compose_lucide_icons.helpers.IconsHelper
import com.firebaseapp.controlefinanceiro.data.entities.Category
import com.firebaseapp.controlefinanceiro.data.entities.CategoryType
import com.firebaseapp.controlefinanceiro.data.repositories.CategoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RegisterCategoryViewModel(
    private val categoryRepository: CategoryRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val initialOption = savedStateHandle.get<Int?>("categoryType")


    var registerCategoryState =
        MutableStateFlow(RegisterCategoryDetails())

    var loading = MutableStateFlow<Boolean>(true)

    init {
        registerCategoryState.value = registerCategoryState.value.copy(selectedOption = initialOption ?: 0)
        loading.value = false
    }

    var uiState: StateFlow<RegisterCategoryUiState> = combine(
        registerCategoryState, loading
    ) { state, loading ->

        RegisterCategoryUiState(details = state, loading)

    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        RegisterCategoryUiState()
    )

    fun updateUiState(details: RegisterCategoryDetails) {
        this.registerCategoryState.value = details
    }

    fun insertCategory(details: RegisterCategoryDetails, onSuccess: () -> Unit, onError: (CategoryInsertError) -> Unit) {

        viewModelScope.launch {

            val allCategories = categoryRepository.getAllCategoryAsync("%%")

            if (allCategories.any { it.categoryName.trim() ==  details.categoryName.trim()} ) {
                onError(CategoryInsertError.NAME_EXISTS_ERROR)
                return@launch
            }

            if (details.categoryName.trim().isEmpty()) {
                onError(CategoryInsertError.EMPTY_NAME_ERROR)
                return@launch
            }

            categoryRepository.insertCategory(details.toCategory())
            onSuccess()
        }
    }

}

data class RegisterCategoryUiState(
    var details: RegisterCategoryDetails = RegisterCategoryDetails(),
    val isLoading: Boolean = true,
)

data class RegisterCategoryDetails(
    var id: Int = 0,
    var selectedOption: Int = 0,
    var categoryName: String = "",
    var categoryIcon: String = IconsHelper.firstIconName,
    var categoryColor: String = "chart_blue",
    var position: Int = 0
)

fun RegisterCategoryDetails.toCategory(): Category {
    return Category(
        id = id,
        categoryName = categoryName,
        categoryIcon = categoryIcon,
        categoryColor = categoryColor,
        categoryType = if (selectedOption == 0) CategoryType.Expense else CategoryType.Income,
        position = position,
    )
}

fun RegisterCategoryDetails.toNewCategory(): Category {
    return Category(
        categoryName = categoryName,
        categoryIcon = categoryIcon,
        categoryColor = categoryColor,
        categoryType = if (selectedOption == 0) CategoryType.Expense else CategoryType.Income,
        position = position,
    )
}

fun Category.toDetails(): RegisterCategoryDetails {
    return RegisterCategoryDetails(
        id = id,
        selectedOption = if (categoryType == CategoryType.Expense) 0 else 1,
        categoryIcon = categoryIcon,
        categoryName = categoryName,
        categoryColor = categoryColor,
        position = position
    )
}

enum class CategoryInsertError {
    EMPTY_NAME_ERROR,
    NAME_EXISTS_ERROR
}