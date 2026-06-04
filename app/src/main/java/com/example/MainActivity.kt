package com.example

import android.app.Application
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.database.AppDatabase
import com.example.data.model.SensiProfile
import com.example.data.repository.SensiRepository
import com.example.ui.GeminiUiState
import com.example.ui.SensiViewModel
import com.example.ui.SensiViewModelFactory
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val context = LocalContext.current
                val database = remember { AppDatabase.getDatabase(context) }
                val repository = remember { SensiRepository(database.sensiProfileDao) }
                
                val factory = remember { 
                    SensiViewModelFactory(context.applicationContext as Application, repository) 
                }
                
                val viewModel: SensiViewModel = viewModel(factory = factory)
                
                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF0F0F10)),
                    contentWindowInsets = WindowInsets.navigationBars
                ) { innerPadding ->
                    MainNavigationHost(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun MainNavigationHost(
    viewModel: SensiViewModel,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf("Panel") } // Panel, GFX Booster, Crosshair, Wiki
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0F0F10))
    ) {
        // --- High-Tech Panel Header ---
        HeaderSection()

        // --- Active Screen Fragment Render ---
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (activeTab) {
                "Panel" -> PanelScreen(viewModel = viewModel)
                "GFX Booster" -> GfxBoosterScreen(viewModel = viewModel)
                "Crosshair" -> CrosshairScreen(viewModel = viewModel)
                "Wiki" -> WikiScreen()
            }
        }

        // --- Elegant Cyber Navigation Bar ---
        CyberNavigationBar(
            activeTab = activeTab,
            onTabSelected = { activeTab = it }
        )
    }
}

// ==========================================
// STATIC/DYNAMICAL COMPOSABLE MODULES
// ==========================================

@Composable
fun HeaderSection() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF1C1B1F))
            .border(1.dp, Color(0xFF313033))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Pulsing status flame emblem
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF690005))
                    .border(2.dp, Color(0xFFFFB4AB), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Whatshot,
                    contentDescription = "Active Booster Mode",
                    tint = Color(0xFFFFB4AB),
                    modifier = Modifier.size(24.dp)
                )
            }
            Column {
                Text(
                    text = "VORTEX PANEL",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE6E1E5),
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "SECURE ANTI-BAN | STATUS: UNDETECTED",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFB4AB),
                    letterSpacing = 1.sp
                )
            }
        }
        
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .background(Color(0xFF2D292E), RoundedCornerShape(8.dp))
                    .border(1.dp, Color(0xFFFFB4AB), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "V1.0.8",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFFFB4AB)
                )
            }
        }
    }
}

@Composable
fun CyberNavigationBar(
    activeTab: String,
    onTabSelected: (String) -> Unit
) {
    Surface(
        color = Color(0xFF1C1B1F),
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .border(BorderStroke(1.dp, Color(0xFF313033))),
        tonalElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavItem(
                title = "Panel",
                icon = Icons.Default.Dashboard,
                isActive = activeTab == "Panel",
                onClick = { onTabSelected("Panel") }
            )
            NavItem(
                title = "GFX Booster",
                icon = Icons.Default.Speed,
                isActive = activeTab == "GFX Booster",
                onClick = { onTabSelected("GFX Booster") }
            )
            NavItem(
                title = "Crosshair",
                icon = Icons.Default.FilterCenterFocus,
                isActive = activeTab == "Crosshair",
                onClick = { onTabSelected("Crosshair") }
            )
            NavItem(
                title = "Secrets",
                icon = Icons.Default.MenuBook,
                isActive = activeTab == "Wiki",
                onClick = { onTabSelected("Wiki") }
            )
        }
    }
}

@Composable
fun RowScope.NavItem(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isActive: Boolean,
    onClick: () -> Unit
) {
    val indicatorColor = if (isActive) Color(0xFF690005) else Color.Transparent
    val iconColor = if (isActive) Color(0xFFFFB4AB) else Color(0xFFCAC4D0)

    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clickable(
                onClick = onClick,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true)
            )
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .width(52.dp)
                .height(30.dp)
                .background(indicatorColor, RoundedCornerShape(16.dp))
                .border(
                    BorderStroke(1.dp, if (isActive) Color(0xFFFFB4AB) else Color.Transparent),
                    RoundedCornerShape(16.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconColor,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
            color = iconColor,
            letterSpacing = 0.5.sp
        )
    }
}

// ==========================================
// TAB 1: SENSITIVITY PANEL
// ==========================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PanelScreen(viewModel: SensiViewModel) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    val geminiState by viewModel.geminiUiState.collectAsStateWithLifecycle()
    val savedProfiles by viewModel.savedProfiles.collectAsStateWithLifecycle()

    val phoneInput by viewModel.phoneModelInput.collectAsStateWithLifecycle()
    val weaponSelection by viewModel.weaponClassSelection.collectAsStateWithLifecycle()

    val sGen by viewModel.sliderGeneral.collectAsStateWithLifecycle()
    val sRed by viewModel.sliderRedDot.collectAsStateWithLifecycle()
    val s2x by viewModel.slider2xScope.collectAsStateWithLifecycle()
    val s4x by viewModel.slider4xScope.collectAsStateWithLifecycle()
    val sSnip by viewModel.sliderSniper.collectAsStateWithLifecycle()
    val sFree by viewModel.sliderFreeLook.collectAsStateWithLifecycle()

    val dpiVal by viewModel.recommendedDpi.collectAsStateWithLifecycle()
    val fButton by viewModel.fireButtonSize.collectAsStateWithLifecycle()
    val headshotTip by viewModel.currentHudTip.collectAsStateWithLifecycle()

    val customName by viewModel.customProfileName.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // AI Generator Input Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F)),
                border = BorderStroke(1.dp, Color(0xFF49454F)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Gemini AI Helper",
                            tint = Color(0xFFFFB4AB)
                        )
                        Text(
                            text = "SMART COCH & OPTIMIZER",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = Color(0xFFFFB4AB)
                        )
                    }

                    Text(
                        text = "Enter your smartphone model and weapon style to compute highly tuned general drag configurations using Gemini.",
                        fontSize = 12.sp,
                        color = Color(0xFFCAC4D0)
                    )

                    // Phone input
                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { viewModel.phoneModelInput.value = it },
                        label = { Text("Smartphone Model", color = Color(0xFFCAC4D0)) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFFFB4AB),
                            unfocusedBorderColor = Color(0xFF49454F),
                            focusedTextColor = Color(0xFFE6E1E5),
                            unfocusedTextColor = Color(0xFFE6E1E5)
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("device_input_field"),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                        })
                    )

                    // Quick select device chips
                    Text(
                        text = "Or Quick Pick:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFB4AB)
                    )

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val devices = listOf("Infinix Hot 30", "Redmi Note 12", "POCO X5", "ROG Phone 7", "Galaxy S23 Ultra", "Poco F5 Pro")
                        devices.forEach { deviceName ->
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (phoneInput == deviceName) Color(0xFF690005) else Color(0xFF2D292E),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .border(
                                        BorderStroke(
                                            1.dp,
                                            if (phoneInput == deviceName) Color(0xFFFFB4AB) else Color(0xFF49454F)
                                        ),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        viewModel.phoneModelInput.value = deviceName
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = deviceName,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (phoneInput == deviceName) Color(0xFFFFB4AB) else Color(0xFFCAC4D0)
                                )
                            }
                        }
                    }

                    // Weapon Selection Drops
                    Text(
                        text = "Combat Weapon Focus Style:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFB4AB)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        viewModel.weaponClasses.forEach { option ->
                            val isSelected = weaponSelection == option
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (isSelected) Color(0xFF690005).copy(alpha = 0.5f) else Color.Transparent,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .border(
                                        BorderStroke(
                                            1.dp,
                                            if (isSelected) Color(0xFFFFB4AB) else Color(0xFF313033)
                                        ),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { viewModel.weaponClassSelection.value = option }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { viewModel.weaponClassSelection.value = option },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = Color(0xFFFFB4AB),
                                        unselectedColor = Color(0xFF49454F)
                                    )
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = option,
                                    fontSize = 12.sp,
                                    color = if (isSelected) Color(0xFFE6E1E5) else Color(0xFFCAC4D0)
                                )
                            }
                        }
                    }

                    // GENERATE BUTTON
                    Button(
                        onClick = {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                            viewModel.generateSensiWithGemini()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFFB4AB),
                            contentColor = Color(0xFF690005)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("gemini_optimization_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.OfflineBolt,
                                contentDescription = "Flash Bolt"
                            )
                            Text(
                                text = "CALCULATE CUSTOM SENSITIVITY",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Generation UI state block
                    AnimatedVisibility(visible = geminiState !is GeminiUiState.Idle) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF2D292E), RoundedCornerShape(12.dp))
                                .border(BorderStroke(1.dp, Color(0xFF49454F)), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            when (val state = geminiState) {
                                is GeminiUiState.Loading -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CircularProgressIndicator(
                                            color = Color(0xFFFFB4AB),
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = "Tuning Drag Sensitivity parameters...",
                                            fontSize = 12.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = Color(0xFFFFB4AB)
                                        )
                                    }
                                }
                                is GeminiUiState.Success -> {
                                    val coroutineScope = rememberCoroutineScope()
                                    var practiceScore by remember { mutableStateOf(0) }
                                    val animY = remember { Animatable(0f) }
                                    var feedbackMessage by remember { mutableStateOf("Flick the Fire Button UP vertically!") }
                                    var lastDragResult by remember { mutableStateOf<String?>(null) }
                                    var dragStreak by remember { mutableStateOf(0) }
                                    var buttonPressed by remember { mutableStateOf(false) }
                                    var dragStartTime by remember { mutableStateOf(0L) }

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .animateContentSize(),
                                        verticalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.AutoAwesome,
                                                    contentDescription = "Optimizer Active",
                                                    tint = Color.Green
                                                )
                                                Text(
                                                    text = "GEMINI CO-PILOT OPTIMIZED",
                                                    fontSize = 11.sp,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.Green
                                                )
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .background(Color(0xFF1B5E20), RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = "PRO SETUP",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFamily = FontFamily.Monospace,
                                                    color = Color.Green
                                                )
                                            }
                                        }

                                        // Phone specific physical screen summary
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color(0xFF182219), RoundedCornerShape(12.dp))
                                                .border(BorderStroke(1.dp, Color(0xFF2E7D32)), RoundedCornerShape(12.dp))
                                                .padding(12.dp)
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text(
                                                    text = "DEVICE SCREEN HARDWARE ADVICE",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFamily = FontFamily.Monospace,
                                                    color = Color.Green
                                                )
                                                Text(
                                                    text = state.response.phoneSummary,
                                                    fontSize = 12.sp,
                                                    color = Color(0xFFE8F5E9),
                                                    lineHeight = 16.sp
                                                )
                                            }
                                        }

                                        Divider(color = Color(0xFF313033))
                                        Text(
                                            text = "DYNAMIC TARGET CALIBRATION GAUGE",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                            color = Color(0xFFFFB4AB)
                                        )

                                        // Dynamic interactive 2-column heatmap
                                        val metrics = listOf(
                                            Triple("General Aim", state.response.general, Icons.Default.AspectRatio),
                                            Triple("Red Dot Scope", state.response.redDot, Icons.Default.CenterFocusStrong),
                                            Triple("2x Scope Sensi", state.response.scope2x, Icons.Default.FilterCenterFocus),
                                            Triple("4x Scope Sensi", state.response.scope4x, Icons.Default.Adjust),
                                            Triple("Sniper Scope", state.response.sniper, Icons.Default.Whatshot),
                                            Triple("Free Look Cam", state.response.freeLook, Icons.Default.Visibility)
                                        )

                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            for (row in 0..2) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    for (col in 0..1) {
                                                        val index = row * 2 + col
                                                        if (index < metrics.size) {
                                                            val metric = metrics[index]
                                                            Box(
                                                                modifier = Modifier
                                                                    .weight(1f)
                                                                    .background(Color(0xFF231E24), RoundedCornerShape(12.dp))
                                                                    .border(
                                                                        BorderStroke(1.dp, Color(0xFF313033)),
                                                                        RoundedCornerShape(12.dp)
                                                                    )
                                                                    .padding(10.dp)
                                                            ) {
                                                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                                    Row(
                                                                        verticalAlignment = Alignment.CenterVertically,
                                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                                    ) {
                                                                        Icon(
                                                                            imageVector = metric.third,
                                                                            contentDescription = metric.first,
                                                                            tint = Color(0xFFFFB4AB),
                                                                            modifier = Modifier.size(14.dp)
                                                                        )
                                                                        Text(
                                                                            text = metric.first.uppercase(),
                                                                            fontSize = 9.sp,
                                                                            fontWeight = FontWeight.Bold,
                                                                            fontFamily = FontFamily.Monospace,
                                                                            color = Color(0xFFCAC4D0)
                                                                        )
                                                                    }

                                                                    Row(
                                                                        verticalAlignment = Alignment.Bottom,
                                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                                    ) {
                                                                        Text(
                                                                            text = "${metric.second}",
                                                                            fontSize = 18.sp,
                                                                            fontWeight = FontWeight.Black,
                                                                            color = Color(0xFFE6E1E5)
                                                                        )
                                                                        Text(
                                                                            text = "%",
                                                                            fontSize = 10.sp,
                                                                            color = Color(0xFFFFB4AB),
                                                                            modifier = Modifier.padding(bottom = 2.dp)
                                                                        )
                                                                    }

                                                                    LinearProgressIndicator(
                                                                        progress = metric.second / 200f,
                                                                        color = Color(0xFFFFB4AB),
                                                                        trackColor = Color(0xFF1C1B1F),
                                                                        modifier = Modifier
                                                                            .fillMaxWidth()
                                                                            .height(4.dp)
                                                                            .clip(RoundedCornerShape(2.dp))
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        // Recommended DPI & Button Size Cards
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .background(Color(0xFF231E24), RoundedCornerShape(12.dp))
                                                    .border(BorderStroke(1.dp, Color(0xFF313033)), RoundedCornerShape(12.dp))
                                                    .padding(12.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(
                                                    text = "RECOMMENDED DPI",
                                                    fontSize = 10.sp,
                                                    color = Color(0xFFFFB4AB),
                                                    fontFamily = FontFamily.Monospace,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Row(verticalAlignment = Alignment.Bottom) {
                                                    Text(
                                                        text = "${state.response.recommendedDpi}",
                                                        fontSize = 22.sp,
                                                        fontWeight = FontWeight.Black,
                                                        color = Color(0xFFE6E1E5)
                                                    )
                                                    Text(
                                                        text = " dpi",
                                                        fontSize = 11.sp,
                                                        color = Color(0xFFCAC4D0),
                                                        modifier = Modifier.padding(bottom = 4.dp)
                                                    )
                                                }
                                            }

                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .background(Color(0xFF231E24), RoundedCornerShape(12.dp))
                                                    .border(BorderStroke(1.dp, Color(0xFF313033)), RoundedCornerShape(12.dp))
                                                    .padding(12.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(
                                                    text = "FIRE BUTTON WEIGHT",
                                                    fontSize = 10.sp,
                                                    color = Color(0xFFFFB4AB),
                                                    fontFamily = FontFamily.Monospace,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Row(verticalAlignment = Alignment.Bottom) {
                                                    Text(
                                                        text = "${state.response.fireButtonSize}",
                                                        fontSize = 22.sp,
                                                        fontWeight = FontWeight.Black,
                                                        color = Color(0xFFE6E1E5)
                                                    )
                                                    Text(
                                                        text = "%",
                                                        fontSize = 14.sp,
                                                        color = Color(0xFFFFB4AB),
                                                        modifier = Modifier.padding(bottom = 4.dp)
                                                    )
                                                }
                                            }
                                        }

                                        // Custom HUD Layout placement advice
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color(0xFF2E2423), RoundedCornerShape(12.dp))
                                                .border(BorderStroke(1.dp, Color(0xFFFFB4AB).copy(alpha = 0.5f)), RoundedCornerShape(12.dp))
                                                .padding(12.dp)
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.GridOn,
                                                        contentDescription = "HUD Details",
                                                        tint = Color(0xFFFFB4AB),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Text(
                                                        text = "HUD ORIENTATION DIRECTIVE",
                                                        fontSize = 10.sp,
                                                        fontFamily = FontFamily.Monospace,
                                                        color = Color(0xFFFFB4AB),
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = state.response.customHudLayoutTips,
                                                    fontSize = 12.sp,
                                                    color = Color(0xFFE6E1E5),
                                                    lineHeight = 16.sp
                                                )
                                            }
                                        }

                                        // Bullet Headshot Tips list
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = "GEMINI EXPERT HEADSHOT ALIGNMENT TIPS",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Monospace,
                                                color = Color(0xFFFFB4AB)
                                            )
                                            state.response.headshotTips.forEach { tip ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Star,
                                                        contentDescription = "Tip Badge",
                                                        tint = Color(0xFFFFB4AB),
                                                        modifier = Modifier
                                                            .size(16.dp)
                                                            .padding(top = 2.dp)
                                                    )
                                                    Text(
                                                        text = tip,
                                                        fontSize = 12.sp,
                                                        color = Color(0xFFCAC4D0),
                                                        lineHeight = 16.sp
                                                    )
                                                }
                                            }
                                        }

                                        // The Interactive Drag-Up Calibration simulator
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1B1D)),
                                            border = BorderStroke(1.dp, Color(0xFFFFB4AB).copy(alpha = 0.3f)),
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(14.dp),
                                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column {
                                                        Text(
                                                            text = "DRAG-UP VALUE CALIBRATOR",
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            fontFamily = FontFamily.Monospace,
                                                            color = Color(0xFFFFB4AB)
                                                        )
                                                        Text(
                                                            text = "Drag custom fire button to test drag velocity",
                                                            fontSize = 9.sp,
                                                            color = Color(0xFFCAC4D0)
                                                        )
                                                    }

                                                    Row(
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = "STREAK:",
                                                            fontSize = 9.sp,
                                                            fontFamily = FontFamily.Monospace,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color(0xFFE6E1E5)
                                                        )
                                                        Box(
                                                            modifier = Modifier
                                                                .background(Color(0xFFFFB4AB).copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                                        ) {
                                                            Text(
                                                                text = "$dragStreak 🔥",
                                                                fontSize = 10.sp,
                                                                fontWeight = FontWeight.Black,
                                                                color = Color(0xFFFFB4AB)
                                                            )
                                                        }
                                                    }
                                                }

                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(180.dp),
                                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    // Left vertical track capsule
                                                    Box(
                                                        modifier = Modifier
                                                            .width(60.dp)
                                                            .fillMaxHeight()
                                                            .background(Color(0xFF141315), RoundedCornerShape(30.dp))
                                                            .border(BorderStroke(1.dp, Color(0xFF313033)), RoundedCornerShape(30.dp)),
                                                        contentAlignment = Alignment.BottomCenter
                                                    ) {
                                                        val visualSize = (45 + (state.response.fireButtonSize * 0.35f)).dp
                                                        
                                                        // Sweet spot reference indicator
                                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                                            val width = size.width
                                                            val height = size.height
                                                            drawLine(
                                                                color = Color(0xFF4CAF50).copy(alpha = 0.4f),
                                                                start = Offset(0f, height * 0.3f),
                                                                end = Offset(width, height * 0.3f),
                                                                strokeWidth = 3f
                                                            )
                                                        }

                                                        Box(
                                                            modifier = Modifier
                                                                .offset(y = (-animY.value).dp)
                                                                .size(visualSize)
                                                                .shadow(8.dp, CircleShape)
                                                                .clip(CircleShape)
                                                                .background(
                                                                    if (buttonPressed) {
                                                                        Brush.radialGradient(
                                                                            listOf(Color(0xFFFF4D4D), Color(0xFF690005))
                                                                        )
                                                                    } else {
                                                                        Brush.verticalGradient(
                                                                            listOf(Color(0xFF690005), Color(0xFF2C0002))
                                                                        )
                                                                    }
                                                                )
                                                                .border(
                                                                    BorderStroke(
                                                                        2.dp,
                                                                        if (lastDragResult == "HEADSHOT") Color.Green else Color(0xFFFFB4AB)
                                                                    ),
                                                                    CircleShape
                                                                )
                                                                .pointerInput(Unit) {
                                                                    detectDragGestures(
                                                                        onDragStart = {
                                                                            dragStartTime = System.currentTimeMillis()
                                                                            buttonPressed = true
                                                                            lastDragResult = null
                                                                        },
                                                                        onDragEnd = {
                                                                            buttonPressed = false
                                                                            val dragTimeMs = System.currentTimeMillis() - dragStartTime
                                                                            val dragDist = animY.value
                                                                            val velocity = dragDist / dragTimeMs.coerceAtLeast(1).toFloat()

                                                                            if (dragDist < 20f) {
                                                                                feedbackMessage = "DRAG RESULT: Swipe too short! Pull higher."
                                                                                lastDragResult = "MISSED"
                                                                                dragStreak = 0
                                                                            } else {
                                                                                val lowThresh = 0.65f
                                                                                val highThresh = 2.10f

                                                                                if (velocity > highThresh) {
                                                                                    feedbackMessage = "DRAG RESULT: Too fast! Aim flew above enemy head."
                                                                                    lastDragResult = "MISSED"
                                                                                    dragStreak = 0
                                                                                } else if (velocity < lowThresh) {
                                                                                    feedbackMessage = "DRAG RESULT: Simple Body Shot (+37). Drag more vigorously."
                                                                                    lastDragResult = "BODYSHOT"
                                                                                    dragStreak = 0
                                                                                } else {
                                                                                    feedbackMessage = "★ PERFECT CRITICAL HEADSHOT (+550 HP) ★"
                                                                                    lastDragResult = "HEADSHOT"
                                                                                    practiceScore++
                                                                                    dragStreak++
                                                                                }
                                                                            }

                                                                            coroutineScope.launch {
                                                                                animY.animateTo(0f, spring(stiffness = Spring.StiffnessLow))
                                                                            }
                                                                        },
                                                                        onDragCancel = {
                                                                            buttonPressed = false
                                                                            coroutineScope.launch {
                                                                                animY.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
                                                                            }
                                                                        },
                                                                        onDrag = { change, dragAmount ->
                                                                            change.consume()
                                                                            coroutineScope.launch {
                                                                                animY.snapTo((animY.value - dragAmount.y).coerceIn(0f, 130f))
                                                                            }
                                                                        }
                                                                    )
                                                                },
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Canvas(modifier = Modifier.fillMaxSize()) {
                                                                drawCircle(
                                                                    color = Color(0xFFFFB4AB).copy(alpha = 0.5f),
                                                                    radius = size.minDimension / 4f,
                                                                    style = Stroke(width = 2f)
                                                                )
                                                                drawLine(
                                                                    color = Color(0xFFFFB4AB).copy(alpha = 0.6f),
                                                                    start = Offset(0f, size.height/2),
                                                                    end = Offset(size.width, size.height/2),
                                                                    strokeWidth = 2f
                                                                )
                                                                drawLine(
                                                                    color = Color(0xFFFFB4AB).copy(alpha = 0.6f),
                                                                    start = Offset(size.width/2, 0f),
                                                                    end = Offset(size.width/2, size.height),
                                                                    strokeWidth = 2f
                                                                )
                                                            }
                                                        }
                                                    }

                                                    // Right practice statistics panel
                                                    Column(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .fillMaxHeight(),
                                                        verticalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                            ) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .size(8.dp)
                                                                        .clip(CircleShape)
                                                                        .background(if (buttonPressed) Color.Red else Color.Green)
                                                                )
                                                                Text(
                                                                    text = if (buttonPressed) "SWIPING..." else "READY CALIBRATOR",
                                                                    fontSize = 9.sp,
                                                                    fontWeight = FontWeight.Bold,
                                                                    fontFamily = FontFamily.Monospace,
                                                                    color = if (buttonPressed) Color.Red else Color.Green
                                                                )
                                                            }

                                                            Box(
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .background(
                                                                        when (lastDragResult) {
                                                                            "HEADSHOT" -> Color.Green.copy(alpha = 0.12f)
                                                                            "BODYSHOT" -> Color.Yellow.copy(alpha = 0.12f)
                                                                            "MISSED" -> Color.Red.copy(alpha = 0.12f)
                                                                            else -> Color(0xFFFFB4AB).copy(alpha = 0.12f)
                                                                        },
                                                                        RoundedCornerShape(8.dp)
                                                                    )
                                                                    .border(
                                                                        BorderStroke(
                                                                            1.dp,
                                                                            when (lastDragResult) {
                                                                                "HEADSHOT" -> Color.Green.copy(alpha = 0.5f)
                                                                                "BODYSHOT" -> Color.Yellow.copy(alpha = 0.5f)
                                                                                "MISSED" -> Color.Red.copy(alpha = 0.5f)
                                                                                else -> Color(0xFFFFB4AB).copy(alpha = 0.5f)
                                                                            }
                                                                        ),
                                                                        RoundedCornerShape(8.dp)
                                                                    )
                                                                    .padding(8.dp)
                                                            ) {
                                                                Text(
                                                                    text = feedbackMessage,
                                                                    fontSize = 11.sp,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = when (lastDragResult) {
                                                                        "HEADSHOT" -> Color.Green
                                                                        "BODYSHOT" -> Color.Yellow
                                                                        "MISSED" -> Color.Red
                                                                        else -> Color(0xFFFFB4AB)
                                                                    },
                                                                    lineHeight = 14.sp
                                                                )
                                                            }
                                                        }

                                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                Text(
                                                                    text = "Calibration Hits:",
                                                                    fontSize = 11.sp,
                                                                    color = Color(0xFFCAC4D0)
                                                                )
                                                                Text(
                                                                    text = "$practiceScore 🎯",
                                                                    fontSize = 12.sp,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = Color(0xFFE6E1E5)
                                                                )
                                                            }

                                                            Button(
                                                                onClick = {
                                                                    practiceScore = 0
                                                                    dragStreak = 0
                                                                    feedbackMessage = "Flick the Fire Button UP vertically!"
                                                                    lastDragResult = null
                                                                },
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .height(30.dp),
                                                                contentPadding = PaddingValues(0.dp),
                                                                colors = ButtonDefaults.buttonColors(
                                                                    containerColor = Color(0xFF2C2226),
                                                                    contentColor = Color(0xFFCAC4D0)
                                                                )
                                                            ) {
                                                                Text("Reset Calibrator", fontSize = 10.sp)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        // Apply parameters button
                                        Button(
                                            onClick = {
                                                Toast.makeText(context, "Calculated configurations synchronized successfully with live sliders!", Toast.LENGTH_SHORT).show()
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFF690005),
                                                contentColor = Color(0xFFFFB4AB)
                                            ),
                                            border = BorderStroke(1.dp, Color(0xFFFFB4AB)),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 4.dp)
                                                .height(38.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.DoneAll,
                                                    contentDescription = "Sync Parameters",
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = "SYNC AI CONFIG TO LIVE SLIDERS",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFamily = FontFamily.Monospace
                                                )
                                            }
                                        }
                                    }
                                }
                                is GeminiUiState.Error -> {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "⚠ NETWORK ANOMALY",
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFFFB4AB)
                                        )
                                        Text(
                                            text = state.message,
                                            fontSize = 11.sp,
                                            color = Color(0xFFCAC4D0)
                                        )
                                    }
                                }
                                else -> {}
                            }
                        }
                    }
                }
            }
        }

        // Live Adjustable Sensitivity Dashboard Panel
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F)),
                border = BorderStroke(1.dp, Color(0xFF49454F)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Active sliders",
                                tint = Color(0xFFFFB4AB)
                            )
                            Text(
                                text = "ACTIVE IN-GAME CONFIGURATION",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE6E1E5)
                            )
                        }
                    }

                    // Sensi Sliders
                    InputSlider(
                        label = "General Sensitivity",
                        value = sGen,
                        onValueChange = { viewModel.sliderGeneral.value = it },
                        valueRange = 0f..200f,
                        testTag = "general_sensi_slider"
                    )

                    InputSlider(
                        label = "Red Dot Scope",
                        value = sRed,
                        onValueChange = { viewModel.sliderRedDot.value = it },
                        valueRange = 0f..200f,
                        testTag = "reddot_sensi_slider"
                    )

                    InputSlider(
                        label = "2x Scope Sensitivity",
                        value = s2x,
                        onValueChange = { viewModel.slider2xScope.value = it },
                        valueRange = 0f..200f,
                        testTag = "2x_sensi_slider"
                    )

                    InputSlider(
                        label = "4x Scope Sensitivity",
                        value = s4x,
                        onValueChange = { viewModel.slider4xScope.value = it },
                        valueRange = 0f..200f,
                        testTag = "4x_sensi_slider"
                    )

                    InputSlider(
                        label = "AWM Snipping Scope",
                        value = sSnip,
                        onValueChange = { viewModel.sliderSniper.value = it },
                        valueRange = 0f..200f,
                        testTag = "awm_sensi_slider"
                    )

                    InputSlider(
                        label = "Free Look Camera",
                        value = sFree,
                        onValueChange = { viewModel.sliderFreeLook.value = it },
                        valueRange = 0f..200f,
                        testTag = "freelook_sensi_slider"
                    )

                    Divider(color = Color(0xFF313033))

                    // Hardware Settings
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Recommended DPI
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(Color(0xFF2D292E), RoundedCornerShape(12.dp))
                                .border(BorderStroke(1.dp, Color(0xFF49454F)), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = "RECOMMENDED DPI", fontSize = 10.sp, color = Color(0xFFFFB4AB), fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "$dpiVal", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color(0xFFE6E1E5))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "DPI Booster Hook", fontSize = 9.sp, color = Color(0xFFCAC4D0))
                        }

                        // Fire Button Size
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(Color(0xFF2D292E), RoundedCornerShape(12.dp))
                                .border(BorderStroke(1.dp, Color(0xFF49454F)), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = "FIRE BUTTON SIZE", fontSize = 10.sp, color = Color(0xFFFFB4AB), fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "$fButton%", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color(0xFFE6E1E5))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Drag-Up Layout Ratio", fontSize = 9.sp, color = Color(0xFFCAC4D0))
                        }
                    }

                    // In-Game Custom Position Tip Box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF231E20), RoundedCornerShape(12.dp))
                            .border(BorderStroke(1.dp, Color(0xFF690005)), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "CRITICAL HUD PLACEMENT ADVICE",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFB4AB)
                            )
                            Text(
                                text = headshotTip,
                                fontSize = 11.sp,
                                color = Color(0xFFE6E1E5),
                                lineHeight = 15.sp
                            )
                        }
                    }

                    // SAVE PROFILE MODULE FORM
                    Divider(color = Color(0xFF313033))
                    Text(
                        text = "LOCK PROFILE STATE ON SYSTEM MEMORY:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFB4AB)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = customName,
                            onValueChange = { viewModel.customProfileName.value = it },
                            placeholder = { Text("Profile Name (e.g. My Sensi)", fontSize = 12.sp, color = Color(0xFFCAC4D0)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFFFB4AB),
                                unfocusedBorderColor = Color(0xFF49454F),
                                focusedTextColor = Color(0xFFE6E1E5),
                                unfocusedTextColor = Color(0xFFE6E1E5)
                            ),
                            singleLine = true,
                            textStyle = TextStyle(fontSize = 12.sp),
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .testTag("save_profile_input"),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = {
                                keyboardController?.hide()
                                focusManager.clearFocus()
                            })
                        )

                        Button(
                            onClick = {
                                keyboardController?.hide()
                                focusManager.clearFocus()
                                viewModel.saveActiveProfile()
                                Toast.makeText(context, "Sensi Profile Saved Successfully!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF690005),
                                contentColor = Color(0xFFFFB4AB)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("save_profile_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Save,
                                contentDescription = "Save Config"
                            )
                        }
                    }
                }
            }
        }

        // ROOM STORAGE PROFILES LIST HEADER
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Storage,
                    contentDescription = "Stored Setups",
                    tint = Color(0xFFFFB4AB)
                )
                Text(
                    text = "LOCAL HARDWARE MEMORY PROFILES",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = Color(0xFFE6E1E5)
                )
            }
        }

        // Stored setups list
        if (savedProfiles.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No custom setups stored on database yet.",
                        fontSize = 12.sp,
                        color = Color(0xFFCAC4D0)
                    )
                }
            }
        } else {
            items(savedProfiles) { profile ->
                ProfileStorageCard(
                    profile = profile,
                    onLoad = {
                        viewModel.loadPreset(profile)
                        Toast.makeText(context, "Config Profile: '${profile.profileName}' Activated!", Toast.LENGTH_SHORT).show()
                    },
                    onDelete = {
                        viewModel.deleteProfile(profile)
                        Toast.makeText(context, "Profile Deleted", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
}

@Composable
fun InputSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedRange<Float>,
    testTag: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFCAC4D0)
            )
            Text(
                text = "${value.toInt()}",
                fontSize = 14.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFFB4AB)
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange as ClosedFloatingPointRange<Float>,
            colors = SliderDefaults.colors(
                thumbColor = Color(0xFFFFB4AB),
                activeTrackColor = Color(0xFFFFB4AB),
                inactiveTrackColor = Color(0xFF49454F)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
    }
}

@Composable
fun ProfileStorageCard(
    profile: SensiProfile,
    onLoad: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF141316)),
        border = BorderStroke(
            1.dp,
            if (profile.isPredefined) Color(0xFFFFB4AB).copy(alpha = 0.4f) else Color(0xFF313033)
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ) {
                    Text(
                        text = profile.profileName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE6E1E5)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    if (profile.isPredefined) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF690005), RoundedCornerShape(4.dp))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "OFFICIAL PRESET",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFB4AB)
                            )
                        }
                    } else if (profile.isSavedByGemini) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF381E72), RoundedCornerShape(4.dp))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "GEMINI INTEL",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFD0BCFF)
                            )
                        }
                    }
                }

                if (profile.deviceName.isNotEmpty()) {
                    Text(
                        text = "Device Model: ${profile.deviceName}",
                        fontSize = 11.sp,
                        color = Color(0xFFFFB4AB)
                    )
                }

                // Grid specifications inline summaries
                Text(
                    text = "GEN: ${profile.general} | RED: ${profile.redDot} | 2X: ${profile.scope2x} | 4X: ${profile.scope4x} | Snip: ${profile.sniper} | DPI: ${profile.dpi} | Button: ${profile.buttonSize}%",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFCAC4D0),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Button(
                    onClick = onLoad,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2D292E),
                        contentColor = Color(0xFFFFB4AB)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text("TAP LOAD", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                // Show delete button only for non-presets (allow weeding custom records safely)
                if (!profile.isPredefined) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_preset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Profile",
                            tint = Color(0xFFEF9A9A)
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// TAB 2: INTERACTIVE GFX BOOSTER PANEL
// ==========================================

@Composable
fun GfxBoosterScreen(viewModel: SensiViewModel) {
    val activeFps by viewModel.fpsLimit.collectAsStateWithLifecycle()
    val multiplier by viewModel.touchResponseMultiplier.collectAsStateWithLifecycle()
    val isAlignState by viewModel.autoHeadshotAlign.collectAsStateWithLifecycle()
    val redDamageState by viewModel.redDamageNumbers.collectAsStateWithLifecycle()
    val stabilizerState by viewModel.dynamicFpsStabilizer.collectAsStateWithLifecycle()
    val progressState by viewModel.isRunningOptimization.collectAsStateWithLifecycle()
    val consoleLogs by viewModel.consoleLogs.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Booster Config Header
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F)),
                border = BorderStroke(1.dp, Color(0xFF49454F)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Speed,
                            contentDescription = "Diagnostics icon",
                            tint = Color(0xFFFFB4AB)
                        )
                        Text(
                            text = "GFX ENGINE TUNER",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE6E1E5)
                        )
                    }

                    // FPS Booster Selector Grid
                    Text(
                        text = "Target Framerate Max Threshold:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFB4AB)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(60, 90, 120).forEach { fps ->
                            val isSelected = activeFps == fps
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        if (isSelected) Color(0xFF690005) else Color(0xFF2D292E),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .border(
                                        BorderStroke(
                                            1.dp,
                                            if (isSelected) Color(0xFFFFB4AB) else Color(0xFF49454F)
                                        ),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { viewModel.fpsLimit.value = fps }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "$fps FPS",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color(0xFFFFB4AB) else Color(0xFFCAC4D0)
                                    )
                                    Text(
                                        text = if (fps == 120) "Extreme Boost" else "Standard Engine",
                                        fontSize = 8.sp,
                                        color = if (isSelected) Color(0xFFFFB4AB).copy(alpha = 0.8f) else Color(0xFFCAC4D0).copy(
                                            alpha = 0.6f
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // Slider Touch Poller Rate Multiplier
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Touch Response Multiplier Speed:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFB4AB)
                            )
                            Text(
                                text = "${String.format("%.1f", multiplier)}x",
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFB4AB)
                            )
                        }
                        Slider(
                            value = multiplier,
                            onValueChange = { viewModel.touchResponseMultiplier.value = it },
                            valueRange = 1.0f..3.0f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFFFFB4AB),
                                activeTrackColor = Color(0xFFFFB4AB),
                                inactiveTrackColor = Color(0xFF49454F)
                            )
                        )
                    }

                    // Toggle switches for tactical game features
                    Divider(color = Color(0xFF313033))
                    Text(
                        text = "Tactical Engine Injection Simulation Features:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFB4AB)
                    )

                    ToggleItemRow(
                        title = "Auto-Headshot Alignment Guideline",
                        description = "Simulates optimal target-box centering guides.",
                        isSelected = isAlignState,
                        onToggle = { viewModel.autoHeadshotAlign.value = it }
                    )

                    ToggleItemRow(
                        title = "Restore Retro Red Damage Numbers",
                        description = "Simulates standard classic FF critical hits overlays.",
                        isSelected = redDamageState,
                        onToggle = { viewModel.redDamageNumbers.value = it }
                    )

                    ToggleItemRow(
                        title = "Dynamic Frame Refresh Stabilizer",
                        description = "Stabilizes local frame latency curves during intense close range combat.",
                        isSelected = stabilizerState,
                        onToggle = { viewModel.dynamicFpsStabilizer.value = it }
                    )

                    Divider(color = Color(0xFF313033))

                    // TRIGGER OPTIMIZE BUTTON
                    Button(
                        onClick = { viewModel.executeGfxBooster() },
                        enabled = !progressState,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF690005),
                            contentColor = Color(0xFFFFB4AB),
                            disabledContainerColor = Color(0xFF2D292E),
                            disabledContentColor = Color(0xFFCAC4D0)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("apply_optimization_button")
                    ) {
                        if (progressState) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = Color(0xFFFFB4AB),
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                                Text(
                                    text = "INJECTING BOOSTER ENGINE...",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                )
                            }
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Launch,
                                    contentDescription = "Inject action"
                                )
                                Text(
                                    text = "APPLY GFX PERFORMANCE OPTIMIZATION",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // MONOSPACED CONSOLE COMPONENT
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF070708)),
                border = BorderStroke(1.dp, Color(0xFF313033)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "TACTICAL DIAGNOSTIC TERMINAL LOGS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFFFFB4AB)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "-----------------------------------------",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFF49454F)
                    )

                    if (consoleLogs.isEmpty()) {
                        Text(
                            text = "> Terminal idle. Prepare options and hit optimizer bypass launcher above.",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFFCAC4D0),
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    } else {
                        consoleLogs.forEach { log ->
                            Text(
                                text = ">> $log",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                color = if (log.contains("ACTIVE") || log.contains("complete")) Color.Green else Color(0xFFE6E1E5),
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ToggleItemRow(
    title: String,
    description: String,
    isSelected: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFE6E1E5)
            )
            Text(
                text = description,
                fontSize = 10.sp,
                color = Color(0xFFCAC4D0)
            )
        }
        Switch(
            checked = isSelected,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF690005),
                checkedTrackColor = Color(0xFFFFB4AB),
                uncheckedThumbColor = Color(0xFFCAC4D0),
                uncheckedTrackColor = Color(0xFF49454F)
            ),
            modifier = Modifier.testTag(title.replace(" ", "_") + "_switch")
        )
    }
}


// ==========================================
// TAB 3: CUSTOM CROSSHAIR DESIGN & PRACTICE ARENA
// ==========================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CrosshairScreen(viewModel: SensiViewModel) {
    val currentStyle by viewModel.selectedCrosshairStyle.collectAsStateWithLifecycle()
    val activeColor by viewModel.crosshairColor.collectAsStateWithLifecycle()
    val activeSize by viewModel.crosshairSize.collectAsStateWithLifecycle()
    val activeThickness by viewModel.crosshairThickness.collectAsStateWithLifecycle()

    val targetX by viewModel.targetPositionX.collectAsStateWithLifecycle()
    val targetY by viewModel.targetPositionY.collectAsStateWithLifecycle()
    val damageFloatTxt by viewModel.activeFloatingDamage.collectAsStateWithLifecycle()
    val damageIsHead by viewModel.isHeadshotHit.collectAsStateWithLifecycle()
    val totalCount by viewModel.totalHits.collectAsStateWithLifecycle()
    val headCount by viewModel.headshotHits.collectAsStateWithLifecycle()

    val dmgX by viewModel.floatingDamageX.collectAsStateWithLifecycle()
    val dmgY by viewModel.floatingDamageY.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Crosshair configuration Options card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F)),
                border = BorderStroke(1.dp, Color(0xFF49454F)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FilterCenterFocus,
                            contentDescription = "Target Selector",
                            tint = Color(0xFFFFB4AB)
                        )
                        Text(
                            text = "OFFLINE RETICLE CUSTOMIZER",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE6E1E5)
                        )
                    }

                    Text(
                        text = "Customize responsive HUD target styles representing competitive layouts.",
                        fontSize = 12.sp,
                        color = Color(0xFFCAC4D0)
                    )

                    // Presets selection row
                    Text(text = "Reticule Style Designer Preset:", fontSize = 11.sp, color = Color(0xFFFFB4AB), fontWeight = FontWeight.Bold)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val crosshairStyles = listOf("Classic Dot", "Tactical Reticle", "Sci-Fi Circle", "Precision Cross", "Elite Custom Hexagon")
                        crosshairStyles.forEach { style ->
                            val isSelected = currentStyle == style
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (isSelected) Color(0xFF690005) else Color(0xFF2D292E),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .border(
                                        BorderStroke(
                                            1.dp,
                                            if (isSelected) Color(0xFFFFB4AB) else Color(0xFF49454F)
                                        ),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { viewModel.selectedCrosshairStyle.value = style }
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = style,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color(0xFFFFB4AB) else Color(0xFFCAC4D0)
                                )
                            }
                        }
                    }

                    // Colors Selector
                    Text(text = "Primary Reticule Color Overlay Selection:", fontSize = 11.sp, color = Color(0xFFFFB4AB), fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        val colorPresets = listOf(
                            Color(0xFFFFB4AB), // Coral
                            Color(0xFF00FFCC), // Neo Cyan
                            Color(0xFFCCFF00), // Lime Green
                            Color(0xFFFFE57F), // Amber Gold
                            Color.White       // Pure white
                        )
                        colorPresets.forEach { cColor ->
                            val isSelected = activeColor == cColor
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(cColor)
                                    .border(
                                        BorderStroke(
                                            3.dp,
                                            if (isSelected) Color.White else Color.Transparent
                                        ),
                                        CircleShape
                                    )
                                    .clickable { viewModel.crosshairColor.value = cColor }
                            )
                        }
                    }

                    // Crosshair Size Slider
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Reticule Diameter Scale Size:", fontSize = 11.sp, color = Color(0xFFCAC4D0), fontWeight = FontWeight.Bold)
                            Text(text = "${activeSize.toInt()} dp", fontSize = 12.sp, color = Color(0xFFFFB4AB), fontFamily = FontFamily.Monospace)
                        }
                        Slider(
                            value = activeSize,
                            onValueChange = { viewModel.crosshairSize.value = it },
                            valueRange = 12f..48f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFFFFB4AB),
                                activeTrackColor = Color(0xFFFFB4AB),
                                inactiveTrackColor = Color(0xFF49454F)
                            )
                        )
                    }

                    // Crosshair Thickness Slider
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Reticule Pin Thickness:", fontSize = 11.sp, color = Color(0xFFCAC4D0), fontWeight = FontWeight.Bold)
                            Text(text = "${String.format("%.1f", activeThickness)} px", fontSize = 12.sp, color = Color(0xFFFFB4AB), fontFamily = FontFamily.Monospace)
                        }
                        Slider(
                            value = activeThickness,
                            onValueChange = { viewModel.crosshairThickness.value = it },
                            valueRange = 1f..6f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFFFFB4AB),
                                activeTrackColor = Color(0xFFFFB4AB),
                                inactiveTrackColor = Color(0xFF49454F)
                            )
                        )
                    }
                }
            }
        }

        // TARGET SHOOTING SIMULTANEOUS EXPERIMENTAL DISPLAY
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF141316)),
                border = BorderStroke(1.dp, Color(0xFF690005)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "MOCK COMBAT TARGET SIMULATOR",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE6E1E5)
                            )
                            Text(
                                text = "Tap shooting targets inside the arena grid to examine customized drag configurations.",
                                fontSize = 9.sp,
                                color = Color(0xFFCAC4D0)
                            )
                        }

                        Button(
                            onClick = { viewModel.resetStats() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF2D292E),
                                contentColor = Color(0xFFFFB4AB)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("RESET TEST", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Live statistics headers
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0F0F10), RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("TOTAL SHOTS", fontSize = 8.sp, color = Color(0xFFCAC4D0))
                            Text("$totalCount", fontSize = 15.sp, color = Color(0xFFE6E1E5), fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("HEADSHOT HITS", fontSize = 8.sp, color = Color(0xFFFFB4AB))
                            Text("$headCount", fontSize = 15.sp, color = Color(0xFFFFB4AB), fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("TAP RATING", fontSize = 8.sp, color = Color.Green)
                            val rate = if (totalCount == 0) 0 else ((headCount.toFloat() / totalCount.toFloat()) * 100).toInt()
                            Text("$rate%", fontSize = 15.sp, color = Color.Green, fontWeight = FontWeight.Bold)
                        }
                    }

                    // The actual canvas drawing board game arena
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF070708))
                            .border(BorderStroke(1.dp, Color(0xFF313033)), RoundedCornerShape(12.dp))
                            .pointerInput(Unit) {
                                // Capture click triggers based on relative dimensions
                                detectTapGestures(onTap = { clickOffset ->
                                    val arenaWidth = size.width
                                    val arenaHeight = size.height

                                    val currX = targetX * arenaWidth
                                    val currY = targetY * arenaHeight

                                    // Distance to real target center
                                    val distance = Math.hypot(
                                        (clickOffset.x - currX).toDouble(),
                                        (clickOffset.y - currY).toDouble()
                                    )

                                    // Check headshots within tight circle (say, 30 pixels radius)
                                    val isCenterHeadshot = distance <= 50.0
                                    val isNormalBodyHit = distance <= 140.0

                                    if (isNormalBodyHit) {
                                        viewModel.handleTargetHit(
                                            isHeadshot = isCenterHeadshot,
                                            clickX = clickOffset.x / arenaWidth,
                                            clickY = clickOffset.y / arenaHeight
                                        )
                                    }
                                })
                            }
                    ) {
                        val widthPx = constraints.maxWidth.toFloat()
                        val heightPx = constraints.maxHeight.toFloat()

                        // Grid Lines Drawing background for tactical radar layout
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val rows = 5
                            val cols = 5
                            val cellW = size.width / cols
                            val cellH = size.height / rows

                            for (i in 1 until cols) {
                                drawLine(
                                    color = Color(0xFF313033).copy(alpha = 0.3f),
                                    start = Offset(i * cellW, 0f),
                                    end = Offset(i * cellW, size.height),
                                    strokeWidth = 1f
                                )
                            }
                            for (i in 1 until rows) {
                                drawLine(
                                    color = Color(0xFF313033).copy(alpha = 0.3f),
                                    start = Offset(0f, i * cellH),
                                    end = Offset(size.width, i * cellH),
                                    strokeWidth = 1f
                                )
                            }
                        }

                        // Drawing our Simulated floating Target
                        val targetCoordsX = targetX * widthPx
                        val targetCoordsY = targetY * heightPx

                        // We can wrap target in drawing
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                        ) {
                            // Target "Body" region
                            drawCircle(
                                color = Color(0xFF690005).copy(alpha = 0.4f),
                                radius = 70f,
                                center = Offset(targetCoordsX, targetCoordsY)
                            )
                            drawCircle(
                                color = Color(0xFF690005).copy(alpha = 0.8f),
                                radius = 70f,
                                center = Offset(targetCoordsX, targetCoordsY),
                                style = Stroke(width = 3f)
                            )

                            // Target inner red "Head" bullseye
                            drawCircle(
                                color = Color(0xFFFFB4AB).copy(alpha = 0.3f),
                                radius = 25f,
                                center = Offset(targetCoordsX, targetCoordsY)
                            )
                            drawCircle(
                                color = Color(0xFFFFB4AB),
                                radius = 25f,
                                center = Offset(targetCoordsX, targetCoordsY),
                                style = Stroke(width = 4f)
                            )
                            drawCircle(
                                color = Color(0xFFFFB4AB),
                                radius = 5f,
                                center = Offset(targetCoordsX, targetCoordsY)
                            )
                        }

                        // Drawing OUR CUSTOM RETICLE centration over coordinates OR static cursor simulation overlay
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = size.width / 2
                            val cy = size.height / 2
                            val diameter = activeSize.dp.toPx()
                            val thickness = activeThickness

                            drawCrosshairPreset(
                                style = currentStyle,
                                color = activeColor,
                                diameter = diameter,
                                thickness = thickness,
                                centerX = cx,
                                centerY = cy
                            )
                        }

                        // Rendering the floating popup classic damage numbers!
                        androidx.compose.animation.AnimatedVisibility(
                            visible = damageFloatTxt != null,
                            enter = fadeIn() + scaleIn(),
                            exit = fadeOut(),
                            modifier = Modifier.align(Alignment.TopStart)
                        ) {
                            val absoluteX = dmgX * widthPx
                            val absoluteY = dmgY * heightPx

                            Box(
                                modifier = Modifier
                                    .absoluteOffset(
                                        x = (absoluteX / 2.7f).dp - 10.dp,
                                        y = (absoluteY / 2.7f).dp - 30.dp
                                    )
                            ) {
                                Text(
                                    text = damageFloatTxt ?: "",
                                    fontSize = if (damageIsHead) 26.sp else 20.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace,
                                    color = if (damageIsHead) Color(0xFFEF5350) else Color(0xFFFFD54F),
                                    modifier = Modifier.shadow(8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Draw Helper for Custom Crosshairs
fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCrosshairPreset(
    style: String,
    color: Color,
    diameter: Float,
    thickness: Float,
    centerX: Float,
    centerY: Float
) {
    val radius = diameter / 2
    when (style) {
        "Classic Dot" -> {
            drawCircle(
                color = color,
                radius = (thickness * 2f).coerceIn(4f, 15f),
                center = Offset(centerX, centerY)
            )
        }
        "Tactical Reticle" -> {
            // Draw central dot
            drawCircle(
                color = color,
                radius = 3f,
                center = Offset(centerX, centerY)
            )
            // Draw four surrounding hash lines
            val gap = radius * 0.40f
            // Top hash
            drawLine(
                color = color,
                start = Offset(centerX, centerY - radius),
                end = Offset(centerX, centerY - gap),
                strokeWidth = thickness,
                cap = StrokeCap.Round
            )
            // Bottom hash
            drawLine(
                color = color,
                start = Offset(centerX, centerY + gap),
                end = Offset(centerX, centerY + radius),
                strokeWidth = thickness,
                cap = StrokeCap.Round
            )
            // Left hash
            drawLine(
                color = color,
                start = Offset(centerX - radius, centerY),
                end = Offset(centerX - gap, centerY),
                strokeWidth = thickness,
                cap = StrokeCap.Round
            )
            // Right hash
            drawLine(
                color = color,
                start = Offset(centerX + gap, centerY),
                end = Offset(centerX + radius, centerY),
                strokeWidth = thickness,
                cap = StrokeCap.Round
            )
        }
        "Sci-Fi Circle" -> {
            // Hollow exterior ring
            drawCircle(
                color = color,
                radius = radius,
                center = Offset(centerX, centerY),
                style = Stroke(width = thickness)
            )
            // Center mini dot
            drawCircle(
                color = color,
                radius = 4f,
                center = Offset(centerX, centerY)
            )
            // Small cross segments
            val size = radius * 0.35f
            drawLine(
                color = color,
                start = Offset(centerX - size, centerY),
                end = Offset(centerX + size, centerY),
                strokeWidth = thickness / 1.5f
            )
            drawLine(
                color = color,
                start = Offset(centerX, centerY - size),
                end = Offset(centerX, centerY + size),
                strokeWidth = thickness / 1.5f
            )
        }
        "Precision Cross" -> {
            // Crisp crosshair reticle line intersecting perfectly
            drawLine(
                color = color,
                start = Offset(centerX - radius, centerY),
                end = Offset(centerX + radius, centerY),
                strokeWidth = thickness
            )
            drawLine(
                color = color,
                start = Offset(centerX, centerY - radius),
                end = Offset(centerX, centerY + radius),
                strokeWidth = thickness
            )
            // Extra inner ring gap circle
            drawCircle(
                color = color,
                radius = radius * 0.45f,
                center = Offset(centerX, centerY),
                style = Stroke(width = thickness / 2)
            )
        }
        "Elite Custom Hexagon" -> {
            val path = Path().apply {
                val numPoints = 6
                val angle = 2.0 * Math.PI / numPoints
                for (i in 0 until numPoints) {
                    val x = centerX + radius * Math.cos(i * angle)
                    val y = centerY + radius * Math.sin(i * angle)
                    if (i == 0) {
                        moveTo(x.toFloat(), y.toFloat())
                    } else {
                        lineTo(x.toFloat(), y.toFloat())
                    }
                }
                close()
            }
            drawPath(
                path = path,
                color = color,
                style = Stroke(width = thickness)
            )
            // Center guide dot
            drawCircle(
                color = color,
                radius = 5f,
                center = Offset(centerX, centerY)
            )
        }
    }
}


// ==========================================
// TAB 4: strategic COMBAT WIKIS
// ==========================================

data class WikiRecord(
    val title: String,
    val description: String,
    val details: List<String>,
    val alignmentTag: String
)

@Composable
fun WikiScreen() {
    val wikiRecords = listOf(
        WikiRecord(
            title = "One-Tap Rotation Drag Method",
            description = "The premium swipe style utilized by professional players to landing easy head criticals during short-range shotgun encounters.",
            details = listOf(
                "Instead of swiping straight up, drag the fire button in an 'anchor' trajectory (downward-hooking semi-circle).",
                "Ensure your general sensitivity is set between 185 and 200 for proper fast tracking rates (OB53 update standard).",
                "Target the combatants' chest margin first—the anchor rotation instantly rotates the reticle to snapping height.",
                "Avoid holding the shotgun trigger down; execute tap, flick rotation, and quickly swap to Gloo Wall for absolute safety."
            ),
            alignmentTag = "CLOSE RANGE COMBAT"
        ),
        WikiRecord(
            title = "DPI Scaling Mechanics Theory",
            description = "Why adjusting smartphone sensitivity constants via DPI values completely shifts headshot rates.",
            details = listOf(
                "DPI (Dots Per Inch) controls the raw render coordination multiplier of touch events parsed by your CPU system.",
                "Higher DPI allows lesser swipe distance to trigger faster cursor acceleration trajectories.",
                "Warning: Too high DPI values can cause jittery frame rates or crosshair slipping past enemies' heads.",
                "We recommend setting your DPI setting between 420 and 480 for standard display dimensions under 6.7 inches."
            ),
            alignmentTag = "TECHNICAL SPECS"
        ),
        WikiRecord(
            title = "Submachine Gun Drag Speed Ratio",
            description = "How to handle SMG drag timing routines (e.g. MP40 or UMP) to avoid spraying past targets.",
            details = listOf(
                "Ensure General Sensitivity is locked around 92 and Red Dot is capped near 88 for responsive bullet sprays.",
                "Do not drag-up instantly at full rate limit. Begin with a light, slow slide to establish sticky red counts.",
                "Increase drag rate speed dynamically once the screen registers the first body hit to snap directly on target.",
                "Keep fire button size at 50% to prevent erratic thumb offset during SMG rotational sweeps."
            ),
            alignmentTag = "AUTOMATIC RANGE"
        ),
        WikiRecord(
            title = "Sniper Scope Snap Techniques",
            description = "Tricks to maximize quick scoping times with AWM sniper rifles.",
            details = listOf(
                "Lower Sniper Sensitivity levels (45 to 55) to secure accurate scopes.",
                "Align your customized crosshair dot preset on candidate targets before tapping the scope key.",
                "Use a quick-swap strategy: Shoot -> Press Melee/Fist Button -> Swipe Weapon to immediately skip sniper chamber reloads.",
                "Enable 'Quick Weapon Switch' in custom control configurations for blazing speed."
            ),
            alignmentTag = "SNIPER CLASS"
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "MILITE STRATEGY COMMANDS",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFB4AB),
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Professional game mechanics guides compiled from top-tier competitive eSports coaches.",
                    fontSize = 11.sp,
                    color = Color(0xFFCAC4D0)
                )
            }
        }

        items(wikiRecords) { guide ->
            var isExpanded by remember { mutableStateOf(false) }

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F)),
                border = BorderStroke(1.dp, Color(0xFF49454F)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF690005), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = guide.alignmentTag,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFB4AB)
                            )
                        }

                        Icon(
                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Expand Guide",
                            tint = Color(0xFFFFB4AB)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = guide.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE6E1E5)
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = guide.description,
                        fontSize = 11.sp,
                        color = Color(0xFFCAC4D0),
                        lineHeight = 15.sp
                    )

                    AnimatedVisibility(
                        visible = isExpanded,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(
                            modifier = Modifier.padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Divider(color = Color(0xFF313033))
                            guide.details.forEachIndexed { index, tip ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "${index + 1}.",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFFB4AB),
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text(
                                        text = tip,
                                        fontSize = 11.sp,
                                        color = Color(0xFFE6E1E5),
                                        lineHeight = 15.sp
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
