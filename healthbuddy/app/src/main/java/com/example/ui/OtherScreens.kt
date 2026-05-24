package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import com.example.ui.theme.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

// ==========================================
// 1. FOOD & DIET REGIMEN SCREEN
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodRegimenScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val foodReminders by viewModel.foodReminders.collectAsState()
    val scope = rememberCoroutineScope()
    
    // Add custom meal states
    var showAddDialog by remember { mutableStateFlowOf(false) }
    var selectedMealType by remember { mutableStateFlowOf("Snack") }
    var customTime by remember { mutableStateFlowOf("04:30 PM") }
    var customDesc by remember { mutableStateFlowOf("") }
    var isDiabeticFriendly by remember { mutableStateFlowOf(true) }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                TopAppBar(
                    title = { Text("Daily Meal Plan", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color(0xFF2563EB)) },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("food_back")) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Go back", tint = Color(0xFF475569))
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.White,
                        titleContentColor = Color(0xFF2563EB),
                        navigationIconContentColor = Color(0xFF475569)
                    )
                )
                Divider(color = Color(0xFFE2E8F0), thickness = 1.dp)
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8FAFC)) // Sleek light slate background
                .padding(paddingValues)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header card
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SleekBlue50),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Restaurant,
                                    contentDescription = null,
                                    tint = SleekPrimaryBlue,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = "Timed Nutritious Meals",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E293B)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Maintain balanced eating times. Green items highlight safe, low-glycemic, diabetes-friendly plans.",
                                    fontSize = 13.sp,
                                    color = Color(0xFF64748B)
                                )
                            }
                        }
                    }
                }

                // Add custom button
                item {
                    Button(
                        onClick = { showAddDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("add_meal_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = SleekPrimaryBlue),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add Custom Food Reminder", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                // Meal items
                items(foodReminders) { item ->
                    val isComplete = item.isCompleted
                    val cardBgColor = if (isComplete) SleekEmerald50 else Color.White
                    val cardBorder = if (isComplete) BorderStroke(1.dp, SleekEmerald100) else BorderStroke(1.dp, Color(0xFFE2E8F0))
                    val titleColor = if (isComplete) Color(0xFF047857) else Color(0xFF1E293B)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.toggleFoodReminder(item) }
                            .testTag("food_item_${item.id}"),
                        colors = CardDefaults.cardColors(containerColor = cardBgColor),
                        border = cardBorder,
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Checkbox styled large for elderly users
                            Checkbox(
                                checked = item.isCompleted,
                                onCheckedChange = { viewModel.toggleFoodReminder(item) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = SleekSecondaryEmerald,
                                    uncheckedColor = Color(0xFF94A3B8)
                                ),
                                modifier = Modifier
                                    .scale(1.3f)
                                    .testTag("food_checkbox_${item.id}")
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = item.mealType,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = titleColor
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    if (item.isDiabetesFriendly) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(100.dp))
                                                .background(SleekEmerald50)
                                                .border(BorderStroke(1.dp, SleekEmerald100), RoundedCornerShape(100.dp))
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                "Diabetes Friendly",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF047857)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = item.description,
                                    fontSize = 14.sp,
                                    color = Color(0xFF64748B)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.AccessTime, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(text = item.time, fontSize = 13.sp, color = Color(0xFF94A3B8))
                                }
                            }
                        }
                    }
                }
            }

            // Dialog to add customized meal tracker
            if (showAddDialog) {
                AlertDialog(
                    onDismissRequest = { showAddDialog = false },
                    title = { Text("New Meal Reminder", fontWeight = FontWeight.Bold) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Meal Type", fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Breakfast", "Lunch", "Snack", "Dinner").forEach { type ->
                                    FilterChip(
                                        selected = selectedMealType == type,
                                        onClick = { selectedMealType = type },
                                        label = { Text(type) }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = customTime,
                                onValueChange = { customTime = it },
                                label = { Text("Timing (e.g. 08:30 AM)") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = SleekPrimaryBlue,
                                    unfocusedBorderColor = Color(0xFFCBD5E1),
                                    focusedTextColor = Color(0xFF1E293B),
                                    unfocusedTextColor = Color(0xFF1E293B),
                                    focusedLabelColor = SleekPrimaryBlue,
                                    unfocusedLabelColor = Color(0xFF64748B)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = customDesc,
                                onValueChange = { customDesc = it },
                                label = { Text("Dishes / Guidelines") },
                                placeholder = { Text("e.g. Vegetable sandwich and unsweetened tea") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = SleekPrimaryBlue,
                                    unfocusedBorderColor = Color(0xFFCBD5E1),
                                    focusedTextColor = Color(0xFF1E293B),
                                    unfocusedTextColor = Color(0xFF1E293B),
                                    focusedLabelColor = SleekPrimaryBlue,
                                    unfocusedLabelColor = Color(0xFF64748B)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Diabetes Friendly meal?", fontWeight = FontWeight.Bold)
                                Switch(
                                    checked = isDiabeticFriendly,
                                    onCheckedChange = { isDiabeticFriendly = it }
                                )
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (customDesc.isNotBlank()) {
                                    viewModel.addCustomFoodReminder(
                                        selectedMealType,
                                        customTime,
                                        customDesc,
                                        isDiabeticFriendly
                                    )
                                    // Reset states
                                    customDesc = ""
                                    showAddDialog = false
                                }
                            },
                            modifier = Modifier.testTag("confirm_add_meal")
                        ) {
                            Text("Save Reminder")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showAddDialog = false }) {
                            Text("Dismiss")
                        }
                    }
                )
            }
        }
    }
}


// ==========================================
// 2. EMERGENCY SOS SCREEN
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencySosScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val sosActive by viewModel.sosActive.collectAsState()
    val scope = rememberCoroutineScope()
    val userProfile by viewModel.userProfile.collectAsState()

    Scaffold(
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                TopAppBar(
                    title = { Text("Emergency Response", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color(0xFFDC2626)) },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("sos_back")) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Go back", tint = Color(0xFF475569))
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.White,
                        titleContentColor = Color(0xFFDC2626),
                        navigationIconContentColor = Color(0xFF475569)
                    )
                )
                Divider(color = Color(0xFFE2E8F0), thickness = 1.dp)
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(if (sosActive) Color(0xFFFEF2F2) else Color(0xFFF8FAFC))
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    Icons.Default.Warning,
                    contentDescription = null,
                    tint = Color(0xFFDC2626),
                    modifier = Modifier.size(40.dp)
                )
                Text(
                    text = "Emergency SOS Panel",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF1E293B),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Press the red button to alert family members, medical dispatchers, and coordinate your live cellular GPS coordinates.",
                    fontSize = 14.sp,
                    color = Color(0xFF64748B),
                    textAlign = TextAlign.Center
                )
            }

            // Massive SOS button
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(240.dp)
                        .clip(CircleShape)
                        .background(if (sosActive) Color.White else Color(0xFFFEE2E2))
                        .border(
                            BorderStroke(if (sosActive) 8.dp else 4.dp, if (sosActive) Color(0xFFFECACA) else Color(0xFFFEE2E2)),
                            CircleShape
                        )
                        .clickable {
                            if (sosActive) viewModel.cancelSOS() else viewModel.triggerSOS()
                        }
                        .padding(12.dp)
                        .testTag("sos_giant_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(if (sosActive) Color(0xFFDC2626) else Color(0xFFEF4444)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.Campaign,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(56.dp)
                                    .animateContentSize()
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (sosActive) "STOP" else "SOS",
                                fontSize = 38.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                }
                
                if (sosActive) {
                    Text(
                        text = "🚨 LIVE SOS DISPATCH ACTIVE!",
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFDC2626),
                        fontSize = 16.sp,
                        modifier = Modifier.animateContentSize()
                    )
                }
            }

            // Action Quick Links
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "SPEED TRIGGERS",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color(0xFF64748B),
                        letterSpacing = 1.sp
                    )
                    
                    // Call Ambulance
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(SleekRed50)
                            .border(BorderStroke(1.dp, SleekRed100), RoundedCornerShape(14.dp))
                            .clickable { viewModel.callAmbulance() }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SleekRed100),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.LocalHospital, "Ambulance", tint = Color(0xFFDC2626), modifier = Modifier.size(24.dp))
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text("Call Rapid Ambulance", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF7F1D1D))
                            Text("Direct emergency call: 911 / 112", fontSize = 12.sp, color = Color(0xFFB91C1C))
                        }
                    }

                    // Call Family Alert Contact
                    val name = userProfile?.emergencyContactName ?: "Emergency Contact"
                    val num = userProfile?.emergencyContactPhone ?: "+15550199"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(SleekIndigo50)
                            .border(BorderStroke(1.dp, SleekIndigo100), RoundedCornerShape(14.dp))
                            .clickable { viewModel.makePhoneCall(num) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SleekIndigo100),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Phone, "Family", tint = Color(0xFF4F46E5), modifier = Modifier.size(24.dp))
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text("Call Primary Guardian", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1E1B4B))
                            Text("$name ($num) with GPS SMS", fontSize = 12.sp, color = Color(0xFF4F46E5))
                        }
                    }

                    // Share Live Location
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(SleekBlue50)
                            .border(BorderStroke(1.dp, SleekBlue100), RoundedCornerShape(14.dp))
                            .clickable { viewModel.shareLiveLocation() }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SleekBlue100),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Share, "Share", tint = Color(0xFF2563EB), modifier = Modifier.size(24.dp))
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text("Share Live Cellular GPS Location", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1E3A8A))
                            Text("Share coordinates via map link", fontSize = 12.sp, color = Color(0xFF2563EB))
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 3. PROFILE / CREATIVE USER AUTH SCREEN
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileAuthScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val profile by viewModel.userProfile.collectAsState()
    val scope = rememberCoroutineScope()

    var isEditMode by remember { mutableStateFlowOf(false) }
    var inputName by remember { mutableStateFlowOf("") }
    var inputEmail by remember { mutableStateFlowOf("") }
    var inputContactName by remember { mutableStateFlowOf("") }
    var inputContactPhone by remember { mutableStateFlowOf("") }

    // Sync input with state
    LaunchedEffect(profile) {
        profile?.let {
            inputName = it.name
            inputEmail = it.email
            inputContactName = it.emergencyContactName
            inputContactPhone = it.emergencyContactPhone
        }
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                TopAppBar(
                    title = { Text("Family & Settings", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color(0xFF2563EB)) },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("profile_back")) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Go back", tint = Color(0xFF475569))
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.White,
                        titleContentColor = Color(0xFF2563EB),
                        navigationIconContentColor = Color(0xFF475569)
                    )
                )
                Divider(color = Color(0xFFE2E8F0), thickness = 1.dp)
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8FAFC))
                .padding(paddingValues)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header profile card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFF1F5F9))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(96.dp)
                                    .clip(CircleShape)
                                    .background(SleekBlue50)
                                    .border(BorderStroke(2.dp, SleekBlue100), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.AccountCircle,
                                    contentDescription = null,
                                    tint = SleekPrimaryBlue,
                                    modifier = Modifier.size(64.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = profile?.name ?: "Loading...",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E293B)
                            )
                            Text(
                                text = profile?.email ?: "user@example.com",
                                fontSize = 14.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }
                }

                // Edit/Save profile card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFF1F5F9))
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "User Information",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = Color(0xFF2563EB)
                                )
                                TextButton(
                                    onClick = {
                                        if (isEditMode) {
                                            viewModel.updateProfile(
                                                inputName,
                                                inputEmail,
                                                inputContactName,
                                                inputContactPhone
                                            )
                                        }
                                        isEditMode = !isEditMode
                                    },
                                    colors = ButtonDefaults.textButtonColors(contentColor = SleekPrimaryBlue)
                                ) {
                                    Text(
                                        if (isEditMode) "Save Changes" else "Edit Details",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                            }

                            Divider(color = Color(0xFFF1F5F9))

                            if (isEditMode) {
                                OutlinedTextField(
                                    value = inputName,
                                    onValueChange = { inputName = it },
                                    label = { Text("Patient / User Name") },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = SleekPrimaryBlue,
                                        unfocusedBorderColor = Color(0xFFCBD5E1),
                                        focusedTextColor = Color(0xFF1E293B),
                                        unfocusedTextColor = Color(0xFF1E293B),
                                        focusedLabelColor = SleekPrimaryBlue,
                                        unfocusedLabelColor = Color(0xFF64748B)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = inputEmail,
                                    onValueChange = { inputEmail = it },
                                    label = { Text("Email Address") },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = SleekPrimaryBlue,
                                        unfocusedBorderColor = Color(0xFFCBD5E1),
                                        focusedTextColor = Color(0xFF1E293B),
                                        unfocusedTextColor = Color(0xFF1E293B),
                                        focusedLabelColor = SleekPrimaryBlue,
                                        unfocusedLabelColor = Color(0xFF64748B)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                InfoRow(label = "Full Name", value = profile?.name ?: "")
                                InfoRow(label = "Email / Account ID", value = profile?.email ?: "")
                            }
                        }
                    }
                }

                // Emergency Contacts
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFF1F5F9))
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                "Emergency Medical Contact",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color(0xFFDC2626)
                            )
                            Divider(color = Color(0xFFF1F5F9))

                            if (isEditMode) {
                                OutlinedTextField(
                                    value = inputContactName,
                                    onValueChange = { inputContactName = it },
                                    label = { Text("Emergency Guardian Name") },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = SleekPrimaryBlue,
                                        unfocusedBorderColor = Color(0xFFCBD5E1),
                                        focusedTextColor = Color(0xFF1E293B),
                                        unfocusedTextColor = Color(0xFF1E293B),
                                        focusedLabelColor = SleekPrimaryBlue,
                                        unfocusedLabelColor = Color(0xFF64748B)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = inputContactPhone,
                                    onValueChange = { inputContactPhone = it },
                                    label = { Text("Mobile Phone Number") },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = SleekPrimaryBlue,
                                        unfocusedBorderColor = Color(0xFFCBD5E1),
                                        focusedTextColor = Color(0xFF1E293B),
                                        unfocusedTextColor = Color(0xFF1E293B),
                                        focusedLabelColor = SleekPrimaryBlue,
                                        unfocusedLabelColor = Color(0xFF64748B)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                InfoRow(label = "Contact Person", value = profile?.emergencyContactName ?: "None")
                                InfoRow(label = "Mobile Phone", value = profile?.emergencyContactPhone ?: "None")
                            }
                        }
                    }
                }

                // Cloud Sync Actions
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = SleekBlue50),
                        border = BorderStroke(1.dp, SleekBlue100)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                "Firebase Sync Connection",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = SleekPrimaryBlue
                            )
                            Text(
                                "Your profile is synchronized with Firebase Authentication, Realtime Database, and Cloud Storage to provide secure family updates.",
                                textAlign = TextAlign.Center,
                                fontSize = 13.sp,
                                color = Color(0xFF475569)
                            )
                            Button(
                                onClick = { viewModel.syncDataToFirebaseCloud() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("sync_firebase_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = SleekPrimaryBlue),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Default.CloudSync, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Sync database with Firebase Cloud", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(text = label, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface)
    }
}

// Convenient custom state extension function to match compose standards
fun <T> mutableStateFlowOf(value: T): MutableState<T> = mutableStateOf(value)
