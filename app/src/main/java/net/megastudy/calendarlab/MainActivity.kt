package net.megastudy.calendarlab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

class MainActivity : ComponentActivity() {

    private val viewModel: CalendarViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalendarLabTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CalendarRoute(
                        modifier = Modifier.safeDrawingPadding(),
                        viewModel = viewModel,
                    )
                }
            }
        }
    }
}

// 기획서 화면 예시(12/14)에서 뽑은 색. 다크 모드 시안은 없어서 Material3 기본 다크 색을 쓴다.
private val LightColors = lightColorScheme(
    primary = Color(0xFF1F2A44),
    onPrimary = Color.White,
    background = Color(0xFFF3F4F8),
    onBackground = Color(0xFF1F2A44),
    surface = Color.White,
    onSurface = Color(0xFF1F2A44),
    surfaceVariant = Color(0xFFF1F2F6),
    onSurfaceVariant = Color(0xFF6B7280),
    secondaryContainer = Color(0xFFE9EEF9),
    onSecondaryContainer = Color(0xFF1F2A44),
    inverseSurface = Color(0xFF1F2A44),
    inverseOnSurface = Color.White,
    outline = Color(0xFFD5D8E0),
    outlineVariant = Color(0xFFE8EAF0),
    error = Color(0xFFE0352B),
)

/** 스마트러닝의 SmartLearningRoot 자리 */
@Composable
fun CalendarLabTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else LightColors,
        content = content,
    )
}
