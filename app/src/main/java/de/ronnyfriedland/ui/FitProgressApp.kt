package de.ronnyfriedland.ui

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import de.ronnyfriedland.data.DataExporter
import de.ronnyfriedland.data.EntryRepository
import de.ronnyfriedland.data.MachineRepository
import de.ronnyfriedland.data.SharedPreferencesEntryRepository
import de.ronnyfriedland.data.SharedPreferencesMachineRepository
import de.ronnyfriedland.model.Entry
import de.ronnyfriedland.model.Machine
import de.ronnyfriedland.ui.dialogs.AboutDialog
import de.ronnyfriedland.ui.dialogs.EntryDialog
import de.ronnyfriedland.ui.dialogs.MachineDialog
import de.ronnyfriedland.ui.screens.DetailScreen
import de.ronnyfriedland.ui.screens.OverviewScreen
import de.ronnyfriedland.ui.screens.SplashScreen
import de.ronnyfriedland.ui.theme.Bg
import de.ronnyfriedland.ui.theme.FitProgressTheme
import de.ronnyfriedland.ui.theme.Muted
import de.ronnyfriedland.ui.theme.Surface
import de.ronnyfriedland.ui.theme.TextMain
import de.ronnyfriedland.ui.util.currentStorageDate
import de.ronnyfriedland.ui.util.localized

/** Root composable managing global machine state, dialogs, and navigation. */
@Composable
fun FitProgressApp(
    context: Context,
    machineRepository: MachineRepository = remember { SharedPreferencesMachineRepository(context) },
    entryRepository: EntryRepository = remember { SharedPreferencesEntryRepository(context) }
) {
    var showSplash by rememberSaveable { mutableStateOf(true) }
    var machines by remember { mutableStateOf(machineRepository.getMachines()) }
    var selectedId by remember { mutableStateOf<Long?>(null) }
    var entriesForSelected by remember { mutableStateOf<List<Entry>>(emptyList()) }
    var showMachineDialog by remember { mutableStateOf(false) }
    var showEntryDialog by remember { mutableStateOf(false) }
    var entryPendingEdit by remember { mutableStateOf<Entry?>(null) }
    var showChart by remember { mutableStateOf(false) }
    var machinePendingDelete by remember { mutableStateOf<Machine?>(null) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val exportSuccessText = localized(context, "export_success")
    val exportFailedText = localized(context, "export_failed")
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            val success = DataExporter.export(context, uri, machines) { machineId ->
                entryRepository.getEntries(machineId)
            }
            Toast.makeText(
                context,
                if (success) exportSuccessText else exportFailedText,
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Update entries whenever a machine is selected
    LaunchedEffect(selectedId) {
        entriesForSelected = selectedId?.let { entryRepository.getEntries(it) } ?: emptyList()
    }

    val selected = machines.firstOrNull { it.id == selectedId }

    FitProgressTheme {
        Surface(Modifier.fillMaxSize(), color = Bg) {
            Box(Modifier.fillMaxSize()) {
                if (selected == null) {
                    OverviewScreen(
                        machines = machines,
                        getLatestEntry = { machineId -> entryRepository.getLatestEntry(machineId) },
                        trainedToday = { machineId ->
                            val today = currentStorageDate()
                            entryRepository.getEntries(machineId).any { it.date == today }
                        },
                        onOpen = { selectedId = it },
                        onAdd = { showMachineDialog = true },
                        onLongPressMachine = { machinePendingDelete = it },
                        onExport = {
                            exportLauncher.launch("fitprogress_export.json")
                        },
                        onAbout = { showAboutDialog = true }
                    )
                } else {
                    DetailScreen(
                        machine = selected,
                        entries = entriesForSelected,
                        onBack = { selectedId = null; showChart = false },
                        onAdd = {
                            entryPendingEdit = null
                            showEntryDialog = true
                        },
                        onChart = { showChart = !showChart },
                        showChart = showChart,
                        onEditEntry = { entry ->
                            entryPendingEdit = entry
                            showEntryDialog = true
                        },
                        onDeleteEntry = { entry ->
                            entriesForSelected = entryRepository.deleteEntry(selected.id, entry)
                        },
                        onUpdateMachine = { name, image ->
                            machines = machineRepository.updateMachine(selected.id, name, image)
                        }
                    )
                }

                AnimatedVisibility(
                    visible = showSplash,
                    enter = EnterTransition.None,
                    exit = fadeOut(animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing)) +
                        scaleOut(targetScale = 1.05f, animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing))
                ) {
                    SplashScreen(onFinished = { showSplash = false })
                }
            }
        }
    }

    // Confirmation dialog for machine deletion
    machinePendingDelete?.let { machine ->
        AlertDialog(
            onDismissRequest = { machinePendingDelete = null },
            containerColor = Surface,
            title = { Text(localized(context, "delete_machine_title"), color = TextMain) },
            text = { Text(String.format(localized(context, "delete_machine_message"), machine.name), color = TextMain) },
            confirmButton = {
                TextButton(onClick = {
                    machines = machineRepository.deleteMachine(machine.id)
                    entryRepository.deleteEntriesForMachine(machine.id)
                    machinePendingDelete = null
                }) {
                    Text(localized(context, "yes"), color = Color(0xFFFF6B6B))
                }
            },
            dismissButton = {
                TextButton(onClick = { machinePendingDelete = null }) {
                    Text(localized(context, "no"), color = Muted)
                }
            }
        )
    }

    if (showAboutDialog) {
        AboutDialog(onDismiss = { showAboutDialog = false })
    }

    if (showMachineDialog) {
        MachineDialog(context = context, onDismiss = { showMachineDialog = false }) { name, image ->
            machines = machineRepository.addMachine(name, image)
            showMachineDialog = false
        }
    }

    if (showEntryDialog && selected != null) {
        val editing = entryPendingEdit
        EntryDialog(
            context = context,
            initialEntry = editing,
            onDismiss = {
                showEntryDialog = false
                entryPendingEdit = null
            }
        ) { weight, reps, rounds ->
            if (editing != null) {
                val updatedEntry = editing.copy(weight = weight, reps = reps, rounds = rounds)
                entriesForSelected = entryRepository.updateEntry(selected.id, editing, updatedEntry)
            } else {
                val date = currentStorageDate()
                entriesForSelected = entryRepository.addEntry(selected.id, Entry(date, weight, reps, rounds))
            }
            showEntryDialog = false
            entryPendingEdit = null
        }
    }
}
