package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ZoomOutMap
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.GeneratedImageItem
import com.example.model.ImageAspectOption
import com.example.model.ImageGenUiState
import com.example.model.ImageQualityOption
import com.example.model.ImageStylePreset
import com.example.model.SampleShowcaseItem
import com.example.ui.components.AiDisclaimerFooter
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.GlassPanel
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.NeonShimmerCard
import com.example.ui.components.ReportAiContentDialog
import com.example.ui.theme.BrightCyan
import com.example.ui.theme.CardBorderSoft
import com.example.ui.theme.CardSoftLavender
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CosmicDeep
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.VividViolet
import com.example.util.MediaExportHelper
import kotlinx.coroutines.launch

private val bundledImageShowcases = listOf(
    SampleShowcaseItem(
        id = "cyber_mumbai",
        title = "नियॉन मुंबई 2090",
        prompt = "Flying futuristic neon sports car soaring over Gateway of India Mumbai at twilight, cyberpunk reflections on Arabian Sea",
        style = ImageStylePreset.CINEMATIC,
        aspect = ImageAspectOption.LANDSCAPE,
        drawableRes = R.drawable.ic_sample_cyber_mumbai
    ),
    SampleShowcaseItem(
        id = "chai_robot",
        title = "चाय वाला 3D रोबोट",
        prompt = "Cute friendly glossy white 3D cartoon robot making steaming masala kulhad chai at a cozy glowing Indian street stall",
        style = ImageStylePreset.CARTOON_3D,
        aspect = ImageAspectOption.SQUARE,
        drawableRes = R.drawable.ic_sample_chai_robot
    ),
    SampleShowcaseItem(
        id = "anime_sky",
        title = "एनीमे गोल्डन सनसेट",
        prompt = "Breathtaking anime sky with glowing pink and golden sunset clouds reflecting over a calm sparkling ocean cliff",
        style = ImageStylePreset.ANIME,
        aspect = ImageAspectOption.PORTRAIT,
        drawableRes = R.drawable.ic_sample_anime_sky
    ),
    SampleShowcaseItem(
        id = "cosmic_lion",
        title = "कॉस्मिक गोल्डन शेर",
        prompt = "Majestic golden lion with glowing starlight mane standing under a violet nebula night sky, ultra photorealistic 4K",
        style = ImageStylePreset.REALISTIC,
        aspect = ImageAspectOption.SQUARE,
        drawableRes = R.drawable.ic_sample_cosmic_lion
    )
)

@Composable
fun ImageStudioScreen(
    prompt: String,
    selectedAspect: ImageAspectOption,
    selectedQuality: ImageQualityOption,
    selectedStyle: ImageStylePreset,
    uiState: ImageGenUiState,
    gallery: List<GeneratedImageItem>,
    previewItem: GeneratedImageItem?,
    onUpdatePrompt: (String) -> Unit,
    onSelectAspect: (ImageAspectOption) -> Unit,
    onSelectQuality: (ImageQualityOption) -> Unit,
    onSelectStyle: (ImageStylePreset) -> Unit,
    onApplySample: (SampleShowcaseItem) -> Unit,
    onGenerateImage: () -> Unit,
    onSelectGalleryItem: (GeneratedImageItem) -> Unit,
    onOpenPreview: (GeneratedImageItem?) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    var showReportDialog by rememberSaveable { mutableStateOf(false) }

    if (showReportDialog) {
        ReportAiContentDialog(
            contentLabel = "AI इमेज",
            onDismiss = { showReportDialog = false },
            onSubmitted = {
                showReportDialog = false
                Toast.makeText(
                    context,
                    context.getString(R.string.report_ai_submitted_toast),
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }

    if (previewItem != null) {
        BackHandler { onOpenPreview(null) }
        FullscreenImagePreviewDialog(
            item = previewItem,
            onDismiss = { onOpenPreview(null) },
            onSave = {
                scope.launch {
                    val res = MediaExportHelper.saveBitmapToGallery(context, previewItem.bitmap)
                    val msg = if (res.isSuccess) {
                        context.getString(R.string.image_saved_toast)
                    } else {
                        res.exceptionOrNull()?.localizedMessage ?: "सेव करने में त्रुटि।"
                    }
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onShare = {
                scope.launch {
                    MediaExportHelper.shareBitmap(context, previewItem.bitmap, previewItem.prompt)
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Prompt & Controls Card
        GlassPanel(borderColor = RoyalPurple.copy(alpha = 0.35f)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedTextField(
                    value = prompt,
                    onValueChange = onUpdatePrompt,
                    label = { Text("4K इमेज प्रॉम्प्ट (Prompt)", color = RoyalPurple) },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.image_input_hint),
                            color = InkSecondary
                        )
                    },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalPurple,
                        unfocusedBorderColor = CardBorderSoft,
                        focusedContainerColor = CardSoftLavender,
                        unfocusedContainerColor = CardSoftLavender,
                        focusedTextColor = InkPrimary,
                        unfocusedTextColor = InkPrimary,
                        cursorColor = RoyalPurple
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("image_prompt_input")
                )

                // Style Presets (3D Cartoon, Realistic, Anime, Cinematic)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "स्टाइल चुनें (Style Preset)",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkSecondary
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ImageStylePreset.entries.forEach { style ->
                            FilterPill(
                                text = style.label,
                                selected = style == selectedStyle,
                                accentColor = RoyalPurple,
                                onClick = { onSelectStyle(style) },
                                tag = "style_chip_${style.name.lowercase()}"
                            )
                        }
                    }
                }

                // Aspect Ratio & Quality
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1.3f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "आकार (Ratio)",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkSecondary
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ImageAspectOption.entries.forEach { aspect ->
                                FilterPill(
                                    text = aspect.label,
                                    selected = aspect == selectedAspect,
                                    accentColor = BrightCyan,
                                    onClick = { onSelectAspect(aspect) },
                                    tag = "aspect_chip_${aspect.name.lowercase()}"
                                )
                            }
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "क्वालिटी",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkSecondary
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ImageQualityOption.entries.forEach { quality ->
                                FilterPill(
                                    text = quality.label,
                                    selected = quality == selectedQuality,
                                    accentColor = VividViolet,
                                    onClick = { onSelectQuality(quality) },
                                    tag = "quality_chip_${quality.name.lowercase()}"
                                )
                            }
                        }
                    }
                }

                if (uiState is ImageGenUiState.Error) {
                    ErrorBannerCard(
                        message = uiState.message,
                        onRetry = onGenerateImage,
                        onOpenSettings = onOpenSettings
                    )
                }

                NeonGradientButton(
                    text = stringResource(R.string.image_generate_cta),
                    onClick = onGenerateImage,
                    enabled = uiState !is ImageGenUiState.Loading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("generate_image_button"),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
            }
        }

        // Loading or Generated Result Canvas
        when (uiState) {
            is ImageGenUiState.Loading -> {
                NeonShimmerCard(
                    title = "${stringResource(R.string.image_loading_title)} (${uiState.elapsedSeconds}s)",
                    subtitle = stringResource(R.string.image_loading_subtitle),
                    modifier = Modifier.height(250.dp)
                )
            }

            is ImageGenUiState.Success -> {
                val item = uiState.item
                GlassPanel(borderColor = RoyalPurple.copy(alpha = 0.45f)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onOpenPreview(item) }
                                .testTag("generated_image_result")
                        ) {
                            Image(
                                bitmap = item.bitmap.asImageBitmap(),
                                contentDescription = item.prompt,
                                contentScale = ContentScale.FillWidth,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(item.aspect.ratioFloat)
                            )
                            Surface(
                                shape = CircleShape,
                                color = CosmicDeep.copy(alpha = 0.78f),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ZoomOutMap,
                                    contentDescription = "Fullscreen Preview",
                                    tint = Color.White,
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .size(18.dp)
                                )
                            }
                        }

                        Text(
                            text = item.prompt,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        val res = MediaExportHelper.saveBitmapToGallery(context, item.bitmap)
                                        val msg = if (res.isSuccess) {
                                            context.getString(R.string.image_saved_toast)
                                        } else {
                                            res.exceptionOrNull()?.localizedMessage ?: "सेव करने में त्रुटि।"
                                        }
                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    }
                                },
                                border = BorderStroke(1.2.dp, RoyalPurple),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("save_image_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Download,
                                    contentDescription = null,
                                    tint = RoyalPurple,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.image_save),
                                    color = RoyalPurple,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        MediaExportHelper.shareBitmap(context, item.bitmap, item.prompt)
                                    }
                                },
                                border = BorderStroke(1.2.dp, BrightCyan),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("share_image_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Share,
                                    contentDescription = null,
                                    tint = BrightCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.image_share),
                                    color = BrightCyan,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }

                            IconButton(
                                onClick = { showReportDialog = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("report_image_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Flag,
                                    contentDescription = stringResource(R.string.report_ai_action),
                                    tint = InkSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        AiDisclaimerFooter()
                    }
                }
            }

            is ImageGenUiState.Idle, is ImageGenUiState.Error -> {
                // Sample Showcase Gallery below ensures canvas never feels empty!
            }
        }

        // Session Generated Creations Strip
        if (gallery.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.image_recent_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    gallery.forEach { item ->
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.5.dp, RoyalPurple.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                                .clickable { onSelectGalleryItem(item) }
                                .testTag("gallery_thumb_${item.id}")
                        ) {
                            Image(
                                bitmap = item.bitmap.asImageBitmap(),
                                contentDescription = item.prompt,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }

        // Rich Sample Showcase Inspiration Gallery (2x2 visual cards so the tab always looks alive!)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = stringResource(R.string.image_showcase_title),
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
                fontWeight = FontWeight.Bold
            )

            bundledImageShowcases.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { sample ->
                        SampleShowcaseCard(
                            sample = sample,
                            onClick = { onApplySample(sample) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sample_showcase_${sample.id}")
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun SampleShowcaseCard(
    sample: SampleShowcaseItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassPanel(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(116.dp)
            ) {
                Image(
                    painter = painterResource(id = sample.drawableRes),
                    contentDescription = sample.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, CosmicDeep.copy(alpha = 0.78f))
                            )
                        )
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = RoyalPurple.copy(alpha = 0.9f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        text = sample.style.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = sample.title,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun FilterPill(
    text: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (selected) accentColor else CardWhite,
        border = BorderStroke(1.dp, if (selected) accentColor else CardBorderSoft),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) Color.White else InkPrimary,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun FullscreenImagePreviewDialog(
    item: GeneratedImageItem,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    onShare: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CosmicDeep.copy(alpha = 0.96f))
                .padding(16.dp)
        ) {
            Image(
                bitmap = item.bitmap.asImageBitmap(),
                contentDescription = item.prompt,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.Center)
            )

            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onSave,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(RoyalPurple)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Download,
                        contentDescription = stringResource(R.string.image_save),
                        tint = Color.White
                    )
                }
                IconButton(
                    onClick = onShare,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(BrightCyan)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = stringResource(R.string.image_share),
                        tint = Color.White
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f))
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.close),
                        tint = Color.White
                    )
                }
            }
        }
    }
}
