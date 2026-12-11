package com.example.myapp

import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

data class SoundPadItem(
    val label: String,
    val resId: Int
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SoundboardScreen()
                }
            }
        }
    }
}

@Composable
fun SoundboardScreen() {
    val context = LocalContext.current

    // app/src/main/res/raw/ ထဲ ထည့်မယ့် ဖိုင်နာမည်အတိုင်း R.raw.* ပြောင်းထည့်ပါ
    val pads = remember {
        listOf(
            SoundPadItem("Pop", R.raw.pop),
            SoundPadItem("Chime", R.raw.chime),
            SoundPadItem("Boing", R.raw.boing),
            SoundPadItem("Drum", R.raw.drum)
        )
    }

    val soundPool = remember {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        SoundPool.Builder()
            .setMaxStreams(6)
            .setAudioAttributes(attrs)
            .build()
    }

    val loadedSoundIds = remember { mutableStateMapOf<Int, Int>() }

    LaunchedEffect(pads) {
        pads.forEach { item ->
            val soundId = soundPool.load(context, item.resId, 1)
            loadedSoundIds[item.resId] = soundId
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            soundPool.release()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "My Soundboard",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(pads) { item ->
                Button(
                    onClick = {
                        val soundId = loadedSoundIds[item.resId]
                        if (soundId != null) {
                            soundPool.play(soundId, 1f, 1f, 1, 0, 1f)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp),
                    shape = MaterialTheme.shapes.large
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }
            }
        }
    }
}

