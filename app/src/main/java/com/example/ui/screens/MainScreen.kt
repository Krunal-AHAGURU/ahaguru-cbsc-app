package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.VideoItem
import com.example.data.VideoRepository

enum class BottomTab {
    HOME, LEARN, LIBRARY, PROFILE
}

@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    var selectedTab by remember { mutableStateOf(BottomTab.LEARN) } // Matches screenshot (active is Learn)
    var selectedVideo by remember { mutableStateOf<VideoItem?>(null) }

    // Double check back presses
    BackHandler(enabled = selectedVideo != null) {
        selectedVideo = null
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            // Respect safe navigation bar padding insets
            NavigationBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .testTag("app_bottom_bar"),
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                tonalElevation = 8.dp
            ) {
                // Tab 1: Home
                NavigationBarItem(
                    selected = selectedTab == BottomTab.HOME,
                    onClick = {
                        selectedTab = BottomTab.HOME
                        selectedVideo = null
                    },
                    icon = { Icon(Icons.Filled.Home, contentDescription = "Home icon link") },
                    label = { Text("Home", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag("bottom_tab_home")
                )

                // Tab 2: Learn
                NavigationBarItem(
                    selected = selectedTab == BottomTab.LEARN,
                    onClick = { selectedTab = BottomTab.LEARN },
                    icon = { Icon(Icons.Filled.PlayCircle, contentDescription = "Learn icon link") },
                    label = { Text("Learn", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag("bottom_tab_learn")
                )

                // Tab 3: Library
                NavigationBarItem(
                    selected = selectedTab == BottomTab.LIBRARY,
                    onClick = {
                        selectedTab = BottomTab.LIBRARY
                        selectedVideo = null
                    },
                    icon = { Icon(Icons.Filled.MenuBook, contentDescription = "Library icon link") },
                    label = { Text("Library", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag("bottom_tab_library")
                )

                // Tab 4: Profile
                NavigationBarItem(
                    selected = selectedTab == BottomTab.PROFILE,
                    onClick = {
                        selectedTab = BottomTab.PROFILE
                        selectedVideo = null
                    },
                    icon = { Icon(Icons.Filled.Person, contentDescription = "Profile icon link") },
                    label = { Text("Profile", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag("bottom_tab_profile")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "Primary tab screen switch animation"
            ) { tab ->
                when (tab) {
                    BottomTab.LEARN -> {
                        val video = selectedVideo
                        if (video != null) {
                            VideoDetailScreen(
                                videoItem = video,
                                onBackClicked = { selectedVideo = null }
                            )
                        } else {
                            VideoLobbyScreen(
                                onVideoSelected = { videoItem ->
                                    selectedVideo = videoItem
                                }
                            )
                        }
                    }
                    BottomTab.HOME -> {
                        HomeScreenDashboard(onWatchVideoTapped = {
                            selectedVideo = VideoRepository.videoList.firstOrNull()
                            selectedTab = BottomTab.LEARN
                        })
                    }
                    BottomTab.LIBRARY -> {
                        LibraryScreenOutline()
                    }
                    BottomTab.PROFILE -> {
                        ProfileScreenStatistics()
                    }
                }
            }
        }
    }
}

// ==========================================
// MOCK SUPPORT BOARDS: HOME, LIBRARY, PROFILE
// ==========================================

// 1. HOME DASHBOARD
@Composable
fun HomeScreenDashboard(
    onWatchVideoTapped: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF7F9FB))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome and streak overview
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF070235))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "READY FOR JEE & CBSE BOARDS?",
                        color = Color(0xFF767AFF),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "Physics Concept Cheatsheet Booster",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Revise equations, solve interactive quizzes, and seek directly inside lecture streams.",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Button(
                        onClick = onWatchVideoTapped,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF767AFF)),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text("RESUME REVISION SESSION", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        // Daily equation card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "EQUATION OF THE DAY",
                        color = Color(0xFF767AFF),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                    
                    Text(
                        text = "Centripetal Acceleration (a_c)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF191C1E)
                    )
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFD5E3FC), RoundedCornerShape(12.dp))
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "a_c = v² / r = ω² * r",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF070235)
                        )
                    }
                    
                    Text(
                        text = "Where 'v' is tangential velocity, 'ω' is angular velocity, and 'r' is curvature radius. Centripetal acceleration always acts radially inward toward the circular center.",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        // Checklist guidelines
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "YOUR REVISION PROGRESS CHECKLIST",
                        color = Color(0xFF070235),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    ProgressRow(label = "Dynamics: Force vectors review", progress = 1f)
                    ProgressRow(label = "Kinematics: Arc-length calculations", progress = 0.8f)
                    ProgressRow(label = "Thermodynamics: Entropy & isothermal formulas", progress = 0.4f)
                }
            }
        }
    }
}

@Composable
fun ProgressRow(label: String, progress: Float) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, fontSize = 13.sp, color = Color(0xFF191C1E))
            Text(text = "${(progress * 100).toInt()}% completed", fontSize = 11.sp, color = Color.Gray)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { progress },
            color = if (progress == 1f) Color(0xFF2E7D32) else Color(0xFF767AFF),
            trackColor = Color(0xFFECEEF0),
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
        )
    }
}

// 2. LIBRARY SCREEN
@Composable
fun LibraryScreenOutline(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF7F9FB))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Formulary & Revision Library",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF070235)
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("SAVED CHEATSHEETS", fontWeight = FontWeight.Bold, color = Color(0xFF767AFF), fontSize = 11.sp)
                    SavedNotesRow(title = "Rotational Mechanics: Centripetal force balance", savedDate = "Saved 2 days ago")
                    SavedNotesRow(title = "Calorimetry: First Law equation sheet", savedDate = "Saved yesterday")
                    SavedNotesRow(title = "Thermodynamics: State transformations", savedDate = "Saved 1 week ago")
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("BOOKMARKED FORMULAS", fontWeight = FontWeight.Bold, color = Color(0xFF767AFF), fontSize = 11.sp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFD5E3FC).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "v = r * ω (linear-angular linkage)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF070235)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFD5E3FC).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "F = m * v² / r (centripetal force balance)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF070235)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SavedNotesRow(title: String, savedDate: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF191C1E))
            Text(text = savedDate, fontSize = 11.sp, color = Color.Gray)
        }
        Icon(
            imageVector = Icons.Filled.Star,
            contentDescription = "Saved Bookmark Icon",
            tint = Color(0xFFF2994A),
            modifier = Modifier.size(18.dp)
        )
    }
}

// 3. PROFILE SCREEN
@Composable
fun ProfileScreenStatistics(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF7F9FB))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Scholar Avatar Card
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(Color(0xFF070235)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "KS",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Text(
            text = "Krunal Scholar",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF070235)
        )
        Text(
            text = "Preparing for: CBSE Boards / NEET",
            fontSize = 13.sp,
            color = Color.Gray
        )

        Divider(color = Color(0xFFC8C5D0).copy(alpha = 0.5f))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "ACADEMIC SUMMARY TRACKING",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF767AFF),
                    fontSize = 11.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Total study milestones completed:", fontSize = 13.sp, color = Color.Gray)
                    Text("28 revisions", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF191C1E))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Active study hours:", fontSize = 13.sp, color = Color.Gray)
                    Text("18.5 hours", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF191C1E))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Average quiz precision rating:", fontSize = 13.sp, color = Color.Gray)
                    Text("84.2% accuracy", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                }
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        Text(
            text = "App version 2.0.1 (Stable Release)",
            fontSize = 11.sp,
            color = Color.LightGray,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 80.dp)
        )
    }
}
