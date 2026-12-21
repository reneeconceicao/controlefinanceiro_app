package com.firebaseapp.compose_lucide_icons.helpers

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import com.firebaseapp.compose_lucide_icons.IconItem
import com.firebaseapp.compose_lucide_icons.R
import kotlin.getValue
import kotlin.jvm.java


object IconsHelper {
    val allIcons: Map<String, Int> by lazy {
        R.drawable::class.java.declaredFields
            .filter { it.type == Int::class.javaPrimitiveType }
            .filter { it.name.first() != '_' }
            .associate { it.name to it.getInt(null) }
    }
    val iconsByCategories: Map<String, Map<String, Int>> by lazy {
        R.drawable::class.java.declaredFields
            .filter { it.type == Int::class.javaPrimitiveType }
            .filter { it.name.first() != '_' }
            .groupBy { it.name.substringBefore("_") }
            .mapValues { (_, fields) ->
                fields.associate {
                    it.name.substringAfter("_") to it.getInt(null)
                }
            }
    }



    val iconItems: List<IconItem> by lazy {
        val drawables = R.drawable::class.java.declaredFields
            .filter { it.type == Int::class.javaPrimitiveType }
            .filter { it.name.first() != '_' }
        //.associate { IconItem(iconId = it.getInt(null), iconName = it.name) }
        return@lazy drawables.map { IconItem(iconId = it.getInt(null), iconName = it.name) }
    }

    val iconItemsByCategory: Map<String, List<IconItem>> by lazy {
        val drawables = R.drawable::class.java.declaredFields
            .asSequence()
            .filter { it.type == Int::class.javaPrimitiveType }
            .filter { it.name.first() != '_' }
            .map { IconItem(iconId = it.getInt(null), iconName = it.name) }
            .sortedBy { it.iconName.substringAfter("_") }
            .groupBy { it.iconName.substringBefore("_") }


        return@lazy drawables
    }

    val firstIconName = iconItemsByCategory.values.first().first().iconName

    @Composable
    fun iconResourceToString(iconResource: Int): String {
        val iconId = allIcons.entries.find { it.value == iconResource }
        return iconId?.key ?: ""
    }


    @Composable
    fun iconNameToDrawableId(iconName: String): Int {
        val iconId = allIcons[iconName]
        return iconId ?: 0
    }

    @Composable
    fun iconByName(iconName: String): Painter {
        val iconId = allIcons[iconName]
        return if (iconId != null) {
            painterResource(iconId)
        } else {
            painterResource(R.drawable.__banknote_arrow_up)
        }
    }

    @Composable
    fun iconToString(iconResource: Int): String {
        val iconId = allIcons.entries.find { it.value == iconResource }
        return iconId?.key ?: ""
    }

    private val categoriesNames: Map<String, Int> = mapOf(
        "animals" to R.string.nature_icons,
        "food" to R.string.food_icons,
        "finance" to R.string.finance_icons,
        "home" to R.string.home_icons,
        "shopping" to R.string.shopping_icons,
        "transportation" to R.string.transportation_icons,
        "navigation" to R.string.travel_icons
    )

    fun getCategoryName(context: Context, key: String): String {
        val id = categoriesNames.getValue(key)
        return context.getString(id)
    }
}