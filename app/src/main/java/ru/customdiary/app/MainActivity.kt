package ru.customdiary.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Bg = Color(0xFF080B14)
private val Surface = Color(0xFF20283A).copy(alpha = 0.62f)
private val Surface2 = Color(0xFF303B52).copy(alpha = 0.72f)
private val Accent = Color(0xFF9B8CFF)
private val Mint = Color(0xFF62D6B2)
private val TextMain = Color(0xFFF3F4FA)
private val TextMuted = Color(0xFF9299AA)
private val Orange = Color(0xFFFFB86B)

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
    MaterialTheme(colorScheme = darkColorScheme(
        primary = Accent, secondary = Mint, background = Bg, surface = Surface,
        onBackground = TextMain, onSurface = TextMain
    )) {
        Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF101A31), Color(0xFF090D19), Color(0xFF171329))))) {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                NavigationBar(containerColor = Color(0xCC182238), contentColor = TextMuted, modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.13f), RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))) {
                    Tab.values().forEach { tab ->
                        NavigationBarItem(
                            selected = selected == tab,
                            onClick = { selected = tab },
                            icon = { Icon(tab.icon, contentDescription = tab.title) },
                            label = { Text(tab.title, fontSize = 10.sp, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Accent, selectedTextColor = Accent,
                                indicatorColor = Accent.copy(alpha = 0.14f),
                                unselectedIconColor = TextMuted, unselectedTextColor = TextMuted
                            )
                        )
                    }
                }
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when (selected) {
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

private fun Modifier.glassPanel(radius: androidx.compose.ui.unit.Dp = 20.dp): Modifier {
    val shape = RoundedCornerShape(radius)
    return this.clip(shape)
        .background(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.13f), Color(0xFF8DA8D8).copy(alpha = 0.055f), Color.White.copy(alpha = 0.035f))))
        .border(1.dp, Brush.linearGradient(listOf(Color.White.copy(alpha = 0.30f), Color.White.copy(alpha = 0.07f))), shape)
}

@Composable
private fun Page(content: @Composable ColumnScope.() -> Unit) {
    androidx.compose.foundation.lazy.LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) { item { Column(verticalArrangement = Arrangement.spacedBy(16.dp), content = content) } }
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
            Box(Modifier.size(46.dp).clip(CircleShape).background(Surface2), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Person, null, tint = Accent, modifier = Modifier.size(25.dp))
            }
        }
        Card(modifier = Modifier.glassPanel(22.dp), colors = CardDefaults.cardColors(containerColor = Color.Transparent), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("ТВОЯ УСПЕВАЕМОСТЬ", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Icon(Icons.Default.TrendingUp, null, tint = Mint)
                }
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("4.7", color = TextMain, fontSize = 42.sp, fontWeight = FontWeight.Bold)
                    Text("средний балл", color = TextMuted, fontSize = 13.sp, modifier = Modifier.padding(bottom = 8.dp))
                }
                LinearProgressIndicator(progress = { 0.94f }, modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape), color = Mint, trackColor = Surface2)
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
            modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp),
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
        Card(modifier = Modifier.glassPanel(20.dp), colors = CardDefaults.cardColors(containerColor = Color.Transparent), shape = RoundedCornerShape(20.dp)) {
            Row(Modifier.fillMaxWidth().padding(18.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Средний балл", color = TextMuted, fontSize = 13.sp)
                    Text("4.7", color = TextMain, fontSize = 36.sp, fontWeight = FontWeight.Bold)
                }
                Box(Modifier.size(58.dp).clip(CircleShape).background(Mint.copy(alpha = .14f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Star, null, tint = Mint, modifier = Modifier.size(30.dp))
                }
            }
        }
        grades.forEach { grade ->
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).glassPanel(16.dp).padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(grade.subject, color = TextMain, fontWeight = FontWeight.SemiBold)
                    Text(grade.detail, color = TextMuted, fontSize = 12.sp)
                }
                Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(grade.tint.copy(alpha = .15f)), contentAlignment = Alignment.Center) {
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
        Card(colors = CardDefaults.cardColors(containerColor = Surface), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Посещаемость", color = TextMuted, fontSize = 13.sp)
                Text("96%", color = Mint, fontSize = 40.sp, fontWeight = FontWeight.Bold)
                LinearProgressIndicator(progress = { .96f }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape), color = Mint, trackColor = Surface2)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Stat("Посещено", "48", Mint)
                    Stat("Пропуски", "2", Orange)
                    Stat("Опоздания", "1", Accent)
                }
            }
        }
        Text("Последние отметки", color = TextMain, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        listOf("Сегодня · Все уроки посещены" to Mint, "Вчера · Все уроки посещены" to Mint, "12 декабря · Уважительная причина" to Orange).forEach { (label, tint) ->
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Surface).padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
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
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Surface).padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.width(58.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(lesson.time, color = if (next) Accent else TextMain, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("45 мин", color = TextMuted, fontSize = 10.sp)
        }
        Box(Modifier.width(3.dp).height(42.dp).clip(CircleShape).background(if (next) Accent else Surface2))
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
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Surface).padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
        if (showCheck) {
            Checkbox(checked = done, onCheckedChange = { done = it }, colors = CheckboxDefaults.colors(checkedColor = Mint, uncheckedColor = TextMuted))
            Spacer(Modifier.width(5.dp))
        } else {
            Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(Accent.copy(alpha = .14f)), contentAlignment = Alignment.Center) {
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
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Orange.copy(alpha = .10f)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Info, null, tint = Orange, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(9.dp))
        Text("Данные появятся после подключения к официальному порталу.", color = Orange, fontSize = 11.sp)
    }
}
