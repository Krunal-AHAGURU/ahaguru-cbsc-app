package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.components.VideoPlayerView
import kotlinx.coroutines.launch

enum class DetailTab {
    SUMMARY, MCQ, QA, MIND_MAP, TRANSCRIPT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoDetailScreen(
    videoItem: VideoItem,
    onBackClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(DetailTab.SUMMARY) }
    var currentProgressMs by remember { mutableStateOf(0L) }
    var seekTargetMs by remember { mutableStateOf<Long?>(null) }
    
    // Scopes and states
    val coroutineScope = rememberCoroutineScope()
    
    // Core physics databases custom built for each video
    val transcriptList = remember(videoItem.id) { VideoRepository.getTranscriptForVideo(videoItem.id) }
    val chapterSummary = remember(videoItem.id) { VideoRepository.getSummaryForVideo(videoItem.id) }
    val mcqList = remember(videoItem.id) { VideoRepository.getMCQForVideo(videoItem.id) }
    val qaList = remember(videoItem.id) { VideoRepository.getQandAForVideo(videoItem.id) }
    val mindMapNode = remember(videoItem.id) { VideoRepository.getMindMapForVideo(videoItem.id) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        // CBSE Physics top app bar standard
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                IconButton(onClick = onBackClicked, modifier = Modifier.testTag("back_button_lobby")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back back arrow navigation row",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CBSE Physics Exam",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = videoItem.title,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
            
            IconButton(onClick = { /* Additional settings context menu */ }) {
                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = "More Options Vert",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Active Video Player card structure
        VideoPlayerView(
            videoItem = videoItem,
            onVideoTimeUpdated = { currentMs ->
                currentProgressMs = currentMs
            },
            currentTimeSeekTrigger = seekTargetMs,
            onSeekHandled = { seekTargetMs = null }
        )

        // Horizontal navigation tabs capsule (Summary, MCQ, Q&A, Mind Map, Transcript)
        // Highly modeled identically to mockup layouts using baby blue circles with deep indigo/navy selection indicators.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(vertical = 12.dp, horizontal = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Layout 1: Summary
                TabItemCapsule(
                    label = "Summary",
                    imageVector = Icons.Filled.Article,
                    isActive = activeTab == DetailTab.SUMMARY,
                    onClick = { activeTab = DetailTab.SUMMARY }
                )

                // Layout 2: MCQ
                TabItemCapsule(
                    label = "MCQ",
                    imageVector = Icons.Filled.Quiz,
                    isActive = activeTab == DetailTab.MCQ,
                    onClick = { activeTab = DetailTab.MCQ }
                )

                // Layout 3: Q&A
                TabItemCapsule(
                    label = "Q&A",
                    imageVector = Icons.Filled.Forum,
                    isActive = activeTab == DetailTab.QA,
                    onClick = { activeTab = DetailTab.QA }
                )

                // Layout 4: Mind Map
                TabItemCapsule(
                    label = "Mind Map",
                    imageVector = Icons.Filled.AccountTree,
                    isActive = activeTab == DetailTab.MIND_MAP,
                    onClick = { activeTab = DetailTab.MIND_MAP }
                )

                // Layout 5: Transcript
                TabItemCapsule(
                    label = "Transcript",
                    imageVector = Icons.Filled.ClosedCaption,
                    isActive = activeTab == DetailTab.TRANSCRIPT,
                    onClick = { activeTab = DetailTab.TRANSCRIPT }
                )
            }
        }

        Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), thickness = 1.dp)

        // Dynamic Interactive Canvas Body
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "Detail tab contents switcher anim"
            ) { targetTab ->
                when (targetTab) {
                    DetailTab.SUMMARY -> {
                        SummaryTabCanvas(chapterSummary = chapterSummary)
                    }
                    DetailTab.MCQ -> {
                        McqTabCanvas(mcqList = mcqList)
                    }
                    DetailTab.QA -> {
                        QaTabCanvas(qaList = qaList)
                    }
                    DetailTab.MIND_MAP -> {
                        MindMapTabCanvas(rootNode = mindMapNode)
                    }
                    DetailTab.TRANSCRIPT -> {
                        TranscriptTabCanvas(
                            transcriptList = transcriptList,
                            currentProgressMs = currentProgressMs,
                            onLineTapped = { targetMs ->
                                seekTargetMs = targetMs
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TabItemCapsule(
    label: String,
    imageVector: androidx.compose.ui.graphics.vector.ImageVector,
    isActive: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .clickable { onClick() }
            .testTag("tab_navigation_$label")
    ) {
        Box(
            modifier = Modifier
                .size(width = 62.dp, height = 38.dp)
                .clip(CircleShape)
                .background(
                    if (isActive) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = imageVector,
                contentDescription = label,
                tint = if (isActive) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
            color = if (isActive) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ==========================================
// CANVASES FOR INDIVIDUAL DETAIL SECTIONS
// ==========================================

// 1. SUMMARY CANVAS
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SummaryTabCanvas(chapterSummary: ChapterSummary) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("summary_content_area")
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(24.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Headline Title
                Text(
                    text = chapterSummary.heading,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF070235),
                    lineHeight = 28.sp
                )

                // Render Summary list bullets
                chapterSummary.bullets.forEach { bullet ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 8.dp)
                                .size(6.dp)
                                .background(Color(0xFF767AFF), CircleShape)
                        )
                        Text(
                            text = bullet,
                            fontSize = 14.sp,
                            color = Color(0xFF47464F),
                            lineHeight = 22.sp
                        )
                    }
                }

                // Highlight Formula Box layout if defined
                chapterSummary.formulaBox?.let { formula ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFD5E3FC).copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                            .border(
                                border = BorderStroke(1.dp, Color(0xFF767AFF).copy(alpha = 0.3f)),
                                shape = RoundedCornerShape(16.dp)
                            )
                    ) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            // Thick Formula Box Left Stripe Accent
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(60.dp)
                                    .background(Color(0xFF767AFF), RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp))
                                    .align(Alignment.CenterVertically)
                            )
                            
                            Text(
                                text = formula,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF070235),
                                modifier = Modifier.padding(16.dp),
                                lineHeight = 20.sp
                            )
                        }
                    }
                }

                // Footer footnote explanation
                chapterSummary.explanationFootnote?.let { footnote ->
                    Text(
                        text = footnote,
                        fontSize = 12.sp,
                        color = Color.Gray,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        // Render Tag Labels at bottom of summary sheets
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(24.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "RELEVANT SUBJECT CODES",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF070235),
                    letterSpacing = 0.5.sp
                )
                
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    chapterSummary.tags.forEach { tag ->
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFD5E3FC), RoundedCornerShape(20.dp))
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = tag,
                                color = Color(0xFF070235),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// 2. MCQ / QUIZ PRACTICE CANVAS
@Composable
fun McqTabCanvas(mcqList: List<MCQItem>) {
    var activeIdx by remember { mutableStateOf(0) }
    var selectedOptionIdx by remember { mutableStateOf<Int?>(null) }
    var isSubmitted by remember { mutableStateOf(false) }

    val currentQuiz = mcqList.getOrNull(activeIdx) ?: return

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("mcq_content_area")
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Question Body card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PRACTICE QUESTION ${activeIdx + 1} OF ${mcqList.size}",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "+ 4 marks",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(
                        text = currentQuiz.question,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 24.sp
                    )
                }
            }
        }

        // List of Options
        items(currentQuiz.options.size) { optionIdx ->
            val optionText = currentQuiz.options[optionIdx]
            val isSelected = selectedOptionIdx == optionIdx
            val isCorrect = optionIdx == currentQuiz.correctIndex

            val backgroundColor = when {
                isSubmitted && isCorrect -> Color(0xFFE2F4E3) // Correct in Green
                isSubmitted && isSelected && !isCorrect -> Color(0xFFFFEAEA) // Incorrect selected in Red
                isSelected -> MaterialTheme.colorScheme.secondaryContainer // Normal selected in brand lavender
                else -> Color.White
            }

            val strokeColor = when {
                isSubmitted && isCorrect -> Color(0xFF4CAF50)
                isSubmitted && isSelected && !isCorrect -> Color(0xFFF44336)
                isSelected -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.outlineVariant
            }

            val optionLetter = when (optionIdx) {
                0 -> "A"
                1 -> "B"
                2 -> "C"
                else -> "D"
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !isSubmitted) {
                        selectedOptionIdx = optionIdx
                    }
                    .testTag("quiz_option_$optionLetter"),
                color = backgroundColor,
                border = BorderStroke(1.dp, strokeColor),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Circle letter index bubble
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(
                                if (isSelected || (isSubmitted && isCorrect)) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = optionLetter,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected || (isSubmitted && isCorrect)) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Text(
                        text = optionText,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Action panel (Submit / Next)
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!isSubmitted) {
                    Button(
                        onClick = {
                            if (selectedOptionIdx != null) isSubmitted = true
                        },
                        enabled = selectedOptionIdx != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("submit_quiz_button"),
                        shape = RoundedCornerShape(26.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("SUBMIT RESPONSE", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                } else {
                    // Show Feedback Explanation Panel
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (selectedOptionIdx == currentQuiz.correctIndex) Color(0xFFE2F4E3) else Color(0xFFFFDAD6)
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (selectedOptionIdx == currentQuiz.correctIndex) "CORRECT ANSWER!" else "INCORRECT RESPONSE",
                                fontWeight = FontWeight.Bold,
                                color = if (selectedOptionIdx == currentQuiz.correctIndex) Color(0xFF2E7D32) else Color(0xFFC62828),
                                fontSize = 12.sp
                            )
                            Text(
                                text = currentQuiz.explanation,
                                fontSize = 13.sp,
                                color = Color(0xFF191C1E),
                                lineHeight = 18.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            if (activeIdx < mcqList.size -1) {
                                activeIdx += 1
                                selectedOptionIdx = null
                                isSubmitted = false
                            } else {
                                // Wrap around
                                activeIdx = 0
                                selectedOptionIdx = null
                                isSubmitted = false
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("next_quiz_button"),
                        shape = RoundedCornerShape(26.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF767AFF))
                    ) {
                        Text(
                            text = if (activeIdx < mcqList.size - 1) "NEXT QUIZ QUESTION" else "RESET PRACTICE TEST",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

// 3. Q&A ACCORDION CANVAS
@Composable
fun QaTabCanvas(qaList: List<QandAItem>) {
    var expandedIdx by remember { mutableStateOf(0) } // Default expand Question 1 in mockup style

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("qa_content_area")
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(qaList.size) { qIdx ->
            val qa = qaList[qIdx]
            val isExpanded = expandedIdx == qIdx

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(24.dp))
                    .border(
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isExpanded) Color(0xFF767AFF) else Color(0xFFC8C5D0).copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .clip(RoundedCornerShape(24.dp))
            ) {
                // Header row toggle trigger
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            expandedIdx = if (isExpanded) -1 else qIdx
                        }
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = qa.question,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isExpanded) Color(0xFF070235) else Color(0xFF191C1E),
                        modifier = Modifier.weight(1f),
                        lineHeight = 22.sp
                    )
                    
                    Icon(
                        imageVector = if (isExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = "Expand Indicator",
                        tint = if (isExpanded) Color(0xFF767AFF) else Color.Gray,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Expanded canvas details
                AnimatedVisibility(
                    visible = isExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = qa.answer,
                            fontSize = 14.sp,
                            color = Color(0xFF47464F),
                            lineHeight = 22.sp
                        )

                        // Highlight box formula
                        qa.formula?.let { formula ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFD5E3FC).copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                                    .border(
                                        border = BorderStroke(1.dp, Color(0xFF767AFF).copy(alpha = 0.2f)),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                            ) {
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    Box(
                                        modifier = Modifier
                                            .width(4.dp)
                                            .height(44.dp)
                                            .background(Color(0xFF767AFF), RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp))
                                            .align(Alignment.CenterVertically)
                                    )
                                    Text(
                                        text = formula,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF070235),
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 4. MIND MAP VISUAL CANVAS
@Composable
fun MindMapTabCanvas(rootNode: MindMapNode) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("mindmap_content_area")
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(24.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountTree,
                        contentDescription = "Mind Map root",
                        tint = Color(0xFF767AFF)
                    )
                    Text(
                        text = rootNode.label,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF070235)
                    )
                }

                rootNode.items.forEach { bullet ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(start = 12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .size(4.dp)
                                .background(Color.Gray, CircleShape)
                        )
                        Text(bullet, fontSize = 13.sp, color = Color.Gray)
                    }
                }
            }
        }

        // Render sub nodes
        items(rootNode.subNodes.size) { sIdx ->
            val sub = rootNode.subNodes[sIdx]
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFECEEF0))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "CONCEPT LEVEL ${sIdx + 1}: " + sub.label.uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF767AFF),
                        letterSpacing = 0.5.sp
                    )

                    sub.items.forEach { bullet ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 8.dp)
                                    .size(5.dp)
                                    .background(Color(0xFFD5E3FC), CircleShape)
                                    .border(1.dp, Color(0xFF767AFF), CircleShape)
                            )
                            Text(
                                text = bullet,
                                fontSize = 13.sp,
                                color = Color(0xFF191C1E),
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// 5. INTERACTIVE TRANSCRIPT PATH TIMELINE
@Composable
fun TranscriptTabCanvas(
    transcriptList: List<TranscriptLine>,
    currentProgressMs: Long,
    onLineTapped: (Long) -> Unit
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // Determine currently active index based on ExoPlayer media progress
    val activeIndex = remember(transcriptList, currentProgressMs) {
        var matched = 0
        for (i in transcriptList.indices) {
            if (currentProgressMs >= transcriptList[i].milliseconds) {
                matched = i
            }
        }
        matched
    }

    // Auto-scroll timeline to active segment smoothly
    LaunchedEffect(activeIndex) {
        if (activeIndex >= 0 && transcriptList.isNotEmpty()) {
            coroutineScope.launch {
                listState.animateScrollToItem(activeIndex)
            }
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .testTag("transcript_content_area")
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Horizontal tabs indicating Segments or Transcript (mock layout support)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { /* segments mock click */ },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("Segments", color = Color.Gray, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                
                Column {
                    Text("Transcript", color = Color(0xFF070235), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Box(modifier = Modifier.size(width = 64.dp, height = 3.dp).background(Color(0xFF070235)))
                }
            }
        }

        items(transcriptList.size) { idx ->
            val transcriptLine = transcriptList[idx]
            val isActive = idx == activeIndex

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (isActive) Color.White else Color.Transparent
                    )
                    .clickable {
                        onLineTapped(transcriptLine.milliseconds)
                    }
                    .border(
                        border = BorderStroke(
                            width = if (isActive) 1.5.dp else 0.dp,
                            color = if (isActive) Color(0xFF070235) else Color.Transparent
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(16.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    // Left timestamp text
                    Text(
                        text = transcriptLine.timestamp,
                        color = if (isActive) Color(0xFF070235) else Color.Gray,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )

                    // Transcript Text box. Tapping triggers arrow indicator
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = transcriptLine.text,
                            color = if (isActive) Color(0xFF070235) else Color(0xFF47464F),
                            fontSize = 14.sp,
                            fontWeight = if (isActive) FontWeight.Medium else FontWeight.Normal,
                            lineHeight = 22.sp
                        )
                    }

                    if (isActive) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(Color(0xFF767AFF), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ArrowForward,
                                contentDescription = "Active arrow point",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
