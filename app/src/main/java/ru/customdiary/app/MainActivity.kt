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
private val Accent = Color(0xFFAA9BFF)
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
    var selected by remember { mutableStateOf(Tab.HOME) }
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
                        GlassTabBar(
                            itemCount = Tab.values().size,
                            selectedIndex = Tab.values().indexOf(selected),
                            onSelected = { index -> selected = Tab.values()[index] },
                            // iOS 27-inspired tab bar: V3 uses the measured tab-bar material
                            // and a deforming selector, rather than a scaled floating pill.
                            // Keep the outer silhouette a true capsule and avoid an extra halo shadow:
                            // the glass shader supplies the dark contour and specular rim.
                            style = GlassTabBarStyle.V3(dark = true).let { base ->
                                base.copy(
                                    // Give the resting plate a little more visible glass character:
                                    // a restrained backdrop blur, a clearer bend and a brighter rim.
                                    // Keep the tint dark and the optical changes subtle.
                                    bar = base.bar.copy(
                                        backdropBlur = 2.5.dp,
                                        refractionDepth = 9.dp,
                                        dispersion = 0.018f,
                                        bevel = 1.6.dp,
                                        specular = 0.22f,
                                        specularPower = 3.2f,
                                        edgeLight = 6.4f,
                                        mirror = 0.08f,
                                        tint = Color(0xFF182238).copy(alpha = 0.30f)
                                    ),
                                    shape = RoundedCornerShape(percent = 50),
                                    height = 64.dp
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            motionEnabled = true
                        ) { index, isSelected ->
                            val tab = Tab.values()[index]
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    tab.icon, contentDescription = tab.title,
                                    tint = if (isSelected) Accent else TextMuted,
                                    modifier = Modifier.size(21.dp)
                                )
                                Text(tab.title, color = if (isSelected) Accent else TextMuted, fontSize = 9.sp, maxLines = 1)
                            }
                        }
                    }
                ) { padding ->
                    Box(Modifier.fillMaxSize().padding(padding)) {
                        Crossfade(
                            targetState = selected,
                            animationSpec = tween(durationMillis = 160),
                            label = "diary-page-transition"
                        ) { tab ->
                            when (tab) {
                                Tab.HOME -> HomeScreen { selected = Tab.GRADES }
                                Tab.GRADES -> GradesScreen()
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

/* Lightweight glass treatment for repeated rows: gradient + fine rim, no per-row shader. */
/* Lightweight surface for repeated rows. Keep GPU refraction for key surfaces only,
   so scrolling stays smooth instead of running a full scene shader on every list item. */
private fun Modifier.glassPanel(radius: Dp = 20.dp): Modifier {
    val shape = RoundedCornerShape(radius)
    return this
        .clip(shape)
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
                listOf(Color.White.copy(alpha = .34f), Color.White.copy(alpha = .07f), Accent.copy(alpha = .20f))
            ),
            shape = shape
        )
}

/* Actual refractive material: used sparingly on the main summary surface. */
private fun Modifier.liquidGlassPanel(radius: Dp = 24.dp): Modifier {
    val shape = RoundedCornerShape(radius)
    return this
        .glassEffect(Glass.Regular, shape)
        .border(
            width = 0.9.dp,
            brush = Brush.linearGradient(
                listOf(Color.White.copy(alpha = .52f), Accent.copy(alpha = .25f), Color.White.copy(alpha = .12f))
            ),
            shape = shape
        )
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
private fun HomeScreen(onOpenGrades: () -> Unit) {
    val context = LocalContext.current
    val date = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale("ru")))
    Page {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("CUSTOM DIARY", color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text("Привет! 👋", color = TextMain, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text(date.replaceFirstChar { it.uppercase() }, color = TextMuted, fontSize = 13.sp)
            }
            Box(
                Modifier.size(48.dp).glassPanel(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, null, tint = Accent, modifier = Modifier.size(25.dp))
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
private fun GradesScreen() {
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
