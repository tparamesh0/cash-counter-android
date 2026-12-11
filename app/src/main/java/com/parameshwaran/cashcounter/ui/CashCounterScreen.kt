package com.parameshwaran.cashcounter.ui

import androidx.compose.material.icons.filled.Close

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.key
import com.parameshwaran.cashcounter.model.CashKind
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.parameshwaran.cashcounter.R
import com.parameshwaran.cashcounter.data.HistoryEntry
import com.parameshwaran.cashcounter.model.Denomination
import com.parameshwaran.cashcounter.model.Denominations
import com.parameshwaran.cashcounter.model.IndianFormat
import com.parameshwaran.cashcounter.ui.theme.CC
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashCounterScreen(
    onOpenSettings: () -> Unit,
    vm: CashCounterViewModel,
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showHistory by rememberSaveable { mutableStateOf(false) }
    var coinsOpen by rememberSaveable { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        Backdrop()
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbar) },
            bottomBar = {
                TotalBar(
                    state = state,
                    keyboardOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0,
                    onSave = {
                        val saved = vm.save()
                        scope.launch {
                            snackbar.showSnackbar(
                                if (saved) "Saved to history. Counter cleared." else "Enter some notes or coins first"
                            )
                        }
                    },
                    onClear = { vm.clear() },
                )
            },
        ) { padding ->
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
            ) {
                Header(onOpenSettings)
                Spacer(Modifier.height(10.dp))
                HistoryCard(count = state.history.size) {
                    vm.refreshHistory()
                    showHistory = true
                }
                Spacer(Modifier.height(12.dp))
                NotesSection(state, vm)
                Spacer(Modifier.height(12.dp))
                CoinsSection(state, vm, open = coinsOpen, onToggle = { coinsOpen = !coinsOpen })
                Spacer(Modifier.height(12.dp))
                MemoField(state.memo, vm::setMemo)
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showHistory) {
        ModalBottomSheet(onDismissRequest = { showHistory = false }, containerColor = Color.White) {
            HistorySheet(
                entries = state.history,
                onLoad = {
                    vm.load(it)
                    showHistory = false
                    scope.launch { snackbar.showSnackbar("Entry loaded") }
                },
                onDelete = vm::delete,
            )
        }
    }
}

/* ---------------------------------------------------------------- Backdrop */

@Composable
fun Backdrop() {
    Canvas(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(CC.BgTop, CC.BgBottom, Color(0xFFD7E6FA))))
    ) {
        drawCircle(Color(0xFF9FD0F5).copy(alpha = 0.55f), radius = size.width * 0.55f, center = Offset(size.width * 0.95f, size.height * 0.04f))
        drawCircle(Color(0xFFB7A6F5).copy(alpha = 0.35f), radius = size.width * 0.45f, center = Offset(size.width * 1.05f, size.height * 0.62f))
        drawCircle(Color(0xFFA7C8F3).copy(alpha = 0.35f), radius = size.width * 0.5f, center = Offset(-size.width * 0.1f, size.height * 0.95f))
    }
}

/* ------------------------------------------------------------------ Header */

@Composable
private fun Header(onOpenSettings: () -> Unit) {
  Column(Modifier.fillMaxWidth().padding(top = 8.dp)) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            onClick = onOpenSettings,
            shape = CircleShape,
            color = Color.White,
            shadowElevation = 4.dp,
            modifier = Modifier.size(46.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = CC.Navy, modifier = Modifier.size(26.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(color = CC.Navy)) { append("Cash ") }
                    withStyle(SpanStyle(color = CC.Purple)) { append("Counter") }
                },
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                lineHeight = 30.sp,
                maxLines = 1,
            )
            Text("Count your cash easily", color = CC.Navy, fontSize = 14.sp, fontStyle = FontStyle.Italic)
        }
        // The app's own icon artwork, shown as the header illustration.
        Image(
            painter = painterResource(R.drawable.app_logo),
            contentDescription = null,
            modifier = Modifier
                .size(76.dp)
                .shadow(6.dp, RoundedCornerShape(18.dp))
                .clip(RoundedCornerShape(18.dp)),
        )
    }
    // Developer credit: its own full-width line so it never gets cut off.
    Spacer(Modifier.height(8.dp))
    Text(
        "Developed by Parameshwaran",
        color = Color.White,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        softWrap = false,
        modifier = Modifier
            .align(Alignment.CenterHorizontally)
            .shadow(2.dp, RoundedCornerShape(50))
            .clip(RoundedCornerShape(50))
            .background(Brush.horizontalGradient(listOf(CC.Blue, CC.PurpleLight)))
            .padding(horizontal = 16.dp, vertical = 5.dp),
    )
  }
}

/* ----------------------------------------------------------------- History */

@Composable
private fun HistoryCard(count: Int, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(horizontal = 18.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            ClockIcon(Modifier.size(30.dp))
            Spacer(Modifier.width(14.dp))
            Text("History ($count)", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = CC.Navy, modifier = Modifier.weight(1f))
            Box(Modifier.width(1.5.dp).height(26.dp).background(CC.Divider))
            Spacer(Modifier.width(14.dp))
            Text("Last 24 hours", fontSize = 16.sp, color = CC.Navy, fontWeight = FontWeight.Medium)
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = CC.Muted)
        }
    }
}

@Composable
private fun ClockIcon(modifier: Modifier) {
    Canvas(modifier) {
        val r = size.minDimension / 2
        drawCircle(CC.GreenIcon, r)
        drawCircle(Color.White, r * 0.62f, style = Stroke(r * 0.16f))
        drawLine(Color.White, center, Offset(center.x, center.y - r * 0.4f), r * 0.14f)
        drawLine(Color.White, center, Offset(center.x + r * 0.3f, center.y + r * 0.1f), r * 0.14f)
    }
}

@Composable
private fun HistorySheet(entries: List<HistoryEntry>, onLoad: (HistoryEntry) -> Unit, onDelete: (HistoryEntry) -> Unit) {
    val timeFmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
    Column(Modifier.padding(horizontal = 20.dp).navigationBarsPadding()) {
        Text("History — last 24 hours", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = CC.Navy)
        Text("Entries are removed automatically after 24 hours.", fontSize = 13.sp, color = CC.Muted)
        Spacer(Modifier.height(12.dp))
        if (entries.isEmpty()) {
            Text(
                "No saved counts yet.\nTap Save at the bottom to keep a count here.",
                color = CC.Muted, fontSize = 16.sp, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
            )
        } else {
            LazyColumn(Modifier.heightIn(max = 520.dp)) {
                items(entries, key = { it.id }) { e ->
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(CC.FieldBg)
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(timeFmt.format(Date(e.timestamp)), color = CC.Muted, fontSize = 14.sp, modifier = Modifier.weight(1f))
                            Text(IndianFormat.rupees(e.total), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = CC.GreenDark)
                        }
                        Text(breakdown(e.counts), fontSize = 14.sp, color = CC.Navy, modifier = Modifier.padding(top = 4.dp))
                        if (e.memo.isNotBlank()) {
                            Text("Note: ${e.memo}", fontSize = 14.sp, fontStyle = FontStyle.Italic, color = CC.Purple, modifier = Modifier.padding(top = 4.dp))
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { onDelete(e) }) {
                                Icon(Icons.Filled.Delete, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Delete", color = Color(0xFFDC2626))
                            }
                            TextButton(onClick = { onLoad(e) }) { Text("Load", fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

/** "₹500 × 5 · ₹10 coin × 3", notes first, highest value first; includes extra notes. */
private fun breakdown(counts: Map<String, Int>): String =
    counts.entries
        .filter { it.value > 0 }
        .mapNotNull { (key, n) -> Denomination.parse(key)?.let { (kind, v) -> Triple(kind, v, n) } }
        .sortedWith(compareBy({ it.first != CashKind.NOTE }, { -it.second }))
        .joinToString("  ·  ") { (kind, v, n) -> if (kind == CashKind.NOTE) "₹$v × $n" else "₹$v coin × $n" }

/* ------------------------------------------------------------------- Notes */

@Composable
private fun SectionCard(
    title: String,
    tabBrush: Brush,
    icon: @Composable () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
    onHeaderClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .shadow(3.dp, RoundedCornerShape(26.dp))
            .clip(RoundedCornerShape(26.dp))
            .background(CC.CardTint)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .then(if (onHeaderClick != null) Modifier.clickable(onClick = onHeaderClick) else Modifier),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                Modifier
                    .clip(RoundedCornerShape(topStart = 26.dp, bottomEnd = 30.dp))
                    .background(tabBrush)
                    .padding(start = 20.dp, end = 34.dp, top = 9.dp, bottom = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                icon()
                Spacer(Modifier.width(12.dp))
                Text(title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.weight(1f))
            trailing?.invoke()
        }
        content()
    }
}

@Composable
private fun NotesSection(state: CounterState, vm: CashCounterViewModel) {
    SectionCard(
        title = "Notes",
        tabBrush = Brush.horizontalGradient(listOf(CC.Blue, CC.PurpleLight)),
        icon = { NoteGlyph() },
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = 26.dp, bottomEnd = 26.dp))
                .background(Color.White)
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            state.notes.forEachIndexed { i, d ->
                key(d.key) {
                    NoteRow(
                        d, state.count(d.key),
                        photoPath = state.noteImages[d.key],
                        photoVersion = state.imageVersion,
                        onChange = { vm.setCount(d.key, it) },
                    )
                }
                if (i < state.notes.lastIndex) Box(Modifier.fillMaxWidth().height(1.dp).background(CC.Divider))
            }
        }
    }
}

@Composable
private fun NoteGlyph() {
    Canvas(Modifier.size(width = 30.dp, height = 22.dp)) {
        drawRoundRect(Color.White, style = Stroke(5f), cornerRadius = CornerRadius(6f))
        drawCircle(Color.White, size.height * 0.2f, center, style = Stroke(4f))
        drawCircle(Color.White, 3f, Offset(size.width * 0.2f, center.y))
        drawCircle(Color.White, 3f, Offset(size.width * 0.8f, center.y))
    }
}

@Composable
private fun NoteRow(d: Denomination, count: Int, photoPath: String?, photoVersion: Int, onChange: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NoteChip(d, Modifier.size(width = 112.dp, height = 48.dp), photoPath, photoVersion)
        Text("×", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = CC.Navy, modifier = Modifier.padding(horizontal = 6.dp))
        CountField(count, onChange, label = "₹${d.value} notes", modifier = Modifier.width(104.dp))
        AmountText(d.value.toLong() * count, Modifier.weight(1f).padding(start = 4.dp))
    }
}

@Composable
private fun CountField(count: Int, onChange: (Int) -> Unit, label: String, modifier: Modifier) {
    var text by remember { mutableStateOf(if (count == 0) "" else count.toString()) }
    // Keep in sync when the count changes from outside (Clear / Load from history).
    LaunchedEffect(count) {
        if ((text.toIntOrNull() ?: 0) != count) text = if (count == 0) "" else count.toString()
    }
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    BasicTextField(
        value = text,
        onValueChange = { new ->
            val digits = new.filter(Char::isDigit).take(5)
            text = digits
            onChange(digits.toIntOrNull() ?: 0)
        },
        singleLine = true,
        interactionSource = interaction,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        textStyle = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, color = CC.Navy, textAlign = TextAlign.Center),
        cursorBrush = SolidColor(CC.Purple),
        modifier = modifier
            .height(48.dp)
            .semantics { contentDescription = label },
        decorationBox = { inner ->
            Box(
                Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (focused) Color.White else CC.FieldBg)
                    .border(if (focused) 2.5.dp else 1.5.dp, if (focused) CC.Purple else CC.FieldBorder, RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (text.isEmpty()) Text("0", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = CC.Muted.copy(alpha = 0.6f))
                // Leave room on the right for the clear button so digits never sit under it.
                Box(Modifier.padding(start = 6.dp, end = if (count > 0) 36.dp else 6.dp)) { inner() }
                if (count > 0) {
                    // Small red cross: clears this row in one tap.
                    Box(
                        Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 6.dp)
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFDC2626))
                            .clickable(onClickLabel = "Clear $label") {
                                text = ""
                                onChange(0)
                            }
                            .semantics { contentDescription = "Clear $label" },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }
        },
    )
}

@Composable
private fun AmountText(amount: Long, modifier: Modifier) {
    Box(modifier, contentAlignment = Alignment.CenterEnd) {
        if (amount > 0) {
            val label = IndianFormat.rupees(amount)
            Text(
                label,
                // Shrink long amounts (₹62,500 / ₹1,25,000) so they always fit the row.
                fontSize = when {
                    label.length <= 6 -> 19.sp
                    label.length <= 7 -> 17.sp
                    label.length <= 9 -> 15.sp
                    else -> 13.sp
                },
                fontWeight = FontWeight.ExtraBold,
                color = CC.Navy,
                maxLines = 1,
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(CC.GreenPill)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
            )
        } else {
            Text("₹0", fontSize = 19.sp, fontWeight = FontWeight.SemiBold, color = CC.Muted, modifier = Modifier.padding(end = 6.dp))
        }
    }
}

/* ------------------------------------------------------------------- Coins */

@Composable
private fun CoinsSection(state: CounterState, vm: CashCounterViewModel, open: Boolean, onToggle: () -> Unit) {
    val rotation by animateFloatAsState(if (open) 180f else 0f, label = "arrow")
    val coinTotal = Denominations.coins.sumOf { it.value.toLong() * state.count(it.key) }
    SectionCard(
        title = "Coins",
        tabBrush = Brush.horizontalGradient(listOf(CC.Blue, Color(0xFF1D4ED8))),
        icon = { CoinGlyph() },
        onHeaderClick = onToggle,
        trailing = {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(end = 12.dp)) {
                if (coinTotal > 0) Text(IndianFormat.rupees(coinTotal), fontWeight = FontWeight.Bold, color = CC.Navy, fontSize = 16.sp)
                Box(
                    Modifier
                        .padding(start = 8.dp)
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Filled.KeyboardArrowDown,
                        contentDescription = if (open) "Hide coins" else "Show coins",
                        tint = CC.Purple,
                        modifier = Modifier.size(30.dp).rotate(rotation),
                    )
                }
            }
        },
    ) {
        AnimatedVisibility(open, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = 26.dp, bottomEnd = 26.dp))
                    .background(Color.White)
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Denominations.coins.forEachIndexed { i, d ->
                    CoinRow(d, state.count(d.key), onInc = { vm.increment(d.key, 1) }, onDec = { vm.increment(d.key, -1) })
                    if (i < Denominations.coins.lastIndex) Box(Modifier.fillMaxWidth().height(1.dp).background(CC.Divider))
                }
            }
        }
    }
}

@Composable
private fun CoinGlyph() {
    Canvas(Modifier.size(26.dp)) {
        val r = size.minDimension * 0.32f
        drawCircle(Color.White, r, Offset(r + 2f, size.height - r - 2f), style = Stroke(4f))
        drawCircle(Color.White, r, Offset(size.width - r - 2f, r + 2f), style = Stroke(4f))
    }
}

@Composable
private fun CoinRow(d: Denomination, count: Int, onInc: () -> Unit, onDec: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(64.dp), contentAlignment = Alignment.Center) {
            CoinFace(d, Modifier.size(54.dp))
        }
        Text("×", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = CC.Navy, modifier = Modifier.padding(horizontal = 6.dp))
        StepButton(filled = false, onClick = onDec, enabled = count > 0, description = "Remove one ₹${d.value} coin")
        Text(
            count.toString(),
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = CC.Navy,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(50.dp),
        )
        StepButton(filled = true, onClick = onInc, enabled = true, description = "Add one ₹${d.value} coin")
        AmountText(d.value.toLong() * count, Modifier.weight(1f).padding(start = 4.dp))
    }
}

@Composable
private fun CoinFace(d: Denomination, modifier: Modifier) {
    Box(modifier.semantics { contentDescription = "${d.value} rupee coin" }, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val r = size.minDimension / 2
            drawCircle(d.darkColor, r)
            drawCircle(d.color, r * 0.88f)
            drawCircle(Color(0xFFEDEFF3), r * 0.68f)
            drawCircle(d.darkColor.copy(alpha = 0.5f), r * 0.68f, style = Stroke(2f))
        }
        Text("₹${d.value}", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = CC.Navy)
    }
}

@Composable
private fun StepButton(filled: Boolean, onClick: () -> Unit, enabled: Boolean, description: String) {
    val bg = if (filled) Brush.verticalGradient(listOf(CC.PurpleLight, CC.Purple)) else SolidColor(Color(0xFFF1F2F8))
    Box(
        Modifier
            .size(48.dp)
            .shadow(if (filled) 3.dp else 1.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .clickable(enabled = enabled, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        if (filled) {
            Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
        } else {
            Box(Modifier.size(width = 18.dp, height = 3.5.dp).clip(RoundedCornerShape(50)).background(CC.Violet.copy(alpha = if (enabled) 1f else 0.4f)))
        }
    }
}

/* -------------------------------------------------------------------- Memo */

@Composable
private fun MemoField(memo: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = memo,
        onValueChange = { onChange(it.take(300)) },
        label = { Text("Notes / details (optional)") },
        placeholder = { Text("e.g. Shop collection, given to Ravi…") },
        minLines = 2,
        maxLines = 4,
        shape = RoundedCornerShape(20.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedBorderColor = CC.Purple,
            unfocusedBorderColor = CC.FieldBorder,
        ),
        textStyle = TextStyle(fontSize = 17.sp, color = CC.Navy),
        modifier = Modifier.fillMaxWidth(),
    )
}

/* --------------------------------------------------------------- Total bar */

/**
 * Compact total bar. While the keyboard is open it sits just above the keyboard
 * and shrinks to a single "Total ₹x" line so the rows above stay visible.
 */
@Composable
private fun TotalBar(state: CounterState, keyboardOpen: Boolean, onSave: () -> Unit, onClear: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .shadow(8.dp, RoundedCornerShape(22.dp))
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.verticalGradient(listOf(CC.Green, CC.GreenDark)))
                .border(1.5.dp, Color(0xFF4ADE80), RoundedCornerShape(22.dp))
                .padding(horizontal = 16.dp, vertical = if (keyboardOpen) 6.dp else 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Total", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, lineHeight = 22.sp)
                    Text(
                        "${state.noteCount} notes, ${state.coinCount} coins",
                        fontSize = 13.sp, color = Color.White.copy(alpha = 0.9f), fontWeight = FontWeight.Medium,
                    )
                }
                Text(
                    IndianFormat.rupees(state.total),
                    fontSize = when {
                        state.total >= 10_000_000 -> 28.sp
                        state.total >= 100_000 -> 32.sp
                        else -> 36.sp
                    },
                    fontWeight = FontWeight.Black,
                    color = CC.Yellow,
                    maxLines = 1,
                )
            }
            if (!keyboardOpen) {
                Text(
                    IndianFormat.toWords(state.total),
                    fontSize = 13.sp, lineHeight = 16.sp, color = Color.White, fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    modifier = Modifier.padding(top = 2.dp),
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onClear,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.8f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        modifier = Modifier.height(42.dp),
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Clear", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onSave,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = CC.GreenDark),
                        modifier = Modifier.weight(1f).height(42.dp),
                    ) {
                        Text("Save", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}
