package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.di.AppContainer
import com.example.ui.KabarLinggauApp
import com.example.ui.viewmodel.NewsViewModel

class MainActivity : ComponentActivity() {
    private val appContainer by lazy { AppContainer(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val newsViewModel: NewsViewModel = viewModel(
                factory = NewsViewModel.Factory(
                    repository = appContainer.newsRepository,
                    preferences = appContainer.userPreferences
                )
            )
            KabarLinggauApp(viewModel = newsViewModel)
        }
    }
}
