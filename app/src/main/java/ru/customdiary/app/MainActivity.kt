package ru.customdiary.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import com.wexpa.liquidglass.Glass
import com.wexpa.liquidglass.LiquidGlassTheme
import com.wexpa.liquidglass.glassEffect
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF080B13)
private val PrimaryText = Color(0xFFF4F5FC)
private val MutedText = Color(0xFF929CB2)
private val Accent = Color(0xFF9B8CFF)
private val GlassFill = Color(0x22FFFFFF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
    ChatPreview("Друзья", "Стикер", "Вчера", "Д", Color(0xFFB18B58), 1)
)

@Composable
private fun LiquidgramApp() {
    var selectedTab by remember { mutableStateOf(0) }
    var search by remember { mutableStateOf("") }
    var selectedChat by remember { mutableStateOf<ChatPreview?>(null) }

    LiquidGlassTheme(dark = true, background = Background, renderScale = 0.65f) {
    MaterialTheme(colorScheme = darkColorScheme(
        background = Background,
        surface = Color(0xFF171C2A),
        primary = Accent,
        onBackground = PrimaryText,
        onSurface = PrimaryText
    )) {
        Box(Modifier.fillMaxSize().background(Background)) {
            Box(Modifier.align(Alignment.TopEnd).offset(80.dp, (-100).dp).size(280.dp)
                .background(Brush.radialGradient(listOf(Accent.copy(alpha = .28f), Color.Transparent)), CircleShape)
                .blur(35.dp))
            Box(Modifier.align(Alignment.BottomStart).offset((-100).dp, 100.dp).size(300.dp)
                .background(Brush.radialGradient(listOf(Color(0xFF397C9C).copy(alpha = .22f), Color.Transparent)), CircleShape)
                .blur(40.dp))

            if (selectedChat != null) {
                ConversationScreen(chat = selectedChat!!, onBack = { selectedChat = null })
            } else {
                Scaffold(
                    containerColor = Color.Transparent,
                    bottomBar = {
                        GlassBottomBar(selected = selectedTab, onSelect = { selectedTab = it })
                    },
                    floatingActionButton = {
                        if (selectedTab == 0) {
                            FloatingActionButton(
                                onClick = { },
                                containerColor = Accent,
                                contentColor = Background,
                                shape = RoundedCornerShape(20.dp)
                            ) { Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Новое сообщение") }
                        }
                    }
                ) { padding ->
                    Column(Modifier.fillMaxSize().padding(padding)) {
                        when (selectedTab) {
                            0 -> ChatsScreen(search, { search = it }, { selectedChat = it })
                            1 -> SimplePage("Контакты", "Контакты Telegram появятся после подключения аккаунта.", Icons.Default.People)
                            2 -> SimplePage("Настройки", "Темы, оформление и параметры Liquidgram.", Icons.Default.Settings)
                            else -> SimplePage("Профиль", "Ваш аккаунт Telegram и информация профиля.", Icons.Default.Person)
                        }
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun ChatsScreen(search: String, onSearch: (String) -> Unit, onOpenChat: (ChatPreview) -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("LIQUIDGRAM", color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                Text("Сообщения", color = PrimaryText, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            Box(Modifier.size(46.dp).glassSurface(16.dp), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Edit, contentDescription = "Новое сообщение", tint = Accent)
            }
        }
        Spacer(Modifier.height(18.dp))
        OutlinedTextField(
            value = search,
            onValueChange = onSearch,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Поиск", color = MutedText) },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = MutedText) },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Accent.copy(alpha = .7f),
                unfocusedBorderColor = Color.White.copy(alpha = .10f),
                focusedContainerColor = GlassFill,
                unfocusedContainerColor = GlassFill,
                focusedTextColor = PrimaryText,
                unfocusedTextColor = PrimaryText
            )
        )
        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Все чаты", color = PrimaryText, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
            Spacer(Modifier.width(8.dp))
            Text("5", color = MutedText, fontSize = 12.sp)
            Spacer(Modifier.weight(1f))
            Icon(Icons.Default.Tune, contentDescription = "Фильтры", tint = MutedText, modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.height(10.dp))
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(0.dp),
            contentPadding = PaddingValues(bottom = 82.dp)
        ) {
            items(previewChats.filter { it.name.contains(search, ignoreCase = true) || it.message.contains(search, ignoreCase = true) }) { chat ->
                ChatRow(chat = chat, onClick = { onOpenChat(chat) })
            }
        }
    }
}

@Composable
private fun ChatRow(chat: ChatPreview, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box {
            Box(Modifier.size(50.dp).clip(CircleShape).background(
                Brush.linearGradient(listOf(chat.color, chat.color.copy(alpha = .48f)))
            ), contentAlignment = Alignment.Center) {
                Text(chat.initials, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            }
            if (chat.online) {
                Box(Modifier.align(Alignment.BottomEnd).size(13.dp).clip(CircleShape)
                    .background(Color(0xFF70D7A0)).border(2.dp, Color(0xFF171C2A), CircleShape))
            }
        }
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(chat.name, color = PrimaryText, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Text(chat.message, color = MutedText, fontSize = 12.sp, maxLines = 1)
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(chat.time, color = MutedText, fontSize = 10.sp)
            if (chat.unread > 0) {
                Box(Modifier.defaultMinSize(minWidth = 20.dp, minHeight = 20.dp).clip(CircleShape)
                    .background(Accent).padding(horizontal = 5.dp), contentAlignment = Alignment.Center) {
                    Text(chat.unread.toString(), color = Background, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ConversationScreen(chat: ChatPreview, onBack: () -> Unit) {
    var message by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(Modifier.fillMaxWidth().glassSurface(20.dp).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Назад", tint = PrimaryText) }
            Box(Modifier.size(40.dp).clip(CircleShape).background(chat.color), contentAlignment = Alignment.Center) {
                Text(chat.initials, color = Color.White, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(chat.name, color = PrimaryText, fontWeight = FontWeight.SemiBold)
                Text(if (chat.online) "в сети" else "был(а) недавно", color = MutedText, fontSize = 11.sp)
            }
            IconButton(onClick = { }) { Icon(Icons.Default.Call, "Позвонить", tint = Accent) }
            IconButton(onClick = { }) { Icon(Icons.Default.MoreVert, "Ещё", tint = PrimaryText) }
        }
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Forum, null, tint = Accent, modifier = Modifier.size(38.dp))
                Text("Чат Liquidgram", color = PrimaryText, fontWeight = FontWeight.Bold)
                Text("Пока это макет интерфейса. Реальные сообщения\nподключим вместе с Telegram-клиентом.", color = MutedText, fontSize = 12.sp)
            }
        }
        Row(Modifier.fillMaxWidth().glassSurface(22.dp).padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { }) { Icon(Icons.Default.Add, "Вложение", tint = MutedText) }
            TextField(
                value = message,
                onValueChange = { message = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Сообщение", color = MutedText) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedTextColor = PrimaryText,
                    unfocusedTextColor = PrimaryText,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                maxLines = 4
            )
            IconButton(onClick = { }) { Icon(Icons.AutoMirrored.Filled.Send, "Отправить", tint = Accent) }
        }
    }
}

@Composable
private fun GlassBottomBar(selected: Int, onSelect: (Int) -> Unit) {
    val items = listOf(
        Triple("Чаты", Icons.Default.ChatBubble, 0),
        Triple("Контакты", Icons.Default.People, 1),
        Triple("Настройки", Icons.Default.Settings, 2),
        Triple("Профиль", Icons.Default.Person, 3)
    )
    val animatedSelection by animateFloatAsState(
        targetValue = selected.toFloat(),
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 360f),
        label = "liquidgram-tab-lens"
    )

    // Same lightweight glass shelf used by Custom Diary: layered gradient + bright rim.
    // The refractive shader is deliberately not applied to this moving navigation shelf.
    Row(
        modifier = Modifier.fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .glassPanel(32.dp)
            .padding(5.dp)
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth().height(48.dp)) {
            val itemWidth = maxWidth / items.size
            Box(
                Modifier.offset(x = itemWidth * animatedSelection)
                    .width(itemWidth)
                    .fillMaxHeight()
                    .padding(horizontal = 1.dp, vertical = 1.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color.White.copy(alpha = .17f),
                                Accent.copy(alpha = .13f),
                                Color.White.copy(alpha = .045f)
                            )
                        )
                    )
                    .border(
                        0.8.dp,
                        Brush.linearGradient(
                            listOf(Color.White.copy(alpha = .30f), Accent.copy(alpha = .18f), Color.Transparent)
                        ),
                        RoundedCornerShape(26.dp)
                    )
            )
            Row(Modifier.fillMaxSize()) {
                items.forEach { (label, icon, index) ->
                    val active = selected == index
                    val interactionSource = remember { MutableInteractionSource() }
                    val pressed by interactionSource.collectIsPressedAsState()
                    val pressScale by animateFloatAsState(
                        targetValue = if (pressed) 0.94f else 1f,
                        animationSpec = spring(dampingRatio = 0.48f, stiffness = 520f),
                        label = "liquidgram-tab-press-$index"
                    )
                    Column(
                        modifier = Modifier.weight(1f)
                            .fillMaxHeight()
                            .graphicsLayer {
                                scaleX = pressScale
                                scaleY = pressScale
                            }
                            .clip(RoundedCornerShape(26.dp))
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null
                            ) { onSelect(index) }
                            .padding(vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            icon,
                            contentDescription = label,
                            tint = if (active) Accent else MutedText,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            label,
                            color = if (active) Accent else MutedText,
                            fontSize = 9.sp,
                            lineHeight = 11.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SimplePage(title: String, description: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Column(Modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Spacer(Modifier.height(10.dp))
        Text("LIQUIDGRAM", color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
        Text(title, color = PrimaryText, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Column(Modifier.fillMaxWidth().glassSurface(24.dp).padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = Accent, modifier = Modifier.size(38.dp))
            Spacer(Modifier.height(12.dp))
            Text(description, color = MutedText, fontSize = 13.sp)
        }
    }
}

private fun Modifier.glassPanel(radius: androidx.compose.ui.unit.Dp): Modifier {
    val shape = RoundedCornerShape(radius)
    return this.clip(shape)
        .background(
            Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = .105f),
                    Color(0xFF879BCB).copy(alpha = .075f),
                    Color(0xFF45577F).copy(alpha = .12f)
                )
            )
        )
        .border(
            width = 0.8.dp,
            brush = Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = .34f),
                    Color.White.copy(alpha = .07f),
                    Accent.copy(alpha = .20f)
                )
            ),
            shape = shape
        )
}

private fun Modifier.glassSurface(radius: Dp): Modifier = glassPanel(radius)

private fun Modifier.liquidGlassPanel(radius: Dp = 24.dp): Modifier {
    val shape = RoundedCornerShape(radius)
    return this.glassEffect(Glass.Regular, shape).border(
        width = 0.9.dp,
        brush = Brush.linearGradient(listOf(Color.White.copy(alpha = .52f), Accent.copy(alpha = .25f), Color.White.copy(alpha = .12f))),
        shape = shape
    )
}
