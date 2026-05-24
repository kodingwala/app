package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HydrationScreen(
    viewModel: MainViewModel
) {
    val hydrationLogs by viewModel.hydrationLogs.collectAsState()
    val stats by viewModel.hydrationStats.collectAsState()
    val scope = rememberCoroutineScope()

    var customAmount by remember { mutableStateOf("") }
    var selectedLiquidType by remember { mutableStateOf("Water") }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                TopAppBar(
                    title = { Text("Hydration Tracker", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color(0xFF2563EB)) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.White,
                        titleContentColor = Color(0xFF2563EB)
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
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Giant progress visual card for elderly users
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Liquid Intake", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                                Text("Goal: 1500 ml", fontSize = 14.sp, color = Color(0xFF2563EB), fontWeight = FontWeight.Bold)
                            }
                            
                            Spacer(modifier = Modifier.height(24.dp))

                            // Giant Circular Indicator mimicking a progress ring
                            Box(
                                modifier = Modifier.size(180.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    progress = stats.percentOfGoal / 100f,
                                    modifier = Modifier.fillMaxSize(),
                                    strokeWidth = 14.dp,
                                    color = Color(0xFF2563EB),
                                    trackColor = Color(0xFFEFF6FF)
                                )
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${stats.totalConsumedMl}",
                                        fontSize = 42.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF1E293B)
                                    )
                                    Text(
                                        text = "ml consumed",
                                        fontSize = 12.sp,
                                        color = Color(0xFF64748B),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${stats.percentOfGoal.toInt()}% reached",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF2563EB)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            // Smart status advice
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(SleekBlue50)
                                    .border(BorderStroke(1.dp, SleekBlue100), RoundedCornerShape(14.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Waves,
                                    contentDescription = null,
                                    tint = SleekPrimaryBlue,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (stats.percentOfGoal >= 100f) {
                                        "Excellent work! You have hit your fluid targets for the day."
                                    } else {
                                        "Drink water! You have ${stats.remainingMl} ml left today to maintain perfect kidney functions."
                                    },
                                    fontSize = 13.sp,
                                    color = Color(0xFF1E293B),
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Quick buttons list (very descriptive and large)
                item {
                    Text(
                        "QUICK LOGGING",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color(0xFF64748B),
                        letterSpacing = 1.sp,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Water quick log
                            Button(
                                onClick = { viewModel.recordHydration("Water", 250) },
                                modifier = Modifier.weight(1.2f).height(50.dp).testTag("log_250_water"),
                                colors = ButtonDefaults.buttonColors(containerColor = SleekBlue50, contentColor = Color(0xFF1D4ED8)),
                                border = BorderStroke(1.dp, SleekBlue100),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Default.WaterDrop, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Water +250ml", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            
                            // Milk quick log
                            Button(
                                onClick = { viewModel.recordHydration("Milk", 200) },
                                modifier = Modifier.weight(1f).height(50.dp).testTag("log_200_milk"),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFEF3C7), contentColor = Color(0xFFD97706)),
                                border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Default.LocalCafe, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Milk +200ml", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Juice quick log
                            Button(
                                onClick = { viewModel.recordHydration("Juice", 150) },
                                modifier = Modifier.weight(1f).height(50.dp).testTag("log_150_juice"),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFF7ED), contentColor = Color(0xFFEA580C)),
                                border = BorderStroke(1.dp, Color(0xFFFED7AA)),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Default.Kitchen, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Juice +150ml", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }

                            // Soup quick log
                            Button(
                                onClick = { viewModel.recordHydration("Soup", 200) },
                                modifier = Modifier.weight(1.1f).height(50.dp).testTag("log_200_soup"),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFEF2F2), contentColor = Color(0xFFDC2626)),
                                border = BorderStroke(1.dp, Color(0xFFFEE2E2)),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Default.LocalHospital, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Soup +200ml", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }

                // Custom amount logging field
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, Color(0xFFF1F5F9))
                    ) {
                        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Other Liquid Log", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1E293B))
                            
                            // Row selecting liquid type
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("ORS", "Tea", "Coffee", "Soup").forEach { type ->
                                    FilterChip(
                                        selected = selectedLiquidType == type,
                                        onClick = { selectedLiquidType = type },
                                        label = { Text(type) },
                                        shape = RoundedCornerShape(100.dp),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = SleekBlue50,
                                            selectedLabelColor = SleekPrimaryBlue
                                        )
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedTextField(
                                    value = customAmount,
                                    onValueChange = { customAmount = it },
                                    label = { Text("Amount (ml)") },
                                    placeholder = { Text("e.g. 100") },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = SleekPrimaryBlue,
                                        unfocusedBorderColor = Color(0xFFCBD5E1),
                                        focusedTextColor = Color(0xFF1E293B),
                                        unfocusedTextColor = Color(0xFF1E293B),
                                        focusedLabelColor = SleekPrimaryBlue,
                                        unfocusedLabelColor = Color(0xFF64748B)
                                    ),
                                    modifier = Modifier.weight(1f).testTag("custom_liquid_input")
                                )
                                Button(
                                    onClick = {
                                        val amt = customAmount.toIntOrNull()
                                        if (amt != null && amt > 0) {
                                            viewModel.recordHydration(selectedLiquidType, amt)
                                            customAmount = ""
                                        }
                                    },
                                    modifier = Modifier.height(50.dp).testTag("log_custom_liquid_btn"),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Add Log", fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }

                // Fluid Log history of the day
                item {
                    Text(
                        "TODAY'S FLUID RECORDS",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color(0xFF64748B),
                        letterSpacing = 1.sp,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp)
                    )
                }

                if (hydrationLogs.isEmpty()) {
                    item {
                        Text(
                            "No liquids consumed yet.",
                            color = Color(0xFF94A3B8),
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                } else {
                    items(hydrationLogs) { log ->
                        val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
                        val timeString = timeFormat.format(Date(log.timestamp))
                        
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(SleekBlue50),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.WaterDrop,
                                            contentDescription = null,
                                            tint = Color(0xFF2563EB),
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text("${log.liquidType} (${log.amountMl} ml)", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1E293B))
                                        Text("Logged at: $timeString", fontSize = 12.sp, color = Color(0xFF64748B))
                                    }
                                }

                                IconButton(
                                    onClick = { viewModel.removeHydrationLog(log) },
                                    modifier = Modifier.testTag("delete_hydration_log_${log.id}")
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete record", tint = Color(0xFF94A3B8))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
