package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.ui.VpnDashboard
import com.example.ui.theme.MyApplicationTheme
import com.example.vpnapi.VpnViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    
    val viewModel = ViewModelProvider(this)[VpnViewModel::class.java]

    setContent {
      MyApplicationTheme(darkTheme = false) { // Use light theme for the clean Geometric Balance palette
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = com.example.ui.GeometricBg
        ) {
          VpnDashboard(viewModel = viewModel)
        }
      }
    }
  }
}

