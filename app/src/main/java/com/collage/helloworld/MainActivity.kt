
package com.collage.helloworld

import android.os.Bundle
import android.content.Context
import android.util.Patterns
import android.util.Base64
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.collage.helloworld.ui.theme.HelloWorldTheme

// COLORS
val PrimaryBlue = Color(0xFF2563EB)
val DarkBlue = Color(0xFF172554)
val LightBlue = Color(0xFFEFF6FF)
val PageBackground = Color(0xFFF5F8FF)
val TextDark = Color(0xFF1E293B)
val TextGrey = Color(0xFF64748B)
val GreenColor = Color(0xFF16A34A)
val RedColor = Color(0xFFDC2626)

// DATA MODEL
data class LearningTask(
    val id: Int,
    val title: String,
    val completed: Boolean = false
)

// DEFAULT TASKS
fun defaultTasks(): List<LearningTask> {
    return listOf(
        LearningTask(1, "Kotlin Fundamentals"),
        LearningTask(2, "Variables and Data Types"),
        LearningTask(3, "Conditions and Loops"),
        LearningTask(4, "Functions"),
        LearningTask(5, "Android UI Design"),
        LearningTask(6, "Jetpack Compose"),
        LearningTask(7, "App Testing"),
        LearningTask(8, "Project Development")
    )
}

// LOCAL STORAGE
fun saveTasks(context: Context, tasks: List<LearningTask>) {
    val data = tasks.joinToString("\n") {
        val title = Base64.encodeToString(
            it.title.toByteArray(Charsets.UTF_8),
            Base64.NO_WRAP
        )
        "${it.id}|${it.completed}|$title"
    }

    context.getSharedPreferences("StudentApp", Context.MODE_PRIVATE)
        .edit()
        .putString("tasks", data)
        .apply()
}

fun loadTasks(context: Context): List<LearningTask> {
    val data = context.getSharedPreferences(
        "StudentApp", Context.MODE_PRIVATE
    ).getString("tasks", null) ?: return defaultTasks()

    return try {
        if (data.isBlank()) return emptyList()

        data.lines().mapNotNull { line ->
            val parts = line.split("|")
            if (parts.size != 3) return@mapNotNull null

            LearningTask(
                parts[0].toInt(),
                String(
                    Base64.decode(parts[2], Base64.NO_WRAP),
                    Charsets.UTF_8
                ),
                parts[1].toBoolean()
            )
        }
    } catch (e: Exception) {
        defaultTasks()
    }
}

fun saveHistory(context: Context, history: List<String>) {
    val data = history.joinToString("\n") {
        Base64.encodeToString(
            it.toByteArray(Charsets.UTF_8),
            Base64.NO_WRAP
        )
    }

    context.getSharedPreferences("StudentApp", Context.MODE_PRIVATE)
        .edit()
        .putString("history", data)
        .apply()
}

fun loadHistory(context: Context): List<String> {
    val data = context.getSharedPreferences(
        "StudentApp", Context.MODE_PRIVATE
    ).getString("history", "") ?: ""

    return try {
        if (data.isBlank()) emptyList()
        else data.lines().map {
            String(
                Base64.decode(it, Base64.NO_WRAP),
                Charsets.UTF_8
            )
        }
    } catch (e: Exception) {
        emptyList()
    }
}

fun isValidEmail(email: String): Boolean {
    return Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            HelloWorldTheme {
                StudentLearningApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentLearningApp() {
    val context = LocalContext.current

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var isLoggedIn by remember { mutableStateOf(false) }

    var tasks by remember { mutableStateOf(loadTasks(context)) }
    var history by remember { mutableStateOf(loadHistory(context)) }

    var showDialog by remember { mutableStateOf(false) }
    var editingTaskId by remember { mutableStateOf<Int?>(null) }
    var taskTitle by remember { mutableStateOf("") }

    LaunchedEffect(tasks) {
        saveTasks(context, tasks)
    }

    LaunchedEffect(history) {
        saveHistory(context, history)
    }

    val completedCount = tasks.count { it.completed }
    val progress = if (tasks.isEmpty()) 0
    else completedCount * 100 / tasks.size

    fun addHistory(message: String) {
        history = listOf(
            "${System.currentTimeMillis()} - $message"
        ) + history
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = PrimaryBlue,
            secondary = DarkBlue,
            background = PageBackground,
            surface = Color.White,
            onPrimary = Color.White,
            onBackground = TextDark,
            onSurface = TextDark,
            error = RedColor
        )
    ) {
        Scaffold(
            containerColor = PageBackground
        ) { padding ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {

                if (!isLoggedIn) {

                    Spacer(Modifier.height(35.dp))

                    // LOGIN HEADER
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                PrimaryBlue,
                                RoundedCornerShape(28.dp)
                            )
                            .padding(28.dp)
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                "STUDENT LEARNING",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            )

                            Text(
                                "Learn. Grow.\nAchieve More.",
                                color = Color.White,
                                fontSize = 30.sp,
                                lineHeight = 38.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                "Your personal learning companion",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 14.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "Welcome Back!",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkBlue
                    )

                    Text(
                        "Login to continue your learning journey.",
                        color = TextGrey,
                        fontSize = 14.sp
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        elevation = CardDefaults.cardElevation(3.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                "Email Address",
                                fontWeight = FontWeight.SemiBold,
                                color = DarkBlue
                            )

                            OutlinedTextField(
                                value = email,
                                onValueChange = {
                                    email = it
                                    errorMessage = ""
                                },
                                placeholder = { Text("Enter your email") },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Email
                                ),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text(
                                "Password",
                                fontWeight = FontWeight.SemiBold,
                                color = DarkBlue
                            )

                            OutlinedTextField(
                                value = password,
                                onValueChange = {
                                    password = it
                                    errorMessage = ""
                                },
                                placeholder = { Text("Enter your password") },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (errorMessage.isNotEmpty()) {
                                Text(
                                    errorMessage,
                                    color = RedColor,
                                    fontSize = 13.sp
                                )
                            }

                            Button(
                                onClick = {
                                    when {
                                        !isValidEmail(email) ->
                                            errorMessage = "Enter a valid email address."

                                        password.length < 6 ->
                                            errorMessage = "Password must have at least 6 characters."

                                        else -> {
                                            isLoggedIn = true
                                            errorMessage = ""
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    "Login to Account",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Text(
                        "Student Learning & Task Management App",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        color = TextGrey,
                        fontSize = 12.sp
                    )

                } else {

                    // DASHBOARD HEADER
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "MY LEARNING SPACE",
                                color = PrimaryBlue,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp
                            )

                            Text(
                                "Dashboard",
                                color = DarkBlue,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(
                                    LightBlue,
                                    RoundedCornerShape(16.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🎓", fontSize = 25.sp)
                        }
                    }

                    Text(
                        "Welcome, ${email.substringBefore("@")}!",
                        color = TextGrey,
                        fontSize = 15.sp
                    )

                    // PROGRESS CARD
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = PrimaryBlue
                        ),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(13.dp)
                        ) {
                            Text(
                                "YOUR LEARNING PROGRESS",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "$progress%",
                                    color = Color.White,
                                    fontSize = 42.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        "$completedCount / ${tasks.size}",
                                        color = Color.White,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "Tasks completed",
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 12.sp
                                    )
                                }
                            }

                            LinearProgressIndicator(
                                progress = { progress / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(9.dp),
                                color = Color.White,
                                trackColor = Color.White.copy(alpha = 0.3f)
                            )

                            Text(
                                if (progress == 100) "Excellent! All tasks completed."
                                else "Keep learning. You are doing great!",
                                color = Color.White,
                                fontSize = 13.sp
                            )
                        }
                    }

                    // QUICK STATS
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text("📚", fontSize = 22.sp)
                                Text(
                                    "${tasks.size}",
                                    fontSize = 25.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkBlue
                                )
                                Text(
                                    "Total Tasks",
                                    color = TextGrey,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text("✅", fontSize = 22.sp)
                                Text(
                                    "$completedCount",
                                    fontSize = 25.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GreenColor
                                )
                                Text(
                                    "Completed",
                                    color = TextGrey,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    // TASK SECTION HEADER
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                "My Learning Tasks",
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkBlue
                            )
                            Text(
                                "Manage your daily learning goals",
                                fontSize = 12.sp,
                                color = TextGrey
                            )
                        }
                    }

                    // ADD TASK BUTTON
                    Button(
                        onClick = {
                            editingTaskId = null
                            taskTitle = ""
                            showDialog = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            "+  Add New Task",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // TASK LIST
                    if (tasks.isEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            )
                        ) {
                            Text(
                                "No tasks available. Add your first task!",
                                modifier = Modifier.padding(20.dp),
                                color = TextGrey
                            )
                        }
                    }

                    tasks.forEach { task ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = task.completed,
                                        onCheckedChange = { checked ->
                                            tasks = tasks.map {
                                                if (it.id == task.id) {
                                                    it.copy(completed = checked)
                                                } else it
                                            }

                                            addHistory(
                                                if (checked) "Completed: ${task.title}"
                                                else "Reopened: ${task.title}"
                                            )
                                        },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = GreenColor
                                        )
                                    )

                                    Text(
                                        task.title,
                                        modifier = Modifier.weight(1f),
                                        color = if (task.completed) TextGrey else TextDark,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    )

                                    if (task.completed) {
                                        Text(
                                            "DONE",
                                            color = GreenColor,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(
                                        onClick = {
                                            editingTaskId = task.id
                                            taskTitle = task.title
                                            showDialog = true
                                        }
                                    ) {
                                        Text("Edit")
                                    }

                                    TextButton(
                                        onClick = {
                                            tasks = tasks.filterNot {
                                                it.id == task.id
                                            }
                                            addHistory("Deleted: ${task.title}")
                                        }
                                    ) {
                                        Text(
                                            "Delete",
                                            color = RedColor
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // ACTIVITY HISTORY
                    Text(
                        "Recent Activity",
                        color = DarkBlue,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (history.isEmpty()) {
                                Text(
                                    "No activity yet.",
                                    color = TextGrey
                                )
                            } else {
                                history.take(10).forEach { item ->
                                    Text(
                                        "•  $item",
                                        color = TextDark,
                                        fontSize = 12.sp
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = { history = emptyList() },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Clear History")
                            }
                        }
                    }

                    // LOGOUT BUTTON
                    OutlinedButton(
                        onClick = {
                            isLoggedIn = false
                            email = ""
                            password = ""
                            errorMessage = ""
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            "Logout",
                            color = RedColor,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(10.dp))
                }
            }
        }

        // ADD / EDIT TASK DIALOG
        if (showDialog) {
            AlertDialog(
                onDismissRequest = {
                    showDialog = false
                },
                title = {
                    Text(
                        if (editingTaskId == null) "Add New Task"
                        else "Edit Task",
                        color = DarkBlue,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    OutlinedTextField(
                        value = taskTitle,
                        onValueChange = { taskTitle = it },
                        label = { Text("Task Title") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val title = taskTitle.trim()

                            if (title.isNotEmpty()) {
                                if (editingTaskId == null) {
                                    val nextId =
                                        (tasks.maxOfOrNull { it.id } ?: 0) + 1

                                    tasks = tasks + LearningTask(
                                        nextId,
                                        title
                                    )

                                    addHistory("Added: $title")
                                } else {
                                    val oldTask = tasks.find {
                                        it.id == editingTaskId
                                    }

                                    tasks = tasks.map {
                                        if (it.id == editingTaskId) {
                                            it.copy(title = title)
                                        } else it
                                    }

                                    addHistory(
                                        "Edited: ${oldTask?.title ?: title} to $title"
                                    )
                                }

                                showDialog = false
                            }
                        },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Save")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showDialog = false }
                    ) {
                        Text("Cancel")
                    }
                },
                containerColor = Color.White,
                shape = RoundedCornerShape(20.dp)
            )
        }
    }
}
