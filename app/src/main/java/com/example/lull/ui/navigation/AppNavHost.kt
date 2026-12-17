package com.example.lull.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.lull.ui.RulesViewModel
import com.example.lull.ui.screens.RuleEditScreen
import com.example.lull.ui.screens.RuleListScreen

@Composable
fun AppNavHost(vm: RulesViewModel) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "list") {
        composable("list") {
            RuleListScreen(
                vm = vm,
                onAdd = { navController.navigate("edit/0") },
                onEdit = { id -> navController.navigate("edit/$id") },
            )
        }
        composable(
            route = "edit/{ruleId}",
            arguments = listOf(navArgument("ruleId") { type = NavType.LongType }),
        ) { entry ->
            RuleEditScreen(
                ruleId = entry.arguments?.getLong("ruleId") ?: 0L,
                vm = vm,
                onDone = { navController.popBackStack() },
            )
        }
    }
}
