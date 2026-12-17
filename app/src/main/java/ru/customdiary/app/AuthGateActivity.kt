package ru.customdiary.app

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val PORTAL_URL = "https://one.pskovedu.ru/"
private const val STATE_AWAITING_BROWSER = "awaiting_browser_return"

class AuthGateActivity : ComponentActivity() {
    private var awaitingBrowserReturn = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        awaitingBrowserReturn = savedInstanceState?.getBoolean(STATE_AWAITING_BROWSER) ?: false

        setContent {
            var launchError by remember { mutableStateOf(false) }

            MaterialTheme(colorScheme = darkColorScheme(
                primary = Color(0xFFAA9BFF),
                background = Color(0xFF080B14),
                surface = Color(0xFF20283A),
                onBackground = Color(0xFFF5F5FC),
                onSurface = Color(0xFFF5F5FC)
            )) {
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.linearGradient(listOf(Color(0xFF111B32), Color(0xFF080B14), Color(0xFF171329)))
                    ).padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        Modifier.fillMaxWidth()
                            .background(Color(0xFF20283A).copy(alpha = .88f), RoundedCornerShape(28.dp))
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text("CUSTOM DIARY", color = Color(0xFFAA9BFF), fontSize = 12.sp,
                            fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        Text("Вход в дневник", color = Color.White, fontSize = 28.sp,
                            fontWeight = FontWeight.Bold)
                        Text(
                            "Вход откроется в обычном браузере — так официальный портал сможет правильно отобразить страницу ЕСИА. Приложение не запрашивает и не сохраняет пароль или коды.",
                            color = Color(0xFFB7C0D2), fontSize = 14.sp, lineHeight = 20.sp
                        )
                        Button(
                            onClick = {
                                launchError = false
                                awaitingBrowserReturn = true
                                try {
                                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PORTAL_URL)))
                                } catch (_: ActivityNotFoundException) {
                                    awaitingBrowserReturn = false
                                    launchError = true
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Войти через ЕСИА", fontWeight = FontWeight.Bold)
                        }
                        if (launchError) {
                            Text("Не удалось открыть браузер. Проверь, установлен ли Chrome или другой браузер.",
                                color = Color(0xFFFFBD78), fontSize = 12.sp)
                        }
                        Text(
                            "После входа вернись сюда кнопкой «Назад» — Custom Diary откроет главный экран.",
                            color = Color(0xFF9BA4B8), fontSize = 12.sp, lineHeight = 17.sp
                        )
                        Text(
                            "Важно: возврат в приложение ещё не означает, что дневник получил доступ к оценкам. Подключение данных — следующий отдельный этап.",
                            color = Color(0xFFFFBD78), fontSize = 11.sp, lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (awaitingBrowserReturn) {
            awaitingBrowserReturn = false
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean(STATE_AWAITING_BROWSER, awaitingBrowserReturn)
        super.onSaveInstanceState(outState)
    }
}
