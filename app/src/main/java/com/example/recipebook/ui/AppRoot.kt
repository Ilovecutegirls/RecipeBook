package com.example.recipebook.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

private object Routes {
    const val AUTH = "auth"
    const val LIST = "list"
    const val CREATE = "create"
    const val DETAIL = "detail"
    const val RESET_SET = "reset_set"
}

@Composable
fun AppRoot(authVm: AuthViewModel) {
    val nav = rememberNavController()
    val auth by authVm.state.collectAsState()

    val start = if (auth.userId == null) Routes.AUTH else Routes.LIST

    NavHost(navController = nav, startDestination = start) {
        composable(Routes.AUTH) {
            AuthScreen(
                state = auth,
                onSignIn = authVm::signIn,
                onSignUp = authVm::signUp,
                onReset = authVm::resetPassword,
                onAuthed = {
                    authVm.refreshSession()
                    nav.navigate(Routes.LIST) { popUpTo(Routes.AUTH) { inclusive = true } }
                }
            )
        }
        composable(Routes.LIST) {
            val vm: RecipesViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
            RecipesListScreen(
                authVm = authVm,
                vm = vm,
                onOpen = { id -> nav.navigate("${Routes.DETAIL}/$id") },
                onCreate = { nav.navigate(Routes.CREATE) }
            )
        }
        composable(Routes.CREATE) {
            val vm: RecipesViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
            CreateRecipeScreen(vm = vm, onBack = { nav.popBackStack() })
        }
        composable("${Routes.DETAIL}/{id}") { backStack ->
            val id = backStack.arguments?.getString("id")!!
            val vm: RecipesViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
            RecipeDetailScreen(vm = vm, recipeId = id, onBack = { nav.popBackStack() })
        }
        composable(Routes.RESET_SET) {
            ResetSetNewPasswordScreen(authVm = authVm, onDone = {
                nav.navigate(Routes.LIST) { popUpTo(0) }
            })
        }
    }
}
