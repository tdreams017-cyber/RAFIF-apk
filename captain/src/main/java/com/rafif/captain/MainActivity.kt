package com.rafif.captain

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.rafif.core.data.RafifEntryMode
import com.rafif.core.ui.RafifApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RafifApp(entryMode = RafifEntryMode.CAPTAIN_ONLY)
        }
    }
}
