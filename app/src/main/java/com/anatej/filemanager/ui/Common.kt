package com.anatej.filemanager.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anatej.filemanager.ui.theme.LocalClayPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AnatejSurface(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalClayPalette.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background),
    ) {
        content()
    }
}

@Composable
fun Wordmark(modifier: Modifier = Modifier, compact: Boolean = false) {
    val palette = LocalClayPalette.current
    val badgeShape = MaterialTheme.shapes.small
    val gold = palette.accent
    val cutout = palette.onAccent
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        Box(
            modifier = Modifier
                .size(if (compact) 30.dp else 36.dp)
                .clip(badgeShape)
                .background(gold.copy(alpha = 0.12f))
                .border(1.dp, gold.copy(alpha = 0.38f), badgeShape),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(if (compact) 18.dp else 22.dp)) {
                val w = size.width
                val h = size.height
                // A folder silhouette with the Anatej prism cut into it.
                val folder = Path().apply {
                    moveTo(w * 0.06f, h * 0.22f)
                    lineTo(w * 0.38f, h * 0.22f)
                    lineTo(w * 0.46f, h * 0.34f)
                    lineTo(w * 0.94f, h * 0.34f)
                    lineTo(w * 0.94f, h * 0.82f)
                    lineTo(w * 0.06f, h * 0.82f)
                    close()
                }
                drawPath(folder, gold.copy(alpha = 0.92f))
                val left = Path().apply {
                    moveTo(w * 0.50f, h * 0.38f)
                    lineTo(w * 0.34f, h * 0.74f)
                    lineTo(w * 0.44f, h * 0.74f)
                    lineTo(w * 0.50f, h * 0.58f)
                    close()
                }
                drawPath(left, cutout)
                val right = Path().apply {
                    moveTo(w * 0.50f, h * 0.38f)
                    lineTo(w * 0.66f, h * 0.74f)
                    lineTo(w * 0.56f, h * 0.74f)
                    lineTo(w * 0.50f, h * 0.58f)
                    close()
                }
                drawPath(right, cutout)
                drawPath(
                    Path().apply {
                        moveTo(w * 0.44f, h * 0.61f)
                        lineTo(w * 0.56f, h * 0.61f)
                        lineTo(w * 0.53f, h * 0.68f)
                        lineTo(w * 0.47f, h * 0.68f)
                        close()
                    },
                    cutout,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = if (compact) "Anatej" else "Anatej Files",
            style = MaterialTheme.typography.titleMedium,
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = LocalClayPalette.current.textMuted,
        modifier = modifier,
    )
}

@Composable
fun AnatejCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    ClayCard(
        modifier = modifier,
        onClick = onClick,
        onLongClick = onLongClick,
        contentPadding = contentPadding,
        content = content,
    )
}

@Composable
fun AnatejTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    leadingIcon: ImageVector? = null,
    trailing: (@Composable () -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    singleLine: Boolean = true,
    minLines: Int = 1,
    enabled: Boolean = true,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    ClayTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = label,
        placeholder = placeholder,
        leadingIcon = leadingIcon,
        trailing = trailing,
        keyboardType = keyboardType,
        imeAction = imeAction,
        singleLine = singleLine,
        minLines = minLines,
        enabled = enabled,
        visualTransformation = visualTransformation,
        keyboardActions = keyboardActions,
    )
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    ClayPrimaryButton(text = text, onClick = onClick, modifier = modifier, enabled = enabled, icon = icon)
}

@Composable
fun GhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    ClayTonalButton(text = text, onClick = onClick, modifier = modifier, enabled = enabled, icon = icon)
}

@Composable
fun AnatejConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String = "Confirm",
    destructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    ClayDialog(
        onDismissRequest = onDismiss,
        title = title,
        message = message,
        confirmLabel = confirmLabel,
        onConfirm = onConfirm,
        dismissLabel = "Cancel",
        destructive = destructive,
    )
}

@Composable
fun AnatejInputDialog(
    title: String,
    label: String,
    initial: String = "",
    placeholder: String? = null,
    confirmLabel: String = "Save",
    allowEmpty: Boolean = false,
    password: Boolean = false,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var value by remember { mutableStateOf(initial) }
    ClayDialog(
        onDismissRequest = onDismiss,
        title = title,
        confirmLabel = confirmLabel,
        onConfirm = { onConfirm(value.trim()) },
        dismissLabel = "Cancel",
        confirmEnabled = allowEmpty || value.isNotBlank(),
        content = {
            AnatejTextField(
                value = value,
                onValueChange = { value = it },
                label = label,
                placeholder = placeholder,
                singleLine = true,
                imeAction = ImeAction.Done,
                visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
            )
        },
    )
}

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    val palette = LocalClayPalette.current
    Column(
        modifier = modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, contentDescription = null, tint = palette.accent, modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(16.dp))
        Text(title, color = palette.textPrimary, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            message,
            color = palette.textMuted,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        if (action != null) {
            Spacer(Modifier.height(16.dp))
            action()
        }
    }
}

@Composable
fun LoadingLine(label: String = "Loading…", modifier: Modifier = Modifier) {
    val palette = LocalClayPalette.current
    Row(
        modifier = modifier.fillMaxWidth().padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            color = palette.accentDeep,
            strokeWidth = 2.dp,
            trackColor = palette.surfaceSoft,
        )
        Text(label, color = palette.textMuted, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun ThinDivider(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(LocalClayPalette.current.outline.copy(alpha = 0.55f)),
    )
}

@Composable
fun StorageBar(
    fraction: Float,
    modifier: Modifier = Modifier,
    height: Int = 10,
    track: Color = LocalClayPalette.current.surfaceSoft,
) {
    ClayProgressBar(
        progress = fraction.coerceIn(0f, 1f),
        modifier = modifier,
        height = height.dp,
        trackColor = track,
    )
}

@Composable
fun ProgressDialog(
    title: String,
    progress: Float?,
    detail: String,
    current: Int = 0,
    total: Int = 0,
    bytesCopied: Long = 0L,
    bytesTotal: Long = 0L,
    fileBytesCopied: Long = 0L,
    fileBytesTotal: Long = 0L,
    bytesPerSecond: Long = 0L,
    etaSeconds: Long? = null,
    onCancel: (() -> Unit)? = null,
) {
    val palette = LocalClayPalette.current
    ClayDialogSurface(
        onDismissRequest = { onCancel?.invoke() },
        title = title,
        actions = if (onCancel != null) {
            {
                ClayActionRow(
                    dismissAction = {
                        ClayTextButton(text = "Cancel", onClick = onCancel)
                    },
                )
            }
        } else {
            null
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (bytesTotal > 0L) {
                Text(
                    "Overall · " + com.anatej.filemanager.core.formatBytes(bytesCopied) + " of " +
                        com.anatej.filemanager.core.formatBytes(bytesTotal) + " (" + ((bytesCopied * 100L) / bytesTotal) + "%)",
                    color = palette.textSecondary,
                    style = MaterialTheme.typography.labelMedium,
                )
                ClayProgressBar(
                    progress = (bytesCopied.toFloat() / bytesTotal).coerceIn(0f, 1f),
                    modifier = Modifier.fillMaxWidth(),
                    height = 8.dp,
                )
            } else if (progress != null) {
                ClayProgressBar(
                    progress = progress,
                    modifier = Modifier.fillMaxWidth(),
                    height = 8.dp,
                )
            } else {
                ClayProgressBar(
                    progress = null,
                    modifier = Modifier.fillMaxWidth(),
                    height = 8.dp,
                )
            }
            Text(
                detail,
                color = palette.textPrimary,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (fileBytesTotal > 0L) {
                Text(
                    "Current file · " + com.anatej.filemanager.core.formatBytes(fileBytesCopied) + " of " +
                        com.anatej.filemanager.core.formatBytes(fileBytesTotal) + " (" + ((fileBytesCopied * 100L) / fileBytesTotal) + "%)",
                    color = palette.textSecondary,
                    style = MaterialTheme.typography.labelMedium,
                )
                ClayProgressBar(
                    progress = (fileBytesCopied.toFloat() / fileBytesTotal).coerceIn(0f, 1f),
                    modifier = Modifier.fillMaxWidth(),
                    height = 8.dp,
                    color = palette.secondary,
                )
            }
            if (bytesPerSecond > 0L || etaSeconds != null) {
                val rate = if (bytesPerSecond > 0L) com.anatej.filemanager.core.formatBytes(bytesPerSecond) + "/s" else "Calculating…"
                val remaining = etaSeconds?.let(::formatEta) ?: "Calculating…"
                Text("$rate · $remaining remaining", color = palette.textMuted, style = MaterialTheme.typography.labelSmall)
            }
            if (total > 0) {
                Text("$current of $total items", color = palette.textMuted, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

private fun formatEta(seconds: Long): String {
    if (seconds < 60L) return seconds.toString() + "s"
    val minutes = seconds / 60L
    val remaining = seconds % 60L
    return if (minutes < 60L) minutes.toString() + "m " + remaining.toString() + "s"
    else (minutes / 60L).toString() + "h " + (minutes % 60L).toString() + "m"
}

fun formatDate(millis: Long): String {
    if (millis <= 0) return "—"
    return SimpleDateFormat("d MMM yyyy, HH:mm", Locale.getDefault()).format(Date(millis))
}

fun formatShortDate(millis: Long): String {
    if (millis <= 0) return ""
    return SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(millis))
}
