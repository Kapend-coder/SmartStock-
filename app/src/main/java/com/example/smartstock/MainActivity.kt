package com.example.smartstock

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.smartstock.ui.screens.SmartStockMainScreen
import com.example.smartstock.ui.theme.SmartStockTheme
import com.example.smartstock.ui.viewmodel.SmartStockViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: SmartStockViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SmartStockTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SmartStockMainScreen(viewModel = viewModel)
                }
            }
        }
    }
}
