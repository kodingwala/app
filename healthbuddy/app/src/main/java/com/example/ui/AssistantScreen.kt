package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import com.example.ui.theme.SleekBlue50
import com.example.ui.theme.SleekBlue100
import com.example.ui.theme.SleekPrimaryBlue
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssistantScreen(
    viewModel: MainViewModel
) {
    val chatHistory by viewModel.geminiChat.collectAsState()
    val isLoading by viewModel.geminiLoading.collectAsState()
    val scope = rememberCoroutineScope()

    var textQuery by remember { mutableStateOf("") }

    // Rapid prompts
    val suggestions = listOf(
        "Metformin guidelines?",
        "Daily water goals?",
        "Diabetic nutrition tips",
        "Elderly movement actions"
    )

    Scaffold(
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                TopAppBar(
                    title = { Text("HealthBuddy AI", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color(0xFF2563EB)) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.White,
                        titleContentColor = Color(0xFF2563EB)
                    ),
                    actions = {
                        IconButton(onClick = { viewModel.clearChat() }, modifier = Modifier.testTag("clear_chat_button")) {
                            Icon(Icons.Default.DeleteSweep, contentDescription = "Clear Chat History", tint = Color(0xFF64748B))
                        }
                    }
                )
                Divider(color = Color(0xFFE2E8F0), thickness = 1.dp)
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8FAFC))
                .padding(paddingValues)
        ) {
            // Informational medical safety notice card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Color(0xFFFDE68A))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Info, contentDescription = "Advisor Notice", tint = Color(0xFFD97706), modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Guidance: AI helper suggestions do not replace custom clinic physician diagnosis. Call emergency SOS immediately if feeling chest pain.",
                        fontSize = 11.sp,
                        color = Color(0xFF92400E),
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Chat lists
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (chatHistory.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(SleekBlue50)
                                    .border(BorderStroke(1.dp, SleekBlue100), RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = SleekPrimaryBlue,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                            Text(
                                "Ask Your Medicine Companion",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E293B)
                            )
                            Text(
                                "Ask or consult about medicine timings, symptoms, low blood sugar management, or hydration logs.",
                                color = Color(0xFF64748B),
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 24.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }

                    // Suggestions chip grid
                    item {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(top = 16.dp)
                        ) {
                            Text(
                                "COMMON QUESTIONS",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF64748B),
                                letterSpacing = 1.sp
                            )
                            
                            suggestions.chunked(2).forEach { rowList ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowList.forEach { query ->
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("suggestion_$query")
                                                .clip(RoundedCornerShape(100.dp))
                                                .background(Color.White)
                                                .border(BorderStroke(1.dp, Color(0xFFE2E8F0)), RoundedCornerShape(100.dp))
                                                .clickable { viewModel.askAiAssistant(query) }
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = query,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFF2563EB)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    items(chatHistory) { message ->
                        ChatBubbleItem(message = message)
                    }
                }

                if (isLoading) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.Start,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = SleekPrimaryBlue)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("HealthBuddy AI is searching...", fontSize = 13.sp, color = Color(0xFF64748B), fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            // Input widget panel at bottom
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
                    .imePadding(),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                     OutlinedTextField(
                         value = textQuery,
                         onValueChange = { textQuery = it },
                         placeholder = { Text("Ask HealthBuddy about drugs, safety, tips...", fontSize = 14.sp) },
                         modifier = Modifier
                             .weight(1f)
                             .testTag("gemini_prompt_input"),
                         colors = OutlinedTextFieldDefaults.colors(
                             focusedBorderColor = Color.Transparent,
                             unfocusedBorderColor = Color.Transparent,
                             disabledBorderColor = Color.Transparent,
                             errorBorderColor = Color.Transparent,
                             focusedTextColor = MaterialTheme.colorScheme.onSurface,
                             unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                             focusedPlaceholderColor = Color(0xFF94A3B8),
                             unfocusedPlaceholderColor = Color(0xFF94A3B8)
                         ),
                         shape = RoundedCornerShape(16.dp)
                     )
                    IconButton(
                        onClick = {
                            if (textQuery.isNotBlank()) {
                                viewModel.askAiAssistant(textQuery)
                                textQuery = "" // Reset
                            }
                        },
                        modifier = Modifier
                            .size(46.dp)
                            .background(Color(0xFF2563EB), RoundedCornerShape(14.dp))
                            .testTag("send_ai_button")
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send Ask", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun ChatBubbleItem(message: ChatMessage) {
    val alignSide = if (message.isUser) Alignment.End else Alignment.Start
    val sideCorners = if (message.isUser) {
        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 4.dp)
    } else {
        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 4.dp, bottomEnd = 16.dp)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalAlignment = alignSide
    ) {
        if (message.isUser) {
            Box(
                modifier = Modifier
                    .widthIn(max = 280.dp)
                    .clip(sideCorners)
                    .background(Color(0xFF2563EB))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = message.text,
                    fontSize = 14.sp,
                    color = Color.White,
                    lineHeight = 20.sp
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .widthIn(max = 280.dp)
                    .clip(sideCorners)
                    .background(Color.White)
                    .border(BorderStroke(1.dp, Color(0xFFE2E8F0)), sideCorners)
            ) {
                Row(modifier = Modifier.height(IntrinsicSize.Min)) {
                    // Accent bar highlight
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .fillMaxHeight()
                            .background(Color(0xFF2563EB))
                    )
                    Text(
                        text = message.text,
                        fontSize = 14.sp,
                        color = Color(0xFF1E293B),
                        lineHeight = 20.sp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}
