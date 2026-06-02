package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.layout.ContentScale
import com.example.BuildConfig
import com.example.data.database.ReportEntity
import com.example.data.model.HeatItem
import com.example.data.model.ProductionData
import com.example.data.model.ShiftDataSubset
import com.example.data.model.ConsolidatedProductionData
import com.example.ui.theme.ActiveGreen
import com.example.ui.theme.BlastGold
import com.example.ui.theme.ErrorRust
import com.example.ui.theme.MoltenOrange
import com.example.ui.viewmodel.ProductionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: ProductionViewModel = viewModel()
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var currentTab by remember { mutableStateOf(0) } // 0 = Report Generator, 1 = History Logs

    // Dialog state for Generated Report output
    var showReportDialog by remember { mutableStateOf(false) }
    var generatedReportText by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SteelMillLogo()
                        Column {
                            Text(
                                "Production Report Assistant",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                "Steel Melting & Rolling Mills",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(4.dp)
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
            ) {
                NavigationBarItem(
                    selected = currentTab == 0,
                    onClick = { currentTab = 0 },
                    icon = { Icon(Icons.Default.Assignment, contentDescription = "Editor") },
                    label = { Text("Report Editor") }
                )
                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = { currentTab = 1 },
                    icon = { Icon(Icons.Default.History, contentDescription = "History") },
                    label = { Text("Shift History") }
                )
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            when (currentTab) {
                0 -> EditorTabContent(
                    viewModel = viewModel,
                    onPreviewReport = {
                        if (viewModel.activeModeTab == 1) {
                            generatedReportText = viewModel.consolidatedModel.toFormattedReport()
                        } else {
                            val productionData = viewModel.getProductionData()
                            generatedReportText = productionData.toFormattedReport()
                        }
                        showReportDialog = true
                    }
                )
                1 -> HistoryTabContent(
                    viewModel = viewModel
                )
            }
        }
    }

    // Modal Dialog to display perfectly formatted production report
    if (showReportDialog) {
        Dialog(onDismissRequest = { showReportDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.85f)
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Production Report Output",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        IconButton(onClick = { showReportDialog = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }

                    Divider(modifier = Modifier.padding(vertical = 8.dp))

                    // Raw aligned fixed-font block matching strict rule constraints exactly
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .background(Color.Black)
                            .padding(8.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = generatedReportText,
                            color = Color(0xFF00FF00), // Retro Terminal Monitor green
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Divider(modifier = Modifier.padding(vertical = 8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(generatedReportText))
                                Toast.makeText(context, "Report copied to clipboard!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, sizeModifier())
                            Spacer(Modifier.width(4.dp))
                            Text("Copy Report", fontSize = 13.sp)
                        }

                        Button(
                            onClick = {
                                if (viewModel.activeModeTab == 1) {
                                    viewModel.saveConsolidatedReportToDb {
                                        Toast.makeText(context, "Consolidated report saved to history database!", Toast.LENGTH_SHORT).show()
                                        showReportDialog = false
                                    }
                                } else {
                                    viewModel.saveReportToDb {
                                        Toast.makeText(context, "Report saved to history database!", Toast.LENGTH_SHORT).show()
                                        showReportDialog = false
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, sizeModifier())
                            Spacer(Modifier.width(4.dp))
                            Text("Save History", fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

private fun sizeModifier(): Modifier = Modifier.size(16.dp)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditorTabContent(
    viewModel: ProductionViewModel,
    onPreviewReport: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Premium Industrial Brand Hero Banner
        IndustrialBrandHeroBanner()

        // Tab header selection for report mode
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val isSingle = viewModel.activeModeTab == 0
            FilledTonalButton(
                onClick = { viewModel.activeModeTab = 0 },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = if (isSingle) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (isSingle) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.ListAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Solo Shift (Mode 1)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }

            val isConsolidated = viewModel.activeModeTab == 1
            FilledTonalButton(
                onClick = { viewModel.activeModeTab = 1 },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = if (isConsolidated) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (isConsolidated) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Analytics, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Master Consolidated (Mode 2)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        if (viewModel.activeModeTab == 1) {
            ConsolidatedEditorLayout(viewModel = viewModel, onPreviewReport = onPreviewReport)
        } else {
            SoloShiftFormContent(viewModel = viewModel, onPreviewReport = onPreviewReport)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SoloShiftFormContent(
    viewModel: ProductionViewModel,
    onPreviewReport: () -> Unit
) {
    val context = LocalContext.current
    var selectedScenarioIndex by remember { mutableStateOf(0) }
    val scenarioNames = listOf(
        "Shift A (Scenario 30-May)",
        "Shift B (Scenario 30-May)",
        "Shift A (Scenario 1-June)"
    )

    // Image Upload State Hooks supporting multiple registers/pages at once (e.g. CCM 1, CCM 2, BRM, WRM)
    val selectedBitmaps = remember { mutableStateListOf<android.graphics.Bitmap>() }
    
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        uri?.let {
            val bitmap = uriToBitmap(context, it)
            if (bitmap != null) {
                selectedBitmaps.add(bitmap)
                Toast.makeText(context, "Page #${selectedBitmaps.size} added successfully!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: android.graphics.Bitmap? ->
        bitmap?.let {
            selectedBitmaps.add(it)
            Toast.makeText(context, "Photo #${selectedBitmaps.size} captured successfully!", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            try {
                cameraLauncher.launch(null)
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to launch camera: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "Camera permission is required to snap photos directly.", Toast.LENGTH_LONG).show()
        }
    }

    fun checkAndLaunchCamera() {
        val permission = android.Manifest.permission.CAMERA
        val isGranted = androidx.core.content.ContextCompat.checkSelfPermission(
            context,
            permission
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        
        if (isGranted) {
            try {
                cameraLauncher.launch(null)
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to launch camera: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        } else {
            cameraPermissionLauncher.launch(permission)
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        
        // 1. Extraction Assistant Panel
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.AutoAwesome,
                        contentDescription = "AI Extraction Engine",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text("AI Document & Multi-Photo Extraction Engine", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                Text(
                    "Upload photos of CCM-1, CCM-2, BRM, or WRM heat cards (all at once as multiple pages/photos) or select a preloaded scenario dataset to prepare your live report worksheet instantly.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Multiple Image Upload / Horizontal Scroll Preview Row
                if (selectedBitmaps.isEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Gallery Option
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(130.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.08f))
                                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                .clickable { galleryLauncher.launch("image/*") }
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AddPhotoAlternate,
                                    contentDescription = "Open Gallery",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "Open Gallery",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    "Choose Heat Logs",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        // Camera Option
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(130.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.08f))
                                .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                .clickable { checkAndLaunchCamera() }
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = "Take Camera Photo",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "Take Photo",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.secondary,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    "Capture log directly",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Loaded Heat Card Pages / Photos (${selectedBitmaps.size}):",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            selectedBitmaps.forEachIndexed { index, bitmap ->
                                Box(
                                    modifier = Modifier
                                        .size(110.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                ) {
                                    Image(
                                        bitmap = bitmap.asImageBitmap(),
                                        contentDescription = "Uploaded Page ${index + 1}",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                    // Shield Label
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .background(Color.Black.copy(alpha = 0.75f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            "Page ${index + 1}",
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    // Tiny round delete button
                                    IconButton(
                                        onClick = {
                                            selectedBitmaps.removeAt(index)
                                            Toast.makeText(context, "Page removed", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                            .size(24.dp)
                                            .background(Color.Black.copy(alpha = 0.65f), shape = RoundedCornerShape(12.dp))
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Clear Photo Page",
                                            tint = Color.White,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }

                            // Add via Gallery
                            Box(
                                modifier = Modifier
                                    .size(110.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.12f))
                                    .clickable { galleryLauncher.launch("image/*") }
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AddPhotoAlternate,
                                        contentDescription = "Add from Gallery",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        "+ Gallery",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            // Add via Camera
                            Box(
                                modifier = Modifier
                                    .size(110.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.12f))
                                    .clickable { checkAndLaunchCamera() }
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CameraAlt,
                                        contentDescription = "Add via Camera",
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        "+ Camera",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }
                }

                // Scenario Slider Selection (Shown either way, serving as fallback or index reference)
                Column {
                    Text(
                        if (selectedBitmaps.isNotEmpty()) "Choose scenario profile to map parsing context to:" else "Or Select Preloaded Demo Scenario Dataset:",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        scenarioNames.forEachIndexed { index, name ->
                            FilterChip(
                                selected = selectedScenarioIndex == index,
                                onClick = { selectedScenarioIndex = index },
                                label = { Text(name, fontSize = 11.sp) }
                            )
                        }
                    }
                }

                // AI Key warning notification
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceColorAtElevation(6.dp))
                        .padding(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = "API status",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (selectedBitmaps.isNotEmpty() && BuildConfig.GEMINI_API_KEY.isEmpty()) 
                                "Local Simulator will extract high-fidelity sample metrics for chosen scenario since real Gemini Key is missing in Secrets Panel."
                            else 
                                viewModel.aiApiKeyStatusMessage,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            viewModel.clearForm()
                            selectedBitmaps.clear()
                            Toast.makeText(context, "Form & photos cleared!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, sizeModifier())
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reset Editor", fontSize = 12.sp)
                    }

                    Button(
                        onClick = {
                            viewModel.runDocumentExtraction(
                                scenarioName = scenarioNames[selectedScenarioIndex],
                                scenarioIndex = selectedScenarioIndex,
                                customBitmaps = selectedBitmaps.toList()
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedBitmaps.isNotEmpty()) Color(0xFFE67E22) else MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.weight(1.5f),
                        enabled = !viewModel.isExtracting
                    ) {
                        if (viewModel.isExtracting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Analyzing OCR...", fontSize = 12.sp)
                        } else {
                            Icon(
                                imageVector = if (selectedBitmaps.isNotEmpty()) Icons.Default.DocumentScanner else Icons.Default.AutoAwesome,
                                contentDescription = null,
                                modifier = sizeModifier()
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (selectedBitmaps.isNotEmpty()) "Extract Photo Data" else "AI Extract & Load",
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                viewModel.extractionError?.let { err ->
                    Text(
                        text = "Error: $err",
                        color = ErrorRust,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // 2. Real-time Calculation Verification Alerts
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Shift Rules & Mathematical Verifications", fontWeight = FontWeight.Bold, fontSize = 13.sp)

                // WRM PC Check
                VerificationStatusRow(
                    title = "WRM Total PCs matches heats sum? (${viewModel.wrmHeatsList.sumOf { it.pcs }} vs ${viewModel.wrmPcs})",
                    isPassing = viewModel.isWrmSumAccurate,
                    info = "Rule 7 Cross check: Total PCs must strictly equal the sum of constituent individual heats"
                )

                // BRM PC Check
                VerificationStatusRow(
                    title = "BRM Total PCs matches cumulative heats? (${viewModel.brmHeatsList.sumOf { it.pcs }} vs ${viewModel.brmPcs})",
                    isPassing = viewModel.isBrmSumAccurate,
                    info = "Rule 7 Cross check: Sum items accurately across all paper sheets"
                )

                // Dispatch Check
                VerificationStatusRow(
                    title = "Total Dispatch sums correctly? (Ext: ${viewModel.extDispVeh} veh + CSSY: ${viewModel.cssyVeh} veh = ${viewModel.totDispVeh} veh)",
                    isPassing = viewModel.isDispatchMathAccurate,
                    info = "Rule 5 Constraint: Sum vehicles and MT matching dispatcher records precisely"
                )
            }
        }

        // 3. Structured Accordion Cards with TextInputs
        Text("Report Configuration Grid", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)

        val spacing = 12.dp

        // A. Shift Details Meta Section
        ExpandableSectionCard(title = "General Context Parameters", icon = Icons.Default.DateRange) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                OutlinedTextField(
                    value = viewModel.dateState,
                    onValueChange = { viewModel.dateState = it },
                    label = { Text("Production Date") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = viewModel.shiftState,
                    onValueChange = { viewModel.shiftState = it },
                    label = { Text("Shift (A/B/C)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = viewModel.nextInchargeState,
                onValueChange = { viewModel.nextInchargeState = it },
                label = { Text("Next Shift Incharge Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        // B. CCM Continuous Caster Production States
        ExpandableSectionCard(title = "CCM Caster Logs", icon = Icons.Default.DirectionsBoat) {
            Text("CCM Caster Line 1", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BlastGold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                OutlinedTextField(
                    value = viewModel.ccm1Heat,
                    onValueChange = { viewModel.ccm1Heat = it },
                    label = { Text("Total Heat") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = viewModel.ccm1Pcs,
                    onValueChange = { viewModel.ccm1Pcs = it },
                    label = { Text("Total PCs") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = viewModel.ccm1Weight,
                    onValueChange = { viewModel.ccm1Weight = it },
                    label = { Text("Weight (MT)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            Spacer(Modifier.height(12.dp))
            Text("CCM Caster Line 2", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BlastGold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                OutlinedTextField(
                    value = viewModel.ccm2Heat,
                    onValueChange = { viewModel.ccm2Heat = it },
                    label = { Text("Total Heat") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = viewModel.ccm2Pcs,
                    onValueChange = { viewModel.ccm2Pcs = it },
                    label = { Text("Total PCs") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = viewModel.ccm2Weight,
                    onValueChange = { viewModel.ccm2Weight = it },
                    label = { Text("Weight (MT)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
            Spacer(Modifier.height(4.dp))
            OutlinedTextField(
                value = viewModel.ccm2HC,
                onValueChange = { viewModel.ccm2HC = it },
                label = { Text("CCM2 Heating Parameter (H/C)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        // C. Wire Rod Mill (WRM) Rolling States [Rule 4 enforced]
        ExpandableSectionCard(title = "WRM Wire Rod Mill", icon = Icons.Default.Waves) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                OutlinedTextField(
                    value = viewModel.wrmHeat,
                    onValueChange = { viewModel.wrmHeat = it },
                    label = { Text("Total Heat") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = viewModel.wrmPcs,
                    onValueChange = { viewModel.wrmPcs = it },
                    label = { Text("Total Regular PCs") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            Spacer(Modifier.height(8.dp))
            Text("WRM SL Short Length Log (Excluded from Main Total PCs)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ErrorRust)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                OutlinedTextField(
                    value = viewModel.wrmSl11_5,
                    onValueChange = { viewModel.wrmSl11_5 = it },
                    label = { Text("11.5m PCs") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = viewModel.wrmSl9_5,
                    onValueChange = { viewModel.wrmSl9_5 = it },
                    label = { Text("9.5m PCs") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = viewModel.wrmSl6_5,
                    onValueChange = { viewModel.wrmSl6_5 = it },
                    label = { Text("6.5m PCs") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            // Heats items configuration Grid (Rule 7 manual verification)
            Spacer(Modifier.height(12.dp))
            Text("WRM Heat-wise Breakdown (${viewModel.wrmHeatsList.size} Heats)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            HeatsBreakdownGrid(
                heats = viewModel.wrmHeatsList,
                onAdd = { viewModel.wrmHeatsList.add(HeatItem("W", 0)) },
                onRemove = { if (viewModel.wrmHeatsList.isNotEmpty()) viewModel.wrmHeatsList.removeAt(viewModel.wrmHeatsList.lastIndex) },
                onUpdate = { index, heatItem -> viewModel.wrmHeatsList[index] = heatItem }
            )
        }

        // D. Bar Mill (BRM) Rolling States [Rule 4 & 5 enforced]
        ExpandableSectionCard(title = "BRM Bar Rolling Mill", icon = Icons.Default.GridOn) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                OutlinedTextField(
                    value = viewModel.brmHeat,
                    onValueChange = { viewModel.brmHeat = it },
                    label = { Text("Total Heat") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = viewModel.brmPcs,
                    onValueChange = { viewModel.brmPcs = it },
                    label = { Text("Total Regular PCs") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            Spacer(Modifier.height(8.dp))
            Text("BRM SL Short Length Log (Excluded from Main Total PCs)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ErrorRust)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                OutlinedTextField(
                    value = viewModel.brmSl11_5,
                    onValueChange = { viewModel.brmSl11_5 = it },
                    label = { Text("11.5m PCs") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = viewModel.brmSl9_5,
                    onValueChange = { viewModel.brmSl9_5 = it },
                    label = { Text("9.5m PCs") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = viewModel.brmSl6_5,
                    onValueChange = { viewModel.brmSl6_5 = it },
                    label = { Text("6.5m PCs") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
            Spacer(Modifier.height(4.dp))
            OutlinedTextField(
                value = viewModel.brmNonMono,
                onValueChange = { viewModel.brmNonMono = it },
                label = { Text("Non Mono (PCs)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // BRM Heats items (Rule 7 manual verification)
            Spacer(Modifier.height(12.dp))
            Text("BRM Heat-wise Breakdown (${viewModel.brmHeatsList.size} Heats)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            HeatsBreakdownGrid(
                heats = viewModel.brmHeatsList,
                onAdd = { viewModel.brmHeatsList.add(HeatItem("B", 0)) },
                onRemove = { if (viewModel.brmHeatsList.isNotEmpty()) viewModel.brmHeatsList.removeAt(viewModel.brmHeatsList.lastIndex) },
                onUpdate = { index, heatItem -> viewModel.brmHeatsList[index] = heatItem }
            )
        }

        // E. External & Internal Dispatch Logistics Sheet
        ExpandableSectionCard(title = "Dispatch & Logistics", icon = Icons.Default.LocalShipping) {
            Text("External Customer Delivery", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                OutlinedTextField(
                    value = viewModel.extDispVeh,
                    onValueChange = { viewModel.extDispVeh = it },
                    label = { Text("Vehicle count") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = viewModel.extDispWt,
                    onValueChange = { viewModel.extDispWt = it },
                    label = { Text("Weight (MT)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1.2f),
                    singleLine = true
                )
            }

            Spacer(Modifier.height(12.dp))
            Text("Internal CSSY Yard Transfer", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                OutlinedTextField(
                    value = viewModel.cssyVeh,
                    onValueChange = { viewModel.cssyVeh = it },
                    label = { Text("Vehicle count") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = viewModel.cssyWt,
                    onValueChange = { viewModel.cssyWt = it },
                    label = { Text("Weight (MT)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1.2f),
                    singleLine = true
                )
            }

            Spacer(Modifier.height(12.dp))
            Text("Totals & Pending Loadings", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BlastGold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                OutlinedTextField(
                    value = viewModel.totDispVeh,
                    onValueChange = { viewModel.totDispVeh = it },
                    label = { Text("Total Vehicles") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = viewModel.totDispWt,
                    onValueChange = { viewModel.totDispWt = it },
                    label = { Text("Total Weight (MT)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1.2f),
                    singleLine = true
                )
            }
            Spacer(Modifier.height(4.dp))
            OutlinedTextField(
                value = viewModel.pendingVeh,
                onValueChange = { viewModel.pendingVeh = it },
                label = { Text("Pending vehicles waiting for loading") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        // F. Steel Grade Distribution MT
        ExpandableSectionCard(title = "Product Quality Grades (MT)", icon = Icons.Default.Grade) {
            OutlinedTextField(
                value = viewModel.gradesHro,
                onValueChange = { viewModel.gradesHro = it },
                label = { Text("HRO(HV) Grade (MT)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = viewModel.gradesE250aHmn,
                onValueChange = { viewModel.gradesE250aHmn = it },
                label = { Text("E250A(HMn) (MT)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = viewModel.gradesE250a,
                onValueChange = { viewModel.gradesE250a = it },
                label = { Text("E250A Base Grade (MT)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = viewModel.gradesE350c_v,
                onValueChange = { viewModel.gradesE350c_v = it },
                label = { Text("E350C(V) (MT)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = viewModel.gradesMsNonPrime,
                onValueChange = { viewModel.gradesMsNonPrime = it },
                label = { Text("MS NONPRIME Secondary (MT)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        // G. SAP Location Transfer
        ExpandableSectionCard(title = "SAP Location Transfer (Auto-Calculated)", icon = Icons.Default.Transform) {
            Text("WRBY", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BlastGold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                OutlinedTextField(
                    value = viewModel.sapWrby12,
                    onValueChange = { viewModel.sapWrby12 = it },
                    label = { Text("12m PCs") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = viewModel.sapWrby115,
                    onValueChange = { viewModel.sapWrby115 = it },
                    label = { Text("11.5m PCs") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = viewModel.sapWrby95,
                    onValueChange = { viewModel.sapWrby95 = it },
                    label = { Text("9.5m PCs") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = viewModel.sapWrby65,
                    onValueChange = { viewModel.sapWrby65 = it },
                    label = { Text("6.5m PCs") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
            Spacer(Modifier.height(8.dp))
            Text("BMBY", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BlastGold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                OutlinedTextField(
                    value = viewModel.sapBmby12,
                    onValueChange = { viewModel.sapBmby12 = it },
                    label = { Text("12m PCs") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = viewModel.sapBmby115,
                    onValueChange = { viewModel.sapBmby115 = it },
                    label = { Text("11.5m PCs") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = viewModel.sapBmby95,
                    onValueChange = { viewModel.sapBmby95 = it },
                    label = { Text("9.5m PCs") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = viewModel.sapBmby65,
                    onValueChange = { viewModel.sapBmby65 = it },
                    label = { Text("6.5m PCs") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
        }

        // 4. Generate report action trigger
        Button(
            onClick = {
                viewModel.recalculateFormulas()
                onPreviewReport()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(vertical = 4.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MoltenOrange
            )
        ) {
            Icon(Icons.Default.Send, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Double-Check & PRINT FINAL REPORT", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun HistoryTabContent(
    viewModel: ProductionViewModel
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val reports by viewModel.savedReports.collectAsState()
    
    var searchVal by remember { mutableStateOf("") }
    val filteredReports = reports.filter {
        it.date.contains(searchVal) || it.shift.contains(searchVal, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(8.dp))
            Text("Shift Production Logs History", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }

        // Search bar
        OutlinedTextField(
            value = searchVal,
            onValueChange = { searchVal = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search by Date (e.g. 30.05.2026) or Shift...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchVal.isNotEmpty()) {
                    IconButton(onClick = { searchVal = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = null)
                    }
                }
            },
            singleLine = true
        )

        if (filteredReports.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "No production records found.\nGenerate and save a report from the editor!",
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredReports, key = { it.id }) { record ->
                    var isExpanded by remember { mutableStateOf(false) }

                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { isExpanded = !isExpanded }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        "Shift Production Report",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        "Date: ${record.date}  |  Shift: ${record.shift}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Row {
                                    IconButton(onClick = {
                                        clipboardManager.setText(AnnotatedString(record.rawReport))
                                        Toast.makeText(context, "Copied production report text!", Toast.LENGTH_SHORT).show()
                                    }) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy")
                                    }
                                    IconButton(onClick = {
                                        viewModel.deleteReport(record.id)
                                        Toast.makeText(context, "Log deleted successfully", Toast.LENGTH_SHORT).show()
                                    }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = ErrorRust)
                                    }
                                }
                            }

                            AnimatedVisibility(
                                visible = isExpanded,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Column(modifier = Modifier.padding(top = 12.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color.Black)
                                            .padding(8.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                    ) {
                                        Text(
                                            text = record.rawReport,
                                            color = Color(0xFF00FF00),
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 10.sp,
                                            lineHeight = 14.sp,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }

                                    Spacer(Modifier.height(8.dp))
                                    Button(
                                        onClick = {
                                            viewModel.loadReportFromHistory(record)
                                            Toast.makeText(context, "Restored into Editor! Tap Shift Editor Tab.", Toast.LENGTH_LONG).show()
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = null, sizeModifier())
                                        Spacer(Modifier.width(4.dp))
                                        Text("Restore Back to Live Editor", fontSize = 12.sp)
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

@Composable
fun VerificationStatusRow(
    title: String,
    isPassing: Boolean,
    info: String
) {
    var showTooltip by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showTooltip = !showTooltip }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isPassing) Icons.Default.CheckCircle else Icons.Default.Warning,
                contentDescription = null,
                tint = if (isPassing) ActiveGreen else ErrorRust,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isPassing) MaterialTheme.colorScheme.onSurface else ErrorRust,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = if (showTooltip) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
        }

        AnimatedVisibility(visible = showTooltip) {
            Text(
                text = info,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 26.dp, bottom = 4.dp)
            )
        }
    }
}

@Composable
fun HeatsBreakdownGrid(
    heats: List<HeatItem>,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
    onUpdate: (Int, HeatItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        heats.forEachIndexed { idx, item ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = item.heatNo,
                    onValueChange = { onUpdate(idx, HeatItem(it, item.pcs)) },
                    label = { Text("Heat #") },
                    modifier = Modifier.weight(1.5f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = if (item.pcs == 0) "" else item.pcs.toString(),
                    onValueChange = { onUpdate(idx, HeatItem(item.heatNo, it.toIntOrNull() ?: 0)) },
                    label = { Text("Pcs") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onRemove, enabled = heats.isNotEmpty()) {
                Icon(Icons.Default.Remove, contentDescription = "Remove")
                Text("Remove Heat", fontSize = 11.sp)
            }
            TextButton(onClick = onAdd) {
                Icon(Icons.Default.Add, contentDescription = "Add")
                Text("Add Heat", fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun ExpandableSectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp))
                        .padding(12.dp)
                ) {
                    content()
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConsolidatedEditorLayout(
    viewModel: ProductionViewModel,
    onPreviewReport: () -> Unit
) {
    val context = LocalContext.current
    val mockConsolidatedPaste = """
Pro. & Dis. Report's
Shift- C,A & B
Date - 30.05.2026
CASTER 1
Production-
Total Heat :- 41
Total PCs :- 976
Weight :- 663.68 MT
CASTER 2
Production-
Total Heat :- 44
Total PCs :- 1104
Weight :- 750.72 MT
WRM TRANSFER
150X150X12mtr.
Total Heat :- 7
Total PCs :- 960
Weight :- 652.80 MT
Short Length :-
150X150X11.5mtr.
38 PCs 25.84 MT
150X150X9.5mtr.
26 PCs 17.68 MT
150X 150X 6.5mtr.
15 PCs 10.20 MT
Total SL transfer- 53.72 MT
BRM TRANSFER
150X150X12mtr.
Total Heat :- 7
Total PCs :- 1160
Weight :- 788.80 MT
Short Length :-
150X150X11.5mtr.
45 PCs 30.60 MT
150X150X9.5mtr.
34 PCs 23.12 MT
150X 150X 6.5mtr.
19 PCs 12.92 MT
Total SL transfer- 66.64 MT
Total short length transfer to both mill 120.36 MT
External Dispatch-:
C Shift
10 Vehicle 250.00 MT
A Shift
12 Vehicle 302.40 MT
B Shift
14 Vehicle 352.80 MT
Total external dispatch-:
36 Vehicle 905.20 MT
Regards:-
Mr. Ramsubodh
    """.trimIndent()

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // 1. Paste Input & Assistant Engine
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.AutoAwesome,
                        contentDescription = "AI Text Extractor",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text("Paste Text Extraction Engine", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                Text(
                    "Paste raw 3-shift logs or messages from previous shifts and let our smart parser mathematically sum up weights, pieces, heats, and dispatch metrics across all shifts.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = viewModel.pastedTextState,
                    onValueChange = { viewModel.pastedTextState = it },
                    label = { Text("Paste raw shift report text here...") },
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    maxLines = 10,
                    textStyle = androidx.compose.ui.text.TextStyle(fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            viewModel.pastedTextState = mockConsolidatedPaste
                            Toast.makeText(context, "Loaded sample 3-shift log preset!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Demo Paste", fontSize = 12.sp)
                    }

                    Button(
                        onClick = {
                            if (viewModel.pastedTextState.trim().isEmpty()) {
                                Toast.makeText(context, "Please paste some report text or use Demo Paste!", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.parseRawText(viewModel.pastedTextState)
                                Toast.makeText(context, "Pasted records parsed and mathematically summarized!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.weight(1.5f),
                        enabled = !viewModel.isExtracting
                    ) {
                        if (viewModel.isExtracting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Analyzing Text...", fontSize = 12.sp)
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("AI Parse text log", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // 2. Global Date & Regards Meta
        ExpandableSectionCard(title = "Consolidated Meta Details", icon = Icons.Default.Settings) {
            val spacing = 12.dp
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                OutlinedTextField(
                    value = viewModel.consolidatedModel.date,
                    onValueChange = { 
                        viewModel.consolidatedModel = viewModel.consolidatedModel.copy(date = it)
                    },
                    label = { Text("Report Date") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = viewModel.consolidatedModel.regards,
                    onValueChange = { 
                        viewModel.consolidatedModel = viewModel.consolidatedModel.copy(regards = it)
                    },
                    label = { Text("Regards Signature") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
        }

        // 3. Shift Wise Consolidated Inputs (C, A, B)
        Text("Shift Data breakdown (Edit to manual adjust)", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
        
        ShiftBreakdownCard(title = "SHIFT C (Night shift / Early morning)", subset = viewModel.consolidatedModel.shiftC) { updated ->
            val finalUpdated = updated.copy(
                wrm12Wt = String.format(java.util.Locale.US, "%.2f", updated.wrm12Pcs * 2.101).toDoubleOrNull() ?: 0.0,
                wrm115Wt = String.format(java.util.Locale.US, "%.2f", updated.wrm115Pcs * 2.013).toDoubleOrNull() ?: 0.0,
                wrm95Wt = String.format(java.util.Locale.US, "%.2f", updated.wrm95Pcs * 1.663).toDoubleOrNull() ?: 0.0,
                wrm65Wt = String.format(java.util.Locale.US, "%.2f", updated.wrm65Pcs * 1.138).toDoubleOrNull() ?: 0.0,
                brm12Wt = String.format(java.util.Locale.US, "%.2f", updated.brm12Pcs * 2.101).toDoubleOrNull() ?: 0.0,
                brm115Wt = String.format(java.util.Locale.US, "%.2f", updated.brm115Pcs * 2.013).toDoubleOrNull() ?: 0.0,
                brm95Wt = String.format(java.util.Locale.US, "%.2f", updated.brm95Pcs * 1.663).toDoubleOrNull() ?: 0.0,
                brm65Wt = String.format(java.util.Locale.US, "%.2f", updated.brm65Pcs * 1.138).toDoubleOrNull() ?: 0.0,
                ccm1Wt = String.format(java.util.Locale.US, "%.2f", updated.ccm1Pcs * 2.101).toDoubleOrNull() ?: 0.0,
                ccm2Wt = String.format(java.util.Locale.US, "%.2f", updated.ccm2Pcs * 2.101).toDoubleOrNull() ?: 0.0
            )
            viewModel.consolidatedModel = viewModel.consolidatedModel.copy(shiftC = finalUpdated)
        }
        
        ShiftBreakdownCard(title = "SHIFT A (Morning shift / Afternoon)", subset = viewModel.consolidatedModel.shiftA) { updated ->
            val finalUpdated = updated.copy(
                wrm12Wt = String.format(java.util.Locale.US, "%.2f", updated.wrm12Pcs * 2.101).toDoubleOrNull() ?: 0.0,
                wrm115Wt = String.format(java.util.Locale.US, "%.2f", updated.wrm115Pcs * 2.013).toDoubleOrNull() ?: 0.0,
                wrm95Wt = String.format(java.util.Locale.US, "%.2f", updated.wrm95Pcs * 1.663).toDoubleOrNull() ?: 0.0,
                wrm65Wt = String.format(java.util.Locale.US, "%.2f", updated.wrm65Pcs * 1.138).toDoubleOrNull() ?: 0.0,
                brm12Wt = String.format(java.util.Locale.US, "%.2f", updated.brm12Pcs * 2.101).toDoubleOrNull() ?: 0.0,
                brm115Wt = String.format(java.util.Locale.US, "%.2f", updated.brm115Pcs * 2.013).toDoubleOrNull() ?: 0.0,
                brm95Wt = String.format(java.util.Locale.US, "%.2f", updated.brm95Pcs * 1.663).toDoubleOrNull() ?: 0.0,
                brm65Wt = String.format(java.util.Locale.US, "%.2f", updated.brm65Pcs * 1.138).toDoubleOrNull() ?: 0.0,
                ccm1Wt = String.format(java.util.Locale.US, "%.2f", updated.ccm1Pcs * 2.101).toDoubleOrNull() ?: 0.0,
                ccm2Wt = String.format(java.util.Locale.US, "%.2f", updated.ccm2Pcs * 2.101).toDoubleOrNull() ?: 0.0
            )
            viewModel.consolidatedModel = viewModel.consolidatedModel.copy(shiftA = finalUpdated)
        }

        ShiftBreakdownCard(title = "SHIFT B (Evening shift)", subset = viewModel.consolidatedModel.shiftB) { updated ->
            val finalUpdated = updated.copy(
                wrm12Wt = String.format(java.util.Locale.US, "%.2f", updated.wrm12Pcs * 2.101).toDoubleOrNull() ?: 0.0,
                wrm115Wt = String.format(java.util.Locale.US, "%.2f", updated.wrm115Pcs * 2.013).toDoubleOrNull() ?: 0.0,
                wrm95Wt = String.format(java.util.Locale.US, "%.2f", updated.wrm95Pcs * 1.663).toDoubleOrNull() ?: 0.0,
                wrm65Wt = String.format(java.util.Locale.US, "%.2f", updated.wrm65Pcs * 1.138).toDoubleOrNull() ?: 0.0,
                brm12Wt = String.format(java.util.Locale.US, "%.2f", updated.brm12Pcs * 2.101).toDoubleOrNull() ?: 0.0,
                brm115Wt = String.format(java.util.Locale.US, "%.2f", updated.brm115Pcs * 2.013).toDoubleOrNull() ?: 0.0,
                brm95Wt = String.format(java.util.Locale.US, "%.2f", updated.brm95Pcs * 1.663).toDoubleOrNull() ?: 0.0,
                brm65Wt = String.format(java.util.Locale.US, "%.2f", updated.brm65Pcs * 1.138).toDoubleOrNull() ?: 0.0,
                ccm1Wt = String.format(java.util.Locale.US, "%.2f", updated.ccm1Pcs * 2.101).toDoubleOrNull() ?: 0.0,
                ccm2Wt = String.format(java.util.Locale.US, "%.2f", updated.ccm2Pcs * 2.101).toDoubleOrNull() ?: 0.0
            )
            viewModel.consolidatedModel = viewModel.consolidatedModel.copy(shiftB = finalUpdated)
        }

        // 4. Verification Check Card for Mode 2
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Pre-Print Mathematical Summary", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                
                val c = viewModel.consolidatedModel
                val sumC1Heat = c.shiftC.ccm1Heat + c.shiftA.ccm1Heat + c.shiftB.ccm1Heat
                val sumC1Pcs = c.shiftC.ccm1Pcs + c.shiftA.ccm1Pcs + c.shiftB.ccm1Pcs
                val sumC1Wt = c.shiftC.ccm1Wt + c.shiftA.ccm1Wt + c.shiftB.ccm1Wt

                val sumC2Heat = c.shiftC.ccm2Heat + c.shiftA.ccm2Heat + c.shiftB.ccm2Heat
                val sumC2Pcs = c.shiftC.ccm2Pcs + c.shiftA.ccm2Pcs + c.shiftB.ccm2Pcs
                val sumC2Wt = c.shiftC.ccm2Wt + c.shiftA.ccm2Wt + c.shiftB.ccm2Wt

                val wrmSumPcs = c.shiftC.wrm12Pcs + c.shiftA.wrm12Pcs + c.shiftB.wrm12Pcs
                val brmSumPcs = c.shiftC.brm12Pcs + c.shiftA.brm12Pcs + c.shiftB.brm12Pcs

                val wrmSlTotal = c.shiftC.wrm115Wt + c.shiftA.wrm115Wt + c.shiftB.wrm115Wt +
                                 c.shiftC.wrm95Wt + c.shiftA.wrm95Wt + c.shiftB.wrm95Wt +
                                 c.shiftC.wrm65Wt + c.shiftA.wrm65Wt + c.shiftB.wrm65Wt

                val brmSlTotal = c.shiftC.brm115Wt + c.shiftA.brm115Wt + c.shiftB.brm115Wt +
                                 c.shiftC.brm95Wt + c.shiftA.brm95Wt + c.shiftB.brm95Wt +
                                 c.shiftC.brm65Wt + c.shiftA.brm65Wt + c.shiftB.brm65Wt

                val totalVeh = c.shiftC.dispatchVeh + c.shiftA.dispatchVeh + c.shiftB.dispatchVeh
                val totalWt = c.shiftC.dispatchWt + c.shiftA.dispatchWt + c.shiftB.dispatchWt

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Caster 1 (Total/Sum):", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("$sumC1Heat H / $sumC1Pcs PCs / ${String.format(java.util.Locale.US, "%.1f", sumC1Wt)} MT", fontSize = 11.sp)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Caster 2 (Total/Sum):", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("$sumC2Heat H / $sumC2Pcs PCs / ${String.format(java.util.Locale.US, "%.1f", sumC2Wt)} MT", fontSize = 11.sp)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("WRM 12m PCs / Sl Transfer:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("$wrmSumPcs PCs / ${String.format(java.util.Locale.US, "%.1f", wrmSlTotal)} MT", fontSize = 11.sp)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("BRM 12m PCs / Sl Transfer:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("$brmSumPcs PCs / ${String.format(java.util.Locale.US, "%.1f", brmSlTotal)} MT", fontSize = 11.sp)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Dispatch Vehicles / Weight:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("$totalVeh Veh / ${String.format(java.util.Locale.US, "%.1f", totalWt)} MT", fontSize = 11.sp)
                }
            }
        }

        // 5. PRINT CONSOLIDATED REPORT
        Button(
            onClick = onPreviewReport,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(vertical = 4.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MoltenOrange
            )
        ) {
            Icon(Icons.Default.Send, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Double-Check & PRINT CONSOLIDATED", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun ShiftBreakdownCard(
    title: String,
    subset: ShiftDataSubset,
    onSubsetChanged: (ShiftDataSubset) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val spacing = 8.dp

    ElevatedCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Text("View Details", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
            }

            if (expanded) {
                Spacer(Modifier.height(12.dp))
                
                // Caster 1
                Text("CASTER 1 PRODUCTION", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = BlastGold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                    OutlinedTextField(
                        value = if (subset.ccm1Heat == 0) "" else subset.ccm1Heat.toString(),
                        onValueChange = { onSubsetChanged(subset.copy(ccm1Heat = it.toIntOrNull() ?: 0)) },
                        label = { Text("Heats") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = if (subset.ccm1Pcs == 0) "" else subset.ccm1Pcs.toString(),
                        onValueChange = { onSubsetChanged(subset.copy(ccm1Pcs = it.toIntOrNull() ?: 0)) },
                        label = { Text("PCs") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = if (subset.ccm1Wt == 0.0) "" else subset.ccm1Wt.toString(),
                        onValueChange = { onSubsetChanged(subset.copy(ccm1Wt = it.toDoubleOrNull() ?: 0.0)) },
                        label = { Text("MT") },
                        modifier = Modifier.weight(1.2f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }

                Spacer(Modifier.height(8.dp))
                // Caster 2
                Text("CASTER 2 PRODUCTION", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = BlastGold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                    OutlinedTextField(
                        value = if (subset.ccm2Heat == 0) "" else subset.ccm2Heat.toString(),
                        onValueChange = { onSubsetChanged(subset.copy(ccm2Heat = it.toIntOrNull() ?: 0)) },
                        label = { Text("Heats") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = if (subset.ccm2Pcs == 0) "" else subset.ccm2Pcs.toString(),
                        onValueChange = { onSubsetChanged(subset.copy(ccm2Pcs = it.toIntOrNull() ?: 0)) },
                        label = { Text("PCs") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = if (subset.ccm2Wt == 0.0) "" else subset.ccm2Wt.toString(),
                        onValueChange = { onSubsetChanged(subset.copy(ccm2Wt = it.toDoubleOrNull() ?: 0.0)) },
                        label = { Text("MT") },
                        modifier = Modifier.weight(1.2f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }

                Spacer(Modifier.height(8.dp))
                // WRM 12mtr
                Text("WRM 12m TRANSFER", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = BlastGold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                    OutlinedTextField(
                        value = if (subset.wrm12Heat == 0) "" else subset.wrm12Heat.toString(),
                        onValueChange = { onSubsetChanged(subset.copy(wrm12Heat = it.toIntOrNull() ?: 0)) },
                        label = { Text("Heats") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = if (subset.wrm12Pcs == 0) "" else subset.wrm12Pcs.toString(),
                        onValueChange = { onSubsetChanged(subset.copy(wrm12Pcs = it.toIntOrNull() ?: 0)) },
                        label = { Text("PCs") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = if (subset.wrm12Wt == 0.0) "" else subset.wrm12Wt.toString(),
                        onValueChange = { onSubsetChanged(subset.copy(wrm12Wt = it.toDoubleOrNull() ?: 0.0)) },
                        label = { Text("MT") },
                        modifier = Modifier.weight(1.2f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }

                Spacer(Modifier.height(8.dp))
                // WRM Short lengths
                Text("WRM SHORT LENGTHS (11.5m / 9.5m / 6.5m)", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = ErrorRust)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedTextField(
                        value = if (subset.wrm115Pcs == 0) "" else subset.wrm115Pcs.toString(),
                        onValueChange = { onSubsetChanged(subset.copy(wrm115Pcs = it.toIntOrNull() ?: 0)) },
                        label = { Text("11.5m PCs") },
                        modifier = Modifier.weight(1.1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = if (subset.wrm115Wt == 0.0) "" else subset.wrm115Wt.toString(),
                        onValueChange = { onSubsetChanged(subset.copy(wrm115Wt = it.toDoubleOrNull() ?: 0.0)) },
                        label = { Text("MT") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedTextField(
                        value = if (subset.wrm95Pcs == 0) "" else subset.wrm95Pcs.toString(),
                        onValueChange = { onSubsetChanged(subset.copy(wrm95Pcs = it.toIntOrNull() ?: 0)) },
                        label = { Text("9.5m PCs") },
                        modifier = Modifier.weight(1.1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = if (subset.wrm95Wt == 0.0) "" else subset.wrm95Wt.toString(),
                        onValueChange = { onSubsetChanged(subset.copy(wrm95Wt = it.toDoubleOrNull() ?: 0.0)) },
                        label = { Text("MT") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedTextField(
                        value = if (subset.wrm65Pcs == 0) "" else subset.wrm65Pcs.toString(),
                        onValueChange = { onSubsetChanged(subset.copy(wrm65Pcs = it.toIntOrNull() ?: 0)) },
                        label = { Text("6.5m PCs") },
                        modifier = Modifier.weight(1.1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = if (subset.wrm65Wt == 0.0) "" else subset.wrm65Wt.toString(),
                        onValueChange = { onSubsetChanged(subset.copy(wrm65Wt = it.toDoubleOrNull() ?: 0.0)) },
                        label = { Text("MT") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }

                Spacer(Modifier.height(8.dp))
                // BRM 12mtr
                Text("BRM 12m TRANSFER", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = BlastGold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                    OutlinedTextField(
                        value = if (subset.brm12Heat == 0) "" else subset.brm12Heat.toString(),
                        onValueChange = { onSubsetChanged(subset.copy(brm12Heat = it.toIntOrNull() ?: 0)) },
                        label = { Text("Heats") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = if (subset.brm12Pcs == 0) "" else subset.brm12Pcs.toString(),
                        onValueChange = { onSubsetChanged(subset.copy(brm12Pcs = it.toIntOrNull() ?: 0)) },
                        label = { Text("PCs") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = if (subset.brm12Wt == 0.0) "" else subset.brm12Wt.toString(),
                        onValueChange = { onSubsetChanged(subset.copy(brm12Wt = it.toDoubleOrNull() ?: 0.0)) },
                        label = { Text("MT") },
                        modifier = Modifier.weight(1.2f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }

                Spacer(Modifier.height(8.dp))
                // BRM Short lengths
                Text("BRM SHORT LENGTHS (11.5m / 9.5m / 6.5m)", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = ErrorRust)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedTextField(
                        value = if (subset.brm115Pcs == 0) "" else subset.brm115Pcs.toString(),
                        onValueChange = { onSubsetChanged(subset.copy(brm115Pcs = it.toIntOrNull() ?: 0)) },
                        label = { Text("11.5m PCs") },
                        modifier = Modifier.weight(1.1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = if (subset.brm115Wt == 0.0) "" else subset.brm115Wt.toString(),
                        onValueChange = { onSubsetChanged(subset.copy(brm115Wt = it.toDoubleOrNull() ?: 0.0)) },
                        label = { Text("MT") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedTextField(
                        value = if (subset.brm95Pcs == 0) "" else subset.brm95Pcs.toString(),
                        onValueChange = { onSubsetChanged(subset.copy(brm95Pcs = it.toIntOrNull() ?: 0)) },
                        label = { Text("9.5m PCs") },
                        modifier = Modifier.weight(1.1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = if (subset.brm95Wt == 0.0) "" else subset.brm95Wt.toString(),
                        onValueChange = { onSubsetChanged(subset.copy(brm95Wt = it.toDoubleOrNull() ?: 0.0)) },
                        label = { Text("MT") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedTextField(
                        value = if (subset.brm65Pcs == 0) "" else subset.brm65Pcs.toString(),
                        onValueChange = { onSubsetChanged(subset.copy(brm65Pcs = it.toIntOrNull() ?: 0)) },
                        label = { Text("6.5m PCs") },
                        modifier = Modifier.weight(1.1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = if (subset.brm65Wt == 0.0) "" else subset.brm65Wt.toString(),
                        onValueChange = { onSubsetChanged(subset.copy(brm65Wt = it.toDoubleOrNull() ?: 0.0)) },
                        label = { Text("MT") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }

                Spacer(Modifier.height(8.dp))
                // External dispatch
                Text("EXTERNAL DISPATCH LOG", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = BlastGold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                    OutlinedTextField(
                        value = if (subset.dispatchVeh == 0) "" else subset.dispatchVeh.toString(),
                        onValueChange = { onSubsetChanged(subset.copy(dispatchVeh = it.toIntOrNull() ?: 0)) },
                        label = { Text("Vehicles") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = if (subset.dispatchWt == 0.0) "" else subset.dispatchWt.toString(),
                        onValueChange = { onSubsetChanged(subset.copy(dispatchWt = it.toDoubleOrNull() ?: 0.0)) },
                        label = { Text("Dispatch (MT)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
            }
        }
    }
}

@Composable
fun SteelMillLogo(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(38.dp)
            .background(
                brush = androidx.compose.ui.graphics.Brush.radialGradient(
                    colors = listOf(Color(0xFFFF7E40), Color(0xFFD35400).copy(alpha = 0.2f), Color.Transparent),
                    radius = 80f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(28.dp)) {
            val width = size.width
            val height = size.height

            // 1. Draw Outer industrial ring
            drawCircle(
                color = Color(0xFF2C3E50),
                radius = width * 0.44f,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f)
            )

            // Inner furnace glowing arc
            drawArc(
                color = Color(0xFFE67E22),
                startAngle = 45f,
                sweepAngle = 270f,
                useCenter = false,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 5f)
            )

            // 2. Draw Molten steel core drop
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(width * 0.5f, height * 0.22f) // Peak of the drop
                cubicTo(
                    width * 0.25f, height * 0.5f, // Left control
                    width * 0.25f, height * 0.85f, // Left base
                    width * 0.5f, height * 0.85f   // Center bottom
                )
                cubicTo(
                    width * 0.75f, height * 0.85f, // Right base
                    width * 0.75f, height * 0.5f,  // Right control
                    width * 0.5f, height * 0.22f   // Peak of the drop
                )
                close()
            }

            // Draw molten drop with vibrant orange flame gradient
            drawPath(
                path = path,
                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFD000), Color(0xFFD35400))
                )
            )

            // Dynamic rolling beam accent line
            drawLine(
                color = Color.White,
                start = androidx.compose.ui.geometry.Offset(width * 0.22f, height * 0.6f),
                end = androidx.compose.ui.geometry.Offset(width * 0.78f, height * 0.6f),
                strokeWidth = 3f
            )
        }
    }
}

@Composable
fun IndustrialBrandHeroBanner() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
        ),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(Color(0xFF2C3E50), Color(0xFF1E272C))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Glow effect behind the logo inside its dark badge
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            brush = androidx.compose.ui.graphics.Brush.radialGradient(
                                colors = listOf(Color(0xFFE67E22).copy(alpha = 0.5f), Color.Transparent),
                                radius = 70f
                            )
                        )
                )
                SteelMillLogo()
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "SMS & WRM MONITOR",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.sp
                    )
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(ActiveGreen)
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Smart Reporting Terminal",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Consolidated shift production engine calibrated for steel manufacturing metrics.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 14.sp
                )
            }
        }
    }
}

// Utility to convert Android URI to standard Bitmap natively with automatic downsampling to prevent Out-Of-Memory (OOM) crashes
fun uriToBitmap(context: android.content.Context, uri: android.net.Uri): android.graphics.Bitmap? {
    return try {
        val resolver = context.contentResolver
        
        // Step 1: Decode only bounds to find original dimensions
        val options = android.graphics.BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        resolver.openInputStream(uri)?.use { stream ->
            android.graphics.BitmapFactory.decodeStream(stream, null, options)
        }
        
        // Step 2: Calculate scale sample size with 1024px maximum dimension boundaries
        val maxDimension = 1024
        var inSampleSize = 1
        if (options.outWidth > maxDimension || options.outHeight > maxDimension) {
            val halfWidth = options.outWidth / 2
            val halfHeight = options.outHeight / 2
            while ((halfWidth / inSampleSize) >= maxDimension || (halfHeight / inSampleSize) >= maxDimension) {
                inSampleSize *= 2
            }
        }
        
        // Step 3: Decode raw pixels using our safe sample size
        val decodeOptions = android.graphics.BitmapFactory.Options().apply {
            this.inSampleSize = inSampleSize
        }
        var bitmap: android.graphics.Bitmap? = null
        resolver.openInputStream(uri)?.use { stream ->
            bitmap = android.graphics.BitmapFactory.decodeStream(stream, null, decodeOptions)
        }
        bitmap
    } catch (e: Exception) {
        null
    }
}

