package com.example.calculatormobile
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.*
import com.example.calculatormobile.ui.components.CalculatorUI
class MainActivity : ComponentActivity() {
    private lateinit var saveFileLauncher: ActivityResultLauncher<String>
    private var tempContentToSave: String = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        saveFileLauncher = registerForActivityResult(
            ActivityResultContracts.CreateDocument("text/plain")
        ) { uri ->
            if (uri != null) {
                contentResolver.openOutputStream(uri)?.bufferedWriter()?.use {
                    it.write(tempContentToSave)
                }
            }
        }
        setContent {
            MaterialTheme {
                CalculatorUI(
                    onSaveClick = { content ->
                        tempContentToSave = content
                        saveFileLauncher.launch("result.txt")
                    }
                )
            }
        }
    }
}