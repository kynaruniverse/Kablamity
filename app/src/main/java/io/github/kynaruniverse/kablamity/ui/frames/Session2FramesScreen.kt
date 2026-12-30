package io.github.kynaruniverse.kablamity.ui.frames

import android.graphics.BitmapFactory
import android.util.Log
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import io.github.kynaruniverse.kablamity.R
import io.github.kynaruniverse.kablamity.config.Session1Assets
import io.github.kynaruniverse.kablamity.config.Session1Layout
import io.github.kynaruniverse.kablamity.config.Session2Config
import io.github.kynaruniverse.kablamity.config.Session2GrayscalePalette
import io.github.kynaruniverse.kablamity.config.TierPreviewPreset
import io.github.kynaruniverse.kablamity.debugtools.DebugToolsOverlay
import io.github.kynaruniverse.kablamity.ui.setup.AssetLicensesDialog
import io.github.kynaruniverse.kablamity.ui.setup.SetupViewModel
import io.github.kynaruniverse.kablamity.ui.theme.AntonFontFamily
import io.github.kynaruniverse.kablamity.ui.theme.InterFontFamily
import io.github.kynaruniverse.kablamity.ui.theme.LimelightFontFamily
import io.github.kynaruniverse.kablamity.ui.theme.OswaldFontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val FRAME_LOG_TAG = "KablamityFrames"

private sealed interface FrameAssetsState {
    data object Loading : FrameAssetsState
    data class Ready(val starterArt: ImageBitmap, val characterCutout: ImageBitmap) : FrameAssetsState
    data object Failed : FrameAssetsState
}

@Composable
internal fun Session2FramesScreen(viewModel: SetupViewModel) {
    val state by viewModel.uiState
    var showLicenseDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current.applicationContext
    val assetsState = produceState<FrameAssetsState>(
        initialValue = FrameAssetsState.Loading,
        key1 = context,
    ) {
        value = withContext(Dispatchers.IO) {
            try {
                val starter = decodeBundledImage(context.assets.open(Session1Assets.STARTER_ART).use { it })
                val cutout = decodeBundledImage(context.assets.open(Session1Assets.CHARACTER_CUTOUT).use { it })
                FrameAssetsState.Ready(starter, cutout)
            } catch (exception: Exception) {
                Log.w(FRAME_LOG_TAG, "Could not decode Session 2 preview assets.", exception)
                FrameAssetsState.Failed
            }
        }
    }.value
    val grayscaleFilter = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Session2Config.screenPadding)
                .padding(top = Session2Config.screenPadding, bottom = Session2Config.scrollBottomPadding),
            verticalArrangement = Arrangement.spacedBy(Session2Config.sectionSpacing),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(Session2Config.headerItemSpacing)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = LimelightFontFamily,
                        fontSize = Session2Config.topBarTitleTextSize,
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = stringResource(R.string.session2_screen_title),
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    text = stringResource(R.string.session2_intro),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = CutCornerShape(Session1Layout.cardCornerCut),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Column(
                    modifier = Modifier.padding(Session1Layout.cardPadding),
                    verticalArrangement = Arrangement.spacedBy(Session2Config.gridGap),
                ) {
                    Text(
                        text = stringResource(R.string.session2_grid_heading),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Session2Config.tiers.chunked(2).forEach { rowPresets ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Session2Config.gridGap),
                            verticalAlignment = Alignment.Top,
                        ) {
                            rowPresets.forEach { preset ->
                                FramePreviewCell(
                                    preset = preset,
                                    assetsState = assetsState,
                                    grayscaleFilter = grayscaleFilter,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (rowPresets.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            Text(
                text = stringResource(R.string.session2_visual_review_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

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
                    val memoryClassMiB = state.memoryClassMiB
                    val maxHeapMiB = state.maxHeapMiB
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

            TextButton(
                onClick = { showLicenseDialog = true },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.read_font_licenses))
            }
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
private fun FramePreviewCell(
    preset: TierPreviewPreset,
    assetsState: FrameAssetsState,
    grayscaleFilter: ColorFilter,
    modifier: Modifier = Modifier,
) {
    val tierName = stringResource(preset.labelRes)
    val description = stringResource(
        R.string.session2_card_accessibility,
        tierName,
        preset.cornerSteps,
        preset.pipSides,
    )
    val longTitle = stringResource(R.string.session2_long_oswald_title)
    var titleSizePt by remember(preset.id) { mutableFloatStateOf(Session2Config.TITLE_START_PT) }
    var titleFits by remember(preset.id) { mutableStateOf(false) }
    val density = LocalDensity.current

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Session2Config.cardGap),
    ) {
        Text(
            text = tierName,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(Session2Config.CARD_WIDTH_MM / Session2Config.CARD_HEIGHT_MM)
                .clipToBounds()
                .semantics { contentDescription = description },
        ) {
            val dpPerMm = maxWidth / Session2Config.CARD_WIDTH_MM
            fun millimetres(value: Float): Dp = dpPerMm * value
            fun pointSize(value: Float): TextUnit = with(density) {
                (millimetres(value * (25.4f / 72f))).toSp()
            }
            val layout = preset.layout
            val borderInset = preset.borderWidthMm

            Canvas(modifier = Modifier.fillMaxSize()) {
                drawFrameGeometry(preset)
            }

            when (val images = assetsState) {
                FrameAssetsState.Loading -> Box(
                    modifier = Modifier
                        .offset(x = millimetres(borderInset), y = millimetres(layout.artTopMm))
                        .size(
                            width = millimetres(Session2Config.CARD_WIDTH_MM - 2f * borderInset),
                            height = millimetres(layout.artBottomMm - layout.artTopMm),
                        )
                        .background(Session2GrayscalePalette.artBackdrop),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.preview_loading),
                        color = Session2GrayscalePalette.ink,
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = TextAlign.Center,
                    )
                }
                FrameAssetsState.Failed -> Box(
                    modifier = Modifier
                        .offset(x = millimetres(borderInset), y = millimetres(layout.artTopMm))
                        .size(
                            width = millimetres(Session2Config.CARD_WIDTH_MM - 2f * borderInset),
                            height = millimetres(layout.artBottomMm - layout.artTopMm),
                        )
                        .background(Session2GrayscalePalette.artBackdrop),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.preview_load_failed),
                        color = Session2GrayscalePalette.ink,
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = TextAlign.Center,
                    )
                }
                is FrameAssetsState.Ready -> {
                    if (preset.id == Session2Config.syndicate.id) {
                        Image(
                            bitmap = images.characterCutout,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            alignment = Alignment.TopCenter,
                            colorFilter = grayscaleFilter,
                            modifier = Modifier
                                .offset(
                                    x = millimetres(borderInset - preset.breakoutSideMm),
                                    y = millimetres(layout.artTopMm - preset.breakoutTopMm),
                                )
                                .size(
                                    width = millimetres(
                                        Session2Config.CARD_WIDTH_MM - 2f * borderInset + 2f * preset.breakoutSideMm,
                                    ),
                                    height = millimetres(
                                        layout.artBottomMm - layout.artTopMm + preset.breakoutTopMm,
                                    ),
                                ),
                        )
                    } else {
                        Image(
                            bitmap = images.starterArt,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            colorFilter = grayscaleFilter,
                            modifier = Modifier
                                .offset(x = millimetres(borderInset), y = millimetres(layout.artTopMm))
                                .size(
                                    width = millimetres(Session2Config.CARD_WIDTH_MM - 2f * borderInset),
                                    height = millimetres(layout.artBottomMm - layout.artTopMm),
                                ),
                        )
                    }
                }
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                drawInnerArtWindowOutline(preset)
            }

            PreviewZone(
                xMm = Session2Config.TITLE_ZONE_X_MM,
                yMm = layout.nameTopMm,
                widthMm = Session2Config.TITLE_ZONE_WIDTH_MM,
                heightMm = layout.nameHeightMm,
                dpPerMm = dpPerMm,
                background = Session2GrayscalePalette.panel,
            ) {
                if (preset.id == Session2Config.syndicate.id) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        OutlinedAntonLine(
                            text = stringResource(R.string.session2_syndicate_title_line_one),
                            fontFamily = AntonFontFamily,
                            fontSize = pointSize(Session2Config.TITLE_FLOOR_PT),
                            outlineWidth = millimetres(Session2Config.SYNDICATE_TITLE_OUTLINE_MM),
                            offset = millimetres(Session2Config.SYNDICATE_TITLE_OFFSET_MM),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedAntonLine(
                            text = stringResource(R.string.session2_syndicate_title_line_two),
                            fontFamily = AntonFontFamily,
                            fontSize = pointSize(Session2Config.TITLE_FLOOR_PT),
                            outlineWidth = millimetres(Session2Config.SYNDICATE_TITLE_OUTLINE_MM),
                            offset = millimetres(Session2Config.SYNDICATE_TITLE_OFFSET_MM),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                } else {
                    Text(
                        text = longTitle,
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.Center),
                        color = Session2GrayscalePalette.ink,
                        fontFamily = OswaldFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = pointSize(titleSizePt),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Clip,
                        textAlign = TextAlign.Center,
                        onTextLayout = { result ->
                            val nowFits = !result.didOverflowWidth
                            if (!nowFits && titleSizePt > Session2Config.TITLE_FLOOR_PT) {
                                titleSizePt = (titleSizePt - Session2Config.TITLE_STEP_PT)
                                    .coerceAtLeast(Session2Config.TITLE_FLOOR_PT)
                            } else {
                                titleFits = nowFits
                            }
                        },
                    )
                }
            }

            PreviewZone(
                xMm = Session2Config.BODY_ZONE_X_MM,
                yMm = layout.typeTopMm,
                widthMm = Session2Config.BODY_ZONE_WIDTH_MM,
                heightMm = layout.typeBottomMm - layout.typeTopMm,
                dpPerMm = dpPerMm,
                background = Session2GrayscalePalette.panel,
            ) {
                Text(
                    text = stringResource(R.string.session2_sample_type_line),
                    modifier = Modifier.fillMaxSize(),
                    color = Session2GrayscalePalette.ink,
                    fontFamily = InterFontFamily,
                    fontSize = pointSize(Session2Config.TYPE_LINE_SIZE_PT),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip,
                    textAlign = TextAlign.Center,
                )
            }

            PreviewZone(
                xMm = Session2Config.BODY_ZONE_X_MM,
                yMm = layout.rulesTopMm,
                widthMm = Session2Config.BODY_ZONE_WIDTH_MM,
                heightMm = layout.rulesBottomMm - layout.rulesTopMm,
                dpPerMm = dpPerMm,
                background = Session2GrayscalePalette.panel,
            ) {
                Text(
                    text = stringResource(R.string.session2_sample_rules),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            horizontal = millimetres(Session2Config.RULES_HORIZONTAL_PADDING_MM),
                            vertical = millimetres(Session2Config.RULES_VERTICAL_PADDING_MM),
                        ),
                    color = Session2GrayscalePalette.ink,
                    fontFamily = InterFontFamily,
                    fontSize = pointSize(Session2Config.RULES_TEXT_START_PT),
                    lineHeight = pointSize(
                        Session2Config.RULES_TEXT_START_PT * Session2Config.RULES_LINE_HEIGHT_MULTIPLIER,
                    ),
                    maxLines = 5,
                    overflow = TextOverflow.Clip,
                )
            }

            PreviewZone(
                xMm = Session2Config.TITLE_ZONE_X_MM,
                yMm = layout.footerTopMm,
                widthMm = Session2Config.FOOTER_ZONE_WIDTH_MM,
                heightMm = layout.footerBottomMm - layout.footerTopMm,
                dpPerMm = dpPerMm,
                background = Session2GrayscalePalette.panel,
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.session2_sample_stat_label),
                        color = Session2GrayscalePalette.ink,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = pointSize(Session2Config.STAT_LABEL_SIZE_PT),
                        maxLines = 1,
                    )
                    Spacer(Modifier.width(millimetres(1f)))
                    Text(
                        text = stringResource(R.string.session2_sample_stat_value),
                        color = Session2GrayscalePalette.ink,
                        fontFamily = AntonFontFamily,
                        fontSize = pointSize(Session2Config.STAT_NUMBER_SIZE_PT),
                        maxLines = 1,
                    )
                }
            }

        }
        Text(
            text = stringResource(
                R.string.session2_geometry_caption,
                preset.cornerSteps,
                preset.pipSides,
                preset.trimLines,
            ),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
        )
        Text(
            text = if (preset.id == Session2Config.syndicate.id) {
                stringResource(R.string.session2_anton_check)
            } else if (titleFits) {
                stringResource(
                    R.string.session2_title_fit,
                    String.format(java.util.Locale.US, "%.2f", titleSizePt),
                )
            } else if (titleSizePt <= Session2Config.TITLE_FLOOR_PT) {
                stringResource(R.string.session2_title_overflow)
            } else {
                stringResource(R.string.session2_title_pending)
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
        )
    }
}

@Composable
private fun PreviewZone(
    xMm: Float,
    yMm: Float,
    widthMm: Float,
    heightMm: Float,
    dpPerMm: Dp,
    background: Color,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = Modifier
            .offset(x = dpPerMm * xMm, y = dpPerMm * yMm)
            .size(width = dpPerMm * widthMm, height = dpPerMm * heightMm)
            .background(background),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

@Composable
private fun OutlinedAntonLine(
    text: String,
    fontFamily: FontFamily,
    fontSize: TextUnit,
    outlineWidth: Dp,
    offset: Dp,
    modifier: Modifier = Modifier,
) {
    val outlineOffsets: List<Pair<Dp, Dp>> = listOf(
        Pair(-outlineWidth, 0.dp),
        Pair(outlineWidth, 0.dp),
        Pair(0.dp, -outlineWidth),
        Pair(0.dp, outlineWidth),
        Pair(-outlineWidth, -outlineWidth),
        Pair(outlineWidth, -outlineWidth),
        Pair(-outlineWidth, outlineWidth),
        Pair(outlineWidth, outlineWidth),
    )
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        outlineOffsets.forEach { (x, y) ->
            Text(
                text = text,
                modifier = Modifier.offset(x = x, y = y),
                color = Session2GrayscalePalette.ink,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = fontSize,
                maxLines = 1,
                softWrap = false,
                textAlign = TextAlign.Center,
            )
        }
        Text(
            text = text,
            modifier = Modifier.offset(x = offset, y = offset),
            color = Color(0xFF777777),
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize,
            maxLines = 1,
            softWrap = false,
            textAlign = TextAlign.Center,
        )
        Text(
            text = text,
            color = Color.White,
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize,
            maxLines = 1,
            softWrap = false,
            textAlign = TextAlign.Center,
        )
    }
}

private fun decodeBundledImage(stream: java.io.InputStream): ImageBitmap {
    val options = BitmapFactory.Options().apply {
        inSampleSize = Session1Assets.IMAGE_DECODE_SAMPLE_SIZE
        inScaled = false
    }
    val bitmap = BitmapFactory.decodeStream(stream, null, options)
        ?: error("Bundled image could not be decoded.")
    return bitmap.asImageBitmap()
}

private fun DrawScope.drawFrameGeometry(preset: TierPreviewPreset) {
    val scaleX = size.width / Session2Config.CARD_WIDTH_MM
    val scaleY = size.height / Session2Config.CARD_HEIGHT_MM
    val outer = FramePathGenerator.buildPath(size, preset)
    drawPath(outer, color = Session2GrayscalePalette.band)
    drawPath(
        outer,
        color = Session2GrayscalePalette.ink,
        style = Stroke(width = preset.inkOutlineMm * scaleX),
    )

    repeat(preset.trimLines) { index ->
        val insetMm = preset.borderWidthMm - preset.trimGapMm - preset.trimLineWidthMm / 2f -
            index * (preset.trimGapMm + preset.trimLineWidthMm)
        drawPath(
            path = FramePathGenerator.buildPath(size, preset, insetMm = insetMm),
            color = Session2GrayscalePalette.trim,
            style = Stroke(width = preset.trimLineWidthMm * scaleX),
        )
    }

    val inner = FramePathGenerator.buildPath(size, preset, insetMm = preset.borderWidthMm)
    drawPath(inner, color = Session2GrayscalePalette.inner)
    drawPath(
        inner,
        color = Session2GrayscalePalette.ink,
        style = Stroke(width = preset.inkOutlineMm * scaleX),
    )

    if (preset.marqueeDotDiameterMm > 0f && preset.marqueeDotSpacingMm > 0f) {
        val firstX = preset.cornerSteps * preset.stepLengthMm + preset.cornerCutMm +
            Session2Config.MARQUEE_EDGE_INSET_MM
        val lastX = Session2Config.CARD_WIDTH_MM - firstX
        var x = firstX
        while (x <= lastX) {
            val radius = preset.marqueeDotDiameterMm * scaleX / 2f
            drawCircle(
                color = Session2GrayscalePalette.ink,
                radius = radius,
                center = Offset(x * scaleX, preset.borderWidthMm / 2f * scaleY),
            )
            drawCircle(
                color = Session2GrayscalePalette.ink,
                radius = radius,
                center = Offset(x * scaleX, (Session2Config.CARD_HEIGHT_MM - preset.borderWidthMm / 2f) * scaleY),
            )
            x += preset.marqueeDotSpacingMm
        }
    }

    drawPip(preset, scaleX, scaleY)
}

private fun DrawScope.drawInnerArtWindowOutline(preset: TierPreviewPreset) {
    val scaleX = size.width / Session2Config.CARD_WIDTH_MM
    val inner = FramePathGenerator.buildPath(size, preset, insetMm = preset.borderWidthMm)
    drawPath(
        path = inner,
        color = Session2GrayscalePalette.ink,
        style = Stroke(width = preset.inkOutlineMm * scaleX),
    )
}

private fun DrawScope.drawPip(preset: TierPreviewPreset, scaleX: Float, scaleY: Float) {
    val plateLeftMm = Session2Config.CARD_WIDTH_MM - Session2Config.PIP_PLATE_SIZE_MM -
        Session2Config.PIP_PLATE_EDGE_INSET_MM
    val plateTopMm = Session2Config.CARD_HEIGHT_MM - Session2Config.PIP_PLATE_SIZE_MM -
        Session2Config.PIP_PLATE_EDGE_INSET_MM
    val plateSize = Session2Config.PIP_PLATE_SIZE_MM
    drawRect(
        color = Session2GrayscalePalette.pipFill,
        topLeft = Offset(plateLeftMm * scaleX, plateTopMm * scaleY),
        size = Size(plateSize * scaleX, plateSize * scaleY),
    )
    drawRect(
        color = Session2GrayscalePalette.ink,
        topLeft = Offset(plateLeftMm * scaleX, plateTopMm * scaleY),
        size = Size(plateSize * scaleX, plateSize * scaleY),
        style = Stroke(width = Session2Config.PIP_STROKE_MM * scaleX),
    )

    val centerXmm = Session2Config.CARD_WIDTH_MM - Session2Config.PIP_CENTER_FROM_EDGE_MM
    val centerYmm = Session2Config.CARD_HEIGHT_MM - Session2Config.PIP_CENTER_FROM_EDGE_MM
    val center = Offset(centerXmm * scaleX, centerYmm * scaleY)
    val radius = preset.pipDiameterMm * scaleX / 2f
    val pipPath = Path().apply {
        repeat(preset.pipSides) { side ->
            val angle = -PI / 2.0 + side * 2.0 * PI / preset.pipSides
            val x = center.x + (radius * cos(angle)).toFloat()
            val y = center.y + (radius * sin(angle)).toFloat()
            if (side == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    drawPath(pipPath, color = Session2GrayscalePalette.band)
    drawPath(
        pipPath,
        color = Session2GrayscalePalette.ink,
        style = Stroke(width = Session2Config.PIP_STROKE_MM * scaleX),
    )
}
