package ru.customdiary.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import com.wexpa.liquidglass.Glass
import com.wexpa.liquidglass.LiquidGlassTheme
import com.wexpa.liquidglass.glassEffect
import io.github.angelomarzocchi.glass.GlassBackdrop
import io.github.angelomarzocchi.glass.GlassMaterial
import io.github.angelomarzocchi.glass.GlassSurface
import io.github.angelomarzocchi.glass.glassLampFollowsFinger
import io.github.angelomarzocchi.glass.glassBackdrop
import io.github.angelomarzocchi.glass.prepareGlass
import io.github.angelomarzocchi.glass.rememberGlassBackdrop
import io.github.angelomarzocchi.glass.rememberGlassLamp
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

private val Background = Color(0xFF080B13)
private val PrimaryText = Color(0xFFF4F5FC)
private val MutedText = Color(0xFF929CB2)
private val Accent = Color(0xFF9B8CFF)
private val Mint = Color(0xFF72E0C0)
private val GlassFill = Color(0x22FFFFFF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch(Dispatchers.Default) { prepareGlass() }
        setContent { LiquidgramApp() }
    }
}

private data class ChatPreview(
    val name: String,
    val message: String,
    val time: String,
    val initials: String,
    val color: Color,
    val unread: Int = 0,
    val online: Boolean = false
)

private val previewChats = listOf(
    ChatPreview("Избранное", "Заметки и сохранённые сообщения", "12:48", "★", Color(0xFF7667D8)),
    ChatPreview("Александр", "Окей, договорились!", "12:32", "А", Color(0xFF4C9CBA), 2, true),
    ChatPreview("Разработка Liquidgram", "Ты: начинаем с интерфейса", "11:56", "L", Color(0xFF6E9A76), 5),
    ChatPreview("Школьный чат", "Мария: домашнее задание на завтра", "Вчера", "Ш", Color(0xFFB17D9C)),
    ChatPreview("Друзья", "Стикер", "Вчера", "Д", Color(0xFFB18B58), 1),
    ChatPreview("Мама", "Позвони, когда освободишься", "Пн", "М", Color(0xFFC0705A)),
    ChatPreview("Кирилл", "Скинул файл", "Пн", "К", Color(0xFF4F8F7A)),
    ChatPreview("Новости", "Вышло обновление", "Пн", "Н", Color(0xFF5A78B8)),
    ChatPreview("Игры", "Кто сегодня вечером?", "Пн", "И", Color(0xFF8A62A8)),
    ChatPreview("Олег", "Голосовое сообщение", "Пн", "О", Color(0xFF9A8A4A)),
    ChatPreview("Музыка", "Новый плейлист", "Пн", "М", Color(0xFFB0607E)),
    ChatPreview("Тест стекла", "Этот текст должен изгибаться у краёв", "Пн", "Т", Color(0xFF3F93A8))
)

@Composable
private fun LiquidgramApp() {
    var selectedTab by remember { mutableStateOf(0) }
    var search by remember { mutableStateOf("") }
    var selectedChat by remember { mutableStateOf<ChatPreview?>(null) }

    LiquidGlassTheme(dark = true, background = Background, renderScale = 1f) {
    val glassBackdrop = rememberGlassBackdrop()
    val backdrop = rememberLayerBackdrop()
    MaterialTheme(colorScheme = darkColorScheme(
        background = Background,
        surface = Color(0xFF171C2A),
        primary = Accent,
        onBackground = PrimaryText,
        onSurface = PrimaryText
    )) {
        Box(
            Modifier.fillMaxSize().background(
                Brush.linearGradient(
                    listOf(Color(0xFF111B32), Color(0xFF080B14), Color(0xFF171329))
                )
            )
        ) {
            Box(
                Modifier.align(Alignment.TopEnd).offset(x = 105.dp, y = (-95).dp).size(300.dp)
                    .background(Brush.radialGradient(listOf(Accent.copy(alpha = .34f), Color.Transparent)), CircleShape)
            )
            Box(
                Modifier.align(Alignment.BottomStart).offset(x = (-115).dp, y = 110.dp).size(320.dp)
                    .background(Brush.radialGradient(listOf(Mint.copy(alpha = .22f), Color.Transparent)), CircleShape)
            )

            if (selectedChat != null) {
                ConversationScreen(glassBackdrop = glassBackdrop, backdrop = backdrop, chat = selectedChat!!, onBack = { selectedChat = null })
            } else {
                Scaffold(
                    containerColor = Color.Transparent,
                    bottomBar = {
                        GlassBottomBar(backdrop = glassBackdrop, selected = selectedTab, onSelect = { selectedTab = it })
                    },
                ) { padding ->
                    Column(Modifier.fillMaxSize().padding(top = padding.calculateTopPadding())) {
                        when (selectedTab) {
                            0 -> ChatsScreen(glassBackdrop, backdrop, search, { search = it }, { selectedChat = it })
                            1 -> ContactsPage(glassBackdrop, backdrop) { selectedChat = it }
                            2 -> SettingsPage(glassBackdrop, backdrop)
                            else -> ProfilePage(glassBackdrop, backdrop)
                        }
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun ChatsScreen(glassBackdrop: GlassBackdrop, backdrop: LayerBackdrop, search: String, onSearch: (String) -> Unit, onOpenChat: (ChatPreview) -> Unit) {
    val chats = previewChats.filter {
        it.name.contains(search, ignoreCase = true) || it.message.contains(search, ignoreCase = true)
    }
    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize()
                .background(Brush.linearGradient(listOf(Color(0xFF10182A), Color(0xFF090D18), Color(0xFF171329))))
                .layerBackdrop(backdrop)
                .glassBackdrop(glassBackdrop),
            contentPadding = PaddingValues(top = 112.dp, bottom = 110.dp)
        ) {
            items(chats) { chat -> ChatRow(chat) { onOpenChat(chat) } }
        }
        val headerLamp = rememberGlassLamp()
        GlassSurface(
            backdrop = glassBackdrop,
            material = GlassMaterial.liquid(true, finish = 0.34f).copy(
                hairline = 0.95f,
                farHairline = 0.72f,
                hairlineWidth = 1.1.dp,
                hairlineFocus = 2.4f,
                rimGlow = 0.24f,
                shadow = 0.42f,
                tintAmount = 0.34f
            ),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
                .statusBarsPadding().padding(top = 6.dp).height(90.dp)
                .glassLampFollowsFinger(headerLamp),
            cornerRadius = 28.dp,
            lamp = headerLamp,
            dark = true,
            lampInk = Color.White
        ) {
            Column(
                Modifier.fillMaxSize().padding(horizontal = 11.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth().height(27.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Liquidgram", color = PrimaryText, fontSize = 19.sp,
                        fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Icon(Icons.Default.Edit, "Новое сообщение", tint = PrimaryText)
                }
                Row(
                    Modifier.fillMaxWidth().height(37.dp)
                        .drawBackdrop(
                            backdrop = backdrop,
                            shape = { RoundedCornerShape(18.dp) },
                            effects = { vibrancy(); blur(13.dp.toPx()) },
                            highlight = { Highlight.Ambient.copy(width = 1.dp, blurRadius = 2.dp, alpha = 0.78f) },
                            onDrawSurface = { drawRect(Color.White.copy(alpha = 0.075f)) }
                        )
                        .padding(horizontal = 13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Search, null, tint = MutedText, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Box(Modifier.weight(1f)) {
                        if (search.isEmpty()) Text("Поиск", color = MutedText)
                        BasicTextField(
                            value = search, onValueChange = onSearch, singleLine = true,
                            textStyle = TextStyle(color = PrimaryText, fontSize = 16.sp),
                            cursorBrush = SolidColor(Accent),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Avatar(chat: ChatPreview, size: Dp) {
    Box(
        Modifier.size(size).clip(CircleShape)
            .background(Brush.verticalGradient(listOf(chat.color, chat.color.copy(alpha = .6f)))),
        contentAlignment = Alignment.Center
    ) {
        Text(chat.initials, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun ChatRow(chat: ChatPreview, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(start = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Avatar(chat, 56.dp)
        Spacer(Modifier.width(12.dp))
        Column {
            Column(Modifier.padding(top = 11.dp, bottom = 11.dp, end = 14.dp)) {
                Row {
                    Text(chat.name, color = PrimaryText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                        maxLines = 1, modifier = Modifier.weight(1f))
                    Text(chat.time, color = MutedText, fontSize = 12.sp)
                }
                Spacer(Modifier.height(5.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(chat.message, color = MutedText, fontSize = 14.sp, maxLines = 1,
                        modifier = Modifier.weight(1f))
                    if (chat.unread > 0) {
                        Box(
                            Modifier.defaultMinSize(minWidth = 22.dp, minHeight = 22.dp)
                                .clip(CircleShape).background(Accent).padding(horizontal = 6.dp),
                            contentAlignment = Alignment.Center
                        ) { Text("${chat.unread}", color = Background, fontSize = 12.sp) }
                    }
                }
            }
            HorizontalDivider(color = Color.White.copy(alpha = .07f))
        }
    }
}

private data class Msg(val text: String, val time: String, val mine: Boolean)

@Composable
private fun ConversationScreen(
    glassBackdrop: GlassBackdrop,
    backdrop: LayerBackdrop,
    chat: ChatPreview,
    onBack: () -> Unit
) {
    var message by remember { mutableStateOf("") }
    val messages = remember {
        mutableStateListOf<Msg>().apply {
            repeat(4) {
                add(Msg("Привет! Как тебе новое стекло?", "12:30", false))
                add(Msg("Выглядит отлично, прокрути сообщения под шапку", "12:31", true))
                add(Msg(chat.message, chat.time, false))
            }
        }
    }
    BackHandler(onBack = onBack)
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier.fillMaxSize()
                .drawBehind {
                    val step = 72.dp.toPx()
                    var y = 0f
                    var row = 0
                    while (y < size.height) {
                        var x = if (row % 2 == 0) 0f else step / 2
                        while (x < size.width) {
                            drawCircle(Accent.copy(alpha = .16f), 9.dp.toPx(), Offset(x, y))
                            drawCircle(Mint.copy(alpha = .14f), 4.dp.toPx(), Offset(x + step / 3, y + step / 3))
                            x += step
                        }
                        y += step / 2
                        row++
                    }
                }
                .layerBackdrop(backdrop)
                .glassBackdrop(glassBackdrop)
        ) {
            LazyColumn(
                Modifier.fillMaxSize().imePadding(),
                reverseLayout = true,
                contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 110.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(messages.asReversed()) { Bubble(it) }
            }
        }

        val headerLamp = rememberGlassLamp()
        GlassSurface(
            backdrop = glassBackdrop,
            material = GlassMaterial.liquid(true, finish = 0.3f).copy(
                hairline = 1f, farHairline = .7f, rimGlow = .26f, shadow = .42f
            ),
            modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth()
                .statusBarsPadding().padding(horizontal = 8.dp, vertical = 8.dp)
                .height(64.dp).glassLampFollowsFinger(headerLamp),
            cornerRadius = 28.dp,
            lamp = headerLamp,
            dark = true
        ) {
            Row(
                Modifier.fillMaxSize().padding(horizontal = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад", tint = PrimaryText)
                }
                Avatar(chat, 40.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(chat.name, color = PrimaryText, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Text(if (chat.online) "в сети" else "был(а) недавно", color = MutedText, fontSize = 12.sp)
                }
                IconButton(onClick = { }) { Icon(Icons.Default.MoreVert, "Ещё", tint = PrimaryText) }
            }
        }

        val composerLamp = rememberGlassLamp()
        GlassSurface(
            backdrop = glassBackdrop,
            material = GlassMaterial.liquid(true, finish = 0.48f).copy(
                hairline = .9f, farHairline = .6f, rimGlow = .18f, shadow = .38f
            ),
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .navigationBarsPadding().imePadding().padding(8.dp)
                .heightIn(min = 58.dp, max = 116.dp)
                .glassLampFollowsFinger(composerLamp),
            cornerRadius = 28.dp,
            lamp = composerLamp,
            dark = true
        ) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 58.dp, max = 116.dp).padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { }) { Icon(Icons.Default.AttachFile, "Вложение", tint = MutedText) }
                Box(Modifier.weight(1f).padding(vertical = 12.dp)) {
                    if (message.isEmpty()) Text("Сообщение", color = MutedText)
                    BasicTextField(
                        value = message, onValueChange = { message = it }, maxLines = 4,
                        textStyle = TextStyle(color = PrimaryText, fontSize = 16.sp),
                        cursorBrush = SolidColor(Accent),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                IconButton(onClick = {
                    if (message.isNotBlank()) {
                        messages.add(Msg(message.trim(), "сейчас", true))
                        message = ""
                    }
                }) {
                    Icon(if (message.isBlank()) Icons.Default.Mic else Icons.AutoMirrored.Filled.Send,
                        "Отправить", tint = Accent)
                }
            }
        }
    }
}

@Composable
private fun Bubble(msg: Msg) {
    Box(Modifier.fillMaxWidth(), contentAlignment = if (msg.mine) Alignment.CenterEnd else Alignment.CenterStart) {
        Column(
            Modifier.widthIn(max = 290.dp)
                .clip(RoundedCornerShape(18.dp, 18.dp, if (msg.mine) 4.dp else 18.dp, if (msg.mine) 18.dp else 4.dp))
                .background(if (msg.mine) Color(0xFF5B4FC4) else Color(0xFF1D2536))
                .padding(horizontal = 12.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(msg.text, color = PrimaryText, fontSize = 15.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(msg.time, color = Color.White.copy(alpha = .6f), fontSize = 11.sp)
                if (msg.mine) {
                    Spacer(Modifier.width(3.dp))
                    Icon(Icons.Default.DoneAll, null, tint = Mint, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}

@Composable
private fun GlassBottomBar(backdrop: GlassBackdrop, selected: Int, onSelect: (Int) -> Unit) {
    val lamp = rememberGlassLamp()
    var barPressed by remember { mutableStateOf(false) }
    val barScale by animateFloatAsState(
        targetValue = if (barPressed) 0.965f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f),
        label = "bottomBarPress"
    )
    val items = listOf(
        Triple("Чаты", Icons.Default.ChatBubble, 0),
        Triple("Контакты", Icons.Default.People, 1),
        Triple("Настройки", Icons.Default.Settings, 2),
        Triple("Профиль", Icons.Default.Person, 3)
    )

    GlassSurface(
        backdrop = backdrop,
        material = GlassMaterial.liquid(true, finish = 0.72f).copy(
            hairline = 1f,
            farHairline = 0.92f,
            hairlineWidth = 1.35.dp,
            hairlineFocus = 3.2f,
            rimGlow = 0.52f,
            shadow = 0.62f,
            tintAmount = 0.46f
        ),
        modifier = Modifier.fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .height(76.dp)
            .graphicsLayer {
                scaleX = barScale
                scaleY = barScale
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    barPressed = true
                    try {
                        waitForUpOrCancellation(pass = PointerEventPass.Initial)
                    } finally {
                        barPressed = false
                    }
                }
            }
            .glassLampFollowsFinger(lamp),
        cornerRadius = 38.dp,
        lamp = lamp,
        dark = true,
        lampInk = Color.White
    ) {
        Box(Modifier.fillMaxSize()) {
            Row(
                Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { index, item ->
                    val (label, icon, _) = item
                    val isSelected = selected == index
                    val interaction = remember { MutableInteractionSource() }
                    val isPressed by interaction.collectIsPressedAsState()
                    val scale by animateFloatAsState(
                        targetValue = if (isPressed) 0.90f else 1f,
                        animationSpec = spring(
                            dampingRatio = 0.58f,
                            stiffness = 520f
                        ),
                        label = "tabPressScale"
                    )
                    val selectedGlow by animateFloatAsState(
                        targetValue = if (isSelected) 1f else 0f,
                        animationSpec = spring(
                            dampingRatio = 0.82f,
                            stiffness = 360f
                        ),
                        label = "tabSelectedGlow"
                    )

                    Column(
                        Modifier.weight(1f)
                            .fillMaxHeight()
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            }
                            .clip(RoundedCornerShape(30.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.24f * selectedGlow + if (isPressed) 0.18f else 0f),
                                        Accent.copy(alpha = 0.22f * selectedGlow + if (isPressed) 0.10f else 0f),
                                        Color.White.copy(alpha = 0.035f * selectedGlow)
                                    )
                                )
                            )
                            .border(
                                width = (0.9f * selectedGlow + if (isPressed) 0.8f else 0f).dp,
                                brush = Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.58f * selectedGlow + if (isPressed) 0.35f else 0f),
                                        Color.White.copy(alpha = 0.08f * selectedGlow)
                                    )
                                ),
                                shape = RoundedCornerShape(30.dp)
                            )
                            .clickable(
                                interactionSource = interaction,
                                indication = null
                            ) { onSelect(index) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            icon,
                            contentDescription = label,
                            tint = if (isSelected || isPressed) Color.White else MutedText,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            label,
                            color = if (isSelected || isPressed) Color.White else MutedText,
                            fontSize = 9.sp,
                            maxLines = 1,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }

            // Тонкий верхний блик, как отражение света на стеклянной кромке.
            Box(
                Modifier.align(Alignment.TopCenter)
                    .padding(horizontal = 34.dp)
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.68f),
                                Color.White.copy(alpha = 0.24f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }
    }
}

@Composable
private fun Page(title: String, glassBackdrop: GlassBackdrop, backdrop: LayerBackdrop, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().layerBackdrop(backdrop).glassBackdrop(glassBackdrop).verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(title, color = PrimaryText, fontSize = 22.sp, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(8.dp))
        content()
        Spacer(Modifier.height(110.dp))
    }
}

@Composable
private fun Card(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().glassSurface(24.dp).padding(vertical = 6.dp), content = content)
}

@Composable
private fun Item(icon: ImageVector, color: Color, title: String, sub: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(color),
            contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(21.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = PrimaryText, fontSize = 15.sp)
            Text(sub, color = MutedText, fontSize = 12.sp)
        }
        Icon(Icons.Default.ChevronRight, null, tint = MutedText)
    }
}

@Composable
private fun ContactsPage(glassBackdrop: GlassBackdrop, backdrop: LayerBackdrop, onOpen: (ChatPreview) -> Unit) = Page("Контакты", glassBackdrop, backdrop) {
    Card {
        previewChats.filter { it.name in listOf("Александр", "Мама", "Кирилл", "Олег") }.forEach { c ->
            Row(
                Modifier.fillMaxWidth().clickable { onOpen(c) }.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Avatar(c, 44.dp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(c.name, color = PrimaryText, fontSize = 16.sp)
                    Text(if (c.online) "в сети" else "был(а) недавно", color = MutedText, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun SettingsPage(glassBackdrop: GlassBackdrop, backdrop: LayerBackdrop) {
    var open by remember { mutableStateOf<String?>(null) }
    var enabled by remember { mutableStateOf(setOf("Уведомления")) }
    Page("Настройки", glassBackdrop, backdrop) {
        Card {
            Item(Icons.Default.Notifications, Color(0xFFD65C68), "Уведомления", "Звуки и сообщения") { open = "Уведомления" }
            Item(Icons.Default.Lock, Color(0xFF7D8799), "Конфиденциальность", "Кто видит ваши данные") { open = "Конфиденциальность" }
            Item(Icons.Default.DataUsage, Color(0xFF4FAE72), "Данные и память", "Автозагрузка медиа") { open = "Данные и память" }
            Item(Icons.Default.Palette, Color(0xFF4A8FD0), "Оформление", "Тема и стекло") { open = "Оформление" }
        }
    }
    open?.let { name ->
        AlertDialog(
            onDismissRequest = { open = null },
            title = { Text(name) },
            text = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Включено (демо)", Modifier.weight(1f))
                    Switch(
                        checked = name in enabled,
                        onCheckedChange = { enabled = if (it) enabled + name else enabled - name }
                    )
                }
            },
            confirmButton = { TextButton(onClick = { open = null }) { Text("Готово") } }
        )
    }
}

@Composable
private fun ProfilePage(glassBackdrop: GlassBackdrop, backdrop: LayerBackdrop) = Page("Профиль", glassBackdrop, backdrop) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Avatar(ChatPreview("Вы", "", "", "В", Accent), 96.dp)
        Spacer(Modifier.height(8.dp))
        Text("Ваше имя", color = PrimaryText, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Text("в сети", color = MutedText, fontSize = 13.sp)
    }
    Card {
        Item(Icons.Default.Phone, Color(0xFF4FAE72), "+7 000 000-00-00", "Телефон") { }
        Item(Icons.Default.AlternateEmail, Color(0xFF4A8FD0), "username", "Имя пользователя") { }
        Item(Icons.Default.Info, Color(0xFFC08A45), "Пара слов о себе", "О себе") { }
    }
}
private fun Modifier.glassSurface(radius: Dp): Modifier = liquidGlassPanel(radius)

// Используем тот же полноценный Glass.Regular, что и в Custom Diary.
// Glass.Clear был слишком прозрачным и визуально выглядел плоской заливкой.
private fun Modifier.liquidGlassPanel(radius: Dp = 24.dp): Modifier {
    val shape = RoundedCornerShape(radius)
    return this
        .shadow(
            elevation = 14.dp,
            shape = shape,
            clip = false,
            spotColor = Color.Black.copy(alpha = 0.55f),
            ambientColor = Color.Black.copy(alpha = 0.32f)
        )
        .glassEffect(Glass.Regular, shape)
        .border(
            width = 0.9.dp,
            brush = Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = .52f),
                    Accent.copy(alpha = .25f),
                    Color.White.copy(alpha = .12f)
                )
            ),
            shape = shape
        )
}
