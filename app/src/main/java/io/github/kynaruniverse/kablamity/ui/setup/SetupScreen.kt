package io.github.kynaruniverse.kablamity.ui.setup

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import io.github.kynaruniverse.kablamity.R
import io.github.kynaruniverse.kablamity.config.Session1Assets
import io.github.kynaruniverse.kablamity.config.Session1Layout
import io.github.kynaruniverse.kablamity.config.SetupOption
import io.github.kynaruniverse.kablamity.config.SetupPanelConfig
import io.github.kynaruniverse.kablamity.debugtools.DebugToolsOverlay
import io.github.kynaruniverse.kablamity.ui.theme.AntonFontFamily
import io.github.kynaruniverse.kablamity.ui.theme.InterFontFamily
import io.github.kynaruniverse.kablamity.ui.theme.KablamityTheme
import io.github.kynaruniverse.kablamity.ui.theme.LimelightFontFamily
import io.github.kynaruniverse.kablamity.ui.theme.OswaldFontFamily
import io.github.kynaruniverse.kablamity.ui.theme.PlusJakartaSansItalicFontFamily

private data class FontSample(
    val labelRes: Int,
    val sampleRes: Int,
    val fontFamily: FontFamily,
    val isWordmark: Boolean = false,
)

private val bundledFontSamples = listOf(
    FontSample(R.string.font_label_limelight, R.string.font_limelight_sample, LimelightFontFamily, isWordmark = true),
    FontSample(R.string.font_label_inter, R.string.font_inter_sample, InterFontFamily),
    FontSample(R.string.font_label_oswald, R.string.font_oswald_sample, OswaldFontFamily),
    FontSample(R.string.font_label_anton, R.string.font_anton_sample, AntonFontFamily),
    FontSample(R.string.font_label_jakarta, R.string.font_jakarta_sample, PlusJakartaSansItalicFontFamily),
)

@Composable
internal fun SetupScreen(viewModel: SetupViewModel) {
    val state by viewModel.uiState
    var showLicenseDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Session1Layout.screenPadding)
                .padding(top = Session1Layout.screenPadding, bottom = Session1Layout.scrollBottomPadding),
            verticalArrangement = Arrangement.spacedBy(Session1Layout.sectionSpacing),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(Session1Layout.cardItemSpacing)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = LimelightFontFamily,
                        fontSize = Session1Layout.topBarTitleTextSize,
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = stringResource(R.string.setup_screen_title),
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    text = stringResource(R.string.setup_intro),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            StarterArtCard()

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = CutCornerShape(Session1Layout.cardCornerCut),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Column(
                    modifier = Modifier.padding(Session1Layout.cardPadding),
                    verticalArrangement = Arrangement.spacedBy(Session1Layout.sectionSpacing),
                ) {
                    SetupChoiceSection(
                        titleRes = R.string.tier_selector_title,
                        options = SetupPanelConfig.tiers,
                        selectedId = state.selectedTierId,
                        onSelect = viewModel::selectTier,
                    )
                    SetupChoiceSection(
                        titleRes = R.string.finish_selector_title,
                        options = SetupPanelConfig.finishes,
                        selectedId = state.selectedFinishId,
                        onSelect = viewModel::selectFinish,
                    )
                    SetupChoiceSection(
                        titleRes = R.string.input_mode_selector_title,
                        options = SetupPanelConfig.inputModes,
                        selectedId = state.selectedInputModeId,
                        onSelect = viewModel::selectInputMode,
                    )
                    Text(
                        text = stringResource(R.string.selector_demo_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            BundledAssetsCard()
            BundledFontSamplesCard()
            MemoryDiagnosticsCard(
                memoryClassMiB = state.memoryClassMiB,
                maxHeapMiB = state.maxHeapMiB,
            )

            TextButton(
                onClick = { showLicenseDialog = true },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.read_font_licenses))
            }

            Text(
                text = stringResource(R.string.setup_scope_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Start,
            )
        }

        DebugToolsOverlay(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = Session1Layout.debugHudBottomPadding),
        )
    }

    if (showLicenseDialog) {
        AssetLicensesDialog(onDismiss = { showLicenseDialog = false })
    }
}

@Composable
private fun StarterArtCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CutCornerShape(Session1Layout.cardCornerCut),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(
            modifier = Modifier.padding(Session1Layout.cardPadding),
            verticalArrangement = Arrangement.spacedBy(Session1Layout.cardItemSpacing),
        ) {
            Text(
                text = stringResource(R.string.starter_art_heading),
                style = MaterialTheme.typography.titleMedium,
            )
            AssetImagePreview(
                assetPath = Session1Assets.STARTER_ART,
                descriptionRes = R.string.starter_art_description,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Session1Layout.heroPreviewHeight),
                contentScale = ContentScale.Fit,
            )
        }
    }
}

@Composable
private fun SetupChoiceSection(
    titleRes: Int,
    options: List<SetupOption>,
    selectedId: String,
    onSelect: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(Session1Layout.cardItemSpacing)) {
        Text(
            text = stringResource(titleRes),
            style = MaterialTheme.typography.titleMedium,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(Session1Layout.cardItemSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            options.forEach { option ->
                FilterChip(
                    selected = selectedId == option.id,
                    onClick = { onSelect(option.id) },
                    label = { Text(stringResource(option.labelRes)) },
                    shape = CutCornerShape(Session1Layout.chipCornerCut),
                )
            }
        }
    }
}

@Composable
private fun BundledAssetsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CutCornerShape(Session1Layout.cardCornerCut),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(
            modifier = Modifier.padding(Session1Layout.cardPadding),
            verticalArrangement = Arrangement.spacedBy(Session1Layout.sectionSpacing),
        ) {
            Text(
                text = stringResource(R.string.prepared_cutout_heading),
                style = MaterialTheme.typography.titleMedium,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Session1Layout.sectionSpacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AssetImagePreview(
                    assetPath = Session1Assets.CHARACTER_CUTOUT,
                    descriptionRes = R.string.character_cutout_description,
                    modifier = Modifier
                        .size(
                            width = Session1Layout.cutoutPreviewWidth,
                            height = Session1Layout.cutoutPreviewHeight,
                        ),
                    contentScale = ContentScale.Fit,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Session1Layout.cardItemSpacing),
                ) {
                    Image(
                        painter = painterResource(R.drawable.deco_ornament),
                        contentDescription = stringResource(R.string.deco_ornament_description),
                        modifier = Modifier.size(Session1Layout.ornamentSize),
                    )
                    Text(
                        text = stringResource(R.string.ornament_heading),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun BundledFontSamplesCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CutCornerShape(Session1Layout.cardCornerCut),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(
            modifier = Modifier.padding(Session1Layout.cardPadding),
            verticalArrangement = Arrangement.spacedBy(Session1Layout.sectionSpacing),
        ) {
            Text(
                text = stringResource(R.string.font_samples_title),
                style = MaterialTheme.typography.titleMedium,
            )
            bundledFontSamples.forEach { sample ->
                Column(verticalArrangement = Arrangement.spacedBy(Session1Layout.cardItemSpacing)) {
                    Text(
                        text = stringResource(sample.labelRes),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = stringResource(sample.sampleRes),
                        style = if (sample.isWordmark) {
                            MaterialTheme.typography.titleLarge.copy(fontFamily = sample.fontFamily)
                        } else {
                            MaterialTheme.typography.bodyLarge.copy(fontFamily = sample.fontFamily)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun MemoryDiagnosticsCard(
    memoryClassMiB: Int?,
    maxHeapMiB: Long?,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CutCornerShape(Session1Layout.cardCornerCut),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(
            modifier = Modifier.padding(Session1Layout.cardPadding),
            verticalArrangement = Arrangement.spacedBy(Session1Layout.cardItemSpacing),
        ) {
            Text(
                text = stringResource(R.string.memory_diagnostics_title),
                style = MaterialTheme.typography.titleMedium,
            )
            if (memoryClassMiB != null && maxHeapMiB != null) {
                Text(stringResource(R.string.memory_class_format, memoryClassMiB))
                Text(stringResource(R.string.memory_heap_format, maxHeapMiB))
            } else {
                Text(
                    text = stringResource(R.string.memory_pending),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
