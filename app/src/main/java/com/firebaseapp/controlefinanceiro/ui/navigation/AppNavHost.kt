package com.firebaseapp.controlefinanceiro.ui.navigation

import android.util.Log
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable

import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.firebaseapp.controlefinanceiro.ui.screens.camera.MainCameraScreen
import com.firebaseapp.controlefinanceiro.ui.screens.categories.CategoriesScreen
import com.firebaseapp.controlefinanceiro.ui.screens.categories.EditCategoryScreen
import com.firebaseapp.controlefinanceiro.ui.screens.categories.RegisterCategoryScreen
import com.firebaseapp.controlefinanceiro.ui.screens.edit.EditScreen
import com.firebaseapp.controlefinanceiro.ui.screens.main.MainScreen
import com.firebaseapp.controlefinanceiro.ui.screens.register.RegisterScreen


@Composable
fun AppNavHost(navController: NavHostController, startRoute: String) {

    NavHost(
        navController = navController,
        startDestination = startRoute,
        enterTransition = { fadeIn() },
        exitTransition = { ExitTransition.None }) {


        composable(AppDestination.MAIN.route) {

            MainScreen(
                navigateToRegister = { navController.navigate(AppDestination.REGISTER.route) },
                navigateToEdit = {
                    Log.d("TAG", "AppNavHost: ")
                    navController.navigate("${AppDestination.EDIT.route}/${it}")
                },
                navigateToEditRecurring = { id, index ->
                    navController.navigate("${AppDestination.EDIT_RECURRING.route}/${id}/$index")
                },
                navigateToCategories = {
                    navController.navigate(AppDestination.CATEGORIES.route)
                },
            )
        }

        composable(
            route = AppDestination.REGISTER.routeWithArgs,
            arguments = listOf(navArgument("initialOption") {
                type = NavType.IntType
            }),
            enterTransition = { slideInHorizontally { it } }) {

            var camera: String? = navController.currentBackStackEntry?.savedStateHandle["photoUri"]

            navController.currentBackStackEntry
                ?.savedStateHandle
                ?.remove<String>("photoUri")


            RegisterScreen(
                navigateBack = {
                    //navController.popBackStack()
                    navController.navigate(AppDestination.MAIN.route) {
                        popUpTo(AppDestination.REGISTER.routeWithArgs) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                navigateCategories = {
                    val route = "${AppDestination.CATEGORIES.route}/$it"
                    navController.navigate(route)
                },
                navigateCamera = {
                    navController.navigate(AppDestination.CAMERA.route)
                },
                resultForCamera = camera,
            )
        }

        composable(
            route = AppDestination.REGISTER.route,
            enterTransition = { slideInHorizontally { it } }) {

            var camera: String? = navController.currentBackStackEntry?.savedStateHandle["photoUri"]

            navController.currentBackStackEntry
                ?.savedStateHandle
                ?.remove<String>("photoUri")


            RegisterScreen(
                navigateBack = {
                    //navController.popBackStack()
                    navController.navigate(AppDestination.MAIN.route) {
                        popUpTo(AppDestination.REGISTER.route) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                navigateCategories = {
                    val route = "${AppDestination.CATEGORIES.route}/$it"
                    navController.navigate(route)
                },
                navigateCamera = {
                    navController.navigate(AppDestination.CAMERA.route)
                },
                resultForCamera = camera,
            )
        }

        composable(
            AppDestination.CAMERA.route,
            enterTransition = { slideInVertically { it } },
            exitTransition = { slideOutVertically { it } }) {
            MainCameraScreen(
                navigateBack = { uri ->
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("photoUri", uri)

                    navController.popBackStack()
                },
                onCancel = {
                    navController.popBackStack()
                }

            )
        }

        composable(
            route = AppDestination.EDIT.routeWithArgs,
            arguments = listOf(navArgument("wordId") {
                type = NavType.IntType
            })
        ) {
            val camera: String? = navController.currentBackStackEntry?.savedStateHandle["photoUri"]

            navController.currentBackStackEntry
                ?.savedStateHandle
                ?.remove<String>("photoUri")

            Log.d("TAG", "AppNavHost: $camera")

            EditScreen(
                navigateBack = { navController.popBackStack() },
                navigateCategories = {
                    val route = "${AppDestination.CATEGORIES.route}/$it"
                    navController.navigate(route)
                },
                navigateCamera = {
                    navController.navigate(AppDestination.CAMERA.route)
                },
                resultForCamera = camera
            )
        }

        composable(
            route = AppDestination.EDIT_RECURRING.routeWithArgs,
            arguments = listOf(navArgument("wordId") {
                type = NavType.IntType
            }, navArgument("occurrenceIndex") {
                type = NavType.LongType
            })
        ) {

            val camera: String? = navController.currentBackStackEntry?.savedStateHandle["photoUri"]

            navController.currentBackStackEntry
                ?.savedStateHandle
                ?.remove<String>("photoUri")

            EditScreen(
                navigateBack = { navController.popBackStack() },
                navigateCategories = {
                    val route = "${AppDestination.CATEGORIES.route}/$it"
                    navController.navigate(route)
                },
                navigateCamera = {
                    navController.navigate(AppDestination.CAMERA.route)
                },
                resultForCamera = camera
            )
        }

        composable(
            route = AppDestination.CATEGORIES.route,
            enterTransition = { slideInHorizontally { it } }
        ) {
            CategoriesScreen(
                navigateAddCategory = {
                    navController.navigate("${AppDestination.REGISTER_CATEGORY.route}/${it}")
                },
                navigateToEditCategory = { id ->
                    navController.navigate("${AppDestination.EDIT_CATEGORY.route}/${id}")
                },
                navigateBack = { navController.popBackStack() },
            )
        }

        composable(
            route = AppDestination.CATEGORIES.routeWithArgs,
            arguments = listOf(navArgument("categoryType") {
                type = NavType.IntType
            }),
            enterTransition = { slideInHorizontally { it } }
        ) {
            CategoriesScreen(
                navigateAddCategory = {
                    navController.navigate("${AppDestination.REGISTER_CATEGORY.route}/${it}")
                },
                navigateToEditCategory = { id ->
                    navController.navigate("${AppDestination.EDIT_CATEGORY.route}/${id}")
                },
                navigateBack = { navController.popBackStack() },
            )
        }

        composable(
            route = AppDestination.REGISTER_CATEGORY.routeWithArgs,
            arguments = listOf(navArgument("categoryType") {
                type = NavType.IntType
            }),
            enterTransition = { slideInHorizontally { it } }
        ) {
            RegisterCategoryScreen(
                navigateBack = { navController.popBackStack() },
            )
        }

        composable(
            route = AppDestination.EDIT_CATEGORY.routeWithArgs,
            arguments = listOf(navArgument("categoryId") {
                type = NavType.IntType
            }),
            enterTransition = { slideInHorizontally { it } }
        ) {
            EditCategoryScreen(
                navigateBack = { navController.popBackStack() },
            )
        }

    }


}