package com.freshmart.hypermarket

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.freshmart.hypermarket.ui.FreshMartRoot
import com.freshmart.hypermarket.ui.theme.FreshMartTheme

class MainActivity : ComponentActivity() {
    private val viewModel: StoreViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FreshMartTheme {
                FreshMartRoot(viewModel)
            }
        }
    }
}
