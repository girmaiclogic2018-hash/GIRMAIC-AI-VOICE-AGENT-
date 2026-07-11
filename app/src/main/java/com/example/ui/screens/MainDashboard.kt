package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.CalculationHistory
import com.example.data.model.ChatMessage
import com.example.ui.theme.*
import androidx.compose.foundation.BorderStroke
import com.example.ui.viewmodel.ActiveSection
import com.example.ui.viewmodel.AgentStatus
import com.example.ui.viewmodel.CustomsViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainDashboard(
    viewModel: CustomsViewModel,
    hasMicPermission: Boolean,
    onRequestMicPermission: () -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onDialPhone: (String) -> Unit,
    onSendEmail: (String) -> Unit
) {
    val activeSection by viewModel.activeSection.collectAsStateWithLifecycle()
    val activeLanguage by viewModel.activeLanguage.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BentoBg)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Bento Brand Logo Box
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(BentoPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "D",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }
                    Column {
                        Text(
                            text = "DireDawa Customs",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = BentoTextDark,
                            lineHeight = 16.sp
                        )
                        Text(
                            text = "CAPACITY BUILDING BRANCH",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF44474E),
                            letterSpacing = 0.5.sp
                        )
                    }
                }
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Language picker
                    LanguagePickerDropdown(
                        currentLang = activeLanguage,
                        onLanguageSelected = { viewModel.setLanguage(it) }
                    )
                    
                    // Bento Status indicator (Green dot)
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(1.dp, BentoBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(SuccessColor)
                        )
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 0.dp,
                modifier = Modifier.border(BorderStroke(1.dp, BentoBorder), RoundedCornerShape(0.dp))
            ) {
                val navItemColors = NavigationBarItemDefaults.colors(
                    selectedIconColor = BentoPrimary,
                    selectedTextColor = BentoPrimary,
                    unselectedIconColor = Color(0xFF44474E),
                    unselectedTextColor = Color(0xFF44474E),
                    indicatorColor = BentoBlueContainer
                )

                NavigationBarItem(
                    selected = activeSection == ActiveSection.AGENT,
                    onClick = { viewModel.setSection(ActiveSection.AGENT) },
                    icon = { Icon(Icons.Default.Mic, contentDescription = "Voice Agent") },
                    label = { Text("AI Agent", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = navItemColors,
                    modifier = Modifier.testTag("nav_agent")
                )
                NavigationBarItem(
                    selected = activeSection == ActiveSection.CALCULATOR,
                    onClick = { viewModel.setSection(ActiveSection.CALCULATOR) },
                    icon = { Icon(Icons.Default.Calculate, contentDescription = "Tax Calculator") },
                    label = { Text("Calculator", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = navItemColors,
                    modifier = Modifier.testTag("nav_calculator")
                )
                NavigationBarItem(
                    selected = activeSection == ActiveSection.QUIZ,
                    onClick = { viewModel.setSection(ActiveSection.QUIZ) },
                    icon = { Icon(Icons.Default.School, contentDescription = "Capacity Quiz") },
                    label = { Text("Practice Quiz", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = navItemColors,
                    modifier = Modifier.testTag("nav_quiz")
                )
                NavigationBarItem(
                    selected = activeSection == ActiveSection.PROFILE,
                    onClick = { viewModel.setSection(ActiveSection.PROFILE) },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Branch Profile") },
                    label = { Text("Manager", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = navItemColors,
                    modifier = Modifier.testTag("nav_profile")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (activeSection) {
                ActiveSection.AGENT -> VoiceAgentTab(
                    viewModel = viewModel,
                    hasMicPermission = hasMicPermission,
                    onRequestMicPermission = onRequestMicPermission,
                    onStartListening = onStartListening,
                    onStopListening = onStopListening
                )
                ActiveSection.CALCULATOR -> TaxCalculatorTab(viewModel = viewModel)
                ActiveSection.QUIZ -> QuizTab(viewModel = viewModel)
                ActiveSection.PROFILE -> ProfileTab(
                    viewModel = viewModel,
                    onOpenUrl = onOpenUrl,
                    onDialPhone = onDialPhone,
                    onSendEmail = onSendEmail
                )
            }
        }
    }
}

@Composable
fun LanguagePickerDropdown(
    currentLang: String,
    onLanguageSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val languages = listOf("English", "Amharic", "Wolaytaighna", "Oromighna", "Somalighna", "Tigreighna")

    Box {
        TextButton(
            onClick = { expanded = true },
            colors = ButtonDefaults.textButtonColors(contentColor = BentoTextDark)
        ) {
            Icon(Icons.Default.Translate, contentDescription = "Language", modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(currentLang, fontSize = 14.sp)
            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(MaterialTheme.colorScheme.surface)
        ) {
            languages.forEach { lang ->
                DropdownMenuItem(
                    text = { Text(lang, color = MaterialTheme.colorScheme.onSurface) },
                    onClick = {
                        onLanguageSelected(lang)
                        expanded = false
                    },
                    modifier = Modifier.testTag("lang_$lang")
                )
            }
        }
    }
}

// ==========================================
// VOICE AGENT TAB
// ==========================================
@Composable
fun VoiceAgentTab(
    viewModel: CustomsViewModel,
    hasMicPermission: Boolean,
    onRequestMicPermission: () -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit
) {
    val agentStatus by viewModel.agentStatus.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val activeLanguage by viewModel.activeLanguage.collectAsStateWithLifecycle()

    var showChatLogs by remember { mutableStateOf(false) }
    var typedText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    // Auto scroll chat list to end when new messages arrive
    LaunchedEffect(chatMessages.size, showChatLogs) {
        if (chatMessages.isNotEmpty() && showChatLogs) {
            listState.animateScrollToItem(chatMessages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Topic Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
                .border(1.dp, BentoBorder, RoundedCornerShape(20.dp))
                .padding(16.dp)
        ) {
            Column {
                Text(
                    text = when (activeLanguage) {
                        "Amharic" -> "የዕውቀት ግንባታ ድምፅ ወኪል"
                        "Wolaytaighna" -> "AI Sigaara Agent"
                        "Oromighna" -> "AI Sagalee Waajjira Damee"
                        "Somalighna" -> "Wakiilka AI ee Codka"
                        "Tigreighna" -> "ናይ ድምጺ ኤአይ ወኪል"
                        else -> "Interactive AI Voice Agent"
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = BentoPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = when (activeLanguage) {
                        "Amharic" -> "ስለ ጉምሩክ ሕግ፣ ታሪፍ፣ ዕቃዎች አሰያየም እና የስነ-ምግባር ደንቦች ይጠይቁ።"
                        "Wolaytaighna" -> "Customs higgiya, qeretta ashiya nabbabite qas oychite."
                        "Oromighna" -> "Labsiilee kustumii, koodii HS, taarifaa fi qajeelfamoota hojiirra jiran gaafadhaa."
                        "Somalighna" -> "Weydii su'aalaha ku saabsan xeerarka kastamka, HS codes, canshuuraha, iyo habraacyada hoosaadka."
                        "Tigreighna" -> "ብዛዕባ ሕግታት ጉምሩክ፣ ታሪፍ፣ ኮድ HSን ስነ-ስርዓታት ኣሰራርሓን ሕተቱ።"
                        else -> "Ask about Customs declarations, HS Codes, tariffs, and operational guidelines."
                    },
                    fontSize = 11.sp,
                    color = BentoTextDark.copy(alpha = 0.7f),
                    lineHeight = 16.sp
                )
            }
        }

        // Central Avatar and Waves
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(240.dp)
            ) {
                // Wave Animations based on status
                if (agentStatus != AgentStatus.IDLE) {
                    AnimatedWaves(status = agentStatus)
                }

                // Core Agent Button/Avatar
                Box(
                    modifier = Modifier
                        .size(130.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(BentoPrimary, Color(0xFF1E88E5))
                            )
                        )
                        .clickable {
                            if (!hasMicPermission) {
                                onRequestMicPermission()
                            } else {
                                if (agentStatus == AgentStatus.IDLE) {
                                    onStartListening()
                                } else {
                                    onStopListening()
                                }
                            }
                        }
                        .border(4.dp, Color.White, CircleShape)
                        .testTag("mic_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (agentStatus) {
                            AgentStatus.LISTENING -> Icons.Default.Hearing
                            AgentStatus.THINKING -> Icons.Default.AutoAwesome
                            AgentStatus.SPEAKING -> Icons.Default.VolumeUp
                            AgentStatus.IDLE -> Icons.Default.Mic
                        },
                        contentDescription = "Agent State Icon",
                        tint = Color.White,
                        modifier = Modifier.size(56.dp)
                    )
                }
            }

            // Status Indicator Text
            Text(
                text = when (agentStatus) {
                    AgentStatus.LISTENING -> when (activeLanguage) {
                        "Amharic" -> "በማዳመጥ ላይ... አሁን ይናገሩ"
                        "Wolaytaighna" -> "Siyaydda de'ees... Oychite"
                        "Oromighna" -> "Dhaggeeffachaa jira... Amma dubbadha"
                        "Somalighna" -> "Wuu ku dhegaysanayaa... Hada hadal"
                        "Tigreighna" -> "ኣብ ምስማዕ ይርከብ... ሕጂ ይዛረቡ"
                        else -> "Listening... Speak now"
                    }
                    AgentStatus.THINKING -> when (activeLanguage) {
                        "Amharic" -> "በማሰብ ላይ..."
                        "Wolaytaighna" -> "Qoppaydda de'ees..."
                        "Oromighna" -> "Madaallii Kustumii madaalaa jira..."
                        "Somalighna" -> "Wuxuu baarayaa xogta kastamka..."
                        "Tigreighna" -> "ጉምሩክ መረዳእታ ይምርምር ኣሎ..."
                        else -> "Consulting Customs DB..."
                    }
                    AgentStatus.SPEAKING -> when (activeLanguage) {
                        "Amharic" -> "በመናገር ላይ..."
                        "Wolaytaighna" -> "Haasayaydda de'ees..."
                        "Oromighna" -> "Deebii kennaa jira..."
                        "Somalighna" -> "Wuxuu ku celinayaa jawaabta..."
                        "Tigreighna" -> "ይዛረብ ኣሎ..."
                        else -> "Speaking response..."
                    }
                    AgentStatus.IDLE -> when (activeLanguage) {
                        "Amharic" -> "ለማውራት ማይኩን ይጫኑ"
                        "Wolaytaighna" -> "Haasayanaw mic qifite"
                        "Oromighna" -> "Gaaffii gaafachuuf maayikii cuqaasaa"
                        "Somalighna" -> "Taabo makarafoonka si aad u weydiiso su'aal"
                        "Tigreighna" -> "ንምዝራብ ማይክራፎን ይጸቅጡ"
                        else -> "Tap the mic to ask a question"
                    }
                },
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                color = if (agentStatus == AgentStatus.LISTENING) WaveActiveColor else BentoPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )

            // Direct Text Output for speaking
            if (agentStatus == AgentStatus.SPEAKING && chatMessages.isNotEmpty()) {
                val lastResponse = chatMessages.lastOrNull { it.role == "model" }?.text ?: ""
                Text(
                    text = lastResponse.take(120) + if (lastResponse.length > 120) "..." else "",
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                )
            }
        }

        // Quick Suggestion Chips
        if (agentStatus == AgentStatus.IDLE && !showChatLogs) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Quick Capacity Questions:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = BentoTextDark.copy(alpha = 0.5f),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val prompt1 = when (activeLanguage) {
                        "Amharic" -> "HS ኮድ ምንድነው?"
                        "Wolaytaighna" -> "HS Code aybee?"
                        "Oromighna" -> "Koodiin HS maali?"
                        "Somalighna" -> "Waa maxay HS Code?"
                        "Tigreighna" -> "ኮድ HS እንታይ እዩ?"
                        else -> "What is HS Code?"
                    }
                    val prompt2 = when (activeLanguage) {
                        "Amharic" -> "የጉምሩክ እሴት ምንድነው?"
                        "Wolaytaighna" -> "Customs keetta qommo?"
                        "Oromighna" -> "Tooftaan madaallii guddaan maali?"
                        "Somalighna" -> "Waa maxay habka ugu muhiimsan ee qiimaynta?"
                        "Tigreighna" -> "ቀንዲ ኣገባብ ዋጋ አተማመን እንታይ እዩ?"
                        else -> "Primary valuation method?"
                    }
                    OutlinedButton(
                        onClick = { viewModel.sendMessage(prompt1) },
                        border = BorderStroke(1.dp, BentoBorder),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = BentoPrimary),
                        modifier = Modifier.weight(1f).padding(end = 4.dp).testTag("quick_question_1")
                    ) {
                        Text(prompt1, fontSize = 11.sp, maxLines = 1, fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = { viewModel.sendMessage(prompt2) },
                        border = BorderStroke(1.dp, BentoBorder),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = BentoPrimary),
                        modifier = Modifier.weight(1f).padding(start = 4.dp).testTag("quick_question_2")
                    ) {
                        Text(prompt2, fontSize = 11.sp, maxLines = 1, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Collapsible Chat logs view
        AnimatedVisibility(visible = showChatLogs) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .padding(bottom = 8.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .border(1.dp, BentoBorder, RoundedCornerShape(20.dp))
            ) {
                if (chatMessages.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No conversation logs yet.", color = Color.Gray, fontSize = 12.sp)
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                    ) {
                        items(chatMessages) { msg ->
                            val isUser = msg.role == "user"
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(
                                            RoundedCornerShape(
                                                topStart = 16.dp,
                                                topEnd = 16.dp,
                                                bottomStart = if (isUser) 16.dp else 4.dp,
                                                bottomEnd = if (isUser) 4.dp else 16.dp
                                            )
                                        )
                                        .background(if (isUser) BentoPrimary else BentoBlueContainer)
                                        .border(
                                            width = 1.dp,
                                            color = if (isUser) Color.Transparent else BentoBorder.copy(alpha = 0.5f),
                                            shape = RoundedCornerShape(
                                                topStart = 16.dp,
                                                topEnd = 16.dp,
                                                bottomStart = if (isUser) 16.dp else 4.dp,
                                                bottomEnd = if (isUser) 4.dp else 16.dp
                                            )
                                        )
                                        .widthIn(max = 240.dp)
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        text = msg.text,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (isUser) Color.White else BentoTextDark
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Controls: Typing, Chat Log toggler
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { showChatLogs = !showChatLogs },
                modifier = Modifier.testTag("toggle_chat_logs")
            ) {
                Icon(
                    imageVector = if (showChatLogs) Icons.Default.KeyboardArrowDown else Icons.AutoMirrored.Filled.Chat,
                    contentDescription = "Show logs",
                    tint = BentoPrimary
                )
            }

            TextField(
                value = typedText,
                onValueChange = { typedText = it },
                placeholder = {
                    Text(
                        text = when (activeLanguage) {
                            "Amharic" -> "ጥያቄዎን እዚህ መጻፍ ይችላሉ..."
                            "Wolaytaighna" -> "Oyshaa haasayanaw xaafite..."
                            else -> "Type a question instead..."
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Gray
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp)
                    .border(1.dp, BentoBorder, RoundedCornerShape(24.dp))
                    .testTag("text_input_field"),
                shape = RoundedCornerShape(24.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                maxLines = 1,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
            )

            IconButton(
                onClick = {
                    if (typedText.isNotEmpty()) {
                        viewModel.sendMessage(typedText)
                        typedText = ""
                    }
                },
                modifier = Modifier.testTag("send_button"),
                enabled = typedText.isNotEmpty()
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Send",
                    tint = if (typedText.isNotEmpty()) BentoPrimary else Color.Gray
                )
            }
        }
    }
}

@Composable
fun AnimatedWaves(status: AgentStatus) {
    val infiniteTransition = rememberInfiniteTransition(label = "equalizer")
    
    val heightMultiplier1 by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 350, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eq1"
    )

    val heightMultiplier2 by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eq2"
    )

    val heightMultiplier3 by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eq3"
    )

    val rotationDegree by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotate"
    )

    if (status == AgentStatus.THINKING) {
        // Rotating circles when thinking
        Box(
            modifier = Modifier
                .size(200.dp)
                .scale(1.2f)
                .border(2.dp, Brush.sweepGradient(listOf(BentoPrimary, Color.Transparent)), CircleShape)
                .scale(rotationDegree / 360f * 0.2f + 0.9f)
        )
    } else {
        // Listening or Speaking waves
        val waveColor = if (status == AgentStatus.LISTENING) WaveActiveColor else BentoPrimary
        Row(
            modifier = Modifier
                .size(220.dp)
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val barsCount = 7
            for (i in 0 until barsCount) {
                val mult = when (i % 3) {
                    0 -> heightMultiplier1
                    1 -> heightMultiplier2
                    else -> heightMultiplier3
                }
                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .height(((30 + i * 15) * mult).dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(waveColor)
                )
            }
        }
    }
}

// ==========================================
// TAX CALCULATOR TAB
// ==========================================
@Composable
fun TaxCalculatorTab(viewModel: CustomsViewModel) {
    val calculationHistory by viewModel.calculationHistory.collectAsStateWithLifecycle()

    var itemName by remember { mutableStateOf("") }
    var hsCode by remember { mutableStateOf("") }
    var declaredValueText by remember { mutableStateOf("") }
    var freightAndInsuranceText by remember { mutableStateOf("") }
    
    // Standard rates
    var dutyRateSelected by remember { mutableStateOf(30f) }
    var exciseRateSelected by remember { mutableStateOf(0f) }
    var hasSurtax by remember { mutableStateOf(true) }
    var hasWithholding by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CustomsNavy),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Ethiopian Customs Tax Calculator",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        "Educational training simulator based on standard Customs Proclamations.",
                        color = CustomsGoldLight,
                        fontSize = 12.sp
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Calculation Inputs", fontWeight = FontWeight.Bold, fontSize = 14.sp)

                    OutlinedTextField(
                        value = itemName,
                        onValueChange = { itemName = it },
                        label = { Text("Cargo Description (e.g., Electronics)") },
                        modifier = Modifier.fillMaxWidth().testTag("calc_item_name"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = hsCode,
                        onValueChange = { hsCode = it },
                        label = { Text("HS Tariff Code (e.g., 8517.13.00)") },
                        modifier = Modifier.fillMaxWidth().testTag("calc_hs_code"),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    Row(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = declaredValueText,
                            onValueChange = { declaredValueText = it },
                            label = { Text("FOB Value (ETB)") },
                            modifier = Modifier.weight(1f).padding(end = 4.dp).testTag("calc_fob_value"),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                        )

                        OutlinedTextField(
                            value = freightAndInsuranceText,
                            onValueChange = { freightAndInsuranceText = it },
                            label = { Text("Freight/Ins. (ETB)") },
                            modifier = Modifier.weight(1f).padding(start = 4.dp).testTag("calc_freight"),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                        )
                    }

                    // Duty Rate Picker
                    Text("Customs Duty Tariff Rate (%): ${dutyRateSelected.toInt()}%", fontSize = 13.sp)
                    Slider(
                        value = dutyRateSelected,
                        onValueChange = { dutyRateSelected = it },
                        valueRange = 0f..35f,
                        steps = 6, // 0, 5, 10, 20, 30, 35
                        colors = SliderDefaults.colors(thumbColor = CustomsGold, activeTrackColor = CustomsNavy),
                        modifier = Modifier.testTag("calc_duty_slider")
                    )

                    // Excise Rate Picker
                    Text("Excise Tax Rate (%): ${exciseRateSelected.toInt()}%", fontSize = 13.sp)
                    Slider(
                        value = exciseRateSelected,
                        onValueChange = { exciseRateSelected = it },
                        valueRange = 0f..100f,
                        steps = 10,
                        colors = SliderDefaults.colors(thumbColor = CustomsGold, activeTrackColor = CustomsNavy),
                        modifier = Modifier.testTag("calc_excise_slider")
                    )

                    // Additional Taxes Checkboxes
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = hasSurtax,
                                onCheckedChange = { hasSurtax = it },
                                colors = CheckboxDefaults.colors(checkedColor = CustomsNavy),
                                modifier = Modifier.testTag("calc_surtax_check")
                            )
                            Text("Surtax (10%)", fontSize = 12.sp)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = hasWithholding,
                                onCheckedChange = { hasWithholding = it },
                                colors = CheckboxDefaults.colors(checkedColor = CustomsNavy),
                                modifier = Modifier.testTag("calc_withholding_check")
                            )
                            Text("Withholding (3%)", fontSize = 12.sp)
                        }
                    }

                    Button(
                        onClick = {
                            val fob = declaredValueText.toDoubleOrNull() ?: 0.0
                            val freight = freightAndInsuranceText.toDoubleOrNull() ?: 0.0
                            if (fob > 0.0) {
                                viewModel.calculateAndSaveTax(
                                    itemName = itemName,
                                    hsCode = hsCode,
                                    declaredValue = fob,
                                    freightAndInsurance = freight,
                                    dutyRate = dutyRateSelected.toDouble(),
                                    exciseRate = exciseRateSelected.toDouble(),
                                    hasSurtax = hasSurtax,
                                    hasWithholding = hasWithholding
                                )
                                // Clear inputs
                                itemName = ""
                                hsCode = ""
                                declaredValueText = ""
                                freightAndInsuranceText = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CustomsGold),
                        modifier = Modifier.fillMaxWidth().testTag("calculate_button"),
                        enabled = declaredValueText.isNotEmpty()
                    ) {
                        Text("Calculate & Save to History", color = CustomsNavy, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Calculation History list
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Calculation History", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                if (calculationHistory.isNotEmpty()) {
                    TextButton(
                        onClick = { viewModel.clearCalculations() },
                        modifier = Modifier.testTag("clear_calculations")
                    ) {
                        Text("Clear All", color = ErrorColor, fontSize = 12.sp)
                    }
                }
            }
        }

        if (calculationHistory.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Calculate, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.Gray)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No calculations saved yet.", fontSize = 13.sp, color = Color.Gray)
                        }
                    }
                }
            }
        } else {
            items(calculationHistory) { calc ->
                CalculationCard(calc = calc, onDelete = { viewModel.deleteCalculation(calc.id) })
            }
        }
    }
}

@Composable
fun CalculationCard(calc: CalculationHistory, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(calc.itemName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("HS Code: ${calc.hsCode}", fontSize = 12.sp, color = Color.Gray)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = ErrorColor)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Divider(color = MaterialTheme.colorScheme.surfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("CIF Value:", fontSize = 12.sp)
                Text("${String.format("%,.2f", calc.cifValue)} ETB", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Duty (${calc.dutyRate.toInt()}%):", fontSize = 12.sp)
                Text("${String.format("%,.2f", calc.dutyAmount)} ETB", fontSize = 12.sp)
            }

            if (calc.vatAmount > 0.0) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("VAT (15%):", fontSize = 12.sp)
                    Text("${String.format("%,.2f", calc.vatAmount)} ETB", fontSize = 12.sp)
                }
            }

            if (calc.surtaxAmount > 0.0) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Surtax (10%):", fontSize = 12.sp)
                    Text("${String.format("%,.2f", calc.surtaxAmount)} ETB", fontSize = 12.sp)
                }
            }

            if (calc.withholdingTaxAmount > 0.0) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Withholding (3%):", fontSize = 12.sp)
                    Text("${String.format("%,.2f", calc.withholdingTaxAmount)} ETB", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Total Tax Payable:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = CustomsNavy)
                Text(
                    "${String.format("%,.2f", calc.totalTaxPayable)} ETB",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = CustomsGold
                )
            }
        }
    }
}

// ==========================================
// CAPACITY QUIZ TAB
// ==========================================
@Composable
fun QuizTab(viewModel: CustomsViewModel) {
    val quizInProgress by viewModel.quizInProgress.collectAsStateWithLifecycle()
    val activeQuestionIndex by viewModel.currentQuizIndex.collectAsStateWithLifecycle()
    val selectedOptionIndex by viewModel.selectedOptionIndex.collectAsStateWithLifecycle()
    val answerChecked by viewModel.answerChecked.collectAsStateWithLifecycle()
    val currentQuizScore by viewModel.currentQuizScore.collectAsStateWithLifecycle()
    val quizResults by viewModel.quizResults.collectAsStateWithLifecycle()
    val activeLanguage by viewModel.activeLanguage.collectAsStateWithLifecycle()

    val isAmharic = activeLanguage == "Amharic"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (!quizInProgress) {
            // Welcome Header
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CustomsBlue),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (isAmharic) "የጉምሩክ ባለሙያ ብቃት ፈተና" else "Customs Officer Practice Exam",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = if (isAmharic) "እውቀትዎን ለመፈተሽ እና ለማሳደግ 5 ፈታኝ ጥያቄዎችን ይመልሱ።" else "Test your knowledge with 5 multiple choice questions on valuation, HS codes, laws and ethics.",
                            color = CustomsGoldLight,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { viewModel.startQuiz() },
                            colors = ButtonDefaults.buttonColors(containerColor = CustomsGold),
                            modifier = Modifier.testTag("start_quiz_button")
                        ) {
                            Text(
                                if (isAmharic) "የልምምድ ፈተና ጀምር" else "Start Practice Exam",
                                color = CustomsNavy,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // High Score list
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (isAmharic) "ያለፉ ውጤቶች" else "Exam Results History",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    if (quizResults.isNotEmpty()) {
                        TextButton(
                            onClick = { viewModel.clearQuizResults() },
                            modifier = Modifier.testTag("clear_quiz_results")
                        ) {
                            Text(if (isAmharic) "ሁሉንም አጥፋ" else "Clear All", color = ErrorColor)
                        }
                    }
                }
            }

            if (quizResults.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text(
                                if (isAmharic) "ምንም የተመዘገበ ውጤት የለም።" else "No exam history recorded yet.",
                                color = Color.Gray,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            } else {
                items(quizResults) { result ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(result.category, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                val date = SimpleDateFormat("MMM dd, yyyy - HH:mm", Locale.US).format(Date(result.timestamp))
                                Text(date, fontSize = 11.sp, color = Color.Gray)
                            }

                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (result.score >= 3) SuccessColor else ErrorColor
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    "${result.score}/${result.totalQuestions}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

        } else {
            // Active Quiz View
            val currentQuestion = viewModel.customsQuestions[activeQuestionIndex]
            val totalQuestions = viewModel.customsQuestions.size

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${if (isAmharic) "ጥያቄ" else "Question"} ${activeQuestionIndex + 1} / $totalQuestions",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = CustomsNavy
                    )
                    Text(
                        "${if (isAmharic) "ውጤት" else "Score"}: $currentQuizScore",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                LinearProgressIndicator(
                    progress = { (activeQuestionIndex + 1).toFloat() / totalQuestions.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = CustomsGold,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (isAmharic) currentQuestion.category else currentQuestion.category,
                            color = CustomsGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        Text(
                            text = if (isAmharic) currentQuestion.questionAmharic else currentQuestion.questionEnglish,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            lineHeight = 22.sp
                        )
                    }
                }
            }

            val options = if (isAmharic) currentQuestion.optionsAmharic else currentQuestion.optionsEnglish
            options.forEachIndexed { idx, option ->
                item {
                    val isSelected = selectedOptionIndex == idx
                    val isCorrectIdx = currentQuestion.correctOptionIndex == idx
                    val cardBgColor = when {
                        answerChecked && isCorrectIdx -> SuccessColor.copy(alpha = 0.2f)
                        answerChecked && isSelected && !isCorrectIdx -> ErrorColor.copy(alpha = 0.2f)
                        isSelected -> CustomsBlue.copy(alpha = 0.1f)
                        else -> MaterialTheme.colorScheme.surface
                    }
                    val borderStroke = when {
                        answerChecked && isCorrectIdx -> BorderStroke(2.dp, SuccessColor)
                        answerChecked && isSelected && !isCorrectIdx -> BorderStroke(2.dp, ErrorColor)
                        isSelected -> BorderStroke(2.dp, CustomsBlue)
                        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectQuizOption(idx) }
                            .testTag("quiz_option_$idx"),
                        colors = CardDefaults.cardColors(containerColor = cardBgColor),
                        border = borderStroke
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { viewModel.selectQuizOption(idx) },
                                colors = RadioButtonDefaults.colors(selectedColor = CustomsNavy),
                                enabled = !answerChecked
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = option, fontSize = 14.sp)
                        }
                    }
                }
            }

            // Explanation / Results Feedback
            if (answerChecked) {
                item {
                    val isCorrect = selectedOptionIndex == currentQuestion.correctOptionIndex
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isCorrect) SuccessColor.copy(alpha = 0.1f) else ErrorColor.copy(alpha = 0.1f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                    contentDescription = null,
                                    tint = if (isCorrect) SuccessColor else ErrorColor
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isCorrect) {
                                        if (isAmharic) "ትክክል ነው!" else "Correct!"
                                    } else {
                                        if (isAmharic) "ትክክል አይደለም!" else "Incorrect Answer!"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = if (isCorrect) SuccessColor else ErrorColor
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (isAmharic) currentQuestion.explanationAmharic else currentQuestion.explanationEnglish,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            // Submit / Next Buttons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { viewModel.resetQuiz() },
                        modifier = Modifier.testTag("quit_quiz")
                    ) {
                        Text(if (isAmharic) "ተው" else "Quit Exam", color = ErrorColor)
                    }

                    if (!answerChecked) {
                        Button(
                            onClick = { viewModel.submitQuizAnswer() },
                            colors = ButtonDefaults.buttonColors(containerColor = CustomsNavy),
                            enabled = selectedOptionIndex != null,
                            modifier = Modifier.testTag("submit_button")
                        ) {
                            Text(
                                if (isAmharic) "መልስ አረጋግጥ" else "Verify Answer",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Button(
                            onClick = { viewModel.nextQuizQuestion() },
                            colors = ButtonDefaults.buttonColors(containerColor = CustomsGold),
                            modifier = Modifier.testTag("next_button")
                        ) {
                            Text(
                                if (isAmharic) "ቀጣይ ጥያቄ" else "Next Question",
                                color = CustomsNavy,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// PROFILE / MANAGER TAB
// ==========================================
@Composable
fun ProfileTab(
    viewModel: CustomsViewModel,
    onOpenUrl: (String) -> Unit,
    onDialPhone: (String) -> Unit,
    onSendEmail: (String) -> Unit
) {
    val activeLanguage by viewModel.activeLanguage.collectAsStateWithLifecycle()
    val isAmharic = activeLanguage == "Amharic"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Grid Row 1 (Manager & Languages)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Manager Card
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(180.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White)
                        .border(1.dp, BentoBorder, RoundedCornerShape(24.dp))
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = if (isAmharic) "ምክትል ሥራ አስኪያጅ" else "VICE MANAGER",
                                color = BentoPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "GIRMA HAILE BUNARO",
                                color = BentoTextDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                lineHeight = 18.sp
                            )
                        }
                        
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFBAF3FF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "GH",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoPrimary
                            )
                        }
                    }
                }

                // Languages Card
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(180.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(BentoPurpleContainer)
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🗣️", fontSize = 18.sp)
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.4f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (isAmharic) "3 ቋንቋ" else "TRILINGUAL",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BentoTextDark
                                )
                            }
                        }
                        
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Amharic", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = BentoTextDark)
                            Text("English", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = BentoTextDark)
                            Text("Wolaytaighna", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = BentoTextDark)
                        }
                    }
                }
            }
        }

        // Grid Row 2 (WhatsApp, Telegram, Email)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // WhatsApp
                Box(
                    modifier = Modifier
                        .weight(0.25f)
                        .height(75.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(BentoWhatsapp)
                        .clickable { onOpenUrl("https://wa.me/251982422266") }
                        .testTag("whatsapp_girma"),
                    contentAlignment = Alignment.Center
                ) {
                    Text("💬", fontSize = 24.sp)
                }

                // Telegram
                Box(
                    modifier = Modifier
                        .weight(0.25f)
                        .height(75.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(BentoTelegram)
                        .clickable { onOpenUrl("https://t.me/+251982422266") }
                        .testTag("telegram_girma"),
                    contentAlignment = Alignment.Center
                ) {
                    Text("✈️", fontSize = 24.sp)
                }

                // Email
                Box(
                    modifier = Modifier
                        .weight(0.5f)
                        .height(75.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(BentoEmailBg)
                        .clickable { onSendEmail("girmahb1979@gmail.com") }
                        .testTag("email_girma_1")
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("✉️", fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(verticalArrangement = Arrangement.Center) {
                            Text(
                                if (isAmharic) "ዋና ኢሜይል" else "EMAIL OFFICIAL",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                "girmahb1979@gmail.com",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Grid Row 3 (Capacity Stats / Support Availability Banner)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(BentoRedContainer)
                    .clickable { onDialPhone("+251982422266") }
                    .testTag("call_girma")
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(BentoRedText),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("⚡", color = Color.White, fontSize = 14.sp)
                        }
                        Column(verticalArrangement = Arrangement.Center) {
                            Text(
                                text = if (isAmharic) "የድጋፍ ሰዓታት" else "SUPPORT AVAILABILITY",
                                color = BentoRedTextDark,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isAmharic) "የቅርንጫፍ የሥራ ሰዓት: 08:30 - 17:30" else "Branch Office Hours: 08:30 - 17:30",
                                color = BentoRedText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    Text(
                        text = "+251",
                        color = BentoRedText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        // Grid Row 4 (Alternative Contact & About)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White)
                    .border(1.dp, BentoBorder, RoundedCornerShape(24.dp))
                    .padding(16.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSendEmail("girmaiclogic2018@gmail.com") }
                            .testTag("email_girma_2")
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(BentoPurpleContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = BentoPrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isAmharic) "ተለዋጭ ኢሜይል" else "Alternative Email",
                                color = Color.Gray,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "girmaiclogic2018@gmail.com",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = BentoTextDark
                            )
                        }
                    }
                    
                    HorizontalDivider(
                        color = BentoBorder,
                        thickness = 1.dp,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                    
                    Text(
                        text = if (isAmharic) "ስለ ድሬዳዋ ጉምሩክ ቅርንጫፍ" else "About DireDawa Customs Branch",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = BentoPrimary,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Text(
                        text = if (isAmharic) {
                            "የድሬዳዋ ጉምሩክ ቅርንጫፍ ጽሕፈት ቤት በምስራቅ ኢትዮጵያ የሚገኝ ቁልፍ የንግድ መተላለፊያ ማዕከል ነው። የዕውቀት ግንባታ መምሪያው መኮንኖችን በህግጋት፣ ታሪፍ፣ ዕቃዎች አሰያየምና ስነ-ምግባር በማሰልጠን ብቃታቸውን ለማሳደግ በምክትል ሥራ አስኪያጁ ግርማ ኃይሌ ቡናሮ መሪነት ይሰራል ።"
                        } else {
                            "The DireDawa Customs Branch office is a vital gateway of international trade in Eastern Ethiopia. The Capacity Building Department, led by Vice Manager Girma Haile Bunaro, focuses on elevating customs compliance, officer integrity, and tariff classification precision."
                        },
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = BentoTextDark.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}
