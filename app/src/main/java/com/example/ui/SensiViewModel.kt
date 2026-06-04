package com.example.ui

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.model.SensiProfile
import com.example.data.network.GeminiApiClient
import com.example.data.network.GeminiSensiResponse
import com.example.data.repository.SensiRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

sealed interface GeminiUiState {
    object Idle : GeminiUiState
    object Loading : GeminiUiState
    data class Success(val response: GeminiSensiResponse) : GeminiUiState
    data class Error(val message: String) : GeminiUiState
}

class SensiViewModel(
    application: Application,
    private val repository: SensiRepository
) : AndroidViewModel(application) {

    // --- Gemini Interactive Sensi Optimizer ---
    private val _geminiUiState = MutableStateFlow<GeminiUiState>(GeminiUiState.Idle)
    val geminiUiState: StateFlow<GeminiUiState> = _geminiUiState.asStateFlow()

    val phoneModelInput = MutableStateFlow("Redmi Note 12")
    val weaponClassSelection = MutableStateFlow("All Weapons / One Tap")

    // --- Interactive Sensitivity Slider States ---
    val sliderGeneral = MutableStateFlow(190f)
    val sliderRedDot = MutableStateFlow(180f)
    val slider2xScope = MutableStateFlow(170f)
    val slider4xScope = MutableStateFlow(160f)
    val sliderSniper = MutableStateFlow(100f)
    val sliderFreeLook = MutableStateFlow(140f)
    val recommendedDpi = MutableStateFlow(420)
    val fireButtonSize = MutableStateFlow(48)
    val currentHudTip = MutableStateFlow("Place fire button closer to bottom right margin.")

    // --- Custom Profile Saving ---
    val customProfileName = MutableStateFlow("Sleek Pro Aim")

    // --- Room Database Profiles List ---
    private val _savedProfiles = MutableStateFlow<List<SensiProfile>>(emptyList())
    val savedProfiles: StateFlow<List<SensiProfile>> = _savedProfiles.asStateFlow()

    // --- GFX Booster Panel simulation ---
    val fpsLimit = MutableStateFlow(90) // 60, 90, 120
    val touchResponseMultiplier = MutableStateFlow(1.5f) // 1.0x to 3.0x
    val autoHeadshotAlign = MutableStateFlow(true)
    val redDamageNumbers = MutableStateFlow(true)
    val dynamicFpsStabilizer = MutableStateFlow(false)
    val isRunningOptimization = MutableStateFlow(false)
    private val _consoleLogs = MutableStateFlow<List<String>>(emptyList())
    val consoleLogs: StateFlow<List<String>> = _consoleLogs.asStateFlow()

    // --- Crosshair Design Customization ---
    val selectedCrosshairStyle = MutableStateFlow("Tactical Reticle") // Classic Dot, Tactical Reticle, Sci-Fi Circle, Precision Crosser, Elite Hexagon
    val crosshairColor = MutableStateFlow(Color(0xFFFFB4AB)) // default coral red
    val crosshairSize = MutableStateFlow(24f)
    val crosshairThickness = MutableStateFlow(2f)

    // --- Mini-Target Practice Simulator Arena ---
    val targetPositionX = MutableStateFlow(0.5f) // relative 0f to 1f inside bounding box
    val targetPositionY = MutableStateFlow(0.4f)
    val activeFloatingDamage = MutableStateFlow<String?>(null) // e.g. "550" (headshot) or "67" (bodyshot)
    val isHeadshotHit = MutableStateFlow(false)
    val floatingDamageX = MutableStateFlow(0.5f)
    val floatingDamageY = MutableStateFlow(0.4f)
    val totalHits = MutableStateFlow(0)
    val headshotHits = MutableStateFlow(0)

    val weaponClasses = listOf(
        "All Weapons / One Tap",
        "Shotguns (M1887 / Desert Eagle Close)",
        "SMG Spray (MP40 / UMP Speed)",
        "Assault Rifles (AK47 / Woodpecker Drag)"
    )

    init {
        // Fetch profiles from database and seed predefined ones if empty
        viewModelScope.launch {
            repository.allProfiles.collectLatest { profiles ->
                if (profiles.isEmpty()) {
                    // Seed Predefined setups
                    val presets = listOf(
                        SensiProfile(
                            profileName = "Global One-Tap Pro",
                            general = 190, redDot = 180, scope2x = 172, scope4x = 168, sniper = 100, freeLook = 150,
                            dpi = 450, buttonSize = 46, isPredefined = true, deviceName = "Universal Preset"
                        ),
                        SensiProfile(
                            profileName = "Shotgun Drag Setup",
                            general = 188, redDot = 185, scope2x = 150, scope4x = 140, sniper = 90, freeLook = 160,
                            dpi = 490, buttonSize = 42, isPredefined = true, deviceName = "Close Range Elite"
                        ),
                        SensiProfile(
                            profileName = "SMG Fast Spray",
                            general = 180, redDot = 176, scope2x = 184, scope4x = 180, sniper = 110, freeLook = 140,
                            dpi = 400, buttonSize = 51, isPredefined = true, deviceName = "Mid Range Speeder"
                        )
                    )
                    for (preset in presets) {
                        repository.insertProfile(preset)
                    }
                } else {
                    _savedProfiles.value = profiles
                }
            }
        }
    }

    // Generate Custom Setup via Gemini AI
    fun generateSensiWithGemini() {
        val model = phoneModelInput.value.trim()
        val weapon = weaponClassSelection.value
        if (model.isEmpty()) return

        _geminiUiState.value = GeminiUiState.Loading

        viewModelScope.launch {
            try {
                val result = GeminiApiClient.generateSensiConfig(
                    phoneModel = model,
                    weaponClass = weapon
                )
                if (result != null) {
                    _geminiUiState.value = GeminiUiState.Success(result)
                    // Apply to sliders dynamically
                    sliderGeneral.value = result.general.toFloat()
                    sliderRedDot.value = result.redDot.toFloat()
                    slider2xScope.value = result.scope2x.toFloat()
                    slider4xScope.value = result.scope4x.toFloat()
                    sliderSniper.value = result.sniper.toFloat()
                    sliderFreeLook.value = result.freeLook.toFloat()
                    recommendedDpi.value = result.recommendedDpi
                    fireButtonSize.value = result.fireButtonSize
                    currentHudTip.value = result.customHudLayoutTips
                } else {
                    _geminiUiState.value = GeminiUiState.Error(
                        "Please verify your Gemini API Key in your Secrets settings (GEMINI_API_KEY). Proceeding in offline simulated generator mode."
                    )
                    delay(1500)
                    generateSimulatedLocalSensi(model, weapon)
                }
            } catch (e: Exception) {
                _geminiUiState.value = GeminiUiState.Error(
                    "Error: ${e.localizedMessage ?: "Network connection failed"}. Simulated setup applied."
                )
                delay(1500)
                generateSimulatedLocalSensi(model, weapon)
            }
        }
    }

    // Simulated fallback generation if Gemini key is missing or networking fails
    private fun generateSimulatedLocalSensi(device: String, weapon: String) {
        val baseMultiplier = when {
            device.lowercase().contains("iphone") -> 1.05f
            device.lowercase().contains("rog") || device.lowercase().contains("black shark") -> 1.10f
            device.lowercase().contains("redmi") || device.lowercase().contains("poco") -> 0.98f
            else -> 1.0f
        }

        val weaponOffsets = when {
            weapon.contains("Shotgun") -> SensiMetrics(196, 190, 150, 140, 90, 160, 480, 43, "Anchor the shot below enemy shoulders and execute quick rotation-sweeps upward.")
            weapon.contains("SMG") -> SensiMetrics(190, 180, 175, 170, 110, 150, 410, 49, "Keep crosshair red on enemy chest then drag light straight-ups for continuous red counts.")
            weapon.contains("Assault") -> SensiMetrics(180, 170, 165, 160, 120, 140, 440, 52, "Scope-in and immediately flick fire button upward in a controlled vertical slide.")
            else -> SensiMetrics(185, 170, 160, 150, 100, 145, 430, 47, "Standard all-weapon baseline. Keep General above 170 for snappy rotation swipes.")
        }

        val mockSensi = GeminiSensiResponse(
            phoneSummary = "Simulated optimization layout for $device screen response rates and touch-latency values.",
            recommendedDpi = (weaponOffsets.dpi * baseMultiplier).toInt().coerceIn(360, 600),
            fireButtonSize = (weaponOffsets.buttonSize * (2f - baseMultiplier)).toInt().coerceIn(35, 65),
            general = (weaponOffsets.general * baseMultiplier).toInt().coerceIn(150, 200),
            redDot = (weaponOffsets.redDot * baseMultiplier).toInt().coerceIn(140, 200),
            scope2x = (weaponOffsets.scope2x * baseMultiplier).toInt().coerceIn(130, 200),
            scope4x = (weaponOffsets.scope4x * baseMultiplier).toInt().coerceIn(120, 200),
            sniper = (weaponOffsets.sniper * (2f - baseMultiplier)).toInt().coerceIn(80, 160),
            freeLook = (weaponOffsets.freeLook * baseMultiplier).toInt().coerceIn(100, 200),
            headshotTips = listOf(
                "Swipe fire button upward in a straight pattern for standard AR long-shots.",
                "Deliver quick rotation drag-ups for close range shotgun taps."
            ),
            customHudLayoutTips = weaponOffsets.hudText
        )

        _geminiUiState.value = GeminiUiState.Success(mockSensi)
        sliderGeneral.value = mockSensi.general.toFloat()
        sliderRedDot.value = mockSensi.redDot.toFloat()
        slider2xScope.value = mockSensi.scope2x.toFloat()
        slider4xScope.value = mockSensi.scope4x.toFloat()
        sliderSniper.value = mockSensi.sniper.toFloat()
        sliderFreeLook.value = mockSensi.freeLook.toFloat()
        recommendedDpi.value = mockSensi.recommendedDpi
        fireButtonSize.value = mockSensi.fireButtonSize
        currentHudTip.value = mockSensi.customHudLayoutTips
    }

    private data class SensiMetrics(
        val general: Int,
        val redDot: Int,
        val scope2x: Int,
        val scope4x: Int,
        val sniper: Int,
        val freeLook: Int,
        val dpi: Int,
        val buttonSize: Int,
        val hudText: String
    )

    // Save Active Sensitivity Customizations
    fun saveActiveProfile() {
        val name = customProfileName.value.trim()
        if (name.isEmpty()) return

        viewModelScope.launch {
            val profile = SensiProfile(
                profileName = name,
                general = sliderGeneral.value.toInt(),
                redDot = sliderRedDot.value.toInt(),
                scope2x = slider2xScope.value.toInt(),
                scope4x = slider4xScope.value.toInt(),
                sniper = sliderSniper.value.toInt(),
                freeLook = sliderFreeLook.value.toInt(),
                dpi = recommendedDpi.value,
                buttonSize = fireButtonSize.value,
                isPredefined = false,
                isSavedByGemini = _geminiUiState.value is GeminiUiState.Success,
                deviceName = phoneModelInput.value
            )
            repository.insertProfile(profile)
        }
    }

    // Delete a Saved profile
    fun deleteProfile(profile: SensiProfile) {
        viewModelScope.launch {
            repository.deleteProfile(profile)
        }
    }

    // Restore Preset values on slider
    fun loadPreset(profile: SensiProfile) {
        sliderGeneral.value = profile.general.toFloat()
        sliderRedDot.value = profile.redDot.toFloat()
        slider2xScope.value = profile.scope2x.toFloat()
        slider4xScope.value = profile.scope4x.toFloat()
        sliderSniper.value = profile.sniper.toFloat()
        sliderFreeLook.value = profile.freeLook.toFloat()
        recommendedDpi.value = profile.dpi
        fireButtonSize.value = profile.buttonSize
        phoneModelInput.value = if (profile.deviceName.isNotEmpty()) profile.deviceName else "Preset Selected"
    }

    // GFX Diagnostic Trigger Action Simulation
    fun executeGfxBooster() {
        if (isRunningOptimization.value) return
        isRunningOptimization.value = true
        _consoleLogs.value = emptyList()

        viewModelScope.launch {
            val rawLogs = listOf(
                "Initializing GFX Booster diagnostic sequence...",
                "Detecting SoC hardware limits and display rate compatibility...",
                "Injecting safe low-level display hook simulation...",
                "Optimizing graphic rendering paths for GPU stability...",
                "Allocating local RAM pools for heavy frame pipelines...",
                "Setting game processing scheduling priority to maximum...",
                "Flushing inactive system cache files (Recovered 480MB)...",
                "Tweaking local touch-polling response multiplier to ${touchResponseMultiplier.value}x...",
                "Frame dynamic rate optimization complete! LOCKED at ${fpsLimit.value} FPS.",
                "Custom alignment guidelines applied successfully! status: ACTIVE"
            )

            for (log in rawLogs) {
                delay(600)
                _consoleLogs.value = _consoleLogs.value + log
            }
            isRunningOptimization.value = false
        }
    }

    // Mini-game action: Handle Tap Practice Hit
    fun handleTargetHit(isHeadshot: Boolean, clickX: Float, clickY: Float) {
        totalHits.value += 1
        isHeadshotHit.value = isHeadshot

        if (isHeadshot) {
            headshotHits.value += 1
            // Random high headshot damage numbers in true FF red count color!
            val damages = listOf("550", "312", "484", "610")
            activeFloatingDamage.value = damages.random()
        } else {
            // Yellow body hit numbers
            val damages = listOf("76", "98", "124", "135")
            activeFloatingDamage.value = damages.random()
        }

        // Set floating numbers location exactly at target
        floatingDamageX.value = clickX
        floatingDamageY.value = clickY

        viewModelScope.launch {
            // Reset floating animations
            delay(800)
            if (activeFloatingDamage.value != null) {
                activeFloatingDamage.value = null
            }
        }

        // Move target randomly to keep dynamic
        targetPositionX.value = (0.15f + Math.random().toFloat() * 0.70f).coerceIn(0.1f, 0.9f)
        targetPositionY.value = (0.15f + Math.random().toFloat() * 0.70f).coerceIn(0.1f, 0.9f)
    }

    fun resetStats() {
        totalHits.value = 0
        headshotHits.value = 0
    }
}

class SensiViewModelFactory(
    private val application: Application,
    private val repository: SensiRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SensiViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SensiViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
