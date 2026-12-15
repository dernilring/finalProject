package com.example.finalproject.screens

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun CatalogScreen(onOpenHairstyle : (id : String) -> Unit) {
    Text(text = "catalog")
    Button(onClick = { onOpenHairstyle("test-id") }) {
        Text("open test hairstyle")
    }
}