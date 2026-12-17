package ru.customdiary.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.catalog.components.LiquidBottomTab
import com.kyant.backdrop.catalog.components.LiquidBottomTabs
import com.kyant.backdrop.catalog.components.LiquidToggle
import com.kyant.shapes.Capsule

private val Bg: Color
    @Composable get() = MaterialTheme.colorScheme.background
private val TextMain: Color
    @Composable get() = MaterialTheme.colorScheme.onBackground
private val TextMuted: Color
    @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
private val Accent: Color
    @Composable get() = MaterialTheme.colorScheme.primary
private val Mint: Color
    @Composable get() = MaterialTheme.colorScheme.tertiary

private data class Chat(
    val name: String, val message: String, val time: String,
    val initials: String, val color: Color, val unread: Int = 0, val online: Boolean = false
)
private data class Message(val text: String, val time: String, val mine: Boolean)

private val chats = listOf(
    Chat("Избранное", "Заметки и сохранённые сообщения", "12:48", "★", Color(0xFF7667D8)),
    Chat("Александр", "Окей, договорились!", "12:32", "А", Color(0xFF4C9CBA), 2, true),
    Chat("Разработка Liquidgram", "Ты: начинаем с интерфейса", "11:56", "L", Color(0xFF6E9A76), 5),
    Chat("Школьный чат", "Мария: домашнее задание на завтра", "Вчера", "Ш", Color(0xFFB17D9C)),
    Chat("Друзья", "Стикер", "Вчера", "Д", Color(0xFFB18B58), 1),
    Chat("Мама", "Позвони, когда освободишься", "Пн", "М", Color(0xFFC0705A)),
    Chat("Кирилл", "Скинул файл", "Пн", "К", Color(0xFF4F8F7A)),
    Chat("Новости", "Вышло обновление", "Пн", "Н", Color(0xFF5A78B8)),
    Chat("Игры", "Кто сегодня вечером?", "Пн", "И", Color(0xFF8A62A8))
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LiquidgramApp() }
    }
}


@Composable
private fun LiquidgramApp() {
    var tab by remember { mutableIntStateOf(0) }
    var query by remember { mutableStateOf("") }
    var searchExpanded by remember { mutableStateOf(false) }
    var activeChat by remember { mutableStateOf<Chat?>(null) }
    var dayMode by remember { mutableStateOf(false) }
    var extraPage by remember { mutableStateOf<String?>(null) }
    var createGroupDialog by remember { mutableStateOf(false) }
    var proxyDialog by remember { mutableStateOf(false) }
    var settingsDetail by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val preferences = remember {
        context.getSharedPreferences("liquidgram_settings", android.content.Context.MODE_PRIVATE)
    }
    var animationsEnabled by remember {
        mutableStateOf(preferences.getBoolean("animations_enabled", true))
    }
    val screenKey = when {
        activeChat != null -> "chat:${activeChat!!.name}"
        extraPage != null -> "extra:$extraPage"
        tab == 2 && settingsDetail != null -> "settings:$settingsDetail"
        else -> "tab:$tab"
    }
    val backdrop = rememberLayerBackdrop()
    val navBackdrop = rememberLayerBackdrop()
    val ambientTransition = rememberInfiniteTransition(label = "ambient-glass")
    val ambientAlpha by ambientTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "ambient-alpha"
    )

    val colors = if (dayMode) {
        lightColorScheme(
            background = Color(0xFFF0F2F8),
            surface = Color(0xFFF9FAFE),
            primary = Color(0xFF6558C8),
            onBackground = Color(0xFF1D2230),
            onSurface = Color(0xFF1D2230),
            onSurfaceVariant = Color(0xFF70788A),
            tertiary = Color(0xFF438F7D)
        )
    } else {
        darkColorScheme(
            background = Color(0xFF080B13),
            surface = Color(0xFF171C2A),
            primary = Color(0xFF9B8CFF),
            onBackground = Color(0xFFF4F5FC),
            onSurface = Color(0xFFF4F5FC),
            onSurfaceVariant = Color(0xFF929CB2),
            tertiary = Color(0xFF72E0C0)
        )
    }

    MaterialTheme(colorScheme = colors) {
        Box(Modifier.fillMaxSize().background(
            Brush.linearGradient(
                if (dayMode) listOf(Color(0xFFF7F8FC), Color(0xFFE8ECF6), Color(0xFFF1EDF9))
                else listOf(Color(0xFF111B32), Bg, Color(0xFF171329))
            )
        )) {
            // Dedicated backdrop source for the tab bar stays mounted across navigation.
            Box(Modifier.fillMaxSize().layerBackdrop(backdrop).layerBackdrop(navBackdrop)) {
                Box(Modifier.align(Alignment.TopEnd).offset(110.dp, (-100).dp).size(300.dp)
                    .background(Brush.radialGradient(listOf(Accent.copy(if (dayMode) .16f else .32f), Color.Transparent)), CircleShape)
                    .graphicsLayer { alpha = ambientAlpha })
                Box(Modifier.align(Alignment.BottomStart).offset((-110).dp, 110.dp).size(320.dp)
                    .background(Brush.radialGradient(listOf(Mint.copy(if (dayMode) .10f else .2f), Color.Transparent)), CircleShape)
                    .graphicsLayer { alpha = 1.16f - ambientAlpha * .18f })
            }

            AnimatedContent(
                targetState = screenKey,
                transitionSpec = {
                    if (animationsEnabled) {
                        fadeIn(tween(260, easing = FastOutSlowInEasing)) togetherWith
                            fadeOut(tween(180, easing = FastOutSlowInEasing))
                    } else {
                        EnterTransition.None togetherWith ExitTransition.None
                    }
                },
                label = "liquidgram-screen-transition"
            ) { screen ->
                Box(Modifier.fillMaxSize()) {
                    when {
                        screen.startsWith("chat:") -> {
                            val chatName = screen.removePrefix("chat:")
                            val chat = chats.firstOrNull { it.name == chatName }
                            if (chat != null) ConversationScreen(backdrop, chat) { activeChat = null }
                        }
                        screen.startsWith("extra:") -> {
                            SimplePage(backdrop, screen.removePrefix("extra:")) { }
                        }
                        screen.startsWith("settings:") -> {
                            SettingsDetailPage(
                                backdrop = backdrop,
                                title = screen.removePrefix("settings:"),
                                animationsEnabled = animationsEnabled,
                                onAnimationsEnabledChange = { enabled ->
                                    animationsEnabled = enabled
                                    preferences.edit().putBoolean("animations_enabled", enabled).apply()
                                },
                                onBack = { settingsDetail = null }
                            )
                        }
                        screen == "tab:0" -> ChatsScreen(
                            backdrop = backdrop,
                            query = query,
                            onQuery = { query = it },
                            searchExpanded = searchExpanded,
                            onSearchExpanded = { searchExpanded = it; if (!it) query = "" },
                            onMenuAction = { action ->
                                when (action) {
                                    "Дневной режим" -> dayMode = !dayMode
                                    "Контакты" -> { tab = 1; searchExpanded = false }
                                    "Звонки" -> extraPage = "Звонки"
                                    "Создать группу" -> createGroupDialog = true
                                    "Избранное" -> activeChat = chats.first()
                                    "Прокси" -> proxyDialog = true
                                }
                            },
                            open = { activeChat = it }
                        )
                        screen == "tab:1" -> SimplePage(backdrop, "Контакты") {
                            chats.filter { it.online || it.name in listOf("Мама", "Кирилл", "Олег") }.forEach { c ->
                                ContactRow(c) { activeChat = c }
                            }
                        }
                        screen == "tab:2" -> SettingsPage(backdrop, onOpen = { settingsDetail = it })
                        else -> ProfilePage(backdrop)
                    }
                }
            }

            if (activeChat == null) {
                BottomTabs(navBackdrop, tab, { tab = it; extraPage = null; settingsDetail = null; searchExpanded = false }, Modifier.align(Alignment.BottomCenter))
            }

            if (createGroupDialog) {
                AlertDialog(
                    onDismissRequest = { createGroupDialog = false },
                    title = { Text("Создать группу") },
                    text = { Text("Создание групп станет доступно после подключения Telegram API.") },
                    confirmButton = {
                        TextButton(onClick = { createGroupDialog = false }) { Text("Понятно") }
                    }
                )
            }
            if (proxyDialog) {
                AlertDialog(
                    onDismissRequest = { proxyDialog = false },
                    title = { Text("Прокси") },
                    text = { Text("Состояние: отключён") },
                    confirmButton = {
                        TextButton(onClick = { proxyDialog = false }) { Text("Закрыть") }
                    }
                )
            }
        }
    }
}

@Composable
private fun GlassPanel(
    backdrop: LayerBackdrop,
    modifier: Modifier = Modifier,
    radius: Dp = 26.dp,
    intensity: Float = 1f,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier.animateContentSize(
            animationSpec = spring(dampingRatio = 0.84f, stiffness = 420f)
        ).drawBackdrop(
            backdrop = backdrop,
            shape = { RoundedCornerShape(radius) },
            effects = {
                vibrancy()
                blur(10.dp.toPx() * intensity)
                lens(12.dp.toPx() * intensity, 16.dp.toPx() * intensity)
            },
            highlight = { Highlight.Default },
            shadow = { com.kyant.backdrop.shadow.Shadow(radius = 14.dp, color = Color.Black.copy(alpha = .24f)) },
            innerShadow = { com.kyant.backdrop.shadow.InnerShadow(radius = 5.dp, alpha = .16f) },
            onDrawSurface = {
                drawRect(Brush.verticalGradient(listOf(
                    Color.White.copy(alpha = .13f * intensity),
                    Color.White.copy(alpha = .045f * intensity)
                )))
            }
        ).border(.8.dp, Brush.verticalGradient(listOf(Color.White.copy(.42f), Color.White.copy(.07f))),
            RoundedCornerShape(radius)),
        content = content
    )
}


@Composable
private fun ChatsScreen(
    backdrop: LayerBackdrop,
    query: String,
    onQuery: (String) -> Unit,
    searchExpanded: Boolean,
    onSearchExpanded: (Boolean) -> Unit,
    onMenuAction: (String) -> Unit,
    open: (Chat) -> Unit
) {
    val visible = chats.filter { it.name.contains(query, true) || it.message.contains(query, true) }
    var menuExpanded by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize().layerBackdrop(backdrop),
            contentPadding = PaddingValues(top = if (searchExpanded) 132.dp else 88.dp, bottom = 132.dp)
        ) {
            items(visible) { ChatRow(it) { open(it) } }
        }

        GlassPanel(
            backdrop,
            Modifier.fillMaxWidth().align(Alignment.TopCenter)
                .padding(horizontal = 8.dp).statusBarsPadding().padding(top = 5.dp)
                .height(if (searchExpanded) 104.dp else 60.dp),
            23.dp,
            .88f
        ) {
            Column(Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 5.dp)) {
                Row(
                    Modifier.fillMaxWidth().height(48.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy((-5).dp), verticalAlignment = Alignment.CenterVertically) {
                        StoryBubble("М", Color(0xFF4C9CBA))
                        StoryBubble("К", Color(0xFFB17D9C))
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Liquidgram",
                        color = TextMain,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { onSearchExpanded(!searchExpanded) }, modifier = Modifier.size(40.dp)) {
                        Icon(
                            if (searchExpanded) Icons.Default.Close else Icons.Default.Search,
                            if (searchExpanded) "Закрыть поиск" else "Поиск",
                            tint = TextMain,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Box {
                        IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.Default.MoreVert, "Меню", tint = TextMain, modifier = Modifier.size(23.dp))
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            listOf("Дневной режим", "Контакты", "Звонки", "Создать группу", "Избранное").forEach { item ->
                                DropdownMenuItem(
                                    text = { Text(item) },
                                    onClick = { menuExpanded = false; onMenuAction(item) }
                                )
                            }
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Прокси")
                                        Spacer(Modifier.width(28.dp))
                                        Text("Отключён", color = TextMuted, fontSize = 12.sp)
                                    }
                                },
                                onClick = { menuExpanded = false; onMenuAction("Прокси") }
                            )
                        }
                    }
                }

                if (searchExpanded) {
                    Row(
                        Modifier.fillMaxWidth().height(40.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(if (dayModeForSearchPlaceholder()) .32f else .075f))
                            .padding(horizontal = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Search, null, tint = TextMuted, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Box(Modifier.weight(1f)) {
                            if (query.isEmpty()) Text("Поиск", color = TextMuted, fontSize = 14.sp)
                            BasicTextField(
                                value = query,
                                onValueChange = onQuery,
                                singleLine = true,
                                textStyle = TextStyle(color = TextMain, fontSize = 14.sp),
                                cursorBrush = SolidColor(Accent),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (query.isNotEmpty()) {
                            Icon(Icons.Default.Close, "Очистить", tint = TextMuted,
                                modifier = Modifier.clickable { onQuery("") }.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun dayModeForSearchPlaceholder(): Boolean = MaterialTheme.colorScheme.background.red > 0.5f

@Composable
private fun StoryBubble(initial: String, color: Color) {
    Box(
        Modifier.size(34.dp)
            .border(1.5.dp, Brush.sweepGradient(listOf(Accent, Mint, Accent)), CircleShape)
            .padding(3.dp)
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(color, color.copy(alpha = .62f)))),
        contentAlignment = Alignment.Center
    ) {
        Text(initial, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun Avatar(chat: Chat, size: Dp = 52.dp) {
    Box(Modifier.size(size).clip(CircleShape)
        .background(Brush.verticalGradient(listOf(chat.color, chat.color.copy(alpha = .58f)))),
        contentAlignment = Alignment.Center) {
        Text(chat.initials, color = Color.White, fontSize = (size.value * .36f).sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun ChatRow(chat: Chat, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(start = 12.dp, end = 16.dp, top = 7.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Avatar(chat)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f).padding(vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(chat.name, color = TextMain, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                    maxLines = 1, modifier = Modifier.weight(1f))
                Text(chat.time, color = TextMuted, fontSize = 11.sp)
            }
            Spacer(Modifier.height(5.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(chat.message, color = TextMuted, fontSize = 13.sp, maxLines = 1, modifier = Modifier.weight(1f))
                if (chat.unread > 0) Box(Modifier.clip(CircleShape).background(Accent).padding(horizontal = 7.dp, vertical = 3.dp)) {
                    Text(chat.unread.toString(), color = Bg, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(9.dp))
            HorizontalDivider(color = TextMuted.copy(alpha = .16f), thickness = .6.dp)
        }
    }
}


@Composable
private fun BottomTabs(
    backdrop: LayerBackdrop,
    selected: Int,
    select: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LiquidBottomTabs(
        selectedTabIndex = { selected },
        onTabSelected = select,
        backdrop = backdrop,
        tabsCount = 4,
        modifier = modifier.fillMaxWidth()
            .padding(horizontal = 13.dp)
            .navigationBarsPadding()
            .padding(bottom = 7.dp)
            .height(68.dp)
    ) {
        val items = listOf(
            Icons.Default.ChatBubble to "Чаты",
            Icons.Default.People to "Контакты",
            Icons.Default.Settings to "Настройки",
            Icons.Default.Person to "Профиль"
        )
        items.forEachIndexed { index, item ->
            LiquidBottomTab(onClick = { select(index) }) {
                Icon(
                    imageVector = item.first,
                    contentDescription = item.second,
                    tint = if (selected == index) TextMain else TextMuted,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = item.second,
                    color = if (selected == index) TextMain else TextMuted,
                    fontSize = 10.sp,
                    fontWeight = if (selected == index) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun ConversationScreen(backdrop: LayerBackdrop, chat: Chat, back: () -> Unit) {
    var draft by remember { mutableStateOf("") }
    val messages = remember { mutableStateListOf(
        Message("Привет! Как тебе новое стекло?", "12:30", false),
        Message("Выглядит отлично, прокрути сообщения под шапку", "12:31", true),
        Message(chat.message, chat.time, false)
    ) }
    BackHandler(onBack = back)
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().background(
            Brush.linearGradient(listOf(Color(0xFF111B32), Bg, Color(0xFF171329)))
        )) {
            LazyColumn(Modifier.fillMaxSize().imePadding(), reverseLayout = true,
                contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 100.dp, bottom = 94.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)) {
                items(messages.asReversed()) { msg -> MessageBubble(backdrop, msg) }
            }
        }
        GlassPanel(backdrop, Modifier.align(Alignment.TopCenter).fillMaxWidth()
            .statusBarsPadding().padding(horizontal = 8.dp, vertical = 8.dp).height(62.dp), 26.dp) {
            Row(Modifier.fillMaxSize().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = back) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад", tint = TextMain) }
                Avatar(chat, 40.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(chat.name, color = TextMain, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Text(if (chat.online) "в сети" else "был(а) недавно", color = TextMuted, fontSize = 11.sp)
                }
                IconButton(onClick = {}) { Icon(Icons.Default.MoreVert, "Ещё", tint = TextMain) }
            }
        }
        GlassPanel(backdrop, Modifier.align(Alignment.BottomCenter).fillMaxWidth()
            .navigationBarsPadding().imePadding().padding(8.dp).heightIn(min = 58.dp, max = 112.dp), 27.dp) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = {}) { Icon(Icons.Default.AttachFile, "Вложение", tint = TextMuted) }
                Box(Modifier.weight(1f).padding(vertical = 12.dp)) {
                    if (draft.isEmpty()) Text("Сообщение", color = TextMuted)
                    BasicTextField(draft, { draft = it }, maxLines = 4,
                        textStyle = TextStyle(color = TextMain, fontSize = 15.sp),
                        cursorBrush = SolidColor(Accent), modifier = Modifier.fillMaxWidth())
                }
                IconButton(onClick = {
                    if (draft.isNotBlank()) { messages.add(Message(draft.trim(), "сейчас", true)); draft = "" }
                }) { Icon(if (draft.isBlank()) Icons.Default.Mic else Icons.AutoMirrored.Filled.Send,
                    "Отправить", tint = Accent) }
            }
        }
    }
}

@Composable
private fun MessageBubble(backdrop: LayerBackdrop, message: Message) {
    Box(Modifier.fillMaxWidth(), contentAlignment = if (message.mine) Alignment.CenterEnd else Alignment.CenterStart) {
        Column(Modifier.widthIn(max = 290.dp).drawBackdrop(
            backdrop = backdrop,
            shape = { RoundedCornerShape(18.dp, 18.dp, if (message.mine) 4.dp else 18.dp, if (message.mine) 18.dp else 4.dp) },
            effects = { vibrancy(); blur(7.dp.toPx()); lens(9.dp.toPx(), 12.dp.toPx()) },
            highlight = { Highlight.Default.copy(alpha = .55f) }
        )
            .border(.7.dp, Color.White.copy(.12f), RoundedCornerShape(
                18.dp, 18.dp, if (message.mine) 4.dp else 18.dp, if (message.mine) 18.dp else 4.dp
            ))
            .padding(horizontal = 12.dp, vertical = 7.dp), horizontalAlignment = Alignment.End) {
            Text(message.text, color = TextMain, fontSize = 14.sp)
            Text(message.time, color = TextMuted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun SimplePage(backdrop: LayerBackdrop, title: String, content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().layerBackdrop(backdrop)
                .padding(start = 16.dp, end = 16.dp, top = 88.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            content = content
        )
        GlassPanel(
            backdrop,
            Modifier.fillMaxWidth().align(Alignment.TopCenter)
                .padding(horizontal = 8.dp).statusBarsPadding().padding(top = 5.dp)
                .height(58.dp),
            22.dp,
            .92f
        ) {
            Box(Modifier.fillMaxSize().padding(horizontal = 16.dp), contentAlignment = Alignment.CenterStart) {
                Text(title, color = TextMain, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun ContactRow(chat: Chat, open: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = open).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Avatar(chat, 44.dp)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(chat.name, color = TextMain, fontSize = 15.sp)
            Text(if (chat.online) "в сети" else "был(а) недавно", color = TextMuted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun settingIcon(title: String): ImageVector = when (title) {
    "Аккаунт" -> Icons.Default.Person
    "Добавить аккаунт" -> Icons.Default.PersonAdd
    "Настройки чатов", "Анимации", "Размер текста", "Фон чатов" -> Icons.Default.ChatBubble
    "Конфиденциальность", "Двухэтапная аутентификация", "Код-пароль" -> Icons.Default.Lock
    "Уведомления и звуки", "Личные чаты", "Группы", "Каналы", "Звуки приложения" -> Icons.Default.Notifications
    "Данные и память", "Использование сети", "Использование памяти" -> Icons.Default.Storage
    "Папки с чатами", "Создать папку" -> Icons.Default.Folder
    "Устройства", "Текущая сессия" -> Icons.Default.Devices
    "Энергосбережение", "Снижать частоту обновления" -> Icons.Default.BatteryChargingFull
    "Язык" -> Icons.Default.Language
    "Кошелёк", "Баланс", "Пополнить кошелёк" -> Icons.Default.AccountBalanceWallet
    "Telegram Premium", "Преимущества Premium", "Telegram Stars" -> Icons.Default.Star
    "Telegram Business" -> Icons.Default.Business
    "Отправить подарок", "Подарки", "Мои подарки" -> Icons.Default.CardGiftcard
    "Задать вопрос", "Написать в поддержку" -> Icons.Default.Help
    "Частые вопросы" -> Icons.Default.Quiz
    "Возможности Telegram", "Боты", "Стикеры" -> Icons.Default.Apps
    "Политика конфиденциальности" -> Icons.Default.Security
    else -> Icons.Default.Tune
}

@Composable
private fun SettingsPage(backdrop: LayerBackdrop, onOpen: (String) -> Unit) {
    val groups = listOf(
        "Аккаунты" to listOf(
            "Аккаунт" to "Номер телефона, имя пользователя и профиль",
            "Добавить аккаунт" to "Подключение ещё одного аккаунта"
        ),
        "Настройки" to listOf(
            "Настройки чатов" to "Темы, фон, анимации и сообщения",
            "Конфиденциальность" to "Кто может видеть ваши данные",
            "Уведомления и звуки" to "Звуки, вибрация и исключения",
            "Данные и память" to "Использование сети и хранилище",
            "Папки с чатами" to "Организация списка чатов",
            "Устройства" to "Активные сеансы",
            "Энергосбережение" to "Автовоспроизведение и эффекты",
            "Язык" to "Язык интерфейса"
        ),
        "Сервисы" to listOf(
            "Кошелёк" to "Баланс и операции",
            "Telegram Premium" to "Дополнительные возможности",
            "Telegram Stars" to "Звёзды и покупки",
            "Telegram Business" to "Инструменты для бизнеса",
            "Отправить подарок" to "Подарки пользователям"
        ),
        "Помощь" to listOf(
            "Задать вопрос" to "Поддержка приложения",
            "Частые вопросы" to "Ответы и инструкции",
            "Возможности Telegram" to "Что умеет приложение",
            "Политика конфиденциальности" to "Как обрабатываются данные"
        )
    )
    Box(Modifier.fillMaxSize()) {
      LazyColumn(Modifier.fillMaxSize().layerBackdrop(backdrop),
        contentPadding = PaddingValues(top = 88.dp, bottom = 112.dp)) {
        groups.forEach { (header, entries) ->
            item {
                Text(header.uppercase(), color = TextMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(start = 16.dp, top = 18.dp, bottom = 7.dp))
            }
            items(entries) { entry ->
                Row(Modifier.fillMaxWidth().animateContentSize().clickable { onOpen(entry.first) }
                    .padding(horizontal = 16.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(38.dp).clip(RoundedCornerShape(12.dp))
                            .background(Accent.copy(alpha = .14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(settingIcon(entry.first), null, tint = Accent, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(13.dp))
                    Column(Modifier.weight(1f)) {
                        Text(entry.first, color = TextMain, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        Text(entry.second, color = TextMuted, fontSize = 12.sp)
                    }
                    Icon(Icons.Default.ChevronRight, null, tint = TextMuted, modifier = Modifier.size(20.dp))
                }
                HorizontalDivider(color = TextMuted.copy(alpha = .13f), thickness = .6.dp,
                    modifier = Modifier.padding(start = 16.dp))
            }
        }
        item {
            Text("Liquidgram · демонстрационный интерфейс", color = TextMuted, fontSize = 11.sp,
                modifier = Modifier.fillMaxWidth().padding(20.dp))
        }
      }
      GlassPanel(
          backdrop,
          Modifier.fillMaxWidth().align(Alignment.TopCenter)
              .padding(horizontal = 8.dp).statusBarsPadding().padding(top = 5.dp)
              .height(58.dp),
          22.dp,
          .92f
      ) {
          Box(Modifier.fillMaxSize().padding(horizontal = 16.dp), contentAlignment = Alignment.CenterStart) {
              Text("Настройки", color = TextMain, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
          }
      }
    }
}

@Composable
private fun SettingsDetailPage(
    backdrop: LayerBackdrop,
    title: String,
    animationsEnabled: Boolean,
    onAnimationsEnabledChange: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val options = when (title) {
        "Аккаунт" -> listOf("Изменить номер телефона", "Имя пользователя", "О себе", "Двухэтапная аутентификация", "Код-пароль")
        "Добавить аккаунт" -> listOf("Войти по номеру телефона", "Добавить существующий аккаунт")
        "Кошелёк" -> listOf("Баланс", "История операций", "Пополнить кошелёк")
        "Настройки чатов" -> listOf("Тема оформления", "Размер текста", "Фон чатов", "Углы сообщений", "Анимации", "Автовоспроизведение GIF")
        "Конфиденциальность" -> listOf("Последняя активность", "Фотография профиля", "Номер телефона", "Звонки", "Пересылка сообщений", "Группы и каналы", "Заблокированные пользователи")
        "Уведомления и звуки" -> listOf("Личные чаты", "Группы", "Каналы", "Звуки приложения", "Вибрация", "Предпросмотр сообщений")
        "Данные и память" -> listOf("Использование сети", "Использование памяти", "Автозагрузка через мобильную сеть", "Автозагрузка через Wi-Fi", "Сохранять в галерею")
        "Папки с чатами" -> listOf("Создать папку", "Все чаты", "Непрочитанные", "Личные", "Группы", "Каналы")
        "Устройства" -> listOf("Текущая сессия", "Завершить другие сеансы", "Подключить устройство")
        "Энергосбережение" -> listOf("Автовоспроизведение видео", "Анимации интерфейса", "Эффекты Liquid Glass", "Снижать частоту обновления")
        "Язык" -> listOf("Русский", "English", "Язык системы")
        "Telegram Premium" -> listOf("Преимущества Premium", "Управление подпиской")
        "Telegram Stars" -> listOf("Баланс звёзд", "История операций")
        "Telegram Business" -> listOf("Часы работы", "Местоположение", "Быстрые ответы", "Приветствия")
        "Отправить подарок" -> listOf("Подарки", "Мои подарки")
        "Задать вопрос" -> listOf("Написать в поддержку", "Сообщить о проблеме")
        "Частые вопросы" -> listOf("Аккаунт и вход", "Сообщения", "Звонки", "Безопасность")
        "Возможности Telegram" -> listOf("Истории", "Группы и каналы", "Боты", "Стикеры")
        else -> listOf("Открыть документ", "Подробнее")
    }
    val context = LocalContext.current
    val preferences = remember(title) {
        context.getSharedPreferences("liquidgram_settings", android.content.Context.MODE_PRIVATE)
    }
    val toggles = remember(title) { mutableStateMapOf<String, Boolean>() }
    var selected by remember(title) { mutableStateOf(options.firstOrNull().orEmpty()) }
    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize().layerBackdrop(backdrop),
            contentPadding = PaddingValues(top = 88.dp, bottom = 110.dp)
        ) {
            items(options) { option ->
                val toggleable = when (title) {
                    "Настройки чатов" -> option in listOf("Анимации", "Автовоспроизведение GIF")
                    "Конфиденциальность" -> true
                    "Уведомления и звуки" -> true
                    "Данные и память" -> option.startsWith("Автозагрузка") || option == "Сохранять в галерею"
                    "Энергосбережение" -> true
                    else -> false
                }
                val motionOption = option in listOf("Анимации", "Анимации интерфейса")
                val defaultChecked = if (motionOption) animationsEnabled else option == "Эффекты Liquid Glass"
                val checked = toggles[option] ?: preferences.getBoolean("$title::$option", defaultChecked)
                Row(
                    Modifier.fillMaxWidth().animateContentSize()
                        .clickable(enabled = !toggleable) { selected = option }
                        .padding(horizontal = 16.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(34.dp).clip(RoundedCornerShape(11.dp))
                            .background(Accent.copy(alpha = .12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(settingIcon(option), null, tint = Accent, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(option, color = TextMain, fontSize = 15.sp)
                        if (selected == option && title == "Устройства") {
                            Text("Список устройств пока демонстрационный", color = TextMuted, fontSize = 11.sp)
                        }
                    }
                    if (toggleable) {
                        LiquidToggle(
                            selected = { checked },
                            onSelect = { enabled ->
                                toggles[option] = enabled
                                preferences.edit().putBoolean("$title::$option", enabled).apply()
                                if (motionOption) onAnimationsEnabledChange(enabled)
                            },
                            backdrop = backdrop,
                            modifier = Modifier.size(width = 64.dp, height = 28.dp)
                        )
                    } else if (selected == option) {
                        Icon(Icons.Default.Check, null, tint = Accent, modifier = Modifier.size(19.dp))
                    } else {
                        Icon(Icons.Default.ChevronRight, null, tint = TextMuted, modifier = Modifier.size(19.dp))
                    }
                }
                HorizontalDivider(color = TextMuted.copy(alpha = .13f), thickness = .6.dp,
                    modifier = Modifier.padding(start = 16.dp))
            }
            item {
                Text(
                    "Это демонстрационные настройки Liquidgram. Реальные аккаунт, синхронизация и сетевые функции пока не подключены.",
                    color = TextMuted, fontSize = 12.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
        GlassPanel(
            backdrop,
            Modifier.fillMaxWidth().align(Alignment.TopCenter)
                .padding(horizontal = 8.dp).statusBarsPadding().padding(top = 5.dp)
                .height(58.dp),
            22.dp,
            .92f
        ) {
            Row(Modifier.fillMaxSize().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад", tint = TextMain) }
                Text(title, color = TextMain, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun ProfilePage(backdrop: LayerBackdrop) {
    SimplePage(backdrop, "Профиль") {
        Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Avatar(Chat("Вы", "", "", "В", Accent), 88.dp)
            Spacer(Modifier.height(9.dp))
            Text("Ваше имя", color = TextMain, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            Text("в сети", color = TextMuted, fontSize = 12.sp)
        }
        listOf("Телефон" to "+7 000 000-00-00", "Имя пользователя" to "username", "О себе" to "Пара слов о себе")
            .forEach { (label, value) ->
                Column(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 9.dp)) {
                    Text(label, color = TextMuted, fontSize = 11.sp)
                    Text(value, color = TextMain, fontSize = 14.sp)
                }
            }
    }
}
