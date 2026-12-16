package com.example.finalproject.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.finalproject.AppViewModel
import com.example.finalproject.effects.Analysis
import com.example.finalproject.effects.EffectsProcessor
import com.example.finalproject.effects.FaceEffects
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val HAIR_PALETTE: List<Pair<String, Int>> = listOf(
    "Чёрный" to 0xFF1C1C1C.toInt(),
    "Каштан" to 0xFF4A2C1A.toInt(),
    "Блонд" to 0xFFD9B26A.toInt(),
    "Рыжий" to 0xFFB5482A.toInt(),
    "Бордо" to 0xFF6E2233.toInt(),
    "Серебро" to 0xFFBFC3C7.toInt(),
    "Синий" to 0xFF2B4C8C.toInt()
)

private val EYE_PALETTE: List<Pair<String, Int>> = listOf(
    "Карий" to 0xFF5B3A1E.toInt(),
    "Зелёный" to 0xFF3E7A4E.toInt(),
    "Голубой" to 0xFF4E8FBF.toInt(),
    "Серый" to 0xFF7B858C.toInt(),
    "Фиолетовый" to 0xFF6B4A9E.toInt()
)

@Composable
fun CatalogScreen(viewModel: AppViewModel) {
    val context = LocalContext.current
    val rawPhoto = viewModel.photo

    if (rawPhoto == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Сначала добавьте фото в профиле")
        }
        return
    }

    val photo = remember(rawPhoto) { EffectsProcessor.scaleDown(rawPhoto, 1024) }

    val effects = remember { FaceEffects(context) }
    DisposableEffect(effects) {
        onDispose { effects.close() }
    }

    var analysis by remember(photo) { mutableStateOf<Analysis?>(null) }
    var failed by remember(photo) { mutableStateOf(false) }

    LaunchedEffect(photo) {
        analysis = null
        failed = false
        try {
            analysis = withContext(Dispatchers.Default) { effects.analyze(photo) }
        } catch (e: Exception) {
            failed = true
        }
    }

    var hairColor by remember { mutableStateOf<Int?>(null) }
    var eyeColor by remember { mutableStateOf<Int?>(null) }

    val currentAnalysis = analysis
    val preview = remember(photo, currentAnalysis, hairColor, eyeColor) {
        if (currentAnalysis == null) photo
        else EffectsProcessor.apply(photo, currentAnalysis, hairColor, eyeColor)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Image(
            bitmap = preview.asImageBitmap(),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(MaterialTheme.shapes.medium),
            contentScale = ContentScale.Crop
        )

        if (currentAnalysis == null && !failed) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                Text("Анализируем фото…", style = MaterialTheme.typography.bodySmall)
            }
        }
        if (failed) {
            Text(
                "Не удалось обработать фото",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Text("Цвет волос")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HAIR_PALETTE.forEach { (name, color) ->
                ColorDot(
                    color = color,
                    selected = hairColor == color,
                    onClick = { hairColor = if (hairColor == color) null else color }
                )
            }
        }

        Text("Цвет глаз")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            EYE_PALETTE.forEach { (_, color) ->
                ColorDot(
                    color = color,
                    selected = eyeColor == color,
                    onClick = { eyeColor = if (eyeColor == color) null else color }
                )
            }
        }

        Button(
            onClick = {
                val hairName = HAIR_PALETTE.firstOrNull { it.second == hairColor }?.first
                val eyeName = EYE_PALETTE.firstOrNull { it.second == eyeColor }?.first
                val title = listOfNotNull(
                    hairName?.let { "волосы: $it" },
                    eyeName?.let { "глаза: $it" }
                ).joinToString(", ").ifEmpty { "без изменений" }
                viewModel.saveLook(title, preview)
            },
            enabled = currentAnalysis != null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Сохранить образ")
        }
    }
}

@Composable
private fun ColorDot(color: Int, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(Color(color))
            .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outline,
                shape = CircleShape
            )
            .clickable(onClick = onClick)
    )
}
