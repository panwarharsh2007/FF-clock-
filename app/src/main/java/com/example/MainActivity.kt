package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets.navigationBars
                ) { innerPadding ->
                    FreeFireClockApp(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}

// Gaming Theme Color Palette
object GamerColor {
    val DarkScrim = Color(0xD9101115) // Glassmorphism backdrop
    val AccentOrange = Color(0xFFFF5722) // Energetic Free Fire Orange
    val AccentYellow = Color(0xFFFFC107) // Gold/Chrono highlight
    val AccentCyan = Color(0xFF00E5FF) // Cyber Neon blue
    val AccentGreen = Color(0xFF00E676) // Ready status green
    val CardBg = Color(0x661A1C23) // High depth semi-transparent card background
    val CardBorder = Color(0x33FF5722) // Glow border
    val SpaceGrey = Color(0xFF23252E)
}

enum class ClockTab(val title: String) {
    CLOCK("CLOCK"),
    WORLD_CLOCK("WORLD"),
    STOPWATCH("STOPWATCH"),
    TIMER("TACTICAL")
}

@Composable
fun FreeFireClockApp(modifier: Modifier = Modifier) {
    var selectedTab by remember { mutableStateOf(ClockTab.CLOCK) }
    var gamerVibeEnabled by remember { mutableStateOf(true) } // Neon glow pulse effect state

    Box(modifier = modifier.fillMaxSize()) {
        // --- 1. FULL-BLEED BACKGROUND IMAGE (Free Fire Characters) ---
        Image(
            painter = painterResource(id = R.drawable.img_freefire_bg_1781335634064),
            contentDescription = "Free Fire Characters",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // --- 2. SEMI-TRANSPARENT GLOWING OVERLAY FOR LEGIBILITY WITH RADIAL SPOTLIGHTS ---
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x7F000000),
                            GamerColor.DarkScrim.copy(alpha = 0.85f),
                            Color(0xFA08090C)
                        )
                    )
                )
                .drawBehind {
                    // Draw top-right blurred orange source spotlight (simulating Free Fire character dynamic lighting glow)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFF5722).copy(alpha = 0.18f), Color.Transparent),
                            center = Offset(size.width, 0f),
                            radius = size.width * 1.2f
                        ),
                        radius = size.width * 1.2f,
                        center = Offset(size.width, 0f)
                    )
                    // Draw bottom-left deep red/crimson dynamic spotlight
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFD50000).copy(alpha = 0.18f), Color.Transparent),
                            center = Offset(0f, size.height),
                            radius = size.width * 1.2f
                        ),
                        radius = size.width * 1.2f,
                        center = Offset(0f, size.height)
                    )
                }
        )

        // Custom particles drawing on top of the background to simulate sparks / embers
        AnimatedEmbersCanvas(enabled = gamerVibeEnabled)

        // --- 3. MAIN INTERFACE CONTENT ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .statusBarsPadding()
        ) {
            // Header Bar
            HeaderBar(
                gamerVibeEnabled = gamerVibeEnabled,
                onToggleVibe = { gamerVibeEnabled = !gamerVibeEnabled }
            )

            // Dynamic Content Pane depending on tab selection
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (selectedTab) {
                    ClockTab.CLOCK -> ClockDashboard(gamerVibeEnabled)
                    ClockTab.WORLD_CLOCK -> WorldClockDashboard()
                    ClockTab.STOPWATCH -> StopwatchDashboard()
                    ClockTab.TIMER -> TacticalTimerDashboard()
                }
            }

            // Gamified Navigation Selector at the bottom
            GamerNavigationSelector(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it }
            )
        }
    }
}

@Composable
fun HeaderBar(
    gamerVibeEnabled: Boolean,
    onToggleVibe: () -> Unit
) {
    val localZoneName = remember { TimeZone.getDefault().id.uppercase() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.05f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Public,
                    contentDescription = "Chrono Timezone System",
                    tint = GamerColor.AccentOrange,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column {
                Text(
                    text = "CHRONO CLOCK SYSTEM",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "BATTLE SYNC: $localZoneName",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = GamerColor.AccentCyan,
                    letterSpacing = 0.5.sp
                )
            }
        }

        // Pulse energy controller toggle
        IconButton(
            onClick = onToggleVibe,
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.05f))
                .border(
                    width = 1.dp,
                    color = if (gamerVibeEnabled) GamerColor.AccentOrange else Color.Gray.copy(alpha = 0.3f),
                    shape = CircleShape
                )
                .testTag("energy_toggle")
        ) {
            Icon(
                imageVector = if (gamerVibeEnabled) Icons.Default.Cyclone else Icons.Default.FlashOff,
                contentDescription = "Toggle Energy Vibe",
                tint = if (gamerVibeEnabled) GamerColor.AccentYellow else Color.White
            )
        }
    }
}

@Composable
fun ClockDashboard(gamerVibe: Boolean) {
    // Current precise state update
    var timeMillis by remember { mutableStateOf(System.currentTimeMillis()) }

    // Tick loop every ~33ms for smooth clock hands and millisecond accuracy
    LaunchedEffect(Unit) {
        while (true) {
            timeMillis = System.currentTimeMillis()
            delay(33)
        }
    }

    val calendar = remember(timeMillis) {
        Calendar.getInstance().apply { timeInMillis = timeMillis }
    }

    val fullDate = remember(timeMillis) {
        val sdf = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault())
        sdf.format(Date(timeMillis)).uppercase()
    }

    val timeFormat = remember(timeMillis) {
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        sdf.format(Date(timeMillis))
    }

    val millisecondsString = remember(timeMillis) {
        String.format("%03d", timeMillis % 1000)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // --- LARGE ANALOG CALIBRATOR ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = GamerColor.CardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                shape = RoundedCornerShape(24.dp),
                border = BoxBorderGlow(gamerVibe)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Custom drawn beautiful analog face
                    Box(
                        modifier = Modifier
                            .size(240.dp)
                            .padding(12.dp)
                    ) {
                        AnalogClockFace(
                            calendar = calendar,
                            millis = timeMillis % 1000,
                            gamerVibe = gamerVibe
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Digital readout below analog with milliseconds and dynamic red-orange glow drop shadow
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = timeFormat,
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace,
                                color = Color.White,
                                shadow = androidx.compose.ui.graphics.Shadow(
                                    color = GamerColor.AccentOrange.copy(alpha = 0.5f),
                                    offset = Offset(0f, 0f),
                                    blurRadius = 30f
                                )
                            ),
                            letterSpacing = (-0.5).sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = millisecondsString,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = GamerColor.AccentCyan
                            ),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Precise Date Label
                    Text(
                        text = fullDate,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.6f),
                        letterSpacing = 1.5.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Immersive styled active alarm status capsule badge
                    Box(
                        modifier = Modifier
                            .background(GamerColor.AccentOrange.copy(alpha = 0.12f), RoundedCornerShape(20.dp))
                            .border(1.dp, GamerColor.AccentOrange.copy(alpha = 0.22f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Alarm,
                                contentDescription = "Alarm Active",
                                tint = GamerColor.AccentOrange,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ALARM ACTIVE IN 7H 45M",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                color = GamerColor.AccentOrange,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }
            }
        }

        // --- DYNAMIC TACTICAL NEWS / SQUAD SYNC PANEL ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = GamerColor.CardBg),
                shape = RoundedCornerShape(16.dp),
                border = BoxBorderGlow(gamerVibe)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(GamerColor.AccentOrange.copy(alpha = 0.15f))
                            .border(1.dp, GamerColor.AccentOrange, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.HourglassEmpty,
                            contentDescription = "Tactical Mission State",
                            tint = GamerColor.AccentOrange
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AIRDROP FLIGHT CALIBRATION",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GamerColor.AccentCyan,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Free Fire squad synchronizer reports stable atomic timing. Precision clock offsets synced at UTC +0.00ms successfully.",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.8f),
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AnalogClockFace(
    calendar: Calendar,
    millis: Long,
    gamerVibe: Boolean
) {
    val secValue = calendar.get(Calendar.SECOND)
    val minValue = calendar.get(Calendar.MINUTE)
    val hourValue = calendar.get(Calendar.HOUR)

    // Sweeping second animation calculation
    val sweepSecond = secValue + (millis / 1000f)
    val sweepMinute = minValue + (sweepSecond / 60f)
    val sweepHour = (hourValue % 12) + (sweepMinute / 60f)

    // Breathing pulse for neon animations
    val infiniteTransition = rememberInfiniteTransition(label = "face_animations")
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = size.width / 2

        // Draw Clock Ring Outer Frame
        drawCircle(
            color = GamerColor.AccentOrange,
            radius = radius,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
            alpha = if (gamerVibe) 0.8f + (0.2f * glowPulse) else 0.7f
        )

        // Draw Sub-Cyber Ring
        drawCircle(
            color = GamerColor.AccentCyan,
            radius = radius - 12.dp.toPx(),
            style = Stroke(
                width = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 20f), 0f)
            ),
            alpha = 0.4f
        )

        // Draw Center Hub
        drawCircle(
            color = GamerColor.SpaceGrey,
            radius = 12.dp.toPx()
        )
        drawCircle(
            color = GamerColor.AccentYellow,
            radius = 5.dp.toPx()
        )

        // Draw Ticks (12 major ticks around perimeter)
        for (i in 0 until 12) {
            val angle = i * (30 * PI / 180f)
            val outerX = center.x + (radius - 4.dp.toPx()) * cos(angle).toFloat()
            val outerY = center.y + (radius - 4.dp.toPx()) * sin(angle).toFloat()
            val innerX = center.x + (radius - 14.dp.toPx()) * cos(angle).toFloat()
            val innerY = center.y + (radius - 14.dp.toPx()) * sin(angle).toFloat()

            drawLine(
                color = if (i % 3 == 0) GamerColor.AccentCyan else GamerColor.AccentOrange.copy(alpha = 0.6f),
                start = Offset(innerX, innerY),
                end = Offset(outerX, outerY),
                strokeWidth = if (i % 3 == 0) 3.dp.toPx() else 1.5.dp.toPx()
            )
        }

        // 1. HOUR HAND (Shortest, thickest, gold/orange)
        val hourAngle = (sweepHour * 30 - 90) * (PI / 180f)
        val hourHandLength = radius * 0.5f
        val hourEnd = Offset(
            center.x + hourHandLength * cos(hourAngle).toFloat(),
            center.y + hourHandLength * sin(hourAngle).toFloat()
        )
        drawLine(
            color = GamerColor.AccentYellow,
            start = center,
            end = hourEnd,
            strokeWidth = 6.dp.toPx(),
            cap = StrokeCap.Round
        )

        // 2. MINUTE HAND (Medium, medium thickness, cyan neon)
        val minAngle = (sweepMinute * 6 - 90) * (PI / 180f)
        val minHandLength = radius * 0.75f
        val minEnd = Offset(
            center.x + minHandLength * cos(minAngle).toFloat(),
            center.y + minHandLength * sin(minAngle).toFloat()
        )
        drawLine(
            color = GamerColor.AccentCyan,
            start = center,
            end = minEnd,
            strokeWidth = 4.dp.toPx(),
            cap = StrokeCap.Round
        )

        // 3. SECOND HAND (Longest, thinnest, bright crimson orange sweeper)
        val secAngle = (sweepSecond * 6 - 90) * (PI / 180f)
        val secHandLength = radius * 0.88f
        val secEnd = Offset(
            center.x + secHandLength * cos(secAngle).toFloat(),
            center.y + secHandLength * sin(secAngle).toFloat()
        )
        // Back tail for second hand
        val tailAngle = secAngle + PI.toFloat()
        val secTailLength = radius * 0.15f
        val secTailEnd = Offset(
            center.x + secTailLength * cos(tailAngle).toFloat(),
            center.y + secTailLength * sin(tailAngle).toFloat()
        )

        drawLine(
            color = GamerColor.AccentOrange,
            start = secTailEnd,
            end = secEnd,
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Drawing extra secondary pin dot on second's tip
        drawCircle(
            color = GamerColor.AccentOrange,
            radius = 3.dp.toPx(),
            center = secEnd
        )
    }
}

// World timezone model
data class CityZone(val name: String, val timezoneId: String, val baseOffsetHours: Double, val country: String)

@Composable
fun WorldClockDashboard() {
    val predefinedCities = remember {
        listOf(
            CityZone("MUMBAI", "Asia/Kolkata", 5.5, "INDIA"),
            CityZone("TOKYO", "Asia/Tokyo", 9.0, "JAPAN"),
            CityZone("LONDON", "Europe/London", 1.0, "U.K."),
            CityZone("NEW YORK", "America/New_York", -4.0, "U.S.A."),
            CityZone("SINGAPORE", "Asia/Singapore", 8.0, "SINGAPORE"),
            CityZone("SAO PAULO", "America/Sao_Paulo", -3.0, "BRAZIL")
        )
    }

    var timeMillis by remember { mutableStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            timeMillis = System.currentTimeMillis()
            delay(1000)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Text(
            text = "TACTICAL MERIDIAN BROADCASTS",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = GamerColor.AccentYellow,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(bottom = 12.dp, top = 8.dp)
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            val chunkedCities = predefinedCities.chunked(2)
            items(chunkedCities) { rowCities ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowCities.forEach { city ->
                        val tz = TimeZone.getTimeZone(city.timezoneId)
                        val formatter = SimpleDateFormat("HH:mm", Locale.getDefault()).apply {
                            timeZone = tz
                        }
                        val amPmFormatter = SimpleDateFormat("a", Locale.getDefault()).apply {
                            timeZone = tz
                        }
                        val dateFmt = SimpleDateFormat("EEE, d MMM", Locale.getDefault()).apply {
                            timeZone = tz
                        }

                        val formattedTime = formatter.format(Date(timeMillis))
                        val formattedAmPm = amPmFormatter.format(Date(timeMillis))
                        val formattedDate = dateFmt.format(Date(timeMillis)).uppercase()

                        val systemOffset = TimeZone.getDefault().getOffset(timeMillis)
                        val targetOffset = tz.getOffset(timeMillis)
                        val relativeOffsetDiff = (targetOffset - systemOffset) / 3600000.0

                        val relativeSign = if (relativeOffsetDiff >= 0) "+" else ""
                        val relativeLabel = if (relativeOffsetDiff == 0.0) {
                            "LOCAL"
                        } else {
                            "$relativeSign${String.format("%.1f", relativeOffsetDiff)}H"
                        }

                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .height(110.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.04f)),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = city.name,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White.copy(alpha = 0.6f),
                                        letterSpacing = 0.5.sp
                                    )
                                    Text(
                                        text = relativeLabel,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GamerColor.AccentOrange,
                                        letterSpacing = 0.5.sp
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Text(
                                        text = formattedTime,
                                        style = androidx.compose.ui.text.TextStyle(
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.Monospace,
                                            color = Color.White,
                                            shadow = androidx.compose.ui.graphics.Shadow(
                                                color = GamerColor.AccentOrange.copy(alpha = 0.4f),
                                                offset = Offset(0f, 0f),
                                                blurRadius = 15f
                                            )
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = formattedAmPm,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GamerColor.AccentOrange
                                    )
                                }

                                Text(
                                    text = formattedDate,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White.copy(alpha = 0.4f),
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                    }
                    if (rowCities.size < 2) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun StopwatchDashboard() {
    var isRunning by remember { mutableStateOf(false) }
    var elapsedTime by remember { mutableStateOf(0L) }
    var lastTick by remember { mutableStateOf(0L) }
    val laps = remember { mutableStateListOf<Long>() }

    // Coroutine stopwatch driver
    LaunchedEffect(isRunning) {
        if (isRunning) {
            lastTick = System.nanoTime()
            while (isRunning) {
                val current = System.nanoTime()
                elapsedTime += (current - lastTick) / 1000000 // Convert ns to ms
                lastTick = current
                delay(12) // Approximately 80fps accuracy
            }
        }
    }

    // Format stopwatch readout
    val hours = elapsedTime / 3600000
    val minutes = (elapsedTime % 3600000) / 60000
    val seconds = (elapsedTime % 60000) / 1000
    val milliseconds = (elapsedTime % 1000) / 10

    val timeString = String.format("%02d:%02d:%02d", hours, minutes, seconds)
    val msString = String.format("%02d", milliseconds)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "SURVIVAL TOURNAMENT PRECISION LAP SYSTEM",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = GamerColor.AccentYellow,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(bottom = 12.dp, top = 8.dp)
        )

        // Large display card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = GamerColor.CardBg),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, GamerColor.AccentYellow.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = timeString,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            color = Color.White
                        )
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = msString,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = GamerColor.AccentOrange
                        ),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Control buttons Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Start/Pause Button (Main gaming trigger style)
                    Button(
                        onClick = { isRunning = !isRunning },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isRunning) GamerColor.AccentOrange else GamerColor.AccentGreen
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                            .testTag("stopwatch_toggle_btn")
                    ) {
                        Icon(
                            imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isRunning) "Pause" else "Start",
                            tint = Color.Black
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isRunning) "PAUSE MISSION" else "DEPLOY",
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.Black,
                            letterSpacing = 1.sp
                        )
                    }

                    // Lap or Reset button
                    Button(
                        onClick = {
                            if (isRunning) {
                                laps.add(0, elapsedTime) // Record current split
                            } else {
                                elapsedTime = 0L // Reset
                                laps.clear()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GamerColor.SpaceGrey
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                            .border(1.dp, GamerColor.AccentCyan.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .testTag("stopwatch_lap_reset_btn")
                    ) {
                        Icon(
                            imageVector = if (isRunning) Icons.Default.Flag else Icons.Default.Refresh,
                            contentDescription = if (isRunning) "Lap" else "Reset",
                            tint = GamerColor.AccentCyan
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isRunning) "MARK LAP" else "CALIBRATE",
                            fontWeight = FontWeight.ExtraBold,
                            color = GamerColor.AccentCyan,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Splits / Lap Records List
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = CardDefaults.cardColors(containerColor = GamerColor.CardBg),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, GamerColor.AccentCyan.copy(alpha = 0.1f))
        ) {
            if (laps.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Adjust,
                            contentDescription = "No laps",
                            tint = Color.White.copy(alpha = 0.3f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "AWAITING SQUAD TIME TARGETS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.4f),
                            letterSpacing = 1.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(laps.size) { index ->
                        val lapTime = laps[index]
                        val lH = lapTime / 3600000
                        val lM = (lapTime % 3600000) / 60000
                        val lS = (lapTime % 60000) / 1000
                        val lMs = (lapTime % 1000) / 10

                        val lapNum = laps.size - index

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(GamerColor.AccentOrange),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "#$lapNum",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.Black
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "SECTOR TIMING",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }

                            Text(
                                text = String.format("%02d:%02d:%02d.%02d", lH, lM, lS, lMs),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace,
                                color = GamerColor.AccentCyan
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TacticalTimerDashboard() {
    var timerDurationInputSeconds by remember { mutableStateOf(60) } // Preset 1 minute
    var isTimerActive by remember { mutableStateOf(false) }
    var secondsRemaining by remember { mutableStateOf(60) }

    // Sound alert flashing trigger
    var showFlashAlert by remember { mutableStateOf(false) }

    LaunchedEffect(isTimerActive, secondsRemaining) {
        if (isTimerActive && secondsRemaining > 0) {
            delay(1000)
            secondsRemaining--
            if (secondsRemaining == 0) {
                isTimerActive = false
                showFlashAlert = true
            }
        }
    }

    // Alarm flash alert timeout
    LaunchedEffect(showFlashAlert) {
        if (showFlashAlert) {
            delay(5000)
            showFlashAlert = false
        }
    }

    val progress = if (timerDurationInputSeconds > 0) {
        secondsRemaining.toFloat() / timerDurationInputSeconds.toFloat()
    } else {
        1f
    }

    val displayMin = secondsRemaining / 60
    val displaySec = secondsRemaining % 60
    val timerReadout = String.format("%02d:%02d", displayMin, displaySec)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "CHRONO FIELD DISCHARGE CONTROLLER",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = GamerColor.AccentYellow,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(bottom = 12.dp, top = 8.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = GamerColor.CardBg),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, GamerColor.AccentCyan.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Interactive visualization circle
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val progressColor = if (secondsRemaining <= 10) GamerColor.AccentOrange else GamerColor.AccentCyan
                    val flashColorAnim by animateColorAsState(
                        targetValue = if (showFlashAlert && secondsRemaining == 0) GamerColor.AccentOrange else progressColor,
                        animationSpec = repeatallTween(300),
                        label = "alert_color_flash"
                    )

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Background circular track
                        drawCircle(
                            color = GamerColor.SpaceGrey,
                            radius = size.width / 2,
                            style = Stroke(width = 8.dp.toPx())
                        )

                        // Action circular track representing active ticks remaining
                        drawArc(
                            color = flashColorAnim,
                            startAngle = -90f,
                            sweepAngle = 360f * progress,
                            useCenter = false,
                            style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = timerReadout,
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            color = Color.White
                        )
                        Text(
                            text = if (isTimerActive) "CHARGE EMITTING" else if (showFlashAlert) "TACTICAL DETONATION" else "PRE-CHARGED",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black,
                            color = if (secondsRemaining <= 10 || showFlashAlert) GamerColor.AccentOrange else GamerColor.AccentCyan,
                            letterSpacing = 1.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Custom presets selector
                if (!isTimerActive) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(30, 60, 180, 300).forEach { sec ->
                            val capLabel = if (sec < 60) "${sec}S" else "${sec / 60}M"
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        if (timerDurationInputSeconds == sec) GamerColor.AccentOrange else GamerColor.SpaceGrey,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        timerDurationInputSeconds = sec
                                        secondsRemaining = sec
                                    }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = capLabel,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (timerDurationInputSeconds == sec) Color.Black else Color.White
                                )
                            }
                        }
                    }
                } else {
                    // Quick tactical field details
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = GamerColor.AccentOrange,
                        trackColor = GamerColor.SpaceGrey,
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Timer Action Trigger Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            if (isTimerActive) {
                                isTimerActive = false
                            } else {
                                if (secondsRemaining == 0) {
                                    secondsRemaining = timerDurationInputSeconds
                                }
                                isTimerActive = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isTimerActive) GamerColor.AccentOrange else GamerColor.AccentYellow
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("timer_action_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = if (isTimerActive) Icons.Default.Block else Icons.Default.Launch,
                            contentDescription = if (isTimerActive) "Abort" else "Ignit",
                            tint = Color.Black
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isTimerActive) "ABORT" else "LAUNCH FIELD",
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.Black,
                            letterSpacing = 1.sp
                        )
                    }

                    Button(
                        onClick = {
                            isTimerActive = false
                            secondsRemaining = timerDurationInputSeconds
                            showFlashAlert = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GamerColor.SpaceGrey
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, GamerColor.AccentCyan.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .testTag("timer_reset_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SettingsBackupRestore,
                            contentDescription = "Recharge/Reset Timer",
                            tint = GamerColor.AccentCyan
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "RECHARGE",
                            fontWeight = FontWeight.ExtraBold,
                            color = GamerColor.AccentCyan,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }

        // --- ALARM DEPLOYED POPUP ALERT ---
        AnimatedVisibility(
            visible = showFlashAlert,
            enter = scaleIn() + fadeIn(),
            exit = scaleOut() + fadeOut()
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                colors = CardDefaults.cardColors(containerColor = GamerColor.AccentOrange),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Alert Triggered",
                        tint = Color.Black,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "COMPLETED CHRONO FORCE SHIELD",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.Black
                        )
                        Text(
                            text = "Chrono force discharge field fully complete. Return safely to battleground!",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GamerNavigationSelector(
    selectedTab: ClockTab,
    onTabSelected: (ClockTab) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF16151A))
    ) {
        // Decorative "Battle Royale" Horizon Accent Line right above the bottom menu bar
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.5.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            GamerColor.AccentOrange.copy(alpha = 0.45f),
                            Color.Transparent
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(vertical = 12.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ClockTab.values().forEach { tab ->
                val active = tab == selectedTab
                val textGlowTint by animateColorAsState(
                    targetValue = if (active) Color.White else Color.White.copy(alpha = 0.45f),
                    label = "tab_color_anim"
                )

                val tabIcon = when (tab) {
                    ClockTab.CLOCK -> Icons.Default.Schedule
                    ClockTab.WORLD_CLOCK -> Icons.Default.Public
                    ClockTab.STOPWATCH -> Icons.Default.Timer
                    ClockTab.TIMER -> Icons.Default.HourglassTop
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onTabSelected(tab) }
                        .padding(vertical = 4.dp)
                        .testTag("tab_${tab.name.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Modern curved pill selection shape matching Immersive M3 styling
                    Box(
                        modifier = Modifier
                            .width(64.dp)
                            .height(32.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (active) GamerColor.AccentOrange else Color.Transparent
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = tabIcon,
                            contentDescription = tab.title,
                            tint = if (active) Color.Black else Color.White.copy(alpha = 0.5f),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = tab.title,
                        fontSize = 11.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = textGlowTint,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }
}

@Composable
fun AnimatedEmbersCanvas(enabled: Boolean) {
    if (!enabled) return

    val infiniteTransition = rememberInfiniteTransition(label = "ember_transition")
    val alphaAnim by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ember_alpha"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val count = 20
        // Simulate subtle rising gaming orange dots represent battle embers
        for (i in 0 until count) {
            val seedX = (7831 + i * 4921) % size.width
            val progressY = ((System.currentTimeMillis() / 45 + i * 110) % size.height.toInt()).toFloat()
            val finalY = size.height - progressY

            drawCircle(
                color = GamerColor.AccentOrange,
                radius = (1.5 + (i % 2)).dp.toPx(),
                center = Offset(seedX, finalY),
                alpha = alphaAnim * (0.1f + 0.4f * (finalY / size.height))
            )
        }
    }
}

// Helper custom card border glow
@Composable
fun BoxBorderGlow(enabled: Boolean): BorderStroke {
    val infiniteTransition = rememberInfiniteTransition(label = "border_glow")
    val brightness by infiniteTransition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "color_intensity"
    )

    return if (enabled) {
        BorderStroke(
            width = 1.dp,
            color = GamerColor.AccentOrange.copy(alpha = brightness)
        )
    } else {
        BorderStroke(
            width = 1.dp,
            color = Color.White.copy(alpha = 0.1f)
        )
    }
}

// Custom repeatAll helper animation
@Composable
fun repeatallTween(duration: Int): InfiniteRepeatableSpec<Color> {
    return infiniteRepeatable(
        animation = tween(duration, easing = LinearEasing),
        repeatMode = RepeatMode.Reverse
    )
}
