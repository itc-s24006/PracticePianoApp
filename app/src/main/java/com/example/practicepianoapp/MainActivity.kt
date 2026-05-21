package com.example.practicepianoapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.practicepianoapp.ui.theme.PracticePianoAppTheme

import android.media.MediaPlayer
import androidx.compose.material3.Button
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.DisposableEffect
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.pointer.pointerInput

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PracticePianoAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Main(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun Main(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    // MediaPlayerはrememberで1度だけ生成する
//    val mediaPlayer = remember { MediaPlayer.create(context, R.raw.c1) }
//
//    Button(
//        modifier = modifier,
//        onClick = { mediaPlayer.seekTo(0)
//            mediaPlayer.start() // 再生
//        }) {
//        Text(text = "C")
//    }

    // 音声リソースのリスト(白鍵盤)
    val whiteRawIds = remember {
        listOf(R.raw.c1, R.raw.d1, R.raw.e1, R.raw.f1, R.raw.g1, R.raw.a1, R.raw.b1, R.raw.c2)
    }

    // 白鍵盤用MediaPlayerの生成処理
    val whiteKeys = remember {
        whiteRawIds.map { id ->
            MediaPlayer.create(context, id)
        }
    }

    // MediaPlayerの解放処理
    // このComposableが使われなくなったときに呼び出される
    DisposableEffect(Unit) {
        onDispose {
            whiteKeys.forEach { it.release() }
        }
    }

    // 領域すべてを囲うBox (あとで黒鍵盤を上に重ねるための土台)
    Box(modifier = Modifier.fillMaxSize()) {
        // 白鍵盤全体
        Row(modifier = Modifier.fillMaxSize()) {
            whiteKeys.forEach { mediaPlayer ->  // 各キーに対応するMediaPlayer
                Box(
                    // 鍵盤1つ分
                    modifier = Modifier
                        .padding(1.dp)  // 隣接キーとの隙間を開ける
                        .weight(1f) // 横幅を均等にする
                        .fillMaxHeight()    // 高さを最大まで使う
                        .border(1.dp, Color.Gray)   // 枠線をつける
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = { offset ->
                                    mediaPlayer.seekTo(0)   // 先頭に移動する
                                    mediaPlayer.start()     // 再生


                                }
                            )   // Box finish
                        }, // forEach finish
                )
            }
        }   // 白鍵盤Row finish

    }   // Box finish
}   // Main finish

@Composable
fun KeyBox(
    modifier: Modifier = Modifier,
    normalColor: Color,
    pressesColor: Color,
    onplay: () -> Unit,
) {
    var pressed by remember { mutableStateOf(false) }
    Box(
        modifier = modifier
            .border(1.dp, Color.Gray)
            .background(if (pressed) pressesColor else normalColor)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        onplay()
                        try {
                            awaitRelease()
                        } finally {
                            pressed = false
                        }

                    }
                )
            }
    )
}

@Preview(showBackground = true)
@Composable
fun MainPreview() {
    PracticePianoAppTheme {
        Main()
    }
}