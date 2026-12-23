package com.firebaseapp.controlefinanceiro.ui.screens.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.firebaseapp.controlefinanceiro.data.repositories.CategoryRepository
import com.firebaseapp.controlefinanceiro.ui.screens.register.toOriginalWord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class CategoryDetailsViewModel(private val categoryRepository: CategoryRepository) : ViewModel() {

    var currentId = MutableStateFlow<Long?>(null)

    fun updateCategoryId(id: Int) {
        currentId.update {
            id.toLong()
        }
    }

    fun clearCategoryValue() {
        currentId.value = null
    }

    val currentWordStateFlow = combine(currentId) { (id) ->
        id?.let {
            categoryRepository.getCategoryAsync(it.toInt())
        }
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
            initialValue = null
        )

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
    }

}

