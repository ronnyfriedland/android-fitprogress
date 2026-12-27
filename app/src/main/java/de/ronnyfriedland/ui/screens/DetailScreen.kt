package de.ronnyfriedland.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.ronnyfriedland.data.ImageStorage
import de.ronnyfriedland.model.Entry
import de.ronnyfriedland.model.Machine
import de.ronnyfriedland.ui.components.ChartCard
import de.ronnyfriedland.ui.components.Metric
import de.ronnyfriedland.ui.components.TrashIcon
import de.ronnyfriedland.ui.dialogs.MachineDialog
import de.ronnyfriedland.ui.theme.*
import de.ronnyfriedland.ui.theme.readableFieldColors
import de.ronnyfriedland.ui.util.fmt
import de.ronnyfriedland.ui.util.formatDate
import de.ronnyfriedland.ui.util.localized
import de.ronnyfriedland.ui.util.parseDate

/** Formats weight, reps, and rounds for display. */
@Composable
private fun formatEntryStats(context: android.content.Context, entry: Entry): String {
    val weightText = entry.weight?.let { "${fmt(it)} kg" } ?: "–"
    val repsText = "${entry.reps} ${localized(context, "reps_unit")} × ${entry.rounds} ${localized(context, "rounds_unit")}"
    return "$weightText  $repsText"
}

/** Detail screen for a machine showing latest entry, progress chart, and history list. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DetailScreen(
    machine: Machine,
    entries: List<Entry>,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onChart: () -> Unit,
    showChart: Boolean,
    onEditEntry: (Entry) -> Unit = {},
    onDeleteEntry: (Entry) -> Unit,
    onUpdateMachine: (String, String) -> Unit
) {
    val context = LocalContext.current
    var showImageFullscreen by remember { mutableStateOf(false) }
    var showEditMachineDialog by remember { mutableStateOf(false) }
    val imageBitmap = remember(machine.image) { ImageStorage.loadImageBitmap(machine.image) }

    // Android standard back gesture handling (edge swipe / predictive back)
    BackHandler(onBack = onBack)

    Scaffold(
        containerColor = Bg,
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd, containerColor = Accent, contentColor = Color.White) {
                Text("+", fontSize = 30.sp)
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(bottom = 90.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                // Header with horizontal drag to allow swiping back
                Column(
                    Modifier
                        .fillMaxWidth()
                        .pointerInput(Unit) {
                            var dragDistance = 0f
                            detectHorizontalDragGestures(
                                onHorizontalDrag = { _, amount ->
                                    dragDistance += amount
                                },
                                onDragEnd = {
                                    if (dragDistance > 70f) {
                                        onBack()
                                    }
                                    dragDistance = 0f
                                },
                                onDragCancel = { dragDistance = 0f }
                            )
                        }
                ) {
                    Spacer(Modifier.height(20.dp))
                    Text(
                        machine.name,
                        color = TextMain,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.combinedClickable(onClick = {}, onLongClick = { showEditMachineDialog = true })
                    )
                    if (imageBitmap != null) {
                        Image(
                            imageBitmap.asImageBitmap(),
                            contentDescription = machine.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 14.dp)
                                .height(180.dp)
                                .combinedClickable(
                                    onClick = { showImageFullscreen = true },
                                    onLongClick = { showEditMachineDialog = true }
                                )
                        )
                    }
                    val latestEntry = entries.firstOrNull()
                    Card(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .then(
                                if (latestEntry != null) {
                                    Modifier.combinedClickable(
                                        onClick = {},
                                        onLongClick = { onEditEntry(latestEntry) }
                                    )
                                } else {
                                    Modifier
                                }
                            ),
                        colors = CardDefaults.cardColors(containerColor = Surface),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(Modifier.padding(18.dp)) {
                            Text(localized(context, "last_entry"), color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            if (latestEntry != null) {
                                Text(formatDate(latestEntry.date), color = Muted, fontSize = 13.sp)
                                Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(30.dp)) {
                                    Metric(localized(context, "weight"), latestEntry.weight?.let { "${fmt(it)} kg" } ?: "–")
                                    Metric(localized(context, "repetitions"), "${latestEntry.reps} ${localized(context, "reps_unit")} × ${latestEntry.rounds} ${localized(context, "rounds_unit")}")
                                }
                            } else {
                                Text(localized(context, "no_training_data"), color = Muted, modifier = Modifier.padding(top = 8.dp))
                            }
                        }
                    }
                    Button(
                        onClick = onChart,
                        modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Surface2, contentColor = TextMain),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(localized(context, if (showChart) "hide_chart" else "show_chart"))
                    }
                    if (showChart && entries.isNotEmpty()) {
                        ChartCard(entries)
                    }
                }
            }

            item {
                Text(
                    localized(context, "history"),
                    color = Muted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.padding(top = 12.dp, bottom = 0.dp)
                )
            }

            if (entries.isEmpty()) {
                item {
                    Text(localized(context, "entries_here"), color = Muted)
                }
            } else {
                items(
                    items = entries.sortedWith(compareByDescending<Entry> { parseDate(it.date) }.thenByDescending { it.timestamp }),
                    key = { "${it.timestamp}_${it.date}_${it.weight}_${it.reps}_${it.rounds}" }
                ) { entry ->
                    var showDeleteButton by remember(entry) { mutableStateOf(false) }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        // Swipeable entry card: drag left to reveal delete button, long-press to edit
                        Card(
                            Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .combinedClickable(
                                    onClick = {},
                                    onLongClick = { onEditEntry(entry) }
                                )
                                .pointerInput(entry) {
                                    var dragDistance = 0f
                                    detectHorizontalDragGestures(
                                        onHorizontalDrag = { _, amount ->
                                            dragDistance += amount
                                            if (dragDistance < -35f) showDeleteButton = true
                                            if (dragDistance > 35f) showDeleteButton = false
                                        },
                                        onDragEnd = { dragDistance = 0f }
                                    )
                                },
                            colors = CardDefaults.cardColors(containerColor = Surface),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(formatDate(entry.date), color = TextMain, fontWeight = FontWeight.SemiBold)
                                    Text(entry.weight?.let { "${fmt(it)} kg" } ?: "–", color = Color(0xFF8BC6A0), fontSize = 13.sp)
                                }
                                Text("${entry.reps} ${localized(context, "reps_unit")} × ${entry.rounds} ${localized(context, "rounds_unit")}", color = TextMain, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (showDeleteButton) {
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                color = Color(0xFFB3261E),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .size(width = 64.dp, height = 66.dp)
                                    .clickable { onDeleteEntry(entry) }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    TrashIcon(Modifier.size(25.dp), Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Edit machine dialog: long-press on machine name or image
    if (showEditMachineDialog) {
        MachineDialog(
            context = context,
            initialName = machine.name,
            initialImage = machine.image,
            onDismiss = { showEditMachineDialog = false },
            onSave = { name, image ->
                onUpdateMachine(name, image)
                showEditMachineDialog = false
            }
        )
    }

    // Fullscreen image modal: tap anywhere to dismiss
    if (showImageFullscreen && imageBitmap != null) {
        Dialog(
            onDismissRequest = { showImageFullscreen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Bg)
                    .clickable { showImageFullscreen = false },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    imageBitmap.asImageBitmap(),
                    contentDescription = machine.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
