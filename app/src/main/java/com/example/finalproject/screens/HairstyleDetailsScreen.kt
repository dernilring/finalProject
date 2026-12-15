package com.example.finalproject.screens

import android.graphics.drawable.PaintDrawable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finalproject.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HairstyleDetailsScreen( hairstyleId : String, onBack : () -> Unit ) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {Text("hairstyle")},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                      Icon(
                          painter = painterResource(R.drawable.outline_arrow_back_24),
                          contentDescription = "back"
                      )
                    }
                }
            )
        }
    ){ innerPadding ->
        Text(
            text = "hairstyleId = $hairstyleId",
            modifier = Modifier.padding(innerPadding).padding(16.dp)
        )

    }
}