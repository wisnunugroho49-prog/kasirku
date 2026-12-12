package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.domain.model.AppHeaderNotification
import com.example.domain.model.CoinPackage
import com.example.domain.model.NotificationSeverity
import com.example.domain.model.OfflineCoinFailureRecord
import com.example.domain.model.isPromoBannerEligible
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedContainer
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PrimaryBlueContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlateBackground
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateTextMuted
import com.example.ui.theme.SlateTextPrimary
import com.example.ui.theme.SlateTextSecondary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer
import com.example.ui.viewmodel.KasirViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

fun decodeImageDataUriToAndroidBitmap(raw: String): Bitmap? {
    val trimmed = raw.trim()
    if (!trimmed.startsWith("data:image", ignoreCase = true)) return null
    val commaIdx = trimmed.indexOf(',')
    if (commaIdx <= 0 || commaIdx >= trimmed.length - 1) return null
    return runCatching {
        val base64Payload = trimmed.substring(commaIdx + 1)
            .replace("\n", "")
            .replace("\r", "")
            .trim()
        val bytes = Base64.decode(base64Payload, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }.getOrNull()
}

fun decodeImageDataUriBitmap(raw: String): ImageBitmap? =
    decodeImageDataUriToAndroidBitmap(raw)?.asImageBitmap()

@Composable
fun HeaderNotificationPopupDialog(
    notification: AppHeaderNotification,
    onActionClick: (String) -> Unit,
    onOpenHistory: () -> Unit,
    onDismiss: () -> Unit
) {
    val (accent, container, icon) = when (notification.severity) {
        NotificationSeverity.ERROR -> Triple(DangerRed, DangerRedContainer, Icons.Default.ErrorOutline)
        NotificationSeverity.WARNING -> Triple(WarningAmber, WarningAmberContainer, Icons.Default.WarningAmber)
        NotificationSeverity.SUCCESS -> Triple(SuccessGreen, SuccessGreenContainer, Icons.Default.CheckCircle)
        NotificationSeverity.INFO -> Triple(PrimaryBlue, PrimaryBlueContainer, Icons.Default.Info)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Surface(
                color = container,
                shape = CircleShape,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(26.dp))
                }
            }
        },
        title = {
            Text(
                text = notification.title,
                fontWeight = FontWeight.Bold,
                color = SlateTextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = notification.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateTextPrimary
                )
                Text(
                    text = "Notifikasi ini juga tersimpan di Pusat Notifikasi header.",
                    style = MaterialTheme.typography.labelSmall,
                    color = SlateTextMuted
                )
            }
        },
        confirmButton = {
            if (notification.targetAction != "NONE") {
                Button(
                    onClick = {
                        onDismiss()
                        onActionClick(notification.targetAction)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    modifier = Modifier.testTag("header_notification_popup_action_button")
                ) {
                    Text(if (notification.targetAction == "PUSAT_COIN") "Buka Pusat Koin" else "Buka Setup")
                }
            } else {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    modifier = Modifier.testTag("header_notification_popup_ok_button")
                ) {
                    Text("Mengerti")
                }
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(
                    onClick = {
                        onDismiss()
                        onOpenHistory()
                    },
                    modifier = Modifier.testTag("header_notification_popup_history_button")
                ) {
                    Text("Lihat Riwayat")
                }
                if (notification.targetAction != "NONE") {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("header_notification_popup_dismiss_button")
                    ) {
                        Text("Tutup")
                    }
                }
            }
        }
    )
}

@Composable
fun HeaderNotificationBellButton(
    unreadCount: Int,
    hasError: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.testTag("header_notification_bell_button")
    ) {
        BadgedBox(
            badge = {
                if (unreadCount > 0) {
                    Badge(
                        containerColor = if (hasError) DangerRed else PrimaryBlue,
                        contentColor = PureWhite
                    ) {
                        Text(
                            text = if (unreadCount > 99) "99+" else unreadCount.toString(),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        ) {
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = "Pusat Notifikasi",
                tint = if (hasError) DangerRed else SlateTextPrimary
            )
        }
    }
}

@Composable
fun HeaderNotificationStrip(
    notification: AppHeaderNotification?,
    onActionClick: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = notification != null,
        enter = expandVertically(tween(220)) + fadeIn(tween(200)),
        exit = shrinkVertically(tween(180)) + fadeOut(tween(160)),
        modifier = modifier
    ) {
        if (notification != null) {
            val (bg, fg, icon) = when (notification.severity) {
                NotificationSeverity.ERROR -> Triple(DangerRedContainer, DangerRed, Icons.Default.ErrorOutline)
                NotificationSeverity.WARNING -> Triple(WarningAmberContainer, WarningAmber, Icons.Default.WarningAmber)
                NotificationSeverity.SUCCESS -> Triple(SuccessGreenContainer, SuccessGreen, Icons.Default.CheckCircle)
                NotificationSeverity.INFO -> Triple(PrimaryBlueContainer, PrimaryBlue, Icons.Default.Info)
            }
            Surface(
                color = bg,
                border = BorderStroke(1.dp, fg.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = notification.targetAction != "NONE") {
                        onActionClick(notification.targetAction)
                        onDismiss()
                    }
                    .testTag("header_active_notification_strip")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, top = 7.dp, bottom = 7.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = fg,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = notification.title,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = fg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = notification.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateTextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (notification.targetAction != "NONE") {
                        TextButton(
                            onClick = {
                                onActionClick(notification.targetAction)
                                onDismiss()
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (notification.targetAction == "PUSAT_COIN") "Pusat Coin" else "Setup",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = fg
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("header_strip_dismiss_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup Notifikasi",
                            tint = SlateTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HeaderNotificationCenterDialog(
    notifications: List<AppHeaderNotification>,
    offlineCoinFailures: List<OfflineCoinFailureRecord>,
    onDismissFailure: (String) -> Unit,
    onClearAllFailures: () -> Unit,
    onDismissNotification: (String) -> Unit,
    onClearAllNotifications: () -> Unit,
    onNavigateTarget: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val timeFmt = remember { SimpleDateFormat("HH:mm", Locale("id", "ID")) }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Notifications, contentDescription = null, tint = PrimaryBlue) },
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Pusat Notifikasi", fontWeight = FontWeight.Bold)
                if (notifications.isNotEmpty() || offlineCoinFailures.isNotEmpty()) {
                    TextButton(
                        onClick = {
                            onClearAllNotifications()
                            onClearAllFailures()
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Bersihkan", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        },
        text = {
            if (notifications.isEmpty() && offlineCoinFailures.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(32.dp))
                    Text(
                        text = "Belum ada notifikasi terbaru.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateTextSecondary
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (offlineCoinFailures.isNotEmpty()) {
                        item {
                            Surface(
                                color = DangerRedContainer,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Event Koin Offline Gagal (${offlineCoinFailures.size})",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = DangerRed
                                        )
                                        TextButton(
                                            onClick = {
                                                onDismiss()
                                                onNavigateTarget("PUSAT_COIN")
                                            },
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                        ) {
                                            Text("Pusat Coin", style = MaterialTheme.typography.labelSmall, color = DangerRed, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    offlineCoinFailures.forEach { failure ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${failure.actionType} • ${failure.refCode}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = SlateTextPrimary
                                                )
                                                Text(
                                                    text = failure.errorMessage,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = DangerRed
                                                )
                                            }
                                            IconButton(
                                                onClick = { onDismissFailure(failure.id) },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(Icons.Default.Close, contentDescription = "Tutup", tint = DangerRed, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    items(notifications, key = { it.id }) { item ->
                        val (accent, container) = when (item.severity) {
                            NotificationSeverity.ERROR -> DangerRed to DangerRedContainer.copy(alpha = 0.45f)
                            NotificationSeverity.WARNING -> WarningAmber to WarningAmberContainer.copy(alpha = 0.45f)
                            NotificationSeverity.SUCCESS -> SuccessGreen to SuccessGreenContainer.copy(alpha = 0.4f)
                            NotificationSeverity.INFO -> PrimaryBlue to PrimaryBlueContainer.copy(alpha = 0.4f)
                        }
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = if (item.isRead) SlateBackground else container),
                            border = BorderStroke(1.dp, if (item.isRead) SlateBorder else accent.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = item.targetAction != "NONE") {
                                    onDismiss()
                                    onNavigateTarget(item.targetAction)
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = accent
                                        )
                                        Text(
                                            text = timeFmt.format(Date(item.createdAtMs)),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SlateTextMuted
                                        )
                                    }
                                    Text(
                                        text = item.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SlateTextPrimary
                                    )
                                }
                                IconButton(
                                    onClick = { onDismissNotification(item.id) },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Hapus Notifikasi", tint = SlateTextMuted, modifier = Modifier.size(15.dp))
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Text("Tutup")
            }
        }
    )
}

@Composable
fun ClientPromoBanner(
    packages: List<CoinPackage>,
    viewModel: KasirViewModel,
    onPromoClicked: (CoinPackage) -> Unit,
    modifier: Modifier = Modifier
) {
    val promoPackages = remember(packages) {
        packages.filter { isPromoBannerEligible(it) }
    }
    val continuousPkg = remember(promoPackages) {
        promoPackages.firstOrNull { it.promoIntervalMinutes <= 0 }
    }
    val scheduledPkgs = remember(promoPackages) {
        promoPackages.filter { it.promoIntervalMinutes > 0 }
    }

    var activeScheduledPkg by remember { mutableStateOf<CoinPackage?>(null) }
    val coroutineScope = rememberCoroutineScope()

    // Check every 5s if any scheduled promo interval has elapsed; display for 30s then hide
    LaunchedEffect(scheduledPkgs) {
        if (scheduledPkgs.isEmpty()) {
            activeScheduledPkg = null
            return@LaunchedEffect
        }
        while (true) {
            if (activeScheduledPkg == null) {
                val now = System.currentTimeMillis()
                val due = scheduledPkgs.firstOrNull { pkg ->
                    val lastMs = viewModel.getPromoLastShownMs(pkg.id)
                    val intervalMs = pkg.promoIntervalMinutes.toLong() * 60_000L
                    lastMs <= 0L || (now - lastMs) >= intervalMs
                }
                if (due != null) {
                    viewModel.markPromoShownNow(due.id)
                    activeScheduledPkg = due
                    delay(30_000L)
                    activeScheduledPkg = null
                }
            }
            delay(5_000L)
        }
    }

    val displayedPkg = activeScheduledPkg ?: continuousPkg
    val isScheduledPopup = activeScheduledPkg != null

    AnimatedVisibility(
        visible = displayedPkg != null,
        enter = expandVertically(tween(260)) + fadeIn(tween(240)),
        exit = shrinkVertically(tween(200)) + fadeOut(tween(180)),
        modifier = modifier
    ) {
        if (displayedPkg != null) {
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val posterUrl = displayedPkg.promoPosterUrl.trim()
            val decodedPosterBitmap = remember(displayedPkg.id, posterUrl) {
                decodeImageDataUriBitmap(posterUrl)
            }
            val isDataUri = posterUrl.startsWith("data:image", ignoreCase = true)
            var imageFailed by remember(displayedPkg.id, posterUrl) {
                mutableStateOf(isDataUri && decodedPosterBitmap == null)
            }

            if (!imageFailed) {
                Surface(
                    color = PureWhite,
                    border = BorderStroke(1.dp, SlateBorder.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("client_promo_banner_${displayedPkg.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(74.dp)
                            .clipToBounds()
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null
                            ) {
                                onPromoClicked(displayedPkg)
                                if (isScheduledPopup) {
                                    activeScheduledPkg = null
                                }
                            }
                    ) {
                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            val containerWidthPx = with(LocalDensity.current) { maxWidth.toPx() }
                            val posterWidthDp = maxWidth.coerceAtLeast(280.dp) * 0.92f
                            val posterWidthPx = with(LocalDensity.current) { posterWidthDp.toPx() }
                            val transition = rememberInfiniteTransition(label = "promo_marquee")
                            val rawFraction by transition.animateFloat(
                                initialValue = 0f,
                                targetValue = 1f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(durationMillis = 22_000, easing = LinearEasing),
                                    repeatMode = RepeatMode.Restart
                                ),
                                label = "promo_marquee_offset"
                            )
                            var frozenOffset by remember(displayedPkg.id) { mutableStateOf(0f) }
                            val computedOffset = containerWidthPx - rawFraction * (containerWidthPx + posterWidthPx)
                            val effectiveOffset = if (isPressed) frozenOffset else {
                                frozenOffset = computedOffset
                                computedOffset
                            }
                            if (decodedPosterBitmap != null) {
                                Image(
                                    bitmap = decodedPosterBitmap,
                                    contentDescription = "Poster Promo ${displayedPkg.name}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .width(posterWidthDp)
                                        .height(74.dp)
                                        .offset { IntOffset(effectiveOffset.roundToInt(), 0) }
                                )
                            } else {
                                AsyncImage(
                                    model = posterUrl,
                                    contentDescription = "Poster Promo ${displayedPkg.name}",
                                    contentScale = ContentScale.Crop,
                                    onError = { imageFailed = true },
                                    modifier = Modifier
                                        .width(posterWidthDp)
                                        .height(74.dp)
                                        .offset { IntOffset(effectiveOffset.roundToInt(), 0) }
                                )
                            }
                        }

                        if (isScheduledPopup) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.55f),
                                shape = CircleShape,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        coroutineScope.launch {
                                            viewModel.markPromoShownNow(displayedPkg.id)
                                        }
                                        activeScheduledPkg = null
                                    }
                                    .testTag("client_promo_banner_close")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Tutup Promo",
                                        tint = PureWhite,
                                        modifier = Modifier.size(16.dp)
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
