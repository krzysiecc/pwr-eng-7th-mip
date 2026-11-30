package pl.dn.morsik.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.draw.blur
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Accessibility
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun MainScreen(
    state: MainUiState,
    onMessageChange: (String) -> Unit,
    onDictate: () -> Unit,
    onStart: () -> Unit,
    onOpen: (Screen) -> Unit,
    onMenuOpenChange: (Boolean) -> Unit,
    onChannelsChange: (ChannelsUi) -> Unit,
    onUnitMsChange: (Int) -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val menuOpen = state.menuOpen
    val focusManager = LocalFocusManager.current

    BackHandler(enabled = menuOpen) { onMenuOpenChange(false) }

    Box(modifier = modifier.fillMaxSize().safeDrawingPadding().semantics { paneTitle = Strings.AppName }) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                // Bez animacji, bo animowane rozmycie zacinało menu.
                .then(if (menuOpen) Modifier.blur(10.dp) else Modifier)
                // Czytnik ekranu nie wchodzi pod otwarte menu.
                .then(if (menuOpen) Modifier.clearAndSetSemantics {} else Modifier),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Header(onMenu = {
                    // Chowa klawiaturę, żeby nie zasłaniała menu.
                    focusManager.clearFocus()
                    onMenuOpenChange(true)
                })
                MessageField(
                    message = state.message,
                    onMessageChange = onMessageChange,
                    onDictate = onDictate,
                    onStart = onStart,
                    readOnly = state.isTransmitting,
                )
                CodePreview(letters = state.letters, activeLetter = state.transmission?.activeLetter)
                StatusLine(state = state)
                SignalIndicator(signal = state.activeSignal, signalOn = state.transmission?.signalOn == true)
                ChannelToggles(channels = state.channels, onChange = onChannelsChange)
                SpeedControl(unitMs = state.unitMs, onUnitMsChange = onUnitMsChange)
            }
            Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StartButton(enabled = state.canStart, onClick = onStart, modifier = Modifier.weight(1f))
                StopButton(enabled = state.isTransmitting, onClick = onStop, modifier = Modifier.weight(1f))
            }
        }
        MenuOverlay(
            open = menuOpen,
            onClose = { onMenuOpenChange(false) },
            onOpen = onOpen,
        )
    }
}

@Composable
private fun Header(onMenu: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = Strings.AppName.uppercase(),
            modifier = Modifier.weight(1f).semantics { heading() },
            style = MaterialTheme.typography.headlineMedium,
            letterSpacing = 3.sp,
        )
        FilledIconButton(
            onClick = onMenu,
            modifier = Modifier.size(48.dp),
            shape = MaterialTheme.shapes.medium,
            colors = IconButtonDefaults.filledIconButtonColors(containerColor = MorsikGrey, contentColor = MorsikInk),
        ) {
            Icon(Icons.Filled.Menu, contentDescription = Strings.Menu)
        }
    }
}

@Composable
private fun MenuOverlay(open: Boolean, onClose: () -> Unit, onOpen: (Screen) -> Unit) {
    AnimatedVisibility(visible = open, enter = fadeIn(), exit = fadeOut()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White.copy(alpha = 0.55f))
                .pointerInput(Unit) { detectTapGestures { onClose() } }
                .clearAndSetSemantics {},
        )
    }
    AnimatedVisibility(
        visible = open,
        // Bez zanikania, bo wymuszało rysowanie karty w osobnej warstwie.
        enter = slideInHorizontally(initialOffsetX = { it }),
        exit = slideOutHorizontally(targetOffsetX = { it }),
    ) {
        val shape = MaterialTheme.shapes.large
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .clip(shape)
                .background(Color.White)
                .border(2.dp, MorsikGrey, shape)
                // Dotknięcie karty nie może zamykać menu.
                .pointerInput(Unit) { detectTapGestures { } }
                .semantics { paneTitle = Strings.Menu }
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilledIconButton(
                    onClick = onClose,
                    modifier = Modifier.size(48.dp),
                    shape = MaterialTheme.shapes.medium,
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = MorsikGrey, contentColor = MorsikInk),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = Strings.Back)
                }
                Text(
                    text = Strings.Menu,
                    modifier = Modifier.weight(1f).semantics { heading() },
                    style = MaterialTheme.typography.titleLarge,
                    color = MorsikInk,
                )
            }
            MenuItem(Strings.Help, Icons.AutoMirrored.Filled.HelpOutline) { onOpen(Screen.Help) }
            MenuItem(Strings.Accessibility, Icons.Filled.Accessibility) { onOpen(Screen.Accessibility) }
            MenuItem(Strings.About, Icons.Filled.Info) { onOpen(Screen.About) }
        }
    }
}

@Composable
private fun MenuItem(label: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(MorsikGrey)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(icon, contentDescription = null, tint = MorsikInk)
        Text(label, style = MaterialTheme.typography.bodyLarge, color = MorsikInk)
    }
}

@Composable
internal fun SectionLabel(text: String, modifier: Modifier = Modifier, heading: Boolean = true) {
    Text(
        text = text,
        modifier = modifier.semantics { if (heading) heading() },
        style = MaterialTheme.typography.labelSmall,
        color = MorsikInkMuted,
    )
}

@Composable
private fun MessageField(
    message: String,
    onMessageChange: (String) -> Unit,
    onDictate: () -> Unit,
    onStart: () -> Unit,
    readOnly: Boolean,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SectionLabel(Strings.MessageLabel)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextField(
                value = message,
                onValueChange = onMessageChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text(Strings.MessagePlaceholder, color = MorsikInkMuted) },
                textStyle = MaterialTheme.typography.titleMedium,
                singleLine = true,
                readOnly = readOnly,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onStart() }),
                shape = MaterialTheme.shapes.medium,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MorsikGrey,
                    unfocusedContainerColor = MorsikGrey,
                    focusedTextColor = MorsikInk,
                    unfocusedTextColor = MorsikInk,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = MorsikInk,
                ),
            )
            FilledIconButton(
                onClick = onDictate,
                modifier = Modifier.size(56.dp),
                shape = MaterialTheme.shapes.medium,
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = MorsikInk, contentColor = Color.White),
            ) {
                Icon(Icons.Filled.Mic, contentDescription = Strings.Dictate)
            }
        }
    }
}

@Composable
private fun CodePreview(letters: List<LetterUi>, activeLetter: Int?) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(MaterialTheme.shapes.medium)
                .clickable(
                    onClickLabel = if (expanded) Strings.Collapse else Strings.Expand,
                    role = Role.Button,
                    onClick = { expanded = !expanded },
                )
                .semantics { stateDescription = if (expanded) Strings.Expanded else Strings.Collapsed },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SectionLabel(Strings.Preview, Modifier.weight(1f))
            Icon(
                imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = null,
                tint = MorsikInkMuted,
            )
        }
        AnimatedVisibility(visible = expanded) {
            LetterPreview(letters = letters, activeLetter = activeLetter)
        }
    }
}

@Composable
private fun LetterPreview(letters: List<LetterUi>, activeLetter: Int?) {
    val listState = rememberLazyListState()

    // Przewija do nadawanej litery, a przy pisaniu do ostatniej.
    LaunchedEffect(letters.size, activeLetter) {
        val target = activeLetter ?: letters.lastIndex
        if (target >= 0) listState.animateScrollToItem(target)
    }

    LazyRow(state = listState, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        itemsIndexed(letters) { index, letter ->
            val active = index == activeLetter
            Column(
                modifier = Modifier
                    .padding(start = if (letter.startsWord) 16.dp else 0.dp)
                    // Minimalna szerokość, bo długie kody (np. Ś) nie mieszczą się w stałej.
                    .widthIn(min = 72.dp)
                    .background(if (active) MorsikGreen else MorsikGrey, MaterialTheme.shapes.medium)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .clearAndSetSemantics { contentDescription = spokenLetter(letter.symbol, letter.code) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                val textColor = if (active) Color.White else MorsikInk
                Text(letter.symbol, style = MaterialTheme.typography.titleMedium, color = textColor)
                Text(
                    text = displayCode(letter.code),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = textColor,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun StatusLine(state: MainUiState) {
    val letter = state.activeLetter
    val transmission = state.transmission
    val text = if (letter != null && transmission != null) {
        Strings.status(letter.symbol, transmission.activeSymbol + 1, letter.code.length)
    } else {
        Strings.StatusIdle
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (transmission != null) {
            Box(Modifier.size(8.dp).background(MorsikGreen, CircleShape))
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MorsikInkMuted,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun SignalIndicator(signal: Signal?, signalOn: Boolean) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(150.dp)
                .background(MorsikGrey, CircleShape)
                .border(3.dp, MorsikGreen, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            val mark = Modifier.alpha(if (signalOn) 1f else 0.25f)
            when (signal) {
                Signal.Dot -> Box(mark.size(40.dp).background(MorsikGreen, CircleShape))
                Signal.Dash -> Box(mark.size(width = 96.dp, height = 30.dp).background(MorsikGreen, CircleShape))
                null -> Unit
            }
        }
        Text(
            text = when (signal) {
                Signal.Dot -> Strings.SignalDot
                Signal.Dash -> Strings.SignalDash
                null -> Strings.SignalIdle
            },
            style = MaterialTheme.typography.titleMedium,
            color = MorsikInk,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ChannelToggles(channels: ChannelsUi, onChange: (ChannelsUi) -> Unit) {
    // Wszystkie przyciski mają wysokość najwyższego.
    Row(modifier = Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        ChannelToggle(
            label = Strings.Flashlight,
            icon = Icons.Filled.FlashlightOn,
            selected = channels.flashlight,
            onChange = { onChange(channels.copy(flashlight = it)) },
            modifier = Modifier.weight(1f),
        )
        ChannelToggle(
            label = Strings.Vibration,
            icon = Icons.Filled.Vibration,
            selected = channels.vibration,
            onChange = { onChange(channels.copy(vibration = it)) },
            modifier = Modifier.weight(1f),
        )
        ChannelToggle(
            label = Strings.Sound,
            icon = Icons.AutoMirrored.Filled.VolumeUp,
            selected = channels.sound,
            onChange = { onChange(channels.copy(sound = it)) },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ChannelToggle(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val contentColor = if (selected) Color.White else MorsikInkMuted
    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .heightIn(min = 64.dp)
                .clip(MaterialTheme.shapes.medium)
                .background(if (selected) MorsikGreen else MorsikGrey)
                .toggleable(value = selected, role = Role.Switch, onValueChange = onChange)
                .padding(horizontal = 4.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        ) {
            Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(22.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = contentColor, textAlign = TextAlign.Center)
        }
        // Ptaszek, żeby stan nie był pokazany tylko kolorem (WCAG 1.4.1).
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 9.dp, y = (-9).dp)
                    .size(22.dp)
                    .background(MorsikInk, CircleShape)
                    .border(2.dp, Color.White, CircleShape)
                    .clearAndSetSemantics {},
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SpeedControl(unitMs: Int, onUnitMsChange: (Int) -> Unit) {
    val beyondSafe = MainUiState.isBeyondSafeSpeed(unitMs)
    val valueText = Strings.speedValue(unitMs)
    val veryFastAlpha = if (beyondSafe) warningPulse() else 1f
    Column {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            SectionLabel(Strings.SpeedLabel, Modifier.weight(1f))
            Text(valueText, style = MaterialTheme.typography.labelMedium, color = MorsikInk)
        }
        Slider(
            value = MainUiState.sliderPosition(unitMs),
            onValueChange = { onUnitMsChange(MainUiState.unitMsAt(it)) },
            valueRange = MainUiState.FastestUnitMs.toFloat()..MainUiState.SlowestUnitMs.toFloat(),
            // Inaczej TalkBack czytałby procenty odwróconego suwaka.
            modifier = Modifier.semantics {
                contentDescription = Strings.SpeedLabel
                stateDescription = Strings.speedValueSpoken(unitMs, beyondSafe)
            },
            thumb = {
                SliderDefaults.Thumb(
                    interactionSource = remember { MutableInteractionSource() },
                    colors = SliderDefaults.colors(thumbColor = if (beyondSafe) MorsikGreenMuted else MorsikGreen),
                )
            },
            track = { SpeedTrack(it) },
        )
        // 10 dp = połowa uchwytu, o tyle tor jest krótszy od suwaka.
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp)) {
            SectionLabel(Strings.SpeedSlow, Modifier.align(Alignment.CenterStart), heading = false)
            SectionLabel(
                Strings.SpeedFast,
                // Dokładnie pod granicą bezpiecznej szybkości.
                Modifier.align(BiasAlignment(horizontalBias = 2 * MainUiState.SafeZoneEnd - 1, verticalBias = 0f)),
                heading = false,
            )
            SectionLabel(
                Strings.SpeedVeryFast,
                Modifier.align(Alignment.CenterEnd).graphicsLayer { this.alpha = veryFastAlpha },
                heading = false,
            )
        }
    }
}

@Composable
private fun warningPulse(): Float = rememberInfiniteTransition(label = "speedWarning").animateFloat(
    initialValue = 1f,
    targetValue = 0.85f,
    animationSpec = infiniteRepeatable(tween(durationMillis = 1200, easing = LinearEasing), RepeatMode.Reverse),
    label = "speedLabelAlpha",
).value

// Własny tor, bo za granicą bezpiecznej szybkości zmienia kolor.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SpeedTrack(state: SliderState) {
    val range = state.valueRange
    val fraction = ((state.value - range.start) / (range.endInclusive - range.start)).coerceIn(0f, 1f)
    Canvas(modifier = Modifier.fillMaxWidth().height(8.dp)) {
        val corner = CornerRadius(size.height / 2)
        val zoneStart = size.width * MainUiState.SafeZoneEnd
        val thumbX = size.width * fraction
        drawRoundRect(MorsikGrey, cornerRadius = corner)
        clipRect(left = zoneStart) { drawRoundRect(MorsikGreenMuted.copy(alpha = 0.35f), cornerRadius = corner) }
        clipRect(right = thumbX) { drawRoundRect(MorsikGreen, cornerRadius = corner) }
        if (thumbX > zoneStart) {
            clipRect(left = zoneStart, right = thumbX) { drawRoundRect(MorsikGreenMuted, cornerRadius = corner) }
        }
    }
}

@Composable
private fun StartButton(enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(
            containerColor = MorsikGreen,
            contentColor = Color.White,
            disabledContainerColor = MorsikGrey,
            disabledContentColor = MorsikInkMuted,
        ),
    ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(Strings.Start, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
internal fun StopButton(enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(
            containerColor = MorsikRed,
            contentColor = Color.White,
            disabledContainerColor = MorsikGrey,
            disabledContentColor = MorsikInkMuted,
        ),
    ) {
        Icon(Icons.Filled.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(Strings.Stop, style = MaterialTheme.typography.labelLarge)
    }
}
