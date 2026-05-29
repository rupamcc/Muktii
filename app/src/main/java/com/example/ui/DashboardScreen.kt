package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Craving
import com.example.data.QuitSession
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.min

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(viewModel: QuitViewModel) {
    val context = LocalContext.current

    // Gather states from ViewModel
    val elapsedMs by viewModel.elapsedTimeMs.collectAsStateWithLifecycle()
    val userName by viewModel.userName.collectAsStateWithLifecycle()
    val dailyCigs by viewModel.dailyCigarettes.collectAsStateWithLifecycle()
    val cigPrice by viewModel.pricePerCigarette.collectAsStateWithLifecycle()
    val currency by viewModel.currencySymbol.collectAsStateWithLifecycle()
    val quitTime by viewModel.quitTimestamp.collectAsStateWithLifecycle()

    val cravings by viewModel.cravingsList.collectAsStateWithLifecycle()
    val sessions by viewModel.quitSessionsList.collectAsStateWithLifecycle()

    val aiAdvice by viewModel.aiRecommendation.collectAsStateWithLifecycle()
    val aiLoading by viewModel.aiLoading.collectAsStateWithLifecycle()

    // Tab state (0 = Dashboard, 1 = Health, 2 = Craving, 3 = Info/Dev)
    var selectedTab by remember { mutableIntStateOf(0) }

    // Dialog sheets states
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showRelapseDialog by remember { mutableStateOf(false) }
    var showCravingLogDialog by remember { mutableStateOf(false) }

    // Bold Typography Style Palette (Clean Pale Green Light Theme)
    val backgroundColor = Color(0xFFF7F9F2) // Light Sage grey canvas
    val accentColor = Color(0xFF386B40) // Forest Green
    val badgeBackground = Color(0xFFD7E8CD) // Sage green container badge
    val textPrimary = Color(0xFF1A1C19) // near-black high-contrast text
    val textSecondary = Color(0xFF424940) // Muted sage/slate text

    // Math calculations based on actual elapsed time
    val daysQuit = elapsedMs.toDouble() / (24 * 3600 * 1000.0)
    val safeDays = if (daysQuit < 0) 0.0 else daysQuit

    val cigarettesAvoided = (safeDays * dailyCigs).toInt()
    val moneySaved = (cigarettesAvoided * cigPrice).toDouble() // Fixed type safety
    val lifeMinutesRegained = cigarettesAvoided * 11

    // Parse time components
    val totalSeconds = (elapsedMs / 1000).coerceAtLeast(0)
    val seconds = totalSeconds % 60
    val totalMinutes = totalSeconds / 60
    val minutes = totalMinutes % 60
    val totalHours = totalMinutes / 60
    val hours = totalHours % 24
    val days = totalHours / 24

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Muktii / মুক্তি",
                            color = textPrimary,
                            fontWeight = FontWeight.Black,
                            fontSize = 25.sp,
                            letterSpacing = (-0.5).sp
                        )
                        Text(
                            text = "Tobacco-Free Life Tracker",
                            color = accentColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showSettingsDialog = true },
                        modifier = Modifier.testTag("settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = textPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = backgroundColor,
                    titleContentColor = textPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                contentColor = textPrimary,
                tonalElevation = 8.dp,
                modifier = Modifier.border(1.dp, Color(0xFF72796F).copy(alpha = 0.12f))
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Dashboard") }, // Core Icon
                    label = { Text("মূল ট্র্যাকার", fontSize = 10.sp, fontWeight = FontWeight.Black) },
                    modifier = Modifier.testTag("tab_dashboard"),
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = textPrimary,
                        unselectedIconColor = textSecondary,
                        selectedTextColor = textPrimary,
                        unselectedTextColor = textSecondary,
                        indicatorColor = badgeBackground
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Favorite, contentDescription = "Health") }, // Core Icon
                    label = { Text("স্বাস্থ্য পুনরুদ্ধার", fontSize = 10.sp, fontWeight = FontWeight.Black) },
                    modifier = Modifier.testTag("tab_health"),
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = textPrimary,
                        unselectedIconColor = textSecondary,
                        selectedTextColor = textPrimary,
                        unselectedTextColor = textSecondary,
                        indicatorColor = badgeBackground
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Warning, contentDescription = "Cravings") }, // Core Icon
                    label = { Text("ক্র্যাভিং লক", fontSize = 10.sp, fontWeight = FontWeight.Black) },
                    modifier = Modifier.testTag("tab_cravings"),
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = textPrimary,
                        unselectedIconColor = textSecondary,
                        selectedTextColor = textPrimary,
                        unselectedTextColor = textSecondary,
                        indicatorColor = badgeBackground
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Info, contentDescription = "Info & Dev") }, // Core Icon
                    label = { Text("তথ্য ও সাহায্য", fontSize = 10.sp, fontWeight = FontWeight.Black) },
                    modifier = Modifier.testTag("tab_info"),
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = textPrimary,
                        unselectedIconColor = textSecondary,
                        selectedTextColor = textPrimary,
                        unselectedTextColor = textSecondary,
                        indicatorColor = badgeBackground
                    )
                )
            }
        },
        floatingActionButton = {
            if (selectedTab == 0 || selectedTab == 2) {
                ExtendedFloatingActionButton(
                    onClick = { showCravingLogDialog = true },
                    containerColor = textPrimary,
                    contentColor = Color.White,
                    icon = { Icon(Icons.Default.Add, contentDescription = "Log Craving", tint = Color.White) },
                    text = { Text("নতুন ক্র্যাভিং যুক্ত করুন", fontWeight = FontWeight.Black) },
                    modifier = Modifier.testTag("fab_log_craving")
                )
            }
        },
        containerColor = backgroundColor
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundColor)
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> DashboardTab(
                    userName = userName,
                    days = days,
                    hours = hours,
                    minutes = minutes,
                    seconds = seconds,
                    cigarettesAvoided = cigarettesAvoided,
                    moneySaved = moneySaved,
                    lifeMinutes = lifeMinutesRegained,
                    currency = currency,
                    onRelapseClick = { showRelapseDialog = true }
                )
                1 -> HealthTab(
                    elapsedMs = elapsedMs,
                    milestones = viewModel.healthMilestones
                )
                2 -> CravingsTab(
                    cravings = cravings,
                    onDelete = { viewModel.deleteCraving(it) },
                    onClearAll = { viewModel.clearCravings() }
                )
                3 -> InfoHelpTab(
                    userName = userName,
                    sessions = sessions,
                    aiAdvice = aiAdvice,
                    aiLoading = aiLoading,
                    onGetTriggerAdvice = { intensity, trigger ->
                        viewModel.triggerAiCoach(intensity, trigger)
                    },
                    onDismissAi = { viewModel.clearAiMessage() },
                    onClearSessions = { viewModel.clearSessionsHistory() }
                )
            }
        }
    }

    // Settings Profile dialog sheet
    if (showSettingsDialog) {
        var tempName by remember { mutableStateOf(userName) }
        var tempDailyCigs by remember { mutableStateOf(dailyCigs.toString()) }
        var tempPrice by remember { mutableStateOf(cigPrice.toString()) }
        var tempCurrency by remember { mutableStateOf(currency) }

        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            title = { Text("প্রোফাইল সেটআপ এবং অভ্যাস") },
            text = {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        OutlinedTextField(
                            value = tempName,
                            onValueChange = { tempName = it },
                            label = { Text("আপনার নাম (User Name)") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_name_field")
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = tempDailyCigs,
                            onValueChange = { value ->
                                if (value.all { it.isDigit() }) tempDailyCigs = value
                            },
                            label = { Text("প্রতিদিন কয়টি সিগারেট খেতেন?") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_daily_cigs_field")
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = tempPrice,
                            onValueChange = { value ->
                                if (value.isEmpty() || value.toDoubleOrNull() != null) tempPrice = value
                            },
                            label = { Text("প্রতিটির কস্ট (টাকা/রুপি)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_price_field")
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = tempCurrency,
                            onValueChange = { tempCurrency = it },
                            label = { Text("মুদ্রা চিহ্ন (৳, ₹, $)") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_currency_field")
                        )
                    }
                    item {
                        Text(
                            text = "ধূমপান ত্যাগের তারিখ ও সময় পরিবর্তন করতে চান?",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    viewModel.updateQuitTimestamp(System.currentTimeMillis())
                                    Toast.makeText(context, "ধূমপান ত্যাগের সময় নতুন করে এখনই সেট করা হলো!", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("এখনই থেকে শুরু", fontSize = 11.sp, color = Color.White)
                            }
                            Button(
                                onClick = {
                                    // 3 days ago simulation for testing setup
                                    val threeDaysAgo = System.currentTimeMillis() - 3 * 24 * 3600 * 1000L
                                    viewModel.updateQuitTimestamp(threeDaysAgo)
                                    Toast.makeText(context, "৩ দিন আগের সময় সেট করা হলো!", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("৩ দিন আগে থেকে", fontSize = 11.sp, color = Color.Black)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val finalCigs = tempDailyCigs.toIntOrNull() ?: 10
                        val finalPrice = tempPrice.toFloatOrNull() ?: 15.0f
                        viewModel.updateProfileSettings(
                            name = tempName,
                            cigarettes = finalCigs,
                            price = finalPrice,
                            currency = tempCurrency
                        )
                        showSettingsDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    modifier = Modifier.testTag("settings_save_button")
                ) {
                    Text("সংরক্ষণ করুন", color = Color.Black)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSettingsDialog = false }) {
                    Text("বাতিল করুন")
                }
            }
        )
    }

    // Craving logger Dialog sheet
    if (showCravingLogDialog) {
        var selectedIntensity by remember { mutableStateOf(2) } // Medium default
        var selectedTrigger by remember { mutableStateOf("মানসিক চাপ (Stress)") }
        var notesText by remember { mutableStateOf("") }

        val triggers = listOf(
            "মানসিক চাপ (Stress)",
            "সামাজিক আড্ডা (Social)",
            "খাওয়ার পরে (Post-meal)",
            "একঘেয়েমি (Boredom)",
            "অভ্যাস বসত (Habit)"
        )

        AlertDialog(
            onDismissRequest = { showCravingLogDialog = false },
            title = { Text("ক্র্যাভিং / তামাকের তীব্র ইচ্ছা লগ করুন") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("তীব্রতা কেমন ছিল?", fontWeight = FontWeight.SemiBold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(1 to "মৃদু", 2 to "মাঝারি", 3 to "তীব্র").forEach { (level, text) ->
                            val isSelected = selectedIntensity == level
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) accentColor else Color(0xFF334155))
                                    .clickable { selectedIntensity = level }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = text,
                                    color = if (isSelected) Color.Black else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    Text("ট্রিগার বা উৎস কী ছিল?", fontWeight = FontWeight.SemiBold)
                    Column {
                        triggers.forEach { trigger ->
                            val isSelected = selectedTrigger == trigger
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedTrigger = trigger }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { selectedTrigger = trigger }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(trigger, fontSize = 14.sp)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = notesText,
                        onValueChange = { notesText = it },
                        label = { Text("অতিরিক্ত মন্তব্য / আপনি কখন ফিল করেছিলেন? (অপশনাল)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.logCraving(selectedIntensity, selectedTrigger, notesText)
                        Toast.makeText(context, "ক্র্যাভিং সফলভাবে লগ করা হয়েছে!", Toast.LENGTH_SHORT).show()
                        showCravingLogDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    modifier = Modifier.testTag("save_craving_button")
                ) {
                    Text("যোগ করুন", color = Color.Black)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCravingLogDialog = false }) {
                    Text("বাতিল")
                }
            }
        )
    }

    // Relapse reset confirmation Dialog
    if (showRelapseDialog) {
        var relapseNote by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showRelapseDialog = false },
            title = { Text("আপনি কি ধূমপান করে ফেলেছেন?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "চিন্তা করবেন না! একটি ভুল আপনার সম্পূর্ণ যাত্রা নষ্ট করে দেয় না। পুনরায় নতুন উদ্যমে শুরু করুন। ফেলে আসা সেশনের ভুলটি লিখে স্লিপআপটি নথিবদ্ধ করে নিন।",
                        fontSize = 13.sp,
                        color = textSecondary
                    )
                    OutlinedTextField(
                        value = relapseNote,
                        onValueChange = { relapseNote = it },
                        label = { Text("কী ঘটেছিল? (যেমন: অতিরিক্ত বন্ধুর সাথে চাপে)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.recordRelapse(
                            if (relapseNote.isEmpty()) "यात्रा পুনরায় আরম্ভ করা হলো" else relapseNote
                        )
                        Toast.makeText(context, "খাতা নতুন করে আরম্ভ করা হলো! আপনি পারবেন!", Toast.LENGTH_LONG).show()
                        showRelapseDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    modifier = Modifier.testTag("confirm_relapse_button")
                ) {
                    Text("যাত্রা পুনরায় আরম্ভ করুন", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRelapseDialog = false }) {
                    Text("না, ভুলেনি!")
                }
            }
        )
    }
}

// ==========================================
// SCREEN TAB 1 - MAIN TIME TICKER DASHBOARD
// ==========================================
@Composable
fun DashboardTab(
    userName: String,
    days: Long,
    hours: Long,
    minutes: Long,
    seconds: Long,
    cigarettesAvoided: Int,
    moneySaved: Double,
    lifeMinutes: Int,
    currency: String,
    onRelapseClick: () -> Unit
) {
    val accentColor = Color(0xFF386B40) // Forest green
    val cardBackground = Color.White
    val heroCardBackground = Color(0xFFE8F5E9)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Welcome Header
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = cardBackground),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF72796F).copy(alpha = 0.12f), RoundedCornerShape(24.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFD7E8CD))
                            .border(1.dp, Color(0xFF72796F).copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (userName.isNotEmpty()) userName.take(1).uppercase() else "R",
                            color = Color(0xFF1A1C19),
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "স্বাগতম, $userName",
                            color = Color(0xFF1A1C19),
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "আপনার সিদ্ধান্তই আপনার শক্তি!",
                            color = Color(0xFF386B40),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Beautiful Main Hero - Bold Typography Section (Smoke Free Ticker)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = heroCardBackground),
                shape = RoundedCornerShape(32.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF72796F).copy(alpha = 0.12f), RoundedCornerShape(32.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "ধূমপান মুক্ত থাকার সময় (SMOKE FREE FOR)",
                        color = Color(0xFF424940),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "$days",
                            fontSize = 80.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF1A1C19),
                            letterSpacing = (-3).sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "দিন (Days)",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF386B40)
                        )
                    }

                    // Ticker detail pill
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.White.copy(alpha = 0.6f))
                            .border(1.dp, Color.White, RoundedCornerShape(24.dp))
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(Color(0xFF386B40), shape = CircleShape)
                            )
                            Text(
                                text = String.format("%02d: %02d: %02d", hours, minutes, seconds),
                                color = Color(0xFF1A1C19),
                                fontSize = 16.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "ঘণ্টা : মিনিট : সেকেন্ড",
                        color = Color(0xFF424940),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Stats Deck
        item {
            Text(
                text = "আপনার অবিশ্বাস্য লাভসমূহ (Your Gains)",
                color = Color(0xFF1A1C19),
                fontWeight = FontWeight.Black,
                fontSize = 16.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                textAlign = TextAlign.Start
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Avoided Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = cardBackground),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .weight(1.0f)
                        .height(120.dp)
                        .border(1.dp, Color(0xFF72796F).copy(alpha = 0.12f), RoundedCornerShape(24.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "সিগারেট বর্জন",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF424940)
                            )
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Avoided",
                                tint = Color(0xFF386B40),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "$cigarettesAvoided টি",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF1A1C19)
                            )
                            Text(
                                text = "বর্জিত সিগারেট সংখ্যা",
                                fontSize = 10.sp,
                                color = Color(0xFF386B40),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Money Saved Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = cardBackground),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .weight(1.0f)
                        .height(120.dp)
                        .border(1.dp, Color(0xFF72796F).copy(alpha = 0.12f), RoundedCornerShape(24.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "অর্থ সাশ্রয়",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF424940)
                            )
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Saved Cash",
                                tint = Color(0xFF386B40),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = String.format("%.1f %s", moneySaved, currency),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF1A1C19),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "সাশ্রয়কৃত মোট মূল্য",
                                fontSize = 10.sp,
                                color = Color(0xFF386B40),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        item {
            // Life Saved Card
            Card(
                colors = CardDefaults.cardColors(containerColor = cardBackground),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF72796F).copy(alpha = 0.12f), RoundedCornerShape(24.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color(0xFFE8F5E9), shape = CircleShape)
                            .border(1.dp, Color(0xFF386B40).copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Hearts",
                            tint = Color(0xFF386B40)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "জীবনকাল বৃদ্ধি পেল",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF424940)
                        )
                        val formattedLife = if (lifeMinutes >= 60) {
                            val hrs = lifeMinutes / 60
                            val mins = lifeMinutes % 60
                            "$hrs ঘণ্টা $mins মিনিট"
                        } else {
                            "$lifeMinutes মিনিট"
                        }
                        Text(
                            text = formattedLife,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF1A1C19)
                        )
                        Text(
                            text = "প্রতি ১ টি সিগারেট আয়ু প্রায় ১১ মিনিট কমিয়ে দেয়।",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF386B40)
                        )
                    }
                }
            }
        }

        // Panic Reset Option
        item {
            Button(
                onClick = onRelapseClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A1C19)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
                    .testTag("record_relapse_trigger")
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Restart", tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("আমি ভুল বসত সিগারেট খেয়ে ফেলেছি (Slip Up)", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ==========================================
// SCREEN TAB 2 - HEALTH RECOVERY PROGRESS LIST
// ==========================================
@Composable
fun HealthTab(
    elapsedMs: Long,
    milestones: List<HealthMilestone>
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "শারীরিক সুস্থতা পুনর্গঠন ঘড়ি",
                fontWeight = FontWeight.Black,
                color = Color(0xFF1A1C19),
                fontSize = 20.sp
            )
            Text(
                text = "ধূমপান ত্যাগের পর সময় যত অতিবাহিত হচ্ছে, আপনার শরীর যেভাবে সেরে উঠছে:",
                color = Color(0xFF424940),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        items(milestones) { milestone ->
            val progress = if (elapsedMs <= 0) 0f else min(1.0f, elapsedMs.toFloat() / milestone.durationMs.toFloat())
            val isCompleted = progress >= 1.0f

            val containerColor = if (isCompleted) Color(0xFFE8F5E9) else Color.White
            val borderColor = if (isCompleted) Color(0xFF386B40).copy(alpha = 0.2f) else Color(0xFF72796F).copy(alpha = 0.12f)

            Card(
                colors = CardDefaults.cardColors(containerColor = containerColor),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, borderColor, RoundedCornerShape(24.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            progress = { progress },
                            color = if (isCompleted) Color(0xFF386B40) else Color(0xFF72796F).copy(alpha = 0.3f),
                            strokeWidth = 4.dp,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (isCompleted) {
                            Icon(
                                imageVector = Icons.Default.Check, // Core check
                                contentDescription = "Done",
                                tint = Color(0xFF386B40),
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Text(
                                text = "${(progress * 100).toInt()}%",
                                fontSize = 10.sp,
                                color = Color(0xFF1A1C19),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = milestone.titleBn,
                            color = Color(0xFF1A1C19),
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp
                        )
                        Text(
                            text = milestone.titleEn,
                            color = Color(0xFF386B40),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = milestone.infoBn,
                            color = Color(0xFF424940),
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "টার্গেট সময়: " + formatTargetDuration(milestone.durationMs),
                            color = Color(0xFF386B40),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

private fun formatTargetDuration(ms: Long): String {
    val sec = ms / 1000L
    val min = sec / 60L
    if (min < 60) return "$min মিনিট"
    val hr = min / 60L
    if (hr < 24) return "$hr ঘণ্টা"
    val day = hr / 24L
    if (day < 30) return "$day দিন"
    val month = day / 30L
    return "$month মাস (প্রায়)"
}

// ==========================================
// SCREEN TAB 3 - CRAVING LOGGER HISTORY & DIARY
// ==========================================
@Composable
fun CravingsTab(
    cravings: List<Craving>,
    onDelete: (Int) -> Unit,
    onClearAll: () -> Unit
) {
    val accentColor = Color(0xFF386B40)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "ক্র্যাভিং বা তীব্র ইচ্ছা ডায়রি",
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF1A1C19),
                    fontSize = 20.sp
                )
                Text(
                    text = "ধূমপানের তীব্র ইচ্ছেগুলো লগ করুন ও চিহ্নিত করুন",
                    color = Color(0xFF424940),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (cravings.isNotEmpty()) {
                TextButton(onClick = onClearAll) {
                    Text("সব মুছুন", color = Color(0xFFEF4444), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (cravings.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(32.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(Color(0xFFE8F5E9), CircleShape)
                            .border(1.dp, Color(0xFF386B40).copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check, // Standard icon
                            contentDescription = "No cravings yet",
                            tint = accentColor,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "দারুণ! এখনও কোনো তীব্র লালসার রেকর্ড নেই।",
                        color = Color(0xFF1A1C19),
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "যখনই তীব্র লালসা বা তামাকের ইচ্ছা জাগবে, নিজে ডায়েরিতে যোগ করুন। এটি চমৎকার সেলফ-কন্ট্রোল গড়ে তোলে।",
                        color = Color(0xFF424940),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        } else {
            // Analytical mini widget
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF386B40).copy(alpha = 0.15f), RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "লালসা বিশ্লেষণ টুল (Craving Diagnostics)",
                        color = accentColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "মোট তীব্র ইচ্ছা অনুভূত হয়েছে: " + cravings.size + " বার",
                        fontSize = 14.sp,
                        color = Color(0xFF1A1C19),
                        fontWeight = FontWeight.Bold
                    )

                    // Find primary trigger
                    val triggerCounts = cravings.groupBy { it.triggerType }.mapValues { it.value.size }
                    val mainTrigger = triggerCounts.maxByOrNull { it.value }?.key ?: "অজ্ঞাত"
                    Text(
                        text = "প্রধান ক্ষতিকর ট্রিগার: $mainTrigger",
                        fontSize = 14.sp,
                        color = Color(0xFFB91C1C),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(cravings) { item ->
                    val dateStr = remember(item.timestamp) {
                        try {
                            val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
                            sdf.format(Date(item.timestamp))
                        } catch (e: Exception) {
                            "Unknown time"
                        }
                    }

                    val levelColor = when (item.intensity) {
                        1 -> Color(0xFF059669) // Mild - Green
                        2 -> Color(0xFFD97706) // Medium - Amber
                        else -> Color(0xFFDC2626) // Severe - Red
                    }

                    val levelText = when (item.intensity) {
                        1 -> "মৃদু"
                        2 -> "মাঝারি"
                        else -> "তীব্র"
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFF72796F).copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(levelColor, shape = CircleShape)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = item.triggerType,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color(0xFF1A1C19)
                                    )
                                    Text(
                                        text = dateStr,
                                        fontSize = 11.sp,
                                        color = Color(0xFF424940),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = "তীব্রতা: $levelText • " + if (item.notes.isEmpty()) "কোনো মন্তব্য নেই" else item.notes,
                                    fontSize = 12.sp,
                                    color = Color(0xFF424940),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            IconButton(onClick = { onDelete(item.id) }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = Color(0xFF72796F)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN TAB 4 - INFO & HELP (AI MENTOR & DEV CREDITS)
// ==========================================
@Composable
fun InfoHelpTab(
    userName: String,
    sessions: List<QuitSession>,
    aiAdvice: String?,
    aiLoading: Boolean,
    onGetTriggerAdvice: (Int, String) -> Unit,
    onDismissAi: () -> Unit,
    onClearSessions: () -> Unit
) {
    val context = LocalContext.current
    val accentColor = Color(0xFF386B40)
    val textPrimary = Color(0xFF1A1C19)
    val textSecondary = Color(0xFF424940)

    // Temp variables for triggering instant advice
    var triggerOption by remember { mutableStateOf("মানসিক চাপ (Stress)") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // AI Mind Recovery Helper Couch Tool
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF72796F).copy(alpha = 0.12f), RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Info, // Core icon replacing Chat
                            contentDescription = "AI Coach",
                            tint = accentColor,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Muktii AI মাইন্ড কোচ",
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            color = textPrimary
                        )
                    }
                    Text(
                        text = "আপনার যেকোনো মুহূর্তে ধূমপান করার আকস্মিক ইচ্ছা শুরু হলে নিচে ট্রিগার সিলেক্ট করে এআই কোচের বিজ্ঞানসম্মত পরামর্শ বা অনুপ্রেরণা নিন।",
                        fontSize = 12.sp,
                        color = textSecondary,
                        modifier = Modifier.padding(vertical = 6.dp),
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Dropdowns/Selectors for Trigger
                    val choices = listOf(
                        "মানসিক চাপ (Stress)",
                        "সামাজিক আড্ডা (Social)",
                        "খাওয়ার পরে (Post-meal)",
                        "একঘেয়েমি (Boredom)"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        choices.forEach { choice ->
                            val isSelected = triggerOption == choice
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) Color(0xFFD7E8CD) else Color(0xFFE8F5E9).copy(alpha = 0.5f))
                                    .border(1.dp, if (isSelected) accentColor else Color(0xFF72796F).copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                    .clickable { triggerOption = choice }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = choice.substringBefore(" "),
                                    fontSize = 10.sp,
                                    color = textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { onGetTriggerAdvice(2, triggerOption) },
                        colors = ButtonDefaults.buttonColors(containerColor = textPrimary),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("ai_trigger_coach_button")
                    ) {
                        if (aiLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp))
                        } else {
                            Text("এআই পরামর্শ পান (Ask AI Coach)", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }

                    AnimatedVisibility(visible = aiAdvice != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                                .background(Color(0xFFE8F5E9), RoundedCornerShape(12.dp))
                                .border(1.dp, accentColor.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("পরামর্শ:", color = accentColor, fontWeight = FontWeight.Black, fontSize = 12.sp)
                                IconButton(onClick = onDismissAi, modifier = Modifier.size(20.dp)) {
                                    Icon(Icons.Default.Close, contentDescription = "Close", tint = textSecondary)
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = aiAdvice ?: "",
                                color = textPrimary,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // Relapse Reset Sessions History logs
        item {
            Text(
                text = "অতীত সেশনসমূহ ও ট্রায়াল লক",
                fontWeight = FontWeight.Black,
                color = textPrimary,
                fontSize = 16.sp
            )
        }

        if (sessions.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFF72796F).copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                ) {
                    Text(
                        text = "এখনও কোনো রিল্যাপ্স সেশন নেই। আপনার প্রথম প্রথম চেষ্টাতেই আপনি অনেক দূর সফল হচ্ছেন!",
                        color = textSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        } else {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onClearSessions) {
                        Text("অতীত হিস্ট্রি মুছুন", color = Color(0xFFEF4444), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            items(sessions) { session ->
                val startStr = remember(session.startDate) {
                    val sdf = SimpleDateFormat("dd MMM yy", Locale.getDefault())
                    sdf.format(Date(session.startDate))
                }
                val endStr = remember(session.endDate) {
                    val sdf = SimpleDateFormat("dd MMM yy", Locale.getDefault())
                    sdf.format(Date(session.endDate))
                }
                val durationDays = session.durationMs.toDouble() / (24 * 3600 * 1000L)

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                        .border(1.dp, Color(0xFF72796F).copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "সফলকাল: ${String.format("%.1f", durationDays)} দিন",
                                fontWeight = FontWeight.Black,
                                color = accentColor,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "$startStr - $endStr",
                                color = textSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "মন্তব্য: ${session.notes}",
                            color = textSecondary,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // DEVELOPER CREDITS SECTION FOR RUPAM
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
                    .border(1.dp, accentColor.copy(alpha = 0.15f), RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Developed with ❤️ by",
                        color = textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Rupam / রূপম",
                        color = textPrimary,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "Stay smoke free, take care of your lungs.",
                        color = accentColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 2.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://instagram.com/rupm.ig"))
                            context.startActivity(intent)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = textPrimary),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dev_instagram_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share, // Core share icon replacing CameraAlt
                            contentDescription = "Instagram link",
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Instagram: @rupm.ig",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
