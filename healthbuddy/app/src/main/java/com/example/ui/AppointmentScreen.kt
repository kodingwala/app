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
fun AppointmentScreen(
    viewModel: MainViewModel
) {
    val appointments by viewModel.allAppointments.collectAsState()
    val scope = rememberCoroutineScope()

    var showAddDialog by remember { mutableStateOf(false) }
    var doctorName by remember { mutableStateOf("") }
    var hospitalName by remember { mutableStateOf("") }
    var appointmentDate by remember { mutableStateOf("2026-05-25") }
    var appointmentTime by remember { mutableStateOf("10:30 AM") }
    var extraNotes by remember { mutableStateOf("") }
    var selectedPrescriptionName by remember { mutableStateOf<String?>(null) } // Simulated prescription photo

    val context = LocalContext.current
    var showPhotoSourceDialog by remember { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val path = ImageStorageHelper.saveUriToInternalStorage(context, uri)
            if (path != null) {
                selectedPrescriptionName = path
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            val path = ImageStorageHelper.saveBitmapToInternalStorage(context, bitmap)
            if (path != null) {
                selectedPrescriptionName = path
            }
        }
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                TopAppBar(
                    title = { Text("Dr. Consultations", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color(0xFF2563EB)) },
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
                // Schedule New Appointment Action Button
                item {
                    Button(
                        onClick = { showAddDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("add_appt_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add Doctor Appointment", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                if (appointments.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    Icons.Default.Info,
                                    contentDescription = null,
                                    tint = Color(0xFF94A3B8),
                                    modifier = Modifier.size(56.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    "No upcoming consultations",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E293B)
                                )
                                Text(
                                    "Schedule doctor times to receive notification checks 1 day and 1 hour before scheduled consultation slots.",
                                    color = Color(0xFF64748B),
                                    lineHeight = 20.sp,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(top = 8.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                }

                items(appointments) { appt ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("appt_card_${appt.id}"),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    // Doctor visual emblem
                                    Box(
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(SleekIndigo50),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.AccountBox,
                                            contentDescription = null,
                                            tint = SleekIndigo700,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                    
                                    Spacer(modifier = Modifier.width(16.dp))
                                    
                                    Column {
                                        Text(
                                            text = "Dr. ${appt.doctorName}",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1E293B)
                                        )
                                        Text(
                                            text = "${appt.hospitalName}",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF475569)
                                        )
                                        Text(
                                            text = "Scheduled: ${appt.dateTimeString}",
                                            fontSize = 13.sp,
                                            color = SleekIndigo700,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                // Delete appointment button
                                IconButton(
                                    onClick = { viewModel.deleteAppointment(appt) },
                                    modifier = Modifier.testTag("cancel_appt_${appt.id}")
                                ) {
                                    Icon(Icons.Default.Cancel, contentDescription = "Cancel appointment", tint = Color(0xFF94A3B8))
                                }
                            }

                            if (appt.notes.isNotBlank()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFFF8FAFC))
                                        .border(BorderStroke(1.dp, Color(0xFFE2E8F0)), RoundedCornerShape(12.dp))
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        text = "Notes: ${appt.notes}",
                                        fontSize = 13.sp,
                                        color = Color(0xFF475569)
                                    )
                                }
                            }

                            if (appt.prescriptionImagePath != null) {
                                Spacer(modifier = Modifier.height(12.dp))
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
                                        Text("Prescription attachment", fontSize = 12.sp, color = SleekPrimaryBlue, fontWeight = FontWeight.Bold)
                                    }
                                    AsyncImage(
                                        model = appt.prescriptionImagePath,
                                        contentDescription = "Prescription Photo",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(180.dp)
                                            .clip(RoundedCornerShape(8.dp)),
                                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                    )
                                }
                            }

                            // Smart Alert reminder tags
                            Spacer(modifier = Modifier.height(16.dp))
                            Divider(color = Color(0xFFF1F5F9))
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Alert reminders:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
                                
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(100.dp))
                                        .background(SleekBlue50)
                                        .border(BorderStroke(1.dp, SleekBlue100), RoundedCornerShape(100.dp))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("1 Day Before", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SleekPrimaryBlue)
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(100.dp))
                                        .background(SleekEmerald50)
                                        .border(BorderStroke(1.dp, SleekEmerald100), RoundedCornerShape(100.dp))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("1 Hour Before", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF047857))
                                }
                            }
                        }
                    }
                }
            }

            // Dialogue form to add doctor appointment schedule
            if (showAddDialog) {
                AlertDialog(
                    onDismissRequest = { showAddDialog = false },
                    title = { Text("Create Appointment Reminder", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                    text = {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = doctorName,
                                onValueChange = { doctorName = it },
                                label = { Text("Doctor Name") },
                                placeholder = { Text("e.g. Dr. Robert Chen (Cardiologist)") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF2563EB),
                                    unfocusedBorderColor = Color(0xFFCBD5E1),
                                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    focusedLabelColor = Color(0xFF2563EB),
                                    unfocusedLabelColor = Color(0xFF64748B)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("appt_input_doctor")
                            )

                            OutlinedTextField(
                                value = hospitalName,
                                onValueChange = { hospitalName = it },
                                label = { Text("Hospital / Clinic Name") },
                                placeholder = { Text("e.g. St. Jude Memorial Care") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF2563EB),
                                    unfocusedBorderColor = Color(0xFFCBD5E1),
                                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    focusedLabelColor = Color(0xFF2563EB),
                                    unfocusedLabelColor = Color(0xFF64748B)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = appointmentDate,
                                    onValueChange = { appointmentDate = it },
                                    label = { Text("Date (YYYY-MM-DD)") },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF2563EB),
                                        unfocusedBorderColor = Color(0xFFCBD5E1),
                                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                        focusedLabelColor = Color(0xFF2563EB),
                                        unfocusedLabelColor = Color(0xFF64748B)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1.1f)
                                )
                                OutlinedTextField(
                                    value = appointmentTime,
                                    onValueChange = { appointmentTime = it },
                                    label = { Text("Time (e.g. 10:30 AM)") },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF2563EB),
                                        unfocusedBorderColor = Color(0xFFCBD5E1),
                                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                        focusedLabelColor = Color(0xFF2563EB),
                                        unfocusedLabelColor = Color(0xFF64748B)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(0.9f)
                                )
                            }

                            OutlinedTextField(
                                value = extraNotes,
                                onValueChange = { extraNotes = it },
                                label = { Text("Appointment Notes (Optional)") },
                                placeholder = { Text("e.g. Regular cardiac screening. Empty stomach needed.") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF2563EB),
                                    unfocusedBorderColor = Color(0xFFCBD5E1),
                                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    focusedLabelColor = Color(0xFF2563EB),
                                    unfocusedLabelColor = Color(0xFF64748B)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text("Previous Prescription Scan (Optional)", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        showPhotoSourceDialog = true
                                    }
                                    .background(Color(0xFFF5F5F5), RoundedCornerShape(8.dp))
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = Color.Gray)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    if (selectedPrescriptionName != null) "Prescription Photo Added" else "Click to upload previous prescription",
                                    color = if (selectedPrescriptionName != null) MaterialTheme.colorScheme.primary else Color.Gray,
                                    fontWeight = if (selectedPrescriptionName != null) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (doctorName.isNotBlank() && hospitalName.isNotBlank()) {
                                    viewModel.addAppointment(
                                        doctorName,
                                        hospitalName,
                                        appointmentDate,
                                        appointmentTime,
                                        extraNotes,
                                        selectedPrescriptionName
                                    )
                                    // Reset fields
                                    doctorName = ""
                                    hospitalName = ""
                                    extraNotes = ""
                                    selectedPrescriptionName = null
                                    showAddDialog = false
                                }
                            },
                            modifier = Modifier.testTag("confirm_appt_btn")
                        ) {
                            Text("Schedule consultation")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showAddDialog = false }) {
                            Text("Go Back")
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
