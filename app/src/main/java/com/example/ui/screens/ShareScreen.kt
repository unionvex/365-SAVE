package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.ShareCardRenderer
import com.example.domain.ChallengeCalendar
import com.example.domain.SavingPlan
import com.example.ui.MainUiState
import com.example.ui.components.EditorialCard
import com.example.ui.components.LogoVariant
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.Save365LogoMark
import com.example.ui.components.SecondaryActionButton
import com.example.ui.components.SegmentedScaleProgressBar
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CreamSecondary
import com.example.ui.theme.DarkTeal
import com.example.ui.theme.DeepForest
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.FreshLime
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassEmeraldRim
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.InkSoftGrey
import com.example.ui.theme.InkWhite
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftAqua
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.WarmIvory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ShareScreen(
    uiState: MainUiState,
    onFeedback: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val stats = uiState.snapshot.stats
    val prefs = uiState.preferences

    var includeName by remember { mutableStateOf(prefs.displayName.isNotBlank()) }
    val isYearEndCard = stats.isChallengeCompleted
    val effectiveName = if (includeName) prefs.displayName else ""

    val savePngLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("image/png")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    try {
                        val bitmap = ShareCardRenderer.renderBitmap(effectiveName, stats, isYearEndCard)
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                        }
                        bitmap.recycle()
                        true
                    } catch (e: Exception) {
                        false
                    }
                }
                onFeedback(if (ok) "Progress card saved as PNG." else "Could not save image.")
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = DeepForest
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Text(
                            text = if (isYearEndCard) "YEAR-END EDITION" else "SHARE PROGRESS",
                            style = MaterialTheme.typography.labelSmall,
                            color = DarkTeal
                        )
                        Text(
                            text = "Share My Journey",
                            style = MaterialTheme.typography.headlineMedium,
                            color = DeepForest
                        )
                    }
                }
            }

            // Live Card Preview matching ShareCardRenderer v2.0 Swiss-editorial layout
            item {
                val cardBg = if (isYearEndCard) EmeraldDeep else GlassSurface
                val cardBorder = if (isYearEndCard) GlassEmeraldRim else GlassBorder
                val fgPrimary = InkWhite
                val fgSecondary = if (isYearEndCard) EmeraldAccent else InkSoftGrey
                val track = GlassSurfaceElevated

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Save365LogoMark(
                            size = 54.dp,
                            variant = LogoVariant.ON_DARK,
                            containerColor = EmeraldDeep
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "365 SAVE",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = fgPrimary
                        )
                        val planHeader = "${stats.plan.numberLabel} · ${stats.plan.shortTitle.uppercase()}"
                        Text(
                            text = if (isYearEndCard) "2027 CHALLENGE COMPLETED" else planHeader,
                            style = MaterialTheme.typography.labelSmall,
                            color = fgSecondary
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (effectiveName.isNotBlank()) effectiveName else "Small Savings. Big Milestones.",
                            style = MaterialTheme.typography.titleLarge,
                            color = fgPrimary,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(18.dp))
                        HorizontalDivider(thickness = 1.dp, color = cardBorder)
                        Spacer(modifier = Modifier.height(22.dp))

                        Text(
                            text = "TOTAL SAVED",
                            style = MaterialTheme.typography.labelSmall,
                            color = fgSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = ChallengeCalendar.formatInr(stats.totalSaved),
                            style = MaterialTheme.typography.displayLarge.copy(fontFeatureSettings = "tnum"),
                            color = fgPrimary
                        )
                        Text(
                            text = "of ₹66,795 target",
                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                            color = fgSecondary
                        )

                        Spacer(modifier = Modifier.height(22.dp))
                        SegmentedScaleProgressBar(
                            progress = stats.progressFraction,
                            reducedMotion = prefs.reducedMotion,
                            trackColor = track,
                            fillColor = FreshLime,
                            height = 10.dp,
                            tickColor = cardBg
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${ChallengeCalendar.formatPercent(stats.progressPercent)} complete",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = fgPrimary
                            )
                            Text(
                                text = "${stats.completedDays} / 365",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = fgSecondary
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                        HorizontalDivider(thickness = 1.dp, color = cardBorder)
                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "${stats.completedDays}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = fgPrimary
                                )
                                Text(
                                    text = if (stats.plan == SavingPlan.PICK_ANY_NUMBER) "NUMBERS" else "DAYS SAVED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = fgSecondary
                                )
                            }
                            VerticalDivider(thickness = 1.dp, color = cardBorder, modifier = Modifier.height(32.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "${stats.currentStreak}d",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = fgPrimary
                                )
                                Text(
                                    text = "STREAK",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = fgSecondary
                                )
                            }
                            VerticalDivider(thickness = 1.dp, color = cardBorder, modifier = Modifier.height(32.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = ChallengeCalendar.formatInr(stats.remainingTarget),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = fgPrimary,
                                    maxLines = 1
                                )
                                Text(
                                    text = "REMAINING",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = fgSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = if (isYearEndCard) "365 days of quiet discipline · 2027" else "365 SAVE — 2027 Edition",
                            style = MaterialTheme.typography.labelSmall,
                            color = fgSecondary
                        )
                    }
                }
            }

            if (prefs.displayName.isNotBlank()) {
                item {
                    EditorialCard(contentPadding = PaddingValues(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Include display name",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DeepForest
                                )
                                Text(
                                    text = "Show \"${prefs.displayName}\" on the shared card.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedGrey
                                )
                            }
                            Switch(
                                checked = includeName,
                                onCheckedChange = { includeName = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = ObsidianBg,
                                    checkedTrackColor = LimeAccent,
                                    uncheckedThumbColor = InkSoftGrey,
                                    uncheckedTrackColor = GlassSurfaceElevated
                                )
                            )
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PrimaryActionButton(
                        text = "Share Progress Card",
                        onClick = {
                            ShareCardRenderer.shareCard(context, effectiveName, stats, isYearEndCard)
                        },
                        leadingIcon = Icons.Outlined.Share,
                        reducedMotion = prefs.reducedMotion,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("share_card_button")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SecondaryActionButton(
                            text = "Save PNG",
                            onClick = { savePngLauncher.launch("365-save-2027-progress.png") },
                            leadingIcon = Icons.Outlined.Download,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("save_png_button")
                        )
                        SecondaryActionButton(
                            text = "Copy Text",
                            onClick = {
                                val text = ShareCardRenderer.buildSummaryText(effectiveName, stats, isYearEndCard)
                                clipboard.setText(AnnotatedString(text))
                                onFeedback("Progress summary copied.")
                            },
                            leadingIcon = Icons.Outlined.ContentCopy,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("copy_summary_button")
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Cards are generated entirely on your device and shared only when you choose an app.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGrey,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
