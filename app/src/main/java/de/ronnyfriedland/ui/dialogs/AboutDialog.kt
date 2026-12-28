package de.ronnyfriedland.ui.dialogs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.ronnyfriedland.BuildConfig
import de.ronnyfriedland.ui.theme.Accent
import de.ronnyfriedland.ui.theme.Muted
import de.ronnyfriedland.ui.theme.Surface
import de.ronnyfriedland.ui.theme.TextMain
import de.ronnyfriedland.ui.util.localized

/** About dialog showing app name, tagline, and version. */
@Composable
fun AboutDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Surface,
        title = {
            Text("FITPROGRESS", color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        },
        text = {
            Column {
                Text(localized(context, "splash_tagline"), color = TextMain, fontSize = 16.sp)
                Spacer(Modifier.height(12.dp))
                Text(
                    String.format(localized(context, "about_version"), BuildConfig.VERSION_NAME),
                    color = Muted,
                    fontSize = 13.sp
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(localized(context, "ok"), color = Accent)
            }
        }
    )
}
