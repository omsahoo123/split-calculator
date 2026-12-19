package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.BillSplitterScreen
import com.example.ui.BillSplitterViewModel
import com.example.ui.theme.SplitlyTheme

class MainActivity : ComponentActivity() {

    private val viewModel: BillSplitterViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SplitlyTheme {
                BillSplitterScreen(viewModel = viewModel)
            }
        }
    }
}
