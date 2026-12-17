package com.example.lull

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lull.ui.RulesViewModel
import com.example.lull.ui.navigation.AppNavHost
import com.example.lull.ui.theme.LullTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LullTheme {
                val vm: RulesViewModel = viewModel()
                AppNavHost(vm = vm)
            }
        }
    }
}
