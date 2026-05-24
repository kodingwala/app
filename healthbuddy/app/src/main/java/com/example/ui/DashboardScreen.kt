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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onNavigateToMedicines: () -> Unit,
    onNavigateToHydration: () -> Unit,
    onNavigateToAppointments: () -> Unit,
    onNavigateToFood: () -> Unit,
    onNavigateToSOS: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val allMedicines by viewModel.allMedicines.collectAsState()
    val foodReminders by viewModel.foodReminders.collectAsState()
    val hydrationStats by viewModel.hydrationStats.collectAsState()
    val allAppointments by viewModel.allAppointments.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Alert handling
    LaunchedEffect(key1 = true) {
        viewModel.simulatedAlerts.collect { alert ->
            snackbarHostState.showSnackbar(
                message = alert,
                duration = SnackbarDuration.Short
            )
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "HealthBuddy",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF2563EB), // Sleek blue-600
                            letterSpacing = (-0.5).sp
                        )
                        Text(
                            text = "YOUR DAILY HEALTH COMPANION",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF64748B), // Sleek slate-500
                            letterSpacing = 1.sp
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Sleek notification icon
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF1F5F9))
                                .clickable { },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notifications",
                                tint = Color(0xFF475569),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        // Sleek profile badge
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFDBEAFE))
                                .clickable { onNavigateToProfile() }
                                .testTag("nav_profile"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = userProfile?.name?.take(2)?.uppercase() ?: "JD",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFF1D4ED8)
                            )
                        }
                    }
                }
                Divider(color = Color(0xFFE2E8F0), thickness = 1.dp)
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToSOS,
                containerColor = Color(0xFFDC2626), // Sleek red-600
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .size(64.dp)
                    .testTag("dashboard_sos_fab")
            ) {
                Icon(Icons.Default.Campaign, contentDescription = "Emergency SOS Trigger", modifier = Modifier.size(32.dp))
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
                // EMERGENCY SOS BANNER (Sleek Interface Redesign)
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SleekRed50),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, SleekRed100),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToSOS() }
                            .testTag("sos_banner_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .background(SleekRed600, RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.LocationOn, // Map/Pulse replacement matching HTML pulse
                                        contentDescription = "Alert",
                                        tint = Color.White,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        "Emergency SOS",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = SleekRed900
                                    )
                                    Text(
                                        "Tap for Family & Ambulance",
                                        color = Color(0xFFB91C1C), // red-700
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = Color(0xFFF87171), // red-400
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                // HYDRATION CONCISE WIDGET
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToHydration() }
                            .testTag("dashboard_hydration_card")
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.LocalDrink,
                                        contentDescription = null,
                                        tint = SleekPrimaryBlue,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        "Hydration Goal",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color(0xFF64748B),
                                        letterSpacing = 1.sp
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(100.dp))
                                        .background(SleekBlue50)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "${hydrationStats.percentOfGoal}% Done",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = SleekBlue700
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                // Circular / linear indicator metrics
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Consumed", fontSize = 13.sp, color = Color(0xFF64748B), fontWeight = FontWeight.Medium)
                                        Text("${hydrationStats.totalConsumedMl} ml / 1500 ml", fontSize = 13.sp, color = SleekPrimaryBlue, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    LinearProgressIndicator(
                                        progress = hydrationStats.percentOfGoal / 100f,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(12.dp)
                                            .clip(RoundedCornerShape(6.dp)),
                                        color = SleekPrimaryBlue,
                                        trackColor = Color(0xFFEFF6FF)
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            // Smart quick liquid buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { viewModel.recordHydration("Water", 250) },
                                    colors = ButtonDefaults.outlinedButtonColors(containerColor = SleekBlue50, contentColor = SleekBlue700),
                                    border = BorderStroke(1.dp, SleekBlue100),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).testTag("quick_water"),
                                    contentPadding = PaddingValues(vertical = 10.dp)
                                ) {
                                    Text("+250ml Water", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { viewModel.recordHydration("Milk", 200) },
                                    colors = ButtonDefaults.outlinedButtonColors(containerColor = SleekIndigo50, contentColor = SleekIndigo700),
                                    border = BorderStroke(1.dp, SleekIndigo100),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).testTag("quick_milk"),
                                    contentPadding = PaddingValues(vertical = 10.dp)
                                ) {
                                    Text("+200ml Milk", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { viewModel.recordHydration("Juice", 150) },
                                    colors = ButtonDefaults.outlinedButtonColors(containerColor = SleekEmerald50, contentColor = SleekSecondaryEmerald),
                                    border = BorderStroke(1.dp, SleekEmerald100),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).testTag("quick_juice"),
                                    contentPadding = PaddingValues(vertical = 10.dp)
                                ) {
                                    Text("+150ml Juice", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // MEDICINES SUMMARY
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToMedicines() }
                            .testTag("dashboard_medicines_card")
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.MedicalServices,
                                        contentDescription = null,
                                        tint = SleekSecondaryEmerald,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        "Medicines Today",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color(0xFF64748B),
                                        letterSpacing = 1.sp
                                    )
                                }
                                Icon(Icons.Default.ArrowForward, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(20.dp))
                            }
                            
                            Spacer(modifier = Modifier.height(14.dp))

                            if (allMedicines.isEmpty()) {
                                Text(
                                    "No medicines added yet. Click to setup your schedule.",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    allMedicines.take(3).forEach { med ->
                                        val backgroundTileColor = if (med.takenToday) SleekEmerald50 else Color(0xFFF8FAFC)
                                        val borderTileStroke = if (med.takenToday) BorderStroke(1.dp, SleekEmerald100) else BorderStroke(1.dp, Color(0xFFE2E8F0))
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(backgroundTileColor)
                                                .border(borderTileStroke, RoundedCornerShape(14.dp))
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(if (med.takenToday) SleekEmerald100 else Color(0xFFEFF6FF)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        Icons.Default.MedicalServices, // Clean replacement
                                                        contentDescription = null,
                                                        tint = if (med.takenToday) SleekSecondaryEmerald else SleekPrimaryBlue,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column {
                                                    Text(med.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1E293B))
                                                    Text("${med.doseTiming} • ${med.beforeAfterFood}", fontSize = 12.sp, color = Color(0xFF64748B))
                                                }
                                            }
                                            
                                            Button(
                                                onClick = { viewModel.toggleMedicineTaken(med, !med.takenToday) },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (med.takenToday) SleekEmerald100 else SleekSecondaryEmerald,
                                                    contentColor = if (med.takenToday) SleekSecondaryEmerald else Color.White
                                                ),
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                            ) {
                                                if (med.takenToday) {
                                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Taken", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                } else {
                                                    Text("Mark Taken", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                    if (allMedicines.size > 3) {
                                        Text(
                                            "+${allMedicines.size - 3} more medications. View full schedule.",
                                            color = SleekPrimaryBlue,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            modifier = Modifier.align(Alignment.End).padding(top = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // DIET / MEAL TRACKER SUMMARY
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToFood() }
                            .testTag("dashboard_meals_card")
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.RestaurantMenu,
                                        contentDescription = null,
                                        tint = SleekPrimaryBlue,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        "Food Timings Today",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color(0xFF64748B),
                                        letterSpacing = 1.sp
                                    )
                                }
                                Icon(Icons.Default.ArrowForward, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(20.dp))
                            }
                            
                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                foodReminders.forEach { meal ->
                                    val icon = when (meal.mealType) {
                                        "Breakfast" -> Icons.Default.FreeBreakfast
                                        "Lunch" -> Icons.Default.Restaurant
                                        "Snack" -> Icons.Default.Kitchen
                                        else -> Icons.Default.DinnerDining
                                    }
                                    val mealBgColor = if (meal.isCompleted) SleekEmerald50 else Color(0xFFF8FAFC)
                                    val mealBorderColor = if (meal.isCompleted) SleekEmerald100 else Color(0xFFE2E8F0)
                                    val mealTextActiveColor = if (meal.isCompleted) Color(0xFF047857) else Color(0xFF64748B)
                                    val iconActiveColor = if (meal.isCompleted) Color(0xFF059669) else Color(0xFF94A3B8)
                                    
                                    Box(
                                        modifier = Modifier
                                            .weight(1.5f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(mealBgColor)
                                            .border(BorderStroke(1.dp, mealBorderColor), RoundedCornerShape(14.dp))
                                            .clickable { viewModel.toggleFoodReminder(meal) }
                                            .padding(10.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Icon(
                                                icon,
                                                contentDescription = null,
                                                tint = iconActiveColor,
                                                modifier = Modifier.size(22.dp)
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                meal.mealType,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = mealTextActiveColor
                                            )
                                            Text(
                                                meal.time,
                                                fontSize = 9.sp,
                                                color = Color(0xFF94A3B8)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // UPCOMING APPOINTMENTS SUMMARY
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToAppointments() }
                            .testTag("dashboard_appointments_card")
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.DateRange,
                                        contentDescription = null,
                                        tint = SleekPrimaryBlue,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        "Doctor Appointments",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color(0xFF64748B),
                                        letterSpacing = 1.sp
                                    )
                                }
                                Icon(Icons.Default.ArrowForward, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(20.dp))
                            }
                            
                            Spacer(modifier = Modifier.height(14.dp))

                            if (allAppointments.isEmpty()) {
                                Text(
                                    "No upcoming appointments. Click to schedule.",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            } else {
                                val nextAppt = allAppointments.first()
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(SleekIndigo50)
                                        .border(BorderStroke(1.dp, SleekIndigo100), RoundedCornerShape(16.dp))
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(SleekIndigo100),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Event,
                                            contentDescription = null,
                                            tint = SleekIndigo700,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            "Dr. ${nextAppt.doctorName}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = Color(0xFF312E81) // indigo-900
                                        )
                                        Text(
                                            "${nextAppt.hospitalName} • ${nextAppt.dateTimeString}",
                                            fontSize = 13.sp,
                                            color = Color(0xFF4F46E5) // indigo-600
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
}
