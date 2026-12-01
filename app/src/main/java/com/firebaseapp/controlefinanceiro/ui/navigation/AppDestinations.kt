package com.firebaseapp.controlefinanceiro.ui.navigation

enum class AppDestination(
    val route: String,
    val routeWithArgs: String = ""
) {
    MAIN("main"),
    REGISTER("register", routeWithArgs = "register/{initialOption}"),

    CAMERA("camera"),

    EDIT(route = "edit", routeWithArgs = "edit/{wordId}"),

    EDIT_RECURRING(route = "edit_recurring", routeWithArgs = "edit_recurring/{wordId}/{occurrenceIndex}"),

    CATEGORIES(route = "expense_categories", routeWithArgs = "expense_categories/{categoryType}"),

    REGISTER_CATEGORY(route = "register_category", routeWithArgs = "register_category/{categoryType}"),

    EDIT_CATEGORY(route = "edit_category", routeWithArgs = "edit_category/{categoryId}")
}