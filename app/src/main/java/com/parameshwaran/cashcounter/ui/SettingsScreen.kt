package com.parameshwaran.cashcounter.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.parameshwaran.cashcounter.BuildConfig
import com.parameshwaran.cashcounter.model.Denomination
import com.parameshwaran.cashcounter.ui.theme.CC
import kotlinx.coroutines.launch

/** Version text shown in Settings and About, e.g. "Version 1.1.0 (build 2)". */
val appVersionText: String get() = "Version ${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})"

/** Round back button + title, shared by Settings and About. */
@Composable
fun ScreenTopBar(title: String, onBack: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(onClick = onBack, shape = CircleShape, color = Color.White, shadowElevation = 4.dp, modifier = Modifier.size(46.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = CC.Navy, modifier = Modifier.size(24.dp))
            }
        }
        Spacer(Modifier.width(14.dp))
        Text(title, fontSize = 26.sp, fontWeight = FontWeight.Black, color = CC.Navy)
    }
}

/** White rounded card with a coloured title strip. */
@Composable
fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White)
    ) {
        Text(
            title,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(CC.Blue, CC.PurpleLight)))
                .padding(horizontal = 18.dp, vertical = 10.dp),
        )
        content()
    }
}

@Composable
fun SettingsScreen(vm: CashCounterViewModel, onBack: () -> Unit, onOpenAbout: () -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var pickingFor by rememberSaveable { mutableStateOf<String?>(null) }
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var confirmRemove by rememberSaveable { mutableStateOf<Int?>(null) }

    // Android photo picker: no storage permission needed.
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        val key = pickingFor
        pickingFor = null
        if (uri != null && key != null) {
            vm.setNoteImage(key, uri) { ok ->
                scope.launch { snackbar.showSnackbar(if (ok) "Photo updated" else "Couldn't use that image. Try another one.") }
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
        Backdrop()
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbar) },
            topBar = { ScreenTopBar("Settings", onBack) },
        ) { padding ->
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                SettingsCard("Notes") {
                    Button(
                        onClick = { showAddDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CC.Purple),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 14.dp)
                            .height(48.dp),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Add extra note", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        "Tap \"Photo\" to use your own picture from the gallery for a note.",
                        fontSize = 14.sp, color = CC.Muted,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 2.dp),
                    )
                    state.notes.forEach { d ->
                        NoteSettingsRow(
                            d = d,
                            photoPath = state.noteImages[d.key],
                            photoVersion = state.imageVersion,
                            onPickPhoto = {
                                pickingFor = d.key
                                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            onResetPhoto = {
                                vm.resetNoteImage(d.key)
                                scope.launch { snackbar.showSnackbar("₹${d.value} note photo reset") }
                            },
                            onRemove = { confirmRemove = d.value },
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                }

                SettingsCard("App") {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(0.dp))
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(onClick = onOpenAbout, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Info, contentDescription = null, tint = CC.Purple)
                            Spacer(Modifier.width(10.dp))
                            Text("About Cash Counter", fontSize = 17.sp, color = CC.Navy, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = CC.Muted)
                        }
                    }
                    Text(
                        appVersionText,
                        fontSize = 14.sp, color = CC.Muted,
                        modifier = Modifier.padding(start = 18.dp, bottom = 14.dp),
                    )
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }

    if (showAddDialog) {
        AddNoteDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { value ->
                when (vm.addNote(value)) {
                    CashCounterViewModel.AddNoteResult.ADDED -> {
                        showAddDialog = false
                        scope.launch { snackbar.showSnackbar("₹$value note added") }
                        null
                    }
                    CashCounterViewModel.AddNoteResult.EXISTS -> "₹$value is already in the list"
                    CashCounterViewModel.AddNoteResult.INVALID -> "Enter an amount from ₹1 to ₹1,00,000"
                }
            },
        )
    }

    confirmRemove?.let { value ->
        AlertDialog(
            onDismissRequest = { confirmRemove = null },
            title = { Text("Remove ₹$value note?") },
            text = { Text("It will no longer appear on the counter. Saved history is not changed.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.removeNote(value)
                    confirmRemove = null
                }) { Text("Remove", color = Color(0xFFDC2626), fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { confirmRemove = null }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun NoteSettingsRow(
    d: Denomination,
    photoPath: String?,
    photoVersion: Int,
    onPickPhoto: () -> Unit,
    onResetPhoto: () -> Unit,
    onRemove: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NoteChip(d, Modifier.size(width = 100.dp, height = 44.dp), photoPath, photoVersion)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                if (photoPath != null) "Your photo" else if (d.custom) "Extra note" else "Default photo",
                fontSize = 13.sp, color = CC.Muted, maxLines = 1,
            )
            if (photoPath != null) {
                Text(
                    "Reset photo",
                    fontSize = 14.sp, color = CC.Purple, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onResetPhoto)
                        .padding(vertical = 4.dp),
                )
            }
        }
        OutlinedButton(
            onClick = onPickPhoto,
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 14.dp),
            modifier = Modifier.height(40.dp),
        ) {
            Text("Photo", color = CC.Purple, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        if (d.custom) {
            IconButton(onClick = onRemove) {
                Icon(Icons.Filled.Delete, contentDescription = "Remove ₹${d.value} note", tint = Color(0xFFDC2626))
            }
        } else {
            Spacer(Modifier.width(8.dp))
        }
    }
    Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(1.dp).background(CC.Divider))
}

/** [onAdd] returns an error message to show, or null when the note was added. */
@Composable
private fun AddNoteDialog(onDismiss: () -> Unit, onAdd: (Int) -> String?) {
    var text by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val focus = remember { FocusRequester() }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add extra note") },
        text = {
            Column {
                Text("Enter the note value, for example 2000.", color = CC.Muted)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { new ->
                        text = new.filter(Char::isDigit).take(6)
                        error = null
                    },
                    prefix = { Text("₹") },
                    singleLine = true,
                    isError = error != null,
                    supportingText = { error?.let { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.focusRequester(focus),
                )
                LaunchedEffect(Unit) { focus.requestFocus() }
            }
        },
        confirmButton = {
            TextButton(onClick = { error = onAdd(text.toIntOrNull() ?: 0) }) {
                Text("Add", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
