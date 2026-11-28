package com.example

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppDatabase
import com.example.data.repository.PaisaWiseRepository
import com.example.ui.navigation.PaisaWiseApp
import com.example.ui.theme.PaisaWiseTheme
import com.example.ui.viewmodel.PaisaWiseViewModel
import com.example.ui.viewmodel.PaisaWiseViewModelFactory

class MainActivity : ComponentActivity() {

    private val viewModel: PaisaWiseViewModel by viewModels {
        val database = AppDatabase.getDatabase(applicationContext)
        val prefs = applicationContext.getSharedPreferences("paisawise_prefs", Context.MODE_PRIVATE)
        val repository = PaisaWiseRepository(
            transactionDao = database.transactionDao(),
            budgetDao = database.budgetDao(),
            savingsGoalDao = database.savingsGoalDao(),
            familyDao = database.familyDao(),
            userDao = database.userDao(),
            prefs = prefs
        )
        PaisaWiseViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()

            PaisaWiseTheme(darkTheme = isDarkTheme) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PaisaWiseApp(viewModel = viewModel)
                }
            }
        }
    }
}
