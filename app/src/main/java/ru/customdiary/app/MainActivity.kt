package ru.customdiary.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import com.wexpa.liquidglass.Glass
import com.wexpa.liquidglass.GlassTabBar
import com.wexpa.liquidglass.GlassTabBarStyle
import com.wexpa.liquidglass.LiquidGlassTheme
import com.wexpa.liquidglass.glassEffect
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Bg = Color(0xFF080B14)
private val Surface = Color(0xFF20283A).copy(alpha = 0.62f)
private val Surface2 = Color(0xFF303B52).copy(alpha = 0.72f)
private val AccentState = mutableStateOf(Color(0xFFAA9BFF))
private val Accent: Color get() = AccentState.value
private val GlassEnabledState = mutableStateOf(true)

private fun accentFor(name: String): Color = when (name) {
    "blue" -> Color(0xFF70B7FF)
    "mint" -> Color(0xFF72E0C0)
    "pink" -> Color(0xFFFF8FC7)
    "orange" -> Color(0xFFFFB36B)
    else -> Color(0xFFAA9BFF)
}
private val Mint = Color(0xFF72E0C0)
private val TextMain = Color(0xFFF5F5FC)
private val TextMuted = Color(0xFF9BA4B8)
private val Orange = Color(0xFFFFBD78)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CustomDiaryApp() }
    }
}

private enum class Tab(val title: String, val icon: ImageVector) {
    HOME("Главная", Icons.Default.Home),
    GRADES("Оценки", Icons.Default.Grade),
    SCHEDULE("Расписание", Icons.Default.CalendarMonth),
    HOMEWORK("ДЗ", Icons.Default.MenuBook),
    ATTENDANCE("Посещаемость", Icons.Default.FactCheck)
}
private data class Lesson(val time: String, val subject: String, val room: String, val teacher: String)
private data class Grade(val subject: String, val mark: String, val detail: String, val tint: Color)
private data class Task(val subject: String, val text: String, val due: String)

private val lessons = listOf(
    Lesson("08:30", "Алгебра", "Каб. 214", "Ирина Викторовна"),
    Lesson("09:25", "География", "Каб. 308", "Андрей Сергеевич"),
    Lesson("10:30", "Английский язык", "Каб. 116", "Елена Павловна"),
    Lesson("11:25", "Физика", "Каб. 207", "Ольга Николаевна"),
    Lesson("12:20", "Физкультура", "Спортзал", "Дмитрий Олегович")
)
private val grades = listOf(
    Grade("Математика", "5", "Контрольная работа · сегодня", Mint),
    Grade("География", "5", "Практическая работа · вчера", Mint),
    Grade("Русский язык", "4", "Диктант · 14 декабря", Accent),
    Grade("История", "5", "Ответ на уроке · 12 декабря", Mint),
    Grade("Физика", "4", "Самостоятельная · 11 декабря", Accent),
    Grade("Английский язык", "5", "Устный ответ · 10 декабря", Mint)
)
private val tasks = listOf(
    Task("География", "§ 24: прочитать параграф, ответить на вопросы", "Завтра"),
    Task("Алгебра", "№ 418, 420 — решить в тетради", "Завтра"),
    Task("История", "Подготовить краткий рассказ по теме", "Пятница")
)

@Composable
private fun CustomDiaryApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("custom_diary_settings", android.content.Context.MODE_PRIVATE) }
    var selected by remember { mutableStateOf(Tab.HOME) }
    var showSettings by remember { mutableStateOf(false) }
    var showQuarterGrades by remember { mutableStateOf(false) }
    var glassEnabled by remember { mutableStateOf(prefs.getBoolean("glass_enabled", true)) }
    var accentName by remember { mutableStateOf(prefs.getString("accent_name", "violet") ?: "violet") }

    SideEffect {
        GlassEnabledState.value = glassEnabled
        AccentState.value = accentFor(accentName)
    }
    LaunchedEffect(glassEnabled, accentName) {
        prefs.edit().putBoolean("glass_enabled", glassEnabled).putString("accent_name", accentName).apply()
    }

    LiquidGlassTheme(dark = true, background = Bg, renderScale = 1f) {
        MaterialTheme(colorScheme = darkColorScheme(
            primary = Accent, secondary = Mint, background = Bg, surface = Surface,
            onBackground = TextMain, onSurface = TextMain
        )) {
            Box(
                Modifier.fillMaxSize().background(
                    Brush.linearGradient(listOf(Color(0xFF111B32), Color(0xFF080B14), Color(0xFF171329)))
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
                Scaffold(
                    containerColor = Color.Transparent,
                    bottomBar = {
                        if (glassEnabled) {
                            GlassTabBar(
                                itemCount = Tab.values().size,
                                selectedIndex = Tab.values().indexOf(selected),
                                onSelected = { index -> selected = Tab.values()[index] },
                                // Keep the glass lens optical after release. The resting selector uses
                                // the same clear material as the held lens instead of the library's
                                // intentionally flat inset. Fixed geometry prevents press-time wobble.
                                style = GlassTabBarStyle.V3(dark = true).let { base ->
                                    base.copy(
                                        bar = base.bar.copy(
                                            backdropBlur = 2.dp,
                                            refractionDepth = 8.dp,
                                            dispersion = 0.014f,
                                            bevel = 1.4.dp,
                                            specular = 0.20f,
                                            specularPower = 3.2f,
                                            edgeLight = 6.0f,
                                            mirror = 0.06f,
                                            tint = Color(0xFF182238).copy(alpha = 0.28f)
                                        ),
                                        pill = base.lens.copy(
                                            heldLens = 1f,
                                            rawShare = 0.07f,
                                            rawBlur = 12.dp,
                                            specular = 0.22f,
                                            bevel = 1.3.dp
                                        ),
                                        lens = base.lens.copy(
                                            rawShare = 0.09f,
                                            rawBlur = 12.dp,
                                            specular = 0.34f
                                        ),
                                        shape = RoundedCornerShape(percent = 50),
                                        height = 66.dp,
                                        heldScale = 1f,
                                        heldLift = 0f,
                                        touchLift = false,
                                        selectedScale = 1f,
                                        lensOverflow = 3.dp,
                                        lensExtraWidth = 18.dp,
                                        itemsFollowBarPress = false
                                    )
                                },
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                                motionEnabled = true
                            ) { index, isSelected ->
                                val tab = Tab.values()[index]
                                Column(
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        tab.icon, contentDescription = tab.title,
                                        tint = if (isSelected) Accent else TextMuted,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        tab.title,
                                        color = if (isSelected) Accent else TextMuted,
                                        fontSize = 9.sp,
                                        lineHeight = 11.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        } else {
                            NavigationBar(
                                containerColor = Color(0xFF151C2B),
                                contentColor = TextMain
                            ) {
                                Tab.values().forEach { tab ->
                                    NavigationBarItem(
                                        selected = selected == tab,
                                        onClick = { selected = tab },
                                        icon = { Icon(tab.icon, contentDescription = tab.title) },
                                        label = { Text(tab.title, maxLines = 1, fontSize = 10.sp) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = Accent,
                                            selectedTextColor = Accent,
                                            indicatorColor = Accent.copy(alpha = .16f),
                                            unselectedIconColor = TextMuted,
                                            unselectedTextColor = TextMuted
                                        )
                                    )
                                }
                            }
                        }
                    }
                ) { padding ->
                    Box(Modifier.fillMaxSize().padding(padding)) {
                        when {
                            showSettings -> SettingsScreen(
                                glassEnabled = glassEnabled,
                                onGlassEnabledChange = { glassEnabled = it },
                                accentName = accentName,
                                onAccentChange = { accentName = it },
                                onBack = { showSettings = false }
                            )
                            showQuarterGrades -> QuarterGradesScreen(onBack = { showQuarterGrades = false })
                            else -> Crossfade(
                                targetState = selected,
                                animationSpec = tween(durationMillis = 160),
                                label = "diary-page-transition"
                            ) { tab ->
                                when (tab) {
                                    Tab.HOME -> HomeScreen(
                                        onOpenGrades = { selected = Tab.GRADES },
                                        onOpenSettings = { showSettings = true }
                                    )
                                    Tab.GRADES -> GradesScreen(onOpenQuarterGrades = { showQuarterGrades = true })
                                    Tab.SCHEDULE -> ScheduleScreen()
                                    Tab.HOMEWORK -> HomeworkScreen()
                                    Tab.ATTENDANCE -> AttendanceScreen()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
/* Lightweight glass treatment for repeated rows: gradient + fine rim, no per-row shader. */
/* Lightweight surface for repeated rows. Keep GPU refraction for key surfaces only,
   so scrolling stays smooth instead of running a full scene shader on every list item. */
private fun Modifier.glassPanel(radius: Dp = 20.dp): Modifier {
    val shape = RoundedCornerShape(radius)
    val enabled = GlassEnabledState.value
    return this.clip(shape)
        .background(
            if (enabled) Brush.linearGradient(
                listOf(Color.White.copy(alpha = .105f), Color(0xFF879BCB).copy(alpha = .075f), Color(0xFF45577F).copy(alpha = .12f))
            ) else Brush.linearGradient(listOf(Surface, Surface))
        )
        .border(
            width = 0.8.dp,
            brush = Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = if (enabled) .34f else .12f),
                    Color.White.copy(alpha = .07f),
                    Accent.copy(alpha = if (enabled) .20f else .08f)
                )
            ),
            shape = shape
        )
}

/* Actual refractive material: used sparingly on the main summary surface. */
private fun Modifier.liquidGlassPanel(radius: Dp = 24.dp): Modifier {
    val shape = RoundedCornerShape(radius)
    return if (GlassEnabledState.value) {
        this.glassEffect(Glass.Regular, shape).border(
            width = 0.9.dp,
            brush = Brush.linearGradient(listOf(Color.White.copy(alpha = .52f), Accent.copy(alpha = .25f), Color.White.copy(alpha = .12f))),
            shape = shape
        )
    } else {
        this.clip(shape).background(Surface).border(0.9.dp, Color.White.copy(alpha = .10f), shape)
    }
}

@Composable
private fun Page(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = content
    )
}

@Composable
private fun HomeScreen(onOpenGrades: () -> Unit, onOpenSettings: () -> Unit) {
    val context = LocalContext.current
    val date = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale("ru")))
    Page {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("CUSTOM DIARY", color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text("Привет! 👋", color = TextMain, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text(date.replaceFirstChar { it.uppercase() }, color = TextMuted, fontSize = 13.sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                Box(
                    Modifier.size(44.dp).glassPanel(22.dp).clickable { onOpenSettings() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Settings, "Настройки", tint = Accent, modifier = Modifier.size(22.dp))
                }
                Box(
                    Modifier.size(44.dp).glassPanel(22.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, null, tint = Accent, modifier = Modifier.size(24.dp))
                }
            }
        }
        Card(
            modifier = Modifier.liquidGlassPanel(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = .035f)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(Modifier.padding(19.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("ТВОЯ УСПЕВАЕМОСТЬ", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Icon(Icons.Default.TrendingUp, null, tint = Mint)
                }
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("4.7", color = TextMain, fontSize = 42.sp, fontWeight = FontWeight.Bold)
                    Text("средний балл", color = TextMuted, fontSize = 13.sp, modifier = Modifier.padding(bottom = 8.dp))
                }
                LinearProgressIndicator(
                    progress = { 0.94f },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                    color = Mint, trackColor = Color.White.copy(alpha = .12f)
                )
                Text("Пока нет подключения к порталу", color = Orange, fontSize = 11.sp)
                Text("Все оценки", color = Accent, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable { onOpenGrades() })
            }
        }
        SectionTitle("Сегодня по расписанию", "5 уроков")
        lessons.take(3).forEachIndexed { index, lesson -> LessonCard(lesson, index == 0) }
        SectionTitle("Домашние задания", "3 задания")
        tasks.take(2).forEach { TaskCard(it) }
        Button(
            onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://one.pskovedu.ru"))) },
            modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Bg)
        ) {
            Icon(Icons.Default.OpenInBrowser, null)
            Spacer(Modifier.width(8.dp))
            Text("Открыть официальный дневник", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun GradesScreen(onOpenQuarterGrades: () -> Unit) {
    Page {
        PageHeading("Оценки", "Твои результаты по предметам")
        Card(
            modifier = Modifier.glassPanel(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            shape = RoundedCornerShape(22.dp)
        ) {
            Row(Modifier.fillMaxWidth().padding(18.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Средний балл", color = TextMuted, fontSize = 13.sp)
                    Text("4.7", color = TextMain, fontSize = 36.sp, fontWeight = FontWeight.Bold)
                }
                Box(Modifier.size(58.dp).clip(CircleShape).background(Mint.copy(alpha = .16f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Star, null, tint = Mint, modifier = Modifier.size(30.dp))
                }
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth().clickable { onOpenQuarterGrades() }.glassPanel(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            shape = RoundedCornerShape(20.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(Accent.copy(alpha = .16f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Calculate, null, tint = Accent)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Расчёт четвертной оценки", color = TextMain, fontWeight = FontWeight.SemiBold)
                    Text("Добавляй оценки и проверяй средний балл", color = TextMuted, fontSize = 11.sp)
                }
                Icon(Icons.Default.ChevronRight, null, tint = TextMuted)
            }
        }
        grades.forEach { grade ->
            Row(Modifier.fillMaxWidth().glassPanel(18.dp).padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(grade.subject, color = TextMain, fontWeight = FontWeight.SemiBold)
                    Text(grade.detail, color = TextMuted, fontSize = 12.sp)
                }
                Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(grade.tint.copy(alpha = .17f)), contentAlignment = Alignment.Center) {
                    Text(grade.mark, color = grade.tint, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                }
            }
        }
        DemoNotice()
    }
}

@Composable
private fun ScheduleScreen() {
    Page {
        PageHeading("Расписание", "Учебная неделя")
        lessons.forEachIndexed { index, lesson -> LessonCard(lesson, index == 0) }
        DemoNotice()
    }
}

@Composable
private fun HomeworkScreen() {
    Page {
        PageHeading("Домашние задания", "Не забудь выполнить")
        tasks.forEach { TaskCard(it, showCheck = true) }
        DemoNotice()
    }
}

@Composable
private fun AttendanceScreen() {
    Page {
        PageHeading("Посещаемость", "Статистика за период")
        Card(
            modifier = Modifier.glassPanel(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            shape = RoundedCornerShape(22.dp)
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Посещаемость", color = TextMuted, fontSize = 13.sp)
                Text("96%", color = Mint, fontSize = 40.sp, fontWeight = FontWeight.Bold)
                LinearProgressIndicator(progress = { .96f }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape), color = Mint, trackColor = Color.White.copy(alpha = .12f))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Stat("Посещено", "48", Mint)
                    Stat("Пропуски", "2", Orange)
                    Stat("Опоздания", "1", Accent)
                }
            }
        }
        Text("Последние отметки", color = TextMain, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        listOf("Сегодня · Все уроки посещены" to Mint, "Вчера · Все уроки посещены" to Mint, "12 декабря · Уважительная причина" to Orange).forEach { (label, tint) ->
            Row(Modifier.fillMaxWidth().glassPanel(16.dp).padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(9.dp).clip(CircleShape).background(tint))
                Spacer(Modifier.width(12.dp))
                Text(label, color = TextMain, fontSize = 13.sp)
            }
        }
        DemoNotice()
    }
}

@Composable
private fun Stat(label: String, value: String, tint: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(value, color = tint, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(label, color = TextMuted, fontSize = 11.sp)
    }
}

@Composable
private fun LessonCard(lesson: Lesson, next: Boolean) {
    Row(Modifier.fillMaxWidth().glassPanel(18.dp).padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.width(58.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(lesson.time, color = if (next) Accent else TextMain, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("45 мин", color = TextMuted, fontSize = 10.sp)
        }
        Box(Modifier.width(3.dp).height(42.dp).clip(CircleShape).background(if (next) Accent else Color.White.copy(alpha = .16f)))
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(lesson.subject, color = TextMain, fontWeight = FontWeight.SemiBold)
            Text("${lesson.room} · ${lesson.teacher}", color = TextMuted, fontSize = 11.sp)
        }
        if (next) Text("Далее", color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun TaskCard(task: Task, showCheck: Boolean = false) {
    var done by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().glassPanel(18.dp).padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
        if (showCheck) {
            Checkbox(checked = done, onCheckedChange = { done = it }, colors = CheckboxDefaults.colors(checkedColor = Mint, uncheckedColor = TextMuted))
            Spacer(Modifier.width(5.dp))
        } else {
            Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(Accent.copy(alpha = .17f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.MenuBook, null, tint = Accent)
            }
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(task.subject, color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(task.text, color = if (done) TextMuted else TextMain, fontSize = 13.sp)
            Text("Срок: ${task.due}", color = TextMuted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun PageHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(title, color = TextMain, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = TextMuted, fontSize = 13.sp)
    }
}

@Composable
private fun SectionTitle(title: String, trailing: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = TextMain, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(trailing, color = TextMuted, fontSize = 11.sp)
    }
}

@Composable
private fun DemoNotice() {
    Row(Modifier.fillMaxWidth().glassPanel(14.dp).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Info, null, tint = Orange, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(9.dp))
        Text("Данные появятся после подключения к официальному порталу.", color = Orange, fontSize = 11.sp)
    }
}


@Composable
private fun SettingsScreen(
    glassEnabled: Boolean,
    onGlassEnabledChange: (Boolean) -> Unit,
    accentName: String,
    onAccentChange: (String) -> Unit,
    onBack: () -> Unit
) {
    Page {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Назад", tint = TextMain) }
            PageHeading("Настройки", "Внешний вид и поведение приложения")
        }
        Column(Modifier.fillMaxWidth().glassPanel(20.dp).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Жидкое стекло", color = TextMain, fontWeight = FontWeight.SemiBold)
                    Text("Прозрачные панели, блики и преломление", color = TextMuted, fontSize = 11.sp)
                }
                Switch(checked = glassEnabled, onCheckedChange = onGlassEnabledChange)
            }
            Text(
                if (glassEnabled) "Включён стеклянный интерфейс" else "Обычный интерфейс без жидкого стекла",
                color = if (glassEnabled) Mint else TextMuted,
                fontSize = 12.sp
            )
        }
        Column(Modifier.fillMaxWidth().glassPanel(20.dp).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Цвет акцента", color = TextMain, fontWeight = FontWeight.SemiBold)
            Text("Цвет выделения вкладок, кнопок и важных элементов", color = TextMuted, fontSize = 11.sp)
            val choices = listOf(
                "violet" to ("Фиолетовый" to Color(0xFFAA9BFF)),
                "blue" to ("Синий" to Color(0xFF70B7FF)),
                "mint" to ("Мятный" to Color(0xFF72E0C0)),
                "pink" to ("Розовый" to Color(0xFFFF8FC7)),
                "orange" to ("Оранжевый" to Color(0xFFFFB36B))
            )
            choices.forEach { (key, pair) ->
                val (label, color) = pair
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                        .background(if (accentName == key) color.copy(alpha = .13f) else Color.Transparent)
                        .clickable { onAccentChange(key) }.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(22.dp).clip(CircleShape).background(color))
                    Spacer(Modifier.width(12.dp))
                    Text(label, color = TextMain, modifier = Modifier.weight(1f))
                    if (accentName == key) Icon(Icons.Default.Check, null, tint = color)
                }
            }
        }
        Column(Modifier.fillMaxWidth().glassPanel(18.dp).padding(15.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("О приложении", color = TextMain, fontWeight = FontWeight.SemiBold)
            Text("Custom Diary · тестовая версия", color = TextMuted, fontSize = 12.sp)
            Text("Оценки, расписание и задания пока демонстрационные — синхронизация с порталом ещё не подключена.", color = Orange, fontSize = 11.sp)
        }
    }
}

@Composable
private fun QuarterGradesScreen(onBack: () -> Unit) {
    val subjects = listOf("Алгебра", "Геометрия", "Русский язык", "Литература", "География", "История", "Английский язык", "Физика", "Биология")
    val sampleMarks = mapOf(
        "Алгебра" to listOf(5, 4, 5, 4, 5, 5),
        "Геометрия" to listOf(4, 5, 4, 4),
        "Русский язык" to listOf(4, 5, 4, 5, 4),
        "Литература" to listOf(5, 5, 4, 5),
        "География" to listOf(5, 4, 5, 5),
        "История" to listOf(5, 4, 5),
        "Английский язык" to listOf(4, 5, 5, 4, 5),
        "Физика" to listOf(4, 4, 5, 3),
        "Биология" to listOf(5, 4, 5, 5)
    )
    var term by remember { mutableStateOf("Четверть") }
    var selectedSubject by remember { mutableStateOf(subjects.first()) }
    var markMenu by remember { mutableStateOf(false) }
    var calculated by remember { mutableStateOf(false) }
    val additionsBySubject = remember { mutableStateMapOf<String, androidx.compose.runtime.snapshots.SnapshotStateList<Int>>() }
    val added = additionsBySubject.getOrPut(selectedSubject) { mutableStateListOf() }
    val baseMarks = sampleMarks[selectedSubject].orEmpty()
    val allMarks = baseMarks + added
    val average = if (allMarks.isEmpty()) 0.0 else allMarks.average()
    val predicted = when {
        allMarks.isEmpty() -> "—"
        average >= 4.5 -> "5"
        average >= 3.5 -> "4"
        average >= 2.5 -> "3"
        else -> "2"
    }

    Page {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Назад", tint = TextMain) }
            PageHeading("Расчёт оценки", "Проверь, что может выйти за период")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Четверть", "Триместр").forEach { option ->
                FilterChip(
                    selected = term == option,
                    onClick = { term = option; calculated = false },
                    label = { Text(option) }
                )
            }
        }
        Text("Выбери предмет", color = TextMain, fontWeight = FontWeight.SemiBold)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            subjects.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { subject ->
                        val marks = sampleMarks[subject].orEmpty()
                        val avg = if (marks.isEmpty()) 0.0 else marks.average()
                        Card(
                            modifier = Modifier.weight(1f).clickable {
                                selectedSubject = subject
                                calculated = false
                            }.border(
                                1.dp,
                                if (selectedSubject == subject) Accent.copy(alpha = .75f) else Color.White.copy(alpha = .08f),
                                RoundedCornerShape(15.dp)
                            ),
                            colors = CardDefaults.cardColors(containerColor = if (selectedSubject == subject) Accent.copy(alpha = .12f) else Surface),
                            shape = RoundedCornerShape(15.dp)
                        ) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(subject, color = TextMain, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 2)
                                Text("Средний: %.2f".format(Locale.US, avg), color = TextMuted, fontSize = 10.sp)
                            }
                        }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        Column(Modifier.fillMaxWidth().glassPanel(20.dp).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("$selectedSubject · $term", color = TextMain, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text("Оценки за период", color = TextMuted, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
                baseMarks.forEach { mark ->
                    Box(Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(Color.White.copy(alpha = .10f)), contentAlignment = Alignment.Center) {
                        Text(mark.toString(), color = TextMain, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Text("Добавленные тобой оценки", color = TextMuted, fontSize = 12.sp)
            if (added.isEmpty()) {
                Text("Пока ничего не добавлено", color = TextMuted, fontSize = 11.sp)
            } else {
                added.forEachIndexed { index, mark ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Оценка $mark", color = TextMain, modifier = Modifier.weight(1f))
                        IconButton(onClick = { added.removeAt(index); calculated = false }) {
                            Icon(Icons.Default.Close, "Убрать оценку", tint = Orange)
                        }
                    }
                }
            }
            Box {
                OutlinedButton(onClick = { markMenu = true }) {
                    Icon(Icons.Default.Add, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Добавить оценку")
                }
                DropdownMenu(expanded = markMenu, onDismissRequest = { markMenu = false }) {
                    (2..5).forEach { mark ->
                        DropdownMenuItem(
                            text = { Text("Добавить $mark") },
                            onClick = {
                                added.add(mark)
                                markMenu = false
                                calculated = false
                            }
                        )
                    }
                }
            }
            Divider(color = Color.White.copy(alpha = .12f))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Средний балл", color = TextMuted)
                Text(if (allMarks.isEmpty()) "—" else "%.2f".format(Locale.US, average), color = TextMain, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { calculated = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Bg)
            ) {
                Icon(Icons.Default.Calculate, null)
                Spacer(Modifier.width(8.dp))
                Text("Рассчитать")
            }
            if (calculated) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Предварительный результат", color = TextMuted, fontSize = 11.sp)
                        Text("Ориентировочная оценка: $predicted", color = Accent, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                    Icon(Icons.Default.AutoGraph, null, tint = Accent, modifier = Modifier.size(28.dp))
                }
                Text("Это математический прогноз по среднему арифметическому, а не официальная четвертная оценка учителя.", color = Orange, fontSize = 10.sp)
            }
        }
        DemoNotice()
    }
}
