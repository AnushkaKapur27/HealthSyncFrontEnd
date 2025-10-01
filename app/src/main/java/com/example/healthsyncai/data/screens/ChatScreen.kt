package com.example.healthsyncai.data.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val confidenceScore: Float? = null,
    val followUpQuestions: List<String>? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    onNavigateToDoctors: () -> Unit
) {
    var messages by remember { mutableStateOf(listOf<ChatMessage>()) }
    var inputText by remember { mutableStateOf(TextFieldValue("")) }
    var showDialog by remember { mutableStateOf(false) }
    var followUpAnswersCount by remember { mutableStateOf(0) }
    var isFirstMessage by remember { mutableStateOf(true) }
    var selectedQuestion by remember { mutableStateOf<String?>(null) }
    var showAnswerDialog by remember { mutableStateOf(false) }
    var answerText by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Chatbot") },
                actions = {
                    TextButton(onClick = { onNavigateToDoctors() }) {
                        Text("Skip", color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            )
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    placeholder = { Text("Type a message...") }
                )
                IconButton(
                    onClick = {
                        val userMessage = inputText.text.trim()
                        if (userMessage.isNotEmpty()) {
                            messages = messages + ChatMessage(userMessage, true)

                            // simulate bot response
                            scope.launch {
                                delay(500) // pretend network delay

                                if (isFirstMessage) {
                                    // First message: low confidence with follow-up questions
                                    val followUpQuestions = listOf(
                                        "How long have you been experiencing these symptoms?",
                                        "On a scale of 1-10, how severe is your discomfort?",
                                        "Have you taken any medication for this recently?"
                                    )
                                    messages = messages + ChatMessage(
                                        text = "Based on your symptoms, I have some initial insights. However, I need more information to provide a better assessment.",
                                        isUser = false,
                                        confidenceScore = 0.6f,
                                        followUpQuestions = followUpQuestions
                                    )
                                    isFirstMessage = false
                                } else if (followUpAnswersCount < 3) {
                                    // Follow-up answers: just acknowledge
                                    followUpAnswersCount++
                                    messages = messages + ChatMessage(
                                        text = "Thank you for that information.",
                                        isUser = false
                                    )

                                    // If all follow-up questions are answered, provide final assessment
                                    if (followUpAnswersCount == 3) {
                                        delay(300)
                                        messages = messages + ChatMessage(
                                            text = "Based on all the information provided, here's my comprehensive assessment of your condition.",
                                            isUser = false,
                                            confidenceScore = 0.9f
                                        )

                                        // Show dialog for high confidence
                                        delay(500)
                                        showDialog = true
                                    }
                                } else {
                                    // Regular responses after follow-up flow
                                    val confidenceScore = (80..100).random() / 100f
                                    messages = messages + ChatMessage(
                                        text = "Here's additional information based on your query.",
                                        isUser = false,
                                        confidenceScore = confidenceScore
                                    )

                                    if (confidenceScore > 0.8f) {
                                        showDialog = true
                                    }
                                }
                            }
                            inputText = TextFieldValue("")
                        }
                    }
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send")
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF2F2F2)),
            contentPadding = PaddingValues(8.dp)
        ) {
            items(messages) { message ->
                ChatBubble(
                    message = message,
                    onFollowUpClick = { question ->
                        // Show dialog to answer the selected question
                        selectedQuestion = question
                        answerText = ""
                        showAnswerDialog = true
                    }
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }

    // ✅ Answer Dialog for Follow-up Questions
    if (showAnswerDialog && selectedQuestion != null) {
        AlertDialog(
            onDismissRequest = { showAnswerDialog = false },
            title = { Text("Answer Question") },
            text = {
                Column {
                    Text(
                        text = selectedQuestion!!,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    TextField(
                        value = answerText,
                        onValueChange = { answerText = it },
                        placeholder = { Text("Type your answer...") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (answerText.trim().isNotEmpty()) {
                            // Add the question and answer as separate messages
                            messages = messages + ChatMessage("Q: ${selectedQuestion!!}", false)
                            messages = messages + ChatMessage(answerText.trim(), true)

                            showAnswerDialog = false
                            selectedQuestion = null

                            // Process the follow-up answer
                            scope.launch {
                                delay(500)
                                followUpAnswersCount++
                                messages = messages + ChatMessage(
                                    text = "Thank you for that information.",
                                    isUser = false
                                )

                                // If all follow-up questions are answered, provide final assessment
                                if (followUpAnswersCount == 3) {
                                    delay(300)
                                    messages = messages + ChatMessage(
                                        text = "Based on all the information provided, here's my comprehensive assessment of your condition.",
                                        isUser = false,
                                        confidenceScore = 0.9f
                                    )

                                    // Show dialog for high confidence
                                    delay(500)
                                    showDialog = true
                                }
                            }
                        }
                    }
                ) {
                    Text("Submit")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAnswerDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // ✅ Popup Dialog
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Analysis Complete") },
            text = { Text("Symptoms analyzed, moving to doctor screen.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDialog = false
                        onNavigateToDoctors()
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
fun ChatBubble(
    message: ChatMessage,
    onFollowUpClick: (String) -> Unit = {}
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
        ) {
            Surface(
                color = if (message.isUser) MaterialTheme.colorScheme.primary else Color.LightGray,
                shape = MaterialTheme.shapes.medium,
                tonalElevation = 2.dp,
                modifier = Modifier.widthIn(max = 280.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    Text(
                        text = message.text,
                        color = if (message.isUser) Color.White else Color.Black
                    )

                    // Display confidence score if available
                    message.confidenceScore?.let { score ->
                        Spacer(modifier = Modifier.height(8.dp))
                        val scorePercentage = (score * 100).toInt()
                        val scoreColor = when {
                            score >= 0.8f -> Color(0xFF4CAF50) // Green
                            score >= 0.6f -> Color(0xFFFF9800) // Orange
                            else -> Color(0xFFF44336) // Red
                        }

                        Text(
                            text = "Confidence: $scorePercentage%",
                            color = scoreColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Display follow-up questions if available
        message.followUpQuestions?.let { questions ->
            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Please answer these follow-up questions:",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                )

                questions.forEachIndexed { index, question ->
                    OutlinedButton(
                        onClick = { onFollowUpClick(question) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.Transparent
                        ),
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Text(
                            text = "${index + 1}. $question",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 14.sp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}