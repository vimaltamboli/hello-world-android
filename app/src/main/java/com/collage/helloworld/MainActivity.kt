
package com.collage.helloworld

import android.os.Bundle
import android.util.Patterns
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.collage.helloworld.ui.theme.HelloWorldTheme

// Task data model
data class LearningTask(
    val id: Int,
    val title: String
)

// Learning task list
val learningTasks = listOf(
    LearningTask(1, "Kotlin Fundamentals"),
    LearningTask(2, "Variables and Data Types"),
    LearningTask(3, "Conditions and Loops"),
    LearningTask(4, "Functions"),
    LearningTask(5, "UI Design"),
    LearningTask(6, "App Testing")
)

// Email validation
fun isValidEmail(email: String): Boolean {
    return Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
}

// Password validation
fun isValidPassword(password: String): Boolean {
    return password.length >= 6
}

// Progress calculation
fun calculateProgress(completedCount: Int): Int {
    return if (learningTasks.isEmpty()) {
        0
    } else {
        (completedCount * 100) / learningTasks.size
    }
}

// Function with return value
fun addNumbers(a: Int, b: Int): Int {
    return a + b
}

// If-Else exercise
fun getPassStatus(marks: Int): String {
    return if (marks >= 40) {
        "Passed"
    } else {
        "Failed"
    }
}

// When expression exercise
fun getGrade(marks: Int): String {
    return when {
        marks >= 90 -> "A Grade"
        marks >= 75 -> "B Grade"
        marks >= 50 -> "C Grade"
        else -> "Needs Improvement"
    }
}

// For Loop exercise
fun calculateTotal(numbers: List<Int>): Int {
    var total = 0
    for (number in numbers) {
        total += number
    }
    return total
}

// While Loop exercise
fun calculateTotalWhile(numbers: List<Int>): Int {
    var total = 0
    var index = 0

    while (index < numbers.size) {
        total += numbers[index]
        index++
    }

    return total
}

// List exercise
fun getEvenNumbers(numbers: List<Int>): List<Int> {
    return numbers.filter { it % 2 == 0 }
}

// Mutable List exercise
fun createStudentList(): MutableList<String> {
    val students = mutableListOf<String>()
    students.add("Rahul")
    students.add("Aman")
    students.add("Vimal")
    return students
}

// Null Safety exercise
fun getStudentName(name: String?): String {
    return name ?: "Guest Student"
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

@Composable
fun LearningMessage(title: String, description: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )
            Text(text = description)
        }
    }
}

@Composable
fun StudentLearningApp() {

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var isLoggedIn by remember { mutableStateOf(false) }
    var counter by remember { mutableIntStateOf(0) }

    var completedTaskIds by remember {
        mutableStateOf(setOf<Int>())
    }

    val progress = calculateProgress(completedTaskIds.size)

    // Kotlin practice results
    val sumResult = addNumbers(10, 20)
    val passResult = getPassStatus(75)
    val gradeResult = getGrade(85)

    val practiceNumbers = listOf(10, 20, 30)
    val forLoopResult = calculateTotal(practiceNumbers)
    val whileLoopResult = calculateTotalWhile(practiceNumbers)

    val evenNumbers = getEvenNumbers(listOf(1, 2, 3, 4, 5, 6))
    val studentList = createStudentList()
    val studentName = getStudentName(null)

    Scaffold { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp)
        ) {

            if (!isLoggedIn) {

                Text(
                    text = "Student Learning App",
                    style = MaterialTheme.typography.headlineMedium
                )

                Spacer(modifier = Modifier.height(20.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        errorMessage = ""
                    },
                    label = { Text("Email") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        errorMessage = ""
                    },
                    label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                if (errorMessage.isNotEmpty()) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Button(
                    onClick = {
                        when {
                            !isValidEmail(email) -> {
                                errorMessage = "Please enter a valid email."
                            }

                            !isValidPassword(password) -> {
                                errorMessage =
                                    "Password must contain at least 6 characters."
                            }

                            else -> {
                                errorMessage = ""
                                isLoggedIn = true
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Login")
                }

            } else {

                Text(
                    text = "Welcome to Dashboard!",
                    style = MaterialTheme.typography.headlineMedium
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text("Your Learning Progress: $progress%")

                // Kotlin exercises
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "Kotlin Practical Exercises",
                            style = MaterialTheme.typography.titleLarge
                        )

                        Text("Function: 10 + 20 = $sumResult")
                        Text("If-Else: $passResult")
                        Text("When: $gradeResult")
                        Text("For Loop Total: $forLoopResult")
                        Text("While Loop Total: $whileLoopResult")
                        Text("Even Numbers: $evenNumbers")
                        Text("Mutable List: $studentList")
                        Text("Null Safety: $studentName")
                    }
                }

                // Compose State Management
                Text(
                    text = "Learning Counter: $counter",
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    text = when {
                        counter == 0 -> "Start learning!"
                        counter < 5 -> "Good start! Keep going."
                        counter < 10 -> "Great progress!"
                        else -> "Excellent! You are doing amazing!"
                    },
                    color = MaterialTheme.colorScheme.primary
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(onClick = {
                        counter++
                    }) {
                        Text("+")
                    }

                    Button(onClick = {
                        if (counter > 0) {
                            counter--
                        }
                    }) {
                        Text("-")
                    }

                    Button(onClick = {
                        counter = 0
                    }) {
                        Text("Reset")
                    }
                }

                LinearProgressIndicator(
                    progress = { progress / 100f },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Learning Tasks",
                    style = MaterialTheme.typography.titleLarge
                )

                LearningMessage(
                    title = "Kotlin",
                    description = "Learn variables, loops and functions."
                )

                LearningMessage(
                    title = "Android",
                    description = "Learn Android Studio and Jetpack Compose."
                )

                LearningMessage(
                    title = "Practice",
                    description = "Build apps and improve your coding skills."
                )

                LazyColumn(
                    modifier = Modifier.weight(1f)
                ) {
                    items(
                        items = learningTasks,
                        key = { task -> task.id }
                    ) { task ->

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = task.title,
                                    modifier = Modifier.weight(1f)
                                )

                                Checkbox(
                                    checked = task.id in completedTaskIds,
                                    onCheckedChange = { isChecked ->
                                        completedTaskIds =
                                            if (isChecked) {
                                                completedTaskIds + task.id
                                            } else {
                                                completedTaskIds - task.id
                                            }
                                    }
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        isLoggedIn = false
                        email = ""
                        password = ""
                        errorMessage = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Logout")
                }
            }
        }
    }
}
