package com.firebaseapp.controlefinanceiro

import android.app.Application
import com.firebaseapp.controlefinanceiro.data.repositories.CategoryRepository
import com.firebaseapp.controlefinanceiro.data.repositories.WordRepository
import com.firebaseapp.controlefinanceiro.data.MoneyManagerDatabase
import com.firebaseapp.controlefinanceiro.data.repositories.BudgetRepository
import com.firebaseapp.controlefinanceiro.helpers.CurrencyHelper

class MoneyManagerApplication: Application() {
    val wordRepository: WordRepository by lazy {
        WordRepository(this@MoneyManagerApplication, MoneyManagerDatabase.getDatabase(this).wordDao())
    }

    val categoryRepository: CategoryRepository by lazy {
        CategoryRepository(MoneyManagerDatabase.getDatabase(this).categoryDao())
    }

    val budgetRepository: BudgetRepository by lazy {
        BudgetRepository(MoneyManagerDatabase.getDatabase(this).budgetDao())
    }

    override fun onCreate() {
        super.onCreate()
        CurrencyHelper.initialize(this)
    }

}