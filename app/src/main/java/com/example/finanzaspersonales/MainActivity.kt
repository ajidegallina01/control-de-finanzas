package com.example.finanzaspersonales

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.example.finanzaspersonales.data.FinanceDatabase
import com.example.finanzaspersonales.data.FinanceRepository
import com.example.finanzaspersonales.ui.FinanceApp
import com.example.finanzaspersonales.ui.theme.FinanceTheme

class FinanceApplication : Application() {
    val repository by lazy { FinanceRepository(FinanceDatabase.create(this).movements()) }
}

class MainActivity : ComponentActivity() {
    private val model by viewModels<FinanceViewModel> {
        FinanceViewModel.factory((application as FinanceApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FinanceTheme { FinanceApp(model) } }
    }
}
