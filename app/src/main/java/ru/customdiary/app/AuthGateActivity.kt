package ru.customdiary.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

private const val PORTAL_URL = "https://one.pskovedu.ru/"

class AuthGateActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var portalOpened by remember { mutableStateOf(false) }
            var webView by remember { mutableStateOf<WebView?>(null) }
            var loading by remember { mutableStateOf(false) }
            var pageError by remember { mutableStateOf<String?>(null) }

            BackHandler(enabled = portalOpened) {
                val current = webView
                if (current?.canGoBack() == true) current.goBack() else portalOpened = false
            }

            MaterialTheme(colorScheme = darkColorScheme(
                primary = Color(0xFFAA9BFF),
                background = Color(0xFF080B14),
                surface = Color(0xFF20283A),
                onBackground = Color(0xFFF5F5FC),
                onSurface = Color(0xFFF5F5FC)
            )) {
                if (!portalOpened) {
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
                                "Авторизация проходит на официальном портале Псковской области через Госуслуги (ЕСИА). Custom Diary не запрашивает и не сохраняет пароль или коды подтверждения.",
                                color = Color(0xFFB7C0D2), fontSize = 14.sp, lineHeight = 20.sp
                            )
                            Button(
                                onClick = { pageError = null; portalOpened = true },
                                modifier = Modifier.fillMaxWidth().height(54.dp),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text("Войти через ЕСИА", fontWeight = FontWeight.Bold)
                            }
                            Text(
                                "Откроется официальный портал. Войди там обычным способом.",
                                color = Color(0xFF9BA4B8), fontSize = 11.sp
                            )
                        }
                    }
                } else {
                    Column(Modifier.fillMaxSize().background(Color(0xFF080B14))) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { portalOpened = false }) {
                                Icon(Icons.Default.ArrowBack, "Назад", tint = Color.White)
                            }
                            Text("Официальный портал", color = Color.White,
                                modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                            IconButton(onClick = {
                                runCatching {
                                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PORTAL_URL)))
                                }
                            }) {
                                Icon(Icons.Default.OpenInBrowser, "Открыть в браузере", tint = Color.White)
                            }
                        }
                        if (loading) LinearProgressIndicator(
                            Modifier.fillMaxWidth(), color = Color(0xFFAA9BFF)
                        )
                        pageError?.let {
                            Text(it, color = Color(0xFFFFBD78), modifier = Modifier.padding(12.dp), fontSize = 12.sp)
                        }
                        key(portalOpened) {
                            AndroidView(
                                modifier = Modifier.fillMaxSize(),
                                factory = { context ->
                                    WebView(context).apply {
                                        webView = this
                                        settings.javaScriptEnabled = true
                                        settings.domStorageEnabled = true
                                        settings.loadsImagesAutomatically = true
                                        settings.javaScriptCanOpenWindowsAutomatically = true
                                        CookieManager.getInstance().setAcceptCookie(true)
                                        CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                                        webChromeClient = WebChromeClient()
                                        webViewClient = object : WebViewClient() {
                                            override fun onPageStarted(view: WebView, url: String?, favicon: android.graphics.Bitmap?) {
                                                loading = true
                                                pageError = null
                                            }
                                            override fun onPageFinished(view: WebView, url: String?) {
                                                loading = false
                                            }
                                            override fun onReceivedError(
                                                view: WebView,
                                                request: android.webkit.WebResourceRequest,
                                                error: android.webkit.WebResourceError
                                            ) {
                                                if (request.isForMainFrame) {
                                                    loading = false
                                                    pageError = "Не удалось загрузить портал. Попробуй открыть его во внешнем браузере."
                                                }
                                            }
                                        }
                                        loadUrl(PORTAL_URL)
                                    }
                                },
                                update = { webView = it },
                                onRelease = {
                                    webView = null
                                    it.stopLoading()
                                    it.destroy()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
