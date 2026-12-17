package dev.foldkit.sample.android

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.foldkit.compose.AdaptiveWindowBranch
import dev.foldkit.compose.FoldKitProvider
import dev.foldkit.compose.FoldableAwareLayout
import dev.foldkit.compose.rememberFoldKitAdaptiveState
import dev.foldkit.compose.rememberFoldKitController
import dev.foldkit.core.config.AdaptiveMode
import dev.foldkit.core.config.FallbackPolicy
import dev.foldkit.core.engine.AdaptiveWindowEngine
import dev.foldkit.core.engine.FoldStateReducer
import dev.foldkit.core.model.CapabilityStatus
import dev.foldkit.core.model.FoldBounds
import dev.foldkit.core.model.FoldCapabilities
import dev.foldkit.core.model.FoldDeviceState
import dev.foldkit.core.model.FoldPosture
import dev.foldkit.core.model.HingeOcclusionType
import dev.foldkit.core.model.HingeOrientation
import dev.foldkit.core.model.foldDp
import dev.foldkit.core.spi.RawFoldingSignal
import dev.foldkit.core.spi.RawHingeSignal
import dev.foldkit.core.spi.RawWindowSignal

private enum class SimulationPreset(val label: String) {
    LIVE_HARDWARE("Live Hardware"),
    SIM_COMPACT("Sim: Compact Phone"),
    SIM_MEDIUM("Sim: Medium Unfolded"),
    SIM_EXPANDED("Sim: Expanded Tablet"),
    SIM_TABLETOP("Sim: Tabletop (Half-Opened)"),
    SIM_BOOK("Sim: Book (Half-Opened)"),
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun FoldKitSampleScreen() {
    var useCustomMode by remember { mutableStateOf(false) }
    var assumeFlatFallback by remember { mutableStateOf(false) }
    var simulationPreset by remember { mutableStateOf(SimulationPreset.LIVE_HARDWARE) }

    val controller = rememberFoldKitController(
        key = Pair(useCustomMode, assumeFlatFallback),
    ) {
        if (useCustomMode) {
            mode = AdaptiveMode.CUSTOM
            fallbackPolicy = if (assumeFlatFallback) {
                FallbackPolicy.ASSUME_FLAT_STANDARD
            } else {
                FallbackPolicy.GRACEFUL_DEGRADE
            }
            window {
                compactMaxWidth = 520.dp
                mediumMaxWidth = 780.dp
            }
        }
    }

    FoldKitProvider(controller = controller, manageLifecycle = false) {
        val liveState by rememberFoldKitAdaptiveState()
        val displayedState = remember(liveState, simulationPreset) {
            applySimulationPreset(liveState, simulationPreset)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "FoldKit Adaptive Inspector",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )

            // Mode controls
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Adaptive Mode",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !useCustomMode,
                            onClick = { useCustomMode = false },
                            label = { Text("Default Mode (600/840dp)") },
                        )
                        FilterChip(
                            selected = useCustomMode,
                            onClick = { useCustomMode = true },
                            label = { Text("Custom Mode (520/780dp)") },
                        )
                        if (useCustomMode) {
                            FilterChip(
                                selected = assumeFlatFallback,
                                onClick = { assumeFlatFallback = !assumeFlatFallback },
                                label = { Text("Assume Flat Fallback") },
                            )
                        }
                    }
                }
            }

            // Developer Simulation Panel (explicitly labeled as simulated)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (simulationPreset == SimulationPreset.LIVE_HARDWARE) {
                        MaterialTheme.colorScheme.surfaceVariant
                    } else {
                        MaterialTheme.colorScheme.tertiaryContainer
                    },
                ),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val header = if (simulationPreset == SimulationPreset.LIVE_HARDWARE) {
                        "Input Source: Live Platform Signals"
                    } else {
                        "Developer Simulation Mode [SIMULATED — NOT HARDWARE]"
                    }
                    Text(
                        text = header,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SimulationPreset.values().forEach { preset ->
                            FilterChip(
                                selected = simulationPreset == preset,
                                onClick = { simulationPreset = preset },
                                label = { Text(preset.label) },
                            )
                        }
                    }
                }
            }

            // Developer-owned adaptive layout demonstration
            FoldableAwareLayout(deviceState = displayedState) { state, hinge ->
                if (state.foldingState.isTabletop) {
                    TabletopLayoutDemo(state = state, hingeLabel = "Horizontal Hinge (${hinge?.angleDegrees ?: "?"}°)")
                } else {
                    AdaptiveWindowBranch(
                        windowState = state.windowState,
                        compact = {
                            SamplePaneCard(
                                title = "1-Pane Compact Layout",
                                subtitle = "Width class: ${it.widthSizeClass} (${it.dimensions.width})",
                            )
                        },
                        medium = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                SamplePaneCard(
                                    title = "Medium List Pane",
                                    subtitle = "Width: ${it.dimensions.width}",
                                    modifier = Modifier.weight(0.4f),
                                )
                                SamplePaneCard(
                                    title = "Medium Detail Pane",
                                    subtitle = "Adaptive 2-pane split",
                                    modifier = Modifier.weight(0.6f),
                                )
                            }
                        },
                        expanded = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                SamplePaneCard(
                                    title = "Nav Rail",
                                    subtitle = "Expanded",
                                    modifier = Modifier.weight(0.25f),
                                )
                                SamplePaneCard(
                                    title = "Primary Content",
                                    subtitle = "Width: ${it.dimensions.width}",
                                    modifier = Modifier.weight(0.45f),
                                )
                                SamplePaneCard(
                                    title = "Inspector Pane",
                                    subtitle = "Orientation: ${it.orientation}",
                                    modifier = Modifier.weight(0.30f),
                                )
                            }
                        },
                    )
                }
            }

            // Live State Inspector
            StateDetailsCard(state = displayedState)
            CapabilityMatrixCard(capabilities = displayedState.capabilities)
        }
    }
}

@Composable
private fun TabletopLayoutDemo(state: FoldDeviceState, hingeLabel: String) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SamplePaneCard(
            title = "Top Pane (Tabletop Media / Preview)",
            subtitle = "Posture: ${state.foldingState.posture}",
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(6.dp),
                )
                .padding(vertical = 4.dp, horizontal = 8.dp),
        ) {
            Text(
                text = "Hinge Separation Zone — $hingeLabel",
                style = MaterialTheme.typography.labelMedium,
            )
        }
        SamplePaneCard(
            title = "Bottom Pane (Tabletop Controls)",
            subtitle = "Avoids overlapping the physical fold axis",
        )
    }
}

@Composable
private fun SamplePaneCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun StateDetailsCard(state: FoldDeviceState) {
    val w = state.windowState
    val f = state.foldingState
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text("Device State Snapshot", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text("Platform: ${state.platformName} | Mode: ${state.adaptiveMode}")
            Text("Window: ${w.dimensions.width} × ${w.dimensions.height} (Avail: ${w.dimensions.availableWidth} × ${w.dimensions.availableHeight})")
            Text("Size Classes: width=${w.widthSizeClass}, height=${w.heightSizeClass}")
            Text("Orientation: ${w.orientation} | Multi-window: ${w.isMultiWindow}")
            Text("Insets (T/B/L/R): ${w.insets.top}/${w.insets.bottom}/${w.insets.left}/${w.insets.right} (available=${w.insets.isAvailable})")
            Text("Posture: ${f.posture} | Foldable: ${f.isFoldable} | Tabletop: ${f.isTabletop} | Book: ${f.isBookPosture}")
            Text("Hinge: ${f.hinge?.let { "${it.orientation}, separating=${it.isSeparating}, occlusion=${it.occlusionType}, angle=${it.angleDegrees}°" } ?: "None"}")
        }
    }
}

@Composable
private fun CapabilityMatrixCard(capabilities: FoldCapabilities) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text("Honest Capability Matrix", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text("windowMetrics: ${capabilities.windowMetrics}")
            Text("windowInsets: ${capabilities.windowInsets}")
            Text("orientation: ${capabilities.orientation}")
            Text("foldingPosture: ${capabilities.foldingPosture}")
            Text("hingeFeature: ${capabilities.hingeFeature}")
            Text("hingeAngleSensor: ${capabilities.hingeAngleSensor}")
            Text("separatingFeature: ${capabilities.separatingFeature}")
        }
    }
}

private fun applySimulationPreset(
    live: FoldDeviceState,
    preset: SimulationPreset,
): FoldDeviceState {
    if (preset == SimulationPreset.LIVE_HARDWARE) return live

    val config = live.effectiveConfiguration
    val (windowSignal, foldingSignal, capabilities) = when (preset) {
        SimulationPreset.SIM_COMPACT -> Triple(
            RawWindowSignal(widthDp = 390f, heightDp = 844f, density = 3f, insetsTopDp = 24f, insetsBottomDp = 34f, insetsAvailable = true),
            null,
            live.capabilities,
        )
        SimulationPreset.SIM_MEDIUM -> Triple(
            RawWindowSignal(widthDp = 680f, heightDp = 820f, density = 2.5f, insetsTopDp = 24f, insetsBottomDp = 24f, insetsAvailable = true),
            RawFoldingSignal(posture = FoldPosture.FLAT, isFoldableHardware = true, hasActiveFoldingFeature = true),
            simulatedFoldCapabilities(),
        )
        SimulationPreset.SIM_EXPANDED -> Triple(
            RawWindowSignal(widthDp = 1024f, heightDp = 768f, density = 2f, insetsTopDp = 24f, insetsBottomDp = 16f, insetsAvailable = true),
            RawFoldingSignal(posture = FoldPosture.FLAT, isFoldableHardware = true, hasActiveFoldingFeature = false),
            simulatedFoldCapabilities(),
        )
        SimulationPreset.SIM_TABLETOP -> Triple(
            RawWindowSignal(widthDp = 760f, heightDp = 840f, density = 2.5f, insetsTopDp = 24f, insetsBottomDp = 24f, insetsAvailable = true),
            RawFoldingSignal(
                posture = FoldPosture.HALF_OPENED,
                isFoldableHardware = true,
                hasActiveFoldingFeature = true,
                hinge = RawHingeSignal(
                    orientation = HingeOrientation.HORIZONTAL,
                    bounds = FoldBounds(0.foldDp, 416.foldDp, 760.foldDp, 424.foldDp),
                    angleDegrees = 110f,
                    isSeparating = true,
                    occlusionType = HingeOcclusionType.NONE,
                ),
            ),
            simulatedFoldCapabilities(),
        )
        SimulationPreset.SIM_BOOK -> Triple(
            RawWindowSignal(widthDp = 860f, heightDp = 720f, density = 2.5f, insetsTopDp = 24f, insetsBottomDp = 24f, insetsAvailable = true),
            RawFoldingSignal(
                posture = FoldPosture.HALF_OPENED,
                isFoldableHardware = true,
                hasActiveFoldingFeature = true,
                hinge = RawHingeSignal(
                    orientation = HingeOrientation.VERTICAL,
                    bounds = FoldBounds(424.foldDp, 0.foldDp, 436.foldDp, 720.foldDp),
                    angleDegrees = 120f,
                    isSeparating = true,
                    occlusionType = HingeOcclusionType.FULL,
                ),
            ),
            simulatedFoldCapabilities(),
        )
        SimulationPreset.LIVE_HARDWARE -> return live
    }

    return live.copy(
        platformName = "${live.platformName} [SIMULATED — NOT HARDWARE]",
        windowState = AdaptiveWindowEngine.computeWindowState(windowSignal, config.window),
        foldingState = FoldStateReducer.computeFoldingState(foldingSignal, capabilities, config),
        capabilities = capabilities,
    )
}

private fun simulatedFoldCapabilities(): FoldCapabilities = FoldCapabilities(
    windowMetrics = CapabilityStatus.SUPPORTED,
    windowInsets = CapabilityStatus.SUPPORTED,
    orientation = CapabilityStatus.SUPPORTED,
    foldingPosture = CapabilityStatus.SUPPORTED,
    hingeFeature = CapabilityStatus.SUPPORTED,
    hingeAngleSensor = CapabilityStatus.SUPPORTED,
    separatingFeature = CapabilityStatus.SUPPORTED,
)
