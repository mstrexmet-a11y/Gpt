package ru.customdiary.app

import android.content.Intent
import android.os.Bundle
import android.util.Base64
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class AuthGateActivity : ComponentActivity() {
    private val prefs by lazy { getSharedPreferences("custom_diary_local_account", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val registered = remember { prefs.contains("username") && prefs.contains("salt") && prefs.contains("password_hash") }
            var isRegistering by remember { mutableStateOf(!registered) }
            var username by remember { mutableStateOf("") }
            var password by remember { mutableStateOf("") }
            var repeatPassword by remember { mutableStateOf("") }
            var error by remember { mutableStateOf<String?>(null) }
            var busy by remember { mutableStateOf(false) }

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
                        Modifier.fillMaxWidth().background(Color(0xFF20283A).copy(alpha = .82f), RoundedCornerShape(28.dp)).padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text("CUSTOM DIARY", color = Color(0xFFAA9BFF), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        Text(if (isRegistering) "Создать аккаунт" else "С возвращением", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                        Text(
                            if (isRegistering) "Зарегистрируйся, чтобы открыть свой дневник." else "Войди в аккаунт Custom Diary, чтобы продолжить.",
                            color = Color(0xFF9BA4B8), fontSize = 13.sp
                        )
                        OutlinedTextField(
                            value = username, onValueChange = { username = it; error = null },
                            modifier = Modifier.fillMaxWidth(), singleLine = true,
                            label = { Text("Логин") },
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None),
                            shape = RoundedCornerShape(15.dp)
                        )
                        OutlinedTextField(
                            value = password, onValueChange = { password = it; error = null },
                            modifier = Modifier.fillMaxWidth(), singleLine = true,
                            label = { Text("Пароль") }, visualTransformation = PasswordVisualTransformation(),
                            shape = RoundedCornerShape(15.dp)
                        )
                        if (isRegistering) {
                            OutlinedTextField(
                                value = repeatPassword, onValueChange = { repeatPassword = it; error = null },
                                modifier = Modifier.fillMaxWidth(), singleLine = true,
                                label = { Text("Повтори пароль") }, visualTransformation = PasswordVisualTransformation(),
                                shape = RoundedCornerShape(15.dp)
                            )
                        }
                        if (error != null) Text(error!!, color = Color(0xFFFF9A9A), fontSize = 12.sp)
                        Button(
                            enabled = !busy,
                            onClick = {
                                val cleanName = username.trim()
                                when {
                                    cleanName.length < 3 -> error = "Логин должен содержать минимум 3 символа."
                                    password.length < 8 -> error = "Пароль должен содержать минимум 8 символов."
                                    isRegistering && password != repeatPassword -> error = "Пароли не совпадают."
                                    else -> {
                                        busy = true
                                        if (isRegistering) {
                                            val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
                                            val hash = passwordHash(password, salt)
                                            prefs.edit()
                                                .putString("username", cleanName)
                                                .putString("salt", Base64.encodeToString(salt, Base64.NO_WRAP))
                                                .putString("password_hash", Base64.encodeToString(hash, Base64.NO_WRAP))
                                                .apply()
                                            busy = false
                                            openDiary()
                                        } else {
                                            val savedName = prefs.getString("username", null)
                                            val saltText = prefs.getString("salt", null)
                                            val hashText = prefs.getString("password_hash", null)
                                            val valid = savedName.equals(cleanName, ignoreCase = true) && saltText != null && hashText != null &&
                                                MessageDigest.isEqual(
                                                    passwordHash(password, Base64.decode(saltText, Base64.NO_WRAP)),
                                                    Base64.decode(hashText, Base64.NO_WRAP)
                                                )
                                            busy = false
                                            if (valid) openDiary() else error = "Неверный логин или пароль."
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFAA9BFF), contentColor = Color(0xFF080B14))
                        ) {
                            Text(if (isRegistering) "Зарегистрироваться" else "Войти", fontWeight = FontWeight.Bold)
                        }
                        if (registered) {
                            TextButton(onClick = { isRegistering = !isRegistering; error = null }) {
                                Text(if (isRegistering) "Уже есть аккаунт? Войти" else "Нет аккаунта? Зарегистрироваться")
                            }
                        }
                        Text(
                            "Это локальный аккаунт на этом устройстве. Он не является аккаунтом Госуслуг и пока не синхронизируется между устройствами.",
                            color = Color(0xFFFFBD78), fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }

    private fun openDiary() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    private fun passwordHash(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, 120_000, 256)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}
