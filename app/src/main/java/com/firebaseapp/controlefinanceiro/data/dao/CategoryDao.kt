package com.firebaseapp.controlefinanceiro.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.firebaseapp.controlefinanceiro.data.entities.Category
import com.firebaseapp.controlefinanceiro.data.entities.CategoryType
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(category: Category): Long

    @Update
    suspend fun update(category: Category)

    @Delete
    suspend fun delete(category: Category)

    @Query("SELECT * from categories WHERE id = :id")
    fun getCategory(id: Int): Flow<Category?>

    @Query("SELECT * from categories WHERE id = :id")
    suspend fun getCategoryAsync(id: Int): Category?

    @Query("SELECT * from categories WHERE categoryType == :type ORDER BY position ASC")
    fun getCategoriesByType(type: CategoryType) : Flow<List<Category>>

    @Query("SELECT * from categories WHERE categoryType == :type ORDER BY position ASC")
    suspend fun getCategoriesByTypeAsync(type: CategoryType) : List<Category>
    @Query("SELECT * from categories WHERE categoryName LIKE :query ORDER BY position ASC")
    fun getAllCategories(query: String) : Flow<List<Category>>

    @Query("SELECT * from categories WHERE categoryName LIKE :query ORDER BY position ASC")
    suspend fun getAllCategoriesAsync(query: String) : List<Category>

    @Query("UPDATE categories SET position = :position WHERE id = :id")
    suspend fun updatePosition(id: Int, position: Int)

    @Transaction
    suspend fun updatePositions(categories: List<Category>) {
        categories.forEachIndexed { index, category ->
            updatePosition(category.id, index)
        }
    }
}