package ru.customdiary.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.core.FastOutSlowInEasing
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
import com.kyant.backdrop.catalog.components.LiquidBottomTabs
import com.kyant.backdrop.catalog.components.LiquidBottomTab

private val Bg = Color(0xFF080B13)
private val TextMain = Color(0xFFF4F5FC)
private val TextMuted = Color(0xFF929CB2)
private val Accent = Color(0xFF9B8CFF)
private val Mint = Color(0xFF72E0C0)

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
    var activeChat by remember { mutableStateOf<Chat?>(null) }
    val backdrop = rememberLayerBackdrop()
    val ambientTransition = rememberInfiniteTransition(label = "ambient-glass")
    val ambientAlpha by ambientTransition.animateFloat(
        initialValue = 0.82f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(7200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "ambient-alpha"
    )

    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Color(0xFF171C2A), primary = Accent,
        onBackground = TextMain, onSurface = TextMain
    )) {
        Box(Modifier.fillMaxSize().background(
            Brush.linearGradient(listOf(Color(0xFF111B32), Bg, Color(0xFF171329)))
        )) {
            Box(Modifier.align(Alignment.TopEnd).offset(110.dp, (-100).dp).size(300.dp)
                .background(Brush.radialGradient(listOf(Accent.copy(.32f), Color.Transparent)), CircleShape).graphicsLayer { alpha = ambientAlpha })
            Box(Modifier.align(Alignment.BottomStart).offset((-110).dp, 110.dp).size(320.dp)
                .background(Brush.radialGradient(listOf(Mint.copy(.2f), Color.Transparent)), CircleShape).graphicsLayer { alpha = 1.18f - ambientAlpha * .35f })

            if (activeChat != null) {
                ConversationScreen(backdrop, activeChat!!, { activeChat = null })
            } else {
                Box(Modifier.fillMaxSize()) {
                    when (tab) {
                        0 -> ChatsScreen(backdrop, query, { query = it }) { activeChat = it }
                        1 -> SimplePage(backdrop, "Контакты") {
                            chats.filter { it.online || it.name in listOf("Мама", "Кирилл", "Олег") }.forEach { c ->
                                ContactRow(c) { activeChat = c }
                            }
                        }
                        2 -> SettingsPage(backdrop)
                        else -> ProfilePage(backdrop)
                    }
                    BottomTabs(backdrop, tab, { tab = it }, Modifier.align(Alignment.BottomCenter))
                }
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
        modifier.drawBackdrop(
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
private fun ChatsScreen(backdrop: LayerBackdrop, query: String, onQuery: (String) -> Unit, open: (Chat) -> Unit) {
    val visible = chats.filter { it.name.contains(query, true) || it.message.contains(query, true) }
    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize().layerBackdrop(backdrop),
            contentPadding = PaddingValues(top = 112.dp, bottom = 132.dp)
        ) { items(visible) { ChatRow(it) { open(it) } } }

        GlassPanel(backdrop, Modifier.fillMaxWidth().align(Alignment.TopCenter)
            .padding(horizontal = 12.dp).statusBarsPadding().padding(top = 6.dp).height(82.dp), 26.dp) {
            Column(Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Liquidgram", color = TextMain, fontSize = 19.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f))
                    Icon(Icons.Default.Edit, "Новое сообщение", tint = TextMain)
                }
                Row(Modifier.fillMaxWidth().height(34.dp)
                     .clip(RoundedCornerShape(17.dp))
                    .background(Color.White.copy(.075f))
                    .padding(horizontal = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Search, null, tint = TextMuted, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(9.dp))
                    Box(Modifier.weight(1f)) {
                        if (query.isEmpty()) Text("Поиск", color = TextMuted)
                        BasicTextField(query, onQuery, singleLine = true,
                            textStyle = TextStyle(color = TextMain, fontSize = 15.sp),
                            cursorBrush = SolidColor(Accent), modifier = Modifier.fillMaxWidth())
                    }
                    if (query.isNotEmpty()) Icon(Icons.Default.Close, "Очистить", tint = TextMuted,
                        modifier = Modifier.clickable { onQuery("") })
                }
            }
        }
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
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color.White.copy(.022f))
        .clickable(onClick = onClick).padding(start = 13.dp, end = 15.dp, top = 8.dp),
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
            HorizontalDivider(color = Color.White.copy(.07f))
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
    val items = listOf(
        Icons.Default.ChatBubble to "Чаты",
        Icons.Default.People to "Контакты",
        Icons.Default.Settings to "Настройки",
        Icons.Default.Person to "Профиль"
    )
    val selectedValue by rememberUpdatedState(selected)
    val selectedIndex = remember { { selectedValue } }
    LiquidBottomTabs(
        selectedTabIndex = selectedIndex,
        onTabSelected = select,
        backdrop = backdrop,
        tabsCount = items.size,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .navigationBarsPadding()
            .padding(bottom = 8.dp)
    ) {
        items.forEachIndexed { index, item ->
            LiquidBottomTab(onClick = { select(index) }) {
                Icon(
                    imageVector = item.first,
                    contentDescription = item.second,
                    tint = if (selected == index) Color.White else TextMuted,
                    modifier = Modifier.size(23.dp)
                )
                Text(
                    text = item.second,
                    color = if (selected == index) Color.White else TextMuted,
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
        Box(Modifier.fillMaxSize().layerBackdrop(backdrop).background(
            Brush.linearGradient(listOf(Color(0xFF111B32), Bg, Color(0xFF171329)))
        )) {
            LazyColumn(Modifier.fillMaxSize().imePadding(), reverseLayout = true,
                contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 100.dp, bottom = 94.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)) {
                items(messages.asReversed()) { msg -> MessageBubble(msg) }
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
private fun MessageBubble(message: Message) {
    Box(Modifier.fillMaxWidth(), contentAlignment = if (message.mine) Alignment.CenterEnd else Alignment.CenterStart) {
        Column(Modifier.widthIn(max = 290.dp).clip(RoundedCornerShape(
            18.dp, 18.dp, if (message.mine) 4.dp else 18.dp, if (message.mine) 18.dp else 4.dp
        )).background(if (message.mine) Accent.copy(alpha = .42f) else Color.White.copy(alpha = .075f))
            .border(.7.dp, Color.White.copy(.12f), RoundedCornerShape(
                18.dp, 18.dp, if (message.mine) 4.dp else 18.dp, if (message.mine) 18.dp else 4.dp
            ))
            .padding(horizontal = 12.dp, vertical = 7.dp), horizontalAlignment = Alignment.End) {
            Text(message.text, color = TextMain, fontSize = 14.sp)
            Text(message.time, color = Color.White.copy(.58f), fontSize = 10.sp)
        }
    }
}

@Composable
private fun SimplePage(backdrop: LayerBackdrop, title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().layerBackdrop(backdrop).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, color = TextMain, fontSize = 23.sp, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(8.dp))
        GlassPanel(backdrop, Modifier.fillMaxWidth(), 24.dp) {
            Column(Modifier.fillMaxWidth().padding(vertical = 5.dp), content = content)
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
private fun SettingsPage(backdrop: LayerBackdrop) {
    var enabled by remember { mutableStateOf(setOf("Уведомления")) }
    SimplePage(backdrop, "Настройки") {
        listOf("Уведомления", "Конфиденциальность", "Данные и память", "Оформление").forEachIndexed { i, name ->
            Row(Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(name, color = TextMain, fontSize = 15.sp)
                    Text("Параметры Liquidgram", color = TextMuted, fontSize = 11.sp)
                }
                GlassToggle(
                    checked = name in enabled,
                    onCheckedChange = { checked -> enabled = if (checked) enabled + name else enabled - name },
                    modifier = Modifier.padding(end = 10.dp)
                )
            }
        }
    }
}


@Composable
private fun GlassToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val progress by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = androidx.compose.animation.core.spring(
            dampingRatio = 0.78f,
            stiffness = 520f
        ),
        label = "glass-toggle"
    )
    Box(
        modifier = modifier
            .size(width = 50.dp, height = 30.dp)
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.10f + progress * 0.08f))
            .border(1.dp, Color.White.copy(alpha = 0.16f + progress * 0.08f), RoundedCornerShape(50))
            .clickable { onCheckedChange(!checked) }
            .padding(3.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(0.5f)
                .graphicsLayer {
                    translationX = 22.dp.toPx() * progress
                }
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.98f),
                            if (checked) Color(0xFFD8D2FF) else Color(0xFFE0E2EA)
                        )
                    )
                )
                .shadow(3.dp, CircleShape)
        )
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
