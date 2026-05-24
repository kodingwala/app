package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.ui.platform.LocalContext
import com.example.utils.ImageStorageHelper
import coil.compose.AsyncImage
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import com.example.ui.theme.*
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
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicineScreen(
    viewModel: MainViewModel
) {
    val medicines by viewModel.allMedicines.collectAsState()
    val scope = rememberCoroutineScope()
    
    var showAddDialog by remember { mutableStateOf(false) }
    var medName by remember { mutableStateOf("") }
    var medTiming by remember { mutableStateOf("08:00 AM") }
    var beforeAfterFood by remember { mutableStateOf("After Food") }
    var startDate by remember { mutableStateOf("2026-05-24") }
    var endDate by remember { mutableStateOf("2026-06-24") }
    var selectedPhotoName by remember { mutableStateOf<String?>(null) } // Simulated prescription photo

    val context = LocalContext.current
    var showPhotoSourceDialog by remember { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val path = ImageStorageHelper.saveUriToInternalStorage(context, uri)
            if (path != null) {
                selectedPhotoName = path
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            val path = ImageStorageHelper.saveBitmapToInternalStorage(context, bitmap)
            if (path != null) {
                selectedPhotoName = path
            }
        }
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                TopAppBar(
                    title = { Text("Meds Schedule", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color(0xFF2563EB)) },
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Add Medicine Action Button
                item {
                    Button(
                        onClick = { showAddDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("add_medicine_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add New Medicine", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                if (medicines.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    Icons.Default.HealthAndSafety,
                                    contentDescription = null,
                                    tint = Color(0xFFCBD5E1),
                                    modifier = Modifier.size(56.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    "No medicines in schedule",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E293B)
                                )
                                Text(
                                    "Setup medication timings to receive alerts and report missed tracker status to family.",
                                    color = Color(0xFF64748B),
                                    lineHeight = 18.sp,
                                    fontSize = 13.sp,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                        }
                    }
                }

                items(medicines) { med ->
                    val takenBg = Color(0xFFEFF6FF)
                    val takenBorder = Color(0xFFBFDBFE)
                    val untakenBg = Color.White
                    val untakenBorder = Color(0xFFF1F5F9)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("med_card_${med.id}"),
                        colors = CardDefaults.cardColors(
                            containerColor = if (med.takenToday) takenBg else untakenBg
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (med.takenToday) takenBorder else untakenBorder
                        ),
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    // Pill visual icon
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (med.takenToday) Color(0xFFDBEAFE) else Color(0xFFFFECE0)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.FilterVintage,
                                            contentDescription = null,
                                            tint = if (med.takenToday) Color(0xFF1D4ED8) else Color(0xFFE65100),
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    
                                    Spacer(modifier = Modifier.width(12.dp))
                                    
                                    Column {
                                        Text(
                                            text = med.name,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (med.takenToday) Color(0xFF1E3A8A) else Color(0xFF1E293B)
                                        )
                                        Text(
                                            text = "${med.doseTiming} • ${med.beforeAfterFood}",
                                            fontSize = 13.sp,
                                            color = Color(0xFF64748B),
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = "Active: ${med.startDate} to ${med.endDate}",
                                            fontSize = 11.sp,
                                            color = Color(0xFF94A3B8)
                                        )
                                    }
                                }

                                // Delete medicine button
                                IconButton(
                                    onClick = { viewModel.deleteMedicine(med) },
                                    modifier = Modifier.testTag("delete_med_${med.id}")
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete medication", tint = Color(0xFF94A3B8))
                                }
                            }

                            if (med.imagePath != null) {
                                Spacer(modifier = Modifier.height(12.dp))
                                // Picture label indicator
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White)
                                        .border(BorderStroke(1.dp, Color(0xFFE2E8F0)), RoundedCornerShape(12.dp))
                                        .padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Image, contentDescription = null, tint = SleekPrimaryBlue, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Prescription Photo Added", fontSize = 12.sp, color = SleekPrimaryBlue, fontWeight = FontWeight.Bold)
                                    }
                                    AsyncImage(
                                        model = med.imagePath,
                                        contentDescription = "Prescription Photo",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(180.dp)
                                            .clip(RoundedCornerShape(8.dp)),
                                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Interactive state buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // TAKEN BUTTON
                                Button(
                                    onClick = { viewModel.toggleMedicineTaken(med, !med.takenToday) },
                                    modifier = Modifier
                                        .weight(1.2f)
                                        .height(44.dp)
                                        .testTag("med_taken_btn_${med.id}"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (med.takenToday) Color(0xFF10B981) else SleekBlue50,
                                        contentColor = if (med.takenToday) Color.White else Color(0xFF2563EB)
                                    ),
                                    border = if (med.takenToday) null else BorderStroke(1.dp, SleekBlue100),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(
                                        imageVector = if (med.takenToday) Icons.Default.CheckCircle else Icons.Default.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (med.takenToday) "Consumed" else "Log Taken",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }

                                // MISSED ALARM BUTTON
                                Button(
                                    onClick = { viewModel.reportMissedMedicine(med) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .testTag("med_missed_btn_${med.id}"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFFEF2F2),
                                        contentColor = Color(0xFFDC2626)
                                    ),
                                    border = BorderStroke(1.dp, Color(0xFFFFE2E2)),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Error, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        "Missed Alert",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }

                            // Missed dose history counts
                            if (med.missedCount > 0) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Text(
                                        "🚨 Missed total: ${med.missedCount} times (Family alerted)",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFDC2626)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Dialogue form to add medicine schedules
            if (showAddDialog) {
                AlertDialog(
                    onDismissRequest = { showAddDialog = false },
                    title = { Text("Schedule New Medicine", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface) },
                    text = {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = medName,
                                onValueChange = { medName = it },
                                label = { Text("Medicine Name") },
                                placeholder = { Text("e.g. Lipitor 10mg / Metformin 500mg") },
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF2563EB),
                                    unfocusedBorderColor = Color(0xFFCBD5E1),
                                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    focusedLabelColor = Color(0xFF2563EB),
                                    unfocusedLabelColor = Color(0xFF64748B)
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("med_input_name")
                            )

                            OutlinedTextField(
                                value = medTiming,
                                onValueChange = { medTiming = it },
                                label = { Text("Alarm Time (e.g. 08:00 AM)") },
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF2563EB),
                                    unfocusedBorderColor = Color(0xFFCBD5E1),
                                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    focusedLabelColor = Color(0xFF2563EB),
                                    unfocusedLabelColor = Color(0xFF64748B)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text("Timing Food Protocol", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("Before Food", "After Food", "With Food").forEach { label ->
                                    FilterChip(
                                        selected = beforeAfterFood == label,
                                        onClick = { beforeAfterFood = label },
                                        label = { Text(label) },
                                        shape = RoundedCornerShape(100.dp),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = SleekBlue50,
                                            selectedLabelColor = SleekPrimaryBlue
                                        )
                                    )
                                }
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = startDate,
                                    onValueChange = { startDate = it },
                                    label = { Text("Start Date") },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF2563EB),
                                        unfocusedBorderColor = Color(0xFFCBD5E1),
                                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                        focusedLabelColor = Color(0xFF2563EB),
                                        unfocusedLabelColor = Color(0xFF64748B)
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = endDate,
                                    onValueChange = { endDate = it },
                                    label = { Text("End Date") },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF2563EB),
                                        unfocusedBorderColor = Color(0xFFCBD5E1),
                                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                        focusedLabelColor = Color(0xFF2563EB),
                                        unfocusedLabelColor = Color(0xFF64748B)
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Text("Prescription Image (Optional)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        showPhotoSourceDialog = true
                                    }
                                    .background(Color(0xFFF8FAFC))
                                    .border(BorderStroke(1.dp, Color(0xFFE2E8F0)), RoundedCornerShape(12.dp))
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = Color(0xFF64748B))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    if (selectedPhotoName != null) "Photo selected/captured successfully" else "Capture prescription copy",
                                    color = if (selectedPhotoName != null) Color(0xFF2563EB) else Color(0xFF64748B),
                                    fontWeight = if (selectedPhotoName != null) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (medName.isNotBlank()) {
                                    viewModel.addMedicine(
                                        medName,
                                        medTiming,
                                        beforeAfterFood,
                                        startDate,
                                        endDate,
                                        selectedPhotoName
                                    )
                                    // Reset fields
                                    medName = ""
                                    selectedPhotoName = null
                                    showAddDialog = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("confirm_add_med_btn")
                        ) {
                            Text("Add to Schedule", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showAddDialog = false }) {
                            Text("Go Back", color = Color(0xFF64748B), fontWeight = FontWeight.Medium)
                        }
                    }
                )
            }

            if (showPhotoSourceDialog) {
                AlertDialog(
                    onDismissRequest = { showPhotoSourceDialog = false },
                    title = { Text("Upload Prescription Image", fontWeight = FontWeight.Bold) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    cameraLauncher.launch(null)
                                    showPhotoSourceDialog = false
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                            ) {
                                Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Take Photo with Camera", color = Color.White)
                            }
                            Button(
                                onClick = {
                                    galleryLauncher.launch("image/*")
                                    showPhotoSourceDialog = false
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                            ) {
                                Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Choose from Gallery", color = Color.White)
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showPhotoSourceDialog = false }) {
                            Text("Cancel", color = Color(0xFF64748B))
                        }
                    }
                )
            }
        }
    }
}
val IconSize: (Int) -> Modifier get() = { size ->
    Modifier.size(size.dp)
}
