package com.example.prayermate

import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.with
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FilterVintage
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.text.input.KeyboardType
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.provider.Settings
import com.example.prayermate.auto.AutoSilentPrefs
import com.example.prayermate.auto.AutoSilentScheduler
import com.example.prayermate.auto.PrayerTimeProvider

// Sensors for Qibla compass
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.DisposableEffect

// Date/Time formatting for PrayerTimes
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale as JLocale


// Notification permission (Android 13+)
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

// Animation helpers
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.draw.scale

// Reminder manager
import com.example.prayermate.notify.ReminderManager




// ============== THEME ==============

private object DeenPalette {
    val Emerald = Color(0xFF2E7D32)
    val EmeraldDark = Color(0xFF1B5E20)
    val EmeraldSoft = Color(0xFF4CAF50)
    val Gold = Color(0xFFFFD700)
    val White = Color(0xFFFFFFFF)
    val OffWhite = Color(0xFFF7F7F7)
    val Night = Color(0xFF0F0F0F)
    val Graphite = Color(0xFF1C1C1E)
    val SoftGray = Color(0xFF2A2A2C)
}

private val DeenLightColors = lightColorScheme(
    primary = DeenPalette.Emerald,
    onPrimary = Color.White,
    secondary = DeenPalette.Gold,
    onSecondary = Color.Black,
    background = DeenPalette.OffWhite,
    onBackground = Color(0xFF102012),
    surface = Color.White,
    onSurface = Color(0xFF102012)
)

private val DeenDarkColors = darkColorScheme(
    primary = DeenPalette.EmeraldSoft,
    onPrimary = Color.White,
    secondary = DeenPalette.Gold,
    onSecondary = Color.Black,
    background = DeenPalette.Night,
    onBackground = Color(0xFFE6FFE8),
    surface = DeenPalette.Graphite,
    onSurface = Color(0xFFE6FFE8)
)

@Composable
fun DeenTheme(dark: Boolean, lang: Lang, content: @Composable () -> Unit) {
    val bodyFamily = FontFamily.SansSerif // Roboto on Android
    val displayFamily = FontFamily.Serif  // Elegant display for titles
    val localeList = if (lang == Lang.BN) LocaleList(Locale("bn")) else LocaleList(Locale("en"))

    MaterialTheme(
        colorScheme = if (dark) DeenDarkColors else DeenLightColors,
        typography = MaterialTheme.typography.copy(
            headlineLarge = TextStyle(
                fontSize = 28.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.1.sp,
                fontFamily = displayFamily,
                localeList = localeList
            ),
            headlineMedium = TextStyle(
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp,
                fontFamily = displayFamily,
                localeList = localeList
            ),
            titleLarge = TextStyle(
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.6.sp,
                fontFamily = displayFamily,
                localeList = localeList
            ),
            bodyLarge = TextStyle(
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal,
                letterSpacing = 0.2.sp,
                fontFamily = bodyFamily,
                localeList = localeList
            ),
            labelLarge = TextStyle(
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = bodyFamily,
                localeList = localeList
            )
        ),
        content = content
    )
}

// ============== I18N ==============

enum class Lang { EN, BN }

data class Strings(
    val appName: String,
    val prayerTimes: String,
    val fajr: String, val dhuhr: String, val asr: String, val maghrib: String, val isha: String, val jummah: String,
    val refreshTimes: String,
    val reminders: String,
    val hijriCalendar: String,
    val today: String,
    val qiblaCompass: String,
    val bearing: String,
    val tasbih: String,
    val increment: String,
    val decrement: String,
    val reset: String,
    val zakatCalculator: String,
    val gold: String,
    val silver: String,
    val cash: String,
    val assets: String,
    val calculate: String,
    val zakatResult: String,
    val zakatQuote: String,
    val languageBn: String,
    val languageEn: String,
    val gregorian: String,
    val hijri: String,
    // Settings/Auto Silent
    val settings: String,
    val autoSilentTitle: String,
    val autoSilentDesc: String,
    val autoSilentEnableLabel: String,
    val autoSilentDurationLabel: String,
    val autoSilentPerPrayer: String,
    val autoSilentGrantPermission: String,
    val autoSilentPermissionExplain: String,
    val scheduleToday: String,
    val save: String,
    val suspendToday: String,
    // Onboarding/tutorial
    val tutorialNext: String,
    val tutorialSkip: String,
    val tutorialDone: String,
    val tutorialTitle1: String, val tutorialBody1: String,
    val tutorialTitle2: String, val tutorialBody2: String,
    val tutorialTitle3: String, val tutorialBody3: String,
    val tutorialTitle4: String, val tutorialBody4: String
)

private val EN = Strings(
    appName = "Deen Companion",
    prayerTimes = "Prayer Times",
    fajr = "Fajr",
    dhuhr = "Dhuhr",
    asr = "Asr",
    maghrib = "Maghrib",
    isha = "Isha",
    jummah = "Jummah",
    refreshTimes = "Refresh Times",
    reminders = "Reminders",
    hijriCalendar = "Hijri Calendar",
    today = "Today",
    qiblaCompass = "Qibla Compass",
    bearing = "Bearing",
    tasbih = "Tasbih",
    increment = "Increment",
    decrement = "Decrement",
    reset = "Reset",
    zakatCalculator = "Zakat Calculator",
    gold = "Gold",
    silver = "Silver",
    cash = "Cash",
    assets = "Assets",
    calculate = "Calculate",
    zakatResult = "Zakat Due",
    zakatQuote = "“Establish prayer and give zakat.” — Al-Baqarah 2:43",
    languageBn = "বাংলা",
    languageEn = "EN",
    gregorian = "Gregorian",
    hijri = "Hijri",
    settings = "Settings",
    autoSilentTitle = "Auto Silent During Prayer",
    autoSilentDesc = "Automatically set phone to silent at prayer start and restore after duration.",
    autoSilentEnableLabel = "Enable Auto Silent",
    autoSilentDurationLabel = "Default Duration (minutes)",
    autoSilentPerPrayer = "Per-prayer durations",
    autoSilentGrantPermission = "Grant DND Permission",
    autoSilentPermissionExplain = "Notification Policy access is required to change Do Not Disturb.",
    scheduleToday = "Schedule Today",
    save = "Save",
    suspendToday = "Suspend Today",
    tutorialNext = "Next",
    tutorialSkip = "Skip",
    tutorialDone = "Done",
    tutorialTitle1 = "Prayer Times",
    tutorialBody1 = "See today’s schedule, edit times, and get reminders 10 minutes before.",
    tutorialTitle2 = "Qibla & Calendar",
    tutorialBody2 = "Find Qibla direction and view Hijri calendar highlights.",
    tutorialTitle3 = "Tasbih & Zakat",
    tutorialBody3 = "Count dhikr quickly and calculate your zakat with ease.",
    tutorialTitle4 = "Auto Silent",
    tutorialBody4 = "Optionally set phone to silent during prayers and restore after."
)

private val BN = Strings(
    appName = "দীন কম্প্যানিয়ন",
    prayerTimes = "নামাজের সময়সূচি",
    fajr = "ফজর",
    dhuhr = "যোহর",
    asr = "আছর",
    maghrib = "মাগরিব",
    isha = "এশা",
    jummah = "জুম্মা",
    refreshTimes = "সময় রিফ্রেশ",
    reminders = "রিমাইন্ডার",
    hijriCalendar = "হিজরি ক্যালেন্ডার",
    today = "আজ",
    qiblaCompass = "কিবলা কম্পাস",
    bearing = "দিক (ডিগ্রি)",
    tasbih = "তাসবিহ",
    increment = "বাড়ান",
    decrement = "কমান",
    reset = "রিসেট",
    zakatCalculator = "যাকাত ক্যালকুলেটর",
    gold = "স্বর্ণ",
    silver = "রৌপ্য",
    cash = "নগদ",
    assets = "সম্পদ",
    calculate = "হিসাব করুন",
    zakatResult = "যাকাত প্রাপ্য",
    zakatQuote = "“আর নামাজ কায়েম কর এবং যাকাত দাও।” — আল-বাকারা ২:৪৩",
    languageBn = "বাংলা",
    languageEn = "EN",
    gregorian = "গ্রেগরিয়ান",
    hijri = "হিজরি",
    settings = "সেটিংস",
    autoSilentTitle = "নামাজের সময় স্বয়ংক্রিয় নীরব",
    autoSilentDesc = "নামাজের শুরুতে ফোন নীরব করবে এবং নির্দিষ্ট সময় পরে আগের অবস্থায় ফিরিয়ে দেবে।",
    autoSilentEnableLabel = "অটো সাইলেন্ট চালু করুন",
    autoSilentDurationLabel = "ডিফল্ট সময় (মিনিট)",
    autoSilentPerPrayer = "প্রতি নামাজের সময়",
    autoSilentGrantPermission = "ডিএনডি অনুমতি দিন",
    autoSilentPermissionExplain = "ডু নট ডিস্টার্ব পরিবর্তনের জন্য নোটিফিকেশন পলিসি অ্যাক্সেস প্রয়োজন।",
    scheduleToday = "আজকের সময়সূচি তৈরি করুন",
    save = "সংরক্ষণ",
    suspendToday = "আজ স্থগিত রাখুন",
    tutorialNext = "পরবর্তী",
    tutorialSkip = "এড়িয়ে যান",
    tutorialDone = "সমাপ্ত",
    tutorialTitle1 = "নামাজের সময়",
    tutorialBody1 = "আজকের সময়সূচি দেখুন, সময় সম্পাদনা করুন এবং ১০ মিনিট আগে রিমাইন্ডার নিন।",
    tutorialTitle2 = "কিবলা ও ক্যালেন্ডার",
    tutorialBody2 = "কিবলার দিক দেখুন এবং হিজরি ক্যালেন্ডার দেখুন।",
    tutorialTitle3 = "তাসবিহ ও যাকাত",
    tutorialBody3 = "সহজে যিকির গণনা করুন এবং যাকাত হিসাব করুন।",
    tutorialTitle4 = "অটো সাইলেন্ট",
    tutorialBody4 = "নামাজের সময় স্বয়ংক্রিয়ভাবে সাইলেন্ট এবং পরে আগের অবস্থায় ফেরত।"
)

val LocalLang = staticCompositionLocalOf { Lang.EN }
val LocalStrings = staticCompositionLocalOf { EN }

// ============== ENTRY APP ==============

enum class DeenTab { PRAYER, HIJRI, QIBLA, TASBIH, ZAKAT }

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun DeenCompanionApp(initialLang: Lang = Lang.EN, forceDark: Boolean? = null) {
    val dark = forceDark ?: when (LocalConfiguration.current.uiMode and Configuration.UI_MODE_NIGHT_MASK) {
        Configuration.UI_MODE_NIGHT_YES -> true
        else -> false
    }
    val ctx = LocalContext.current
    val langState = remember { mutableStateOf(initialLang) }
    val tabState = remember { mutableStateOf(DeenTab.PRAYER) }
    val showAutoSilentDialog = remember { mutableStateOf(false) }
    val showEditTimesDialog = remember { mutableStateOf(false) }

    // Persist language for reminder notifications and reschedule
    LaunchedEffect(langState.value) {
        ReminderManager.setBangla(ctx, langState.value == Lang.BN)
    }

    // First-time tutorial preference
    val firstRunPrefs = ctx.getSharedPreferences("deen_prefs", Context.MODE_PRIVATE)
    val showOnboarding = remember { mutableStateOf(firstRunPrefs.getBoolean("first_run", true)) }

    // Notification permission (Android 13+)
    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            if (granted) {
                ReminderManager.scheduleToday(ctx)
            }
        }
    )
    LaunchedEffect(Unit) {
        // Ask once on first home appearance
        if (Build.VERSION.SDK_INT >= 33) {
            val asked = firstRunPrefs.getBoolean("notif_prompt_shown", false)
            val granted = ctx.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            if (!asked && !granted) {
                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                firstRunPrefs.edit().putBoolean("notif_prompt_shown", true).apply()
            }
        }
        // Schedule today's reminders on app open
        ReminderManager.scheduleToday(ctx)
    }

    DeenTheme(dark = dark, lang = langState.value) {
        CompositionLocalProvider(
            LocalLang provides langState.value,
            LocalStrings provides if (langState.value == Lang.EN) EN else BN
        ) {
            Scaffold(
                topBar = {
                    TopBar(
                        current = tabState.value,
                        onAutoSilentClick = { showAutoSilentDialog.value = true },
                        onEditTimesClick = { showEditTimesDialog.value = true },
                        onToggleLanguage = {
                            langState.value = if (langState.value == Lang.EN) Lang.BN else Lang.EN
                            // reflect in reminders immediately
                            ReminderManager.setBangla(ctx, langState.value == Lang.BN)
                            ReminderManager.scheduleToday(ctx)
                        }
                    )
                },
                bottomBar = {
                    BottomNav(tabState)
                },
                contentWindowInsets = WindowInsets.systemBars
            ) { padding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    DeenBackground()
                    AnimatedContent(
                        targetState = tabState.value,
                        transitionSpec = {
                            val forward = targetState.ordinal > initialState.ordinal
                            (
                                slideInHorizontally(
                                    initialOffsetX = { if (forward) it else -it },
                                    animationSpec = tween(250)
                                ) + fadeIn(tween(250))
                            ) togetherWith (
                                slideOutHorizontally(
                                    targetOffsetX = { if (forward) -it else it },
                                    animationSpec = tween(250)
                                ) + fadeOut(tween(250))
                            )
                        },
                        label = "tab-anim"
                    ) { tab ->
                        when (tab) {
                            DeenTab.PRAYER -> PrayerTimesScreen()
                            DeenTab.HIJRI -> HijriCalendarScreen()
                            DeenTab.QIBLA -> QiblaCompassScreen()
                            DeenTab.TASBIH -> TasbihScreen()
                            DeenTab.ZAKAT -> ZakatCalculatorScreen()
                        }
                    }
        
                    if (showAutoSilentDialog.value) {
                        AutoSilentQuickDialog(onDismiss = { showAutoSilentDialog.value = false })
                    }
                    if (showEditTimesDialog.value) {
                        EditPrayerTimesDialog(onDismiss = { showEditTimesDialog.value = false })
                    }
                }
            }
        }
    }
}

// ============== CHROME (Top bar, Bottom bar, Background) ==============

@Composable
private fun TopBar(
    current: DeenTab,
    onAutoSilentClick: () -> Unit,
    onEditTimesClick: () -> Unit,
    onToggleLanguage: () -> Unit
) {
    val S = LocalStrings.current
    val ctx = LocalContext.current
    val autoSilentActive = AutoSilentPrefs.isEnabled(ctx) && !AutoSilentPrefs.isSuspended(ctx)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CrescentStarLogo(iconSize = 28.dp, color = MaterialTheme.colorScheme.secondary)
            Spacer(Modifier.size(10.dp))
            Text(
                text = when (current) {
                    DeenTab.PRAYER -> S.prayerTimes
                    DeenTab.HIJRI -> S.hijriCalendar
                    DeenTab.QIBLA -> S.qiblaCompass
                    DeenTab.TASBIH -> S.tasbih
                    DeenTab.ZAKAT -> S.zakatCalculator
                },
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            // Quick Auto Silent entry
            Icon(
                imageVector = Icons.Filled.NotificationsOff,
                contentDescription = "Auto silent",
                tint = if (autoSilentActive) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.06f))
                    .padding(6.dp)
                    .clickableNoRipple { onAutoSilentClick() }
            )
            Spacer(Modifier.size(8.dp))
            // Edit times entry
            TextButton(onClick = onEditTimesClick) {
                Text(if (LocalLang.current == Lang.EN) "Edit Times" else "সময় সম্পাদনা")
            }
            Spacer(Modifier.size(8.dp))
            LanguageToggle(onToggle = onToggleLanguage)
        }
    }
}

@Composable
private fun BottomNav(tabState: MutableState<DeenTab>) {
    val itemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.secondary,
        selectedTextColor = MaterialTheme.colorScheme.secondary
    )
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
    ) {
        @Composable
        fun scaledIcon(selected: Boolean, content: @Composable () -> Unit) {
            val scale = animateFloatAsState(targetValue = if (selected) 1.18f else 1f, label = "nav-scale").value
            Box(Modifier.scale(scale)) { content() }
        }

        NavigationBarItem(
            selected = tabState.value == DeenTab.PRAYER,
            onClick = { tabState.value = DeenTab.PRAYER },
            icon = { scaledIcon(tabState.value == DeenTab.PRAYER) { Icon(Icons.Filled.AccessTime, contentDescription = "Prayer") } },
            label = null,
            alwaysShowLabel = false,
            colors = itemColors
        )
        NavigationBarItem(
            selected = tabState.value == DeenTab.HIJRI,
            onClick = { tabState.value = DeenTab.HIJRI },
            icon = { scaledIcon(tabState.value == DeenTab.HIJRI) { Icon(Icons.Filled.CalendarMonth, contentDescription = "Hijri") } },
            label = null,
            alwaysShowLabel = false,
            colors = itemColors
        )
        NavigationBarItem(
            selected = tabState.value == DeenTab.QIBLA,
            onClick = { tabState.value = DeenTab.QIBLA },
            icon = { scaledIcon(tabState.value == DeenTab.QIBLA) { Icon(Icons.Filled.Explore, contentDescription = "Qibla") } },
            label = null,
            alwaysShowLabel = false,
            colors = itemColors
        )
        NavigationBarItem(
            selected = tabState.value == DeenTab.TASBIH,
            onClick = { tabState.value = DeenTab.TASBIH },
            icon = { scaledIcon(tabState.value == DeenTab.TASBIH) { Icon(Icons.Filled.FilterVintage, contentDescription = "Tasbih") } },
            label = null,
            alwaysShowLabel = false,
            colors = itemColors
        )
        NavigationBarItem(
            selected = tabState.value == DeenTab.ZAKAT,
            onClick = { tabState.value = DeenTab.ZAKAT },
            icon = { scaledIcon(tabState.value == DeenTab.ZAKAT) { Icon(Icons.Filled.Calculate, contentDescription = "Zakat") } },
            label = null,
            alwaysShowLabel = false,
            colors = itemColors
        )
    }
}

@Composable
private fun LanguageToggle(onToggle: () -> Unit) {
    val lang = LocalLang.current
    val S = LocalStrings.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
    ) {
        TextButton(
            onClick = { if (lang != Lang.BN) onToggle() },
            modifier = Modifier
                .background(if (lang == Lang.BN) MaterialTheme.colorScheme.secondary else Color.Transparent)
                .clip(RoundedCornerShape(topStart = 50.dp, bottomStart = 50.dp))
                .padding(horizontal = 10.dp, vertical = 2.dp)
        ) {
            Text(
                S.languageBn,
                color = if (lang == Lang.BN) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface
            )
        }
        TextButton(
            onClick = { if (lang != Lang.EN) onToggle() },
            modifier = Modifier
                .background(if (lang == Lang.EN) MaterialTheme.colorScheme.secondary else Color.Transparent)
                .clip(RoundedCornerShape(topEnd = 50.dp, bottomEnd = 50.dp))
                .padding(horizontal = 10.dp, vertical = 2.dp)
        ) {
            Text(
                S.languageEn,
                color = if (lang == Lang.EN) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun DeenBackground() {
    val dark = MaterialTheme.colorScheme.background == DeenPalette.Night || MaterialTheme.colorScheme.background == DeenDarkColors.background
    val grad = if (dark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0C1F0E),
                Color(0xFF0A140A)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFEFFAF0),
                Color(0xFFFFFFFF)
            )
        )
    }

    Box(modifier = Modifier
        .fillMaxSize()
        .background(grad)
    ) {
        // Faint geometric pattern
        val patternColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.06f)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cell = 48.dp.toPx()
            val rows = (size.height / cell).toInt() + 1
            val cols = (size.width / cell).toInt() + 1
            for (r in 0..rows) {
                for (c in 0..cols) {
                    val cx = c * cell + cell / 2
                    val cy = r * cell + cell / 2
                    drawIslamicStar(Offset(cx, cy), cell * 0.25f, patternColor, stroke = true)
                }
            }
        }
    }
}

private fun DrawScope.drawIslamicStar(center: Offset, radius: Float, color: Color, stroke: Boolean = false) {
    val path = Path()
    val points = 8
    for (i in 0..points) {
        val angle = Math.PI * 2 * (i.toDouble() / points)
        val x = center.x + (radius * kotlin.math.cos(angle)).toFloat()
        val y = center.y + (radius * kotlin.math.sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    if (stroke) drawPath(path, color = color, style = Stroke(width = 1.dp.toPx()))
    else drawPath(path, color = color)
}

@Composable
private fun CrescentStarLogo(iconSize: Dp, color: Color) {
    // Capture theme color outside draw scope to avoid @Composable access inside Canvas
    val surfaceColor = MaterialTheme.colorScheme.surface
    Canvas(modifier = Modifier.size(iconSize)) {
        // Crescent
        drawCircle(color = color, radius = size.minDimension / 2.2f, center = center)
        drawCircle(
            color = surfaceColor,
            radius = size.minDimension / 2.6f,
            center = Offset(center.x + size.minDimension / 6f, center.y - size.minDimension / 10f)
        )
        // Star
        val starCenter = Offset(center.x + size.minDimension / 3.5f, center.y - size.minDimension / 4f)
        drawIslamicStar(starCenter, size.minDimension / 8f, color)
    }
}

// ============== SCREENS ==============

@Composable
private fun PrayerTimesScreen() {
    val S = LocalStrings.current
    val reminderEnabled = remember { mutableStateOf(true) }
    val ctx = LocalContext.current

    // Cache current language once for formatting below; keep helper non-@Composable
    val lang = LocalLang.current
    fun timeLabelLocal(millis: Long): String {
        val fmt = SimpleDateFormat(
            "hh:mm a",
            if (lang == Lang.EN) JLocale.ENGLISH else JLocale("bn", "BD")
        )
        val t = fmt.format(Date(millis))
        return if (lang == Lang.EN) t else toBnDigits(t.replace("AM", "এএম").replace("PM", "পিএম"))
    }

    val providerTimes = remember {
        PrayerTimeProvider.getTodayPrayerTimes(ctx)
    }
    // Build header/reminder helpers (clean)
    val nameByIdx = mapOf(
        0 to S.fajr, 1 to S.dhuhr, 2 to S.asr, 3 to S.maghrib, 4 to S.isha, 5 to S.jummah
    )
    val nextPair = ReminderManager.nextPrayerToday(ctx)
    val nextName = nextPair?.first?.let { nameByIdx[it] } ?: S.prayerTimes
    val lineRot = ReminderManager.randomLine(ctx)
    val nowText = run {
        val df = SimpleDateFormat(
            "EEE, d MMM yyyy • hh:mm a",
            if (lang == Lang.EN) JLocale.ENGLISH else JLocale("bn", "BD")
        )
        val t = df.format(Date())
        if (lang == Lang.EN) t else toBnDigits(t.replace("AM", "এএম").replace("PM", "পিএম"))
    }
    val times = providerTimes.map { (idx, start) ->
        Triple(nameByIdx[idx] ?: "-", timeLabelLocal(start), Icons.Filled.AccessTime)
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Spacer(Modifier.height(8.dp))

        // Header card: date/time and next prayer
        ElevatedCard(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)),
            elevation = CardDefaults.elevatedCardElevation(2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(text = nowText, style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (LocalLang.current==Lang.EN) "Next: $nextName" else "পরবর্তী: $nextName",
                    style = MaterialTheme.typography.titleLarge.copy(color = MaterialTheme.colorScheme.primary)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Prayer Reminder Card (10-min before, rotating line)
        val np = nextPair
        if (np != null) {
            val remaining = np.second - System.currentTimeMillis()
            val mins = (remaining / 60000L).coerceAtLeast(0)
            val minsStr = if (LocalLang.current==Lang.EN) mins.toString() else toBnDigits(mins.toString())
            ElevatedCard(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)),
                elevation = CardDefaults.elevatedCardElevation(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                                    MaterialTheme.colorScheme.surface
                                )
                            )
                        )
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (LocalLang.current==Lang.EN) "Prayer in $minsStr min" else "$minsStr মিনিটে নামাজ",
                        style = MaterialTheme.typography.headlineMedium.copy(color = MaterialTheme.colorScheme.primary)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = lineRot,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        times.forEach { (name, time, icon) ->
            ElevatedCard(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                ),
                elevation = CardDefaults.elevatedCardElevation(3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.size(12.dp))
                        Text(name, style = MaterialTheme.typography.titleLarge)
                    }
                    Text(
                        time,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(S.reminders, style = MaterialTheme.typography.titleLarge)
            Switch(
                checked = reminderEnabled.value,
                onCheckedChange = { reminderEnabled.value = it },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onSecondary,
                    checkedTrackColor = MaterialTheme.colorScheme.secondary
                )
            )
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { /* Mock refresh – times are static for offline UI mockup */ },
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
        ) {
            Text(S.refreshTimes)
        }
    }
}

@Composable
private fun HijriCalendarScreen() {
    val S = LocalStrings.current
    val todayGregorian = if (LocalLang.current == Lang.EN) "9 Aug 2025" else toBnDigits("9 Aug 2025")
    val todayHijri = if (LocalLang.current == Lang.EN) "3 Safar 1447" else toBnDigits("3 সফর ১৪৪৭")
    val daysOfWeekEN = listOf("Sun","Mon","Tue","Wed","Thu","Fri","Sat")
    val daysOfWeekBN = listOf("রবি","সোম","মঙ্গল","বুধ","বৃহ","শুক্র","শনি")
    val daysOfWeek = if (LocalLang.current == Lang.EN) daysOfWeekEN else daysOfWeekBN

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        ElevatedCard(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)),
            elevation = CardDefaults.elevatedCardElevation(3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(S.today, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(6.dp))
                Text("${S.gregorian}: $todayGregorian", color = MaterialTheme.colorScheme.primary)
                Text("${S.hijri}: $todayHijri", color = MaterialTheme.colorScheme.secondary)
            }
        }

        Spacer(Modifier.height(16.dp))

        // Today panel - three dates emphasized
        Text(
            text = if (LocalLang.current == Lang.EN) "Today" else "আজ",
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = "${if (LocalLang.current == Lang.EN) "Gregorian" else "গ্রেগরিয়ান"}: $todayGregorian",
            style = MaterialTheme.typography.titleLarge.copy(color = MaterialTheme.colorScheme.primary)
        )
        Text(
            text = "${S.hijri}: $todayHijri",
            style = MaterialTheme.typography.titleLarge.copy(color = MaterialTheme.colorScheme.secondary)
        )
        Text(
            text = if (LocalLang.current == Lang.EN) "Bangla: ${toBnDigits("25 শ্রাবণ ১৪৩২")}" else "বাংলা: ${toBnDigits("২৫ শ্রাবণ ১৪৩২")}",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(Modifier.height(12.dp))

        // Month header
        Text(
            text = if (LocalLang.current == Lang.EN) "Safar 1447" else "সফর ১৪৪৭",
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = if (LocalLang.current == Lang.EN) "Equivalent: August 2025" else "সমমান: আগস্ট ২০২৫",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )

        Spacer(Modifier.height(10.dp))

        // Days of week row
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            daysOfWeek.forEach { d ->
                Text(
                    d,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    color = if (d.startsWith("Fri") || d == "শুক্র") MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        // Simple mock 6x7 grid with 1..30 and highlight "today" at 9 + major dates
        val totalCells = 42
        val startOffset = 5 // mock start weekday
        val daysInMonth = 30
        val eventDays = setOf(1, 10, 12, 27) // Mock: highlight some notable Islamic dates
        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            content = {
                items(totalCells) { index ->
                    val day = index - startOffset + 1
                    val isValid = day in 1..daysInMonth
                    val isToday = day == 9
                    val isEvent = isValid && day in eventDays
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                when {
                                    isToday -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)
                                    else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
                                }
                            )
                            .padding(vertical = 10.dp)
                    ) {
                        if (isValid) {
                            Text(
                                text = day.toString(),
                                modifier = Modifier.align(Alignment.Center),
                                color = if (isToday) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface
                            )
                            if (isEvent) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.secondary)
                                )
                            }
                        }
                    }
                }
            }
        )
    }
}

@Composable
private fun QiblaCompassScreen() {
    val S = LocalStrings.current
    val qiblaBearing = 293.0f // Dhaka default; replace with location-based bearing if available
    val rotationAnim by rememberInfiniteTransition(label = "stars")
        .animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(120000, easing = LinearEasing)),
            label = "rot"
        )

    // Live azimuth from sensors
    val ctx = LocalContext.current
    val azimuthState = remember { mutableFloatStateOf(0f) }
    DisposableEffect(Unit) {
        val sm = ctx.getSystemService(android.content.Context.SENSOR_SERVICE) as SensorManager
        val acc = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val mag = sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        val gravity = FloatArray(3)
        val geomag = FloatArray(3)
        val R = FloatArray(9)
        val I = FloatArray(9)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomag, 0, 3)
                    }
                }
                if (SensorManager.getRotationMatrix(R, I, gravity, geomag)) {
                    val orientation = FloatArray(3)
                    SensorManager.getOrientation(R, orientation)
                    val azimuth = Math.toDegrees(orientation[0].toDouble()).toFloat()
                    azimuthState.floatValue = (azimuth + 360f) % 360f
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        sm.registerListener(listener, acc, SensorManager.SENSOR_DELAY_UI)
        sm.registerListener(listener, mag, SensorManager.SENSOR_DELAY_UI)
        onDispose {
            sm.unregisterListener(listener)
        }
    }

    // Capture colors outside Canvas to avoid @Composable access in draw scope
    val ringColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
    val tickColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
    val arrowColor = MaterialTheme.colorScheme.secondary
    val kaabaColor = MaterialTheme.colorScheme.primary
    val starsColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .size(280.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier
                .size(260.dp)
                .rotate(0f)) {
                // Outer ring
                drawCircle(
                    color = ringColor,
                    radius = size.minDimension / 2 - 6.dp.toPx(),
                    style = Stroke(width = 6.dp.toPx())
                )
                // Direction ticks
                val center = Offset(size.width / 2, size.height / 2)
                val r = size.minDimension / 2 - 16.dp.toPx()
                for (deg in 0 until 360 step 15) {
                    val rad = Math.toRadians(deg.toDouble()).toFloat()
                    val x1 = center.x + r * kotlin.math.cos(rad)
                    val y1 = center.y + r * kotlin.math.sin(rad)
                    val len = if (deg % 45 == 0) 18.dp.toPx() else 10.dp.toPx()
                    val x2 = center.x + (r - len) * kotlin.math.cos(rad)
                    val y2 = center.y + (r - len) * kotlin.math.sin(rad)
                    drawLine(
                        color = tickColor,
                        start = Offset(x1, y1),
                        end = Offset(x2, y2),
                        strokeWidth = 2.dp.toPx()
                    )
                }
            }
            // Qibla Arrow
            Box(
                modifier = Modifier
                    .size(220.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        // Rotate arrow by (qibla - azimuth)
                        .rotate(qiblaBearing - azimuthState.floatValue)
                ) {
                    val center = Offset(size.width / 2, size.height / 2)
                    val path = Path()
                    val shaftLen = size.minDimension * 0.34f
                    val headLen = size.minDimension * 0.10f
                    val width = size.minDimension * 0.06f
                    // Arrow shaft
                    path.moveTo(center.x - width / 2, center.y)
                    path.lineTo(center.x - width / 2, center.y - shaftLen)
                    path.lineTo(center.x - width, center.y - shaftLen)
                    path.lineTo(center.x, center.y - shaftLen - headLen)
                    path.lineTo(center.x + width, center.y - shaftLen)
                    path.lineTo(center.x + width / 2, center.y - shaftLen)
                    path.lineTo(center.x + width / 2, center.y)
                    path.close()
                    drawPath(path, color = arrowColor)
                    // Kaaba tip icon (small square)
                    drawRect(
                        color = kaabaColor,
                        topLeft = Offset(center.x - 10.dp.toPx(), center.y - shaftLen - headLen - 10.dp.toPx()),
                        size = Size(20.dp.toPx(), 20.dp.toPx())
                    )
                }
            }

            // Subtle rotating stars background inside compass
            Canvas(
                modifier = Modifier
                    .size(160.dp)
                    .rotate(rotationAnim)
            ) {
                val center = Offset(size.width / 2, size.height / 2)
                val color = starsColor
                for (i in 0..6) {
                    val angle = (i * 360f / 7f)
                    val rad = Math.toRadians(angle.toDouble()).toFloat()
                    val r = size.minDimension * 0.32f
                    val cx = center.x + r * kotlin.math.cos(rad)
                    val cy = center.y + r * kotlin.math.sin(rad)
                    drawIslamicStar(Offset(cx, cy), size.minDimension * 0.06f, color)
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Text("${S.bearing}: ${String.format("%.1f", qiblaBearing)}°", style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
private fun TasbihScreen() {
    val S = LocalStrings.current
    val count = remember { mutableIntStateOf(0) }
    val anim by rememberInfiniteTransition(label = "beads")
        .animateFloat(0f, 360f, animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing)), label = "beads-rot")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .size(220.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)),
            contentAlignment = Alignment.Center
        ) {
            // Bead animation
            val beadColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)
            Canvas(modifier = Modifier
                .matchParentSize()
                .rotate(anim)
            ) {
                val center = Offset(size.width / 2, size.height / 2)
                val r = size.minDimension * 0.38f
                for (i in 0 until 18) {
                    val angle = Math.toRadians((i * 20).toDouble()).toFloat()
                    val cx = center.x + r * kotlin.math.cos(angle)
                    val cy = center.y + r * kotlin.math.sin(angle)
                    drawCircle(
                        color = beadColor,
                        radius = size.minDimension * 0.03f,
                        center = Offset(cx, cy)
                    )
                }
            }
            Text(
                text = "${count.intValue}",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 68.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(Modifier.height(16.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Decrement on the left (smaller)
            Button(
                onClick = { if (count.intValue > 0) count.intValue-- },
                modifier = Modifier
                    .weight(1f)
                    .height(64.dp)
                    .clip(RoundedCornerShape(18.dp))
            ) {
                Text("-  ${S.decrement}", fontSize = 20.sp)
            }
            // Increment on the right (bigger and easier to reach)
            Button(
                onClick = { count.intValue++ },
                modifier = Modifier
                    .weight(1.4f)
                    .height(72.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                Text("+  ${S.increment}", fontSize = 22.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = { count.intValue = 0 },
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
        ) { Text(S.reset) }
    }
}

@Composable
private fun ZakatCalculatorScreen() {
    val S = LocalStrings.current

    val gold = remember { mutableStateOf("") }
    val silver = remember { mutableStateOf("") }
    val cash = remember { mutableStateOf("") }
    val assets = remember { mutableStateOf("") }
    val result = remember { mutableFloatStateOf(0f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedInput(label = S.gold, state = gold, modifier = Modifier.weight(1f))
            OutlinedInput(label = S.silver, state = silver, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedInput(label = S.cash, state = cash, modifier = Modifier.weight(1f))
            OutlinedInput(label = S.assets, state = assets, modifier = Modifier.weight(1f))
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                val g = gold.value.toFloatOrNull() ?: 0f
                val s = silver.value.toFloatOrNull() ?: 0f
                val c = cash.value.toFloatOrNull() ?: 0f
                val a = assets.value.toFloatOrNull() ?: 0f
                val total = g + s + c + a
                result.floatValue = total * 0.025f
            },
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
        ) {
            Text(S.calculate)
        }

        Spacer(Modifier.height(16.dp))
        ElevatedCard(
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.18f)
            ),
            elevation = CardDefaults.elevatedCardElevation(2.dp),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(S.zakatResult, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = String.format("%,.2f", result.floatValue),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    S.zakatQuote,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontStyle = FontStyle.Italic
                    ),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
private fun AutoSilentSettingsCard() {
    val S = LocalStrings.current
    val ctx = LocalContext.current
    val nm = ctx.getSystemService(android.content.Context.NOTIFICATION_SERVICE) as NotificationManager
    val enabledState = remember { mutableStateOf(AutoSilentPrefs.isEnabled(ctx)) }
    val defaultDuration = remember { mutableStateOf(AutoSilentPrefs.getDefaultDuration(ctx, 20).toString()) }
    val perFajr = remember { mutableStateOf(AutoSilentPrefs.prefs(ctx).getInt(AutoSilentPrefs.KEY_PER_PRAYER_FAJR, 20).toString()) }
    val perDhuhr = remember { mutableStateOf(AutoSilentPrefs.prefs(ctx).getInt(AutoSilentPrefs.KEY_PER_PRAYER_DHUHR, 20).toString()) }
    val perAsr = remember { mutableStateOf(AutoSilentPrefs.prefs(ctx).getInt(AutoSilentPrefs.KEY_PER_PRAYER_ASR, 20).toString()) }
    val perMaghrib = remember { mutableStateOf(AutoSilentPrefs.prefs(ctx).getInt(AutoSilentPrefs.KEY_PER_PRAYER_MAGHRIB, 20).toString()) }
    val perIsha = remember { mutableStateOf(AutoSilentPrefs.prefs(ctx).getInt(AutoSilentPrefs.KEY_PER_PRAYER_ISHA, 20).toString()) }
    val perJummah = remember { mutableStateOf(AutoSilentPrefs.prefs(ctx).getInt(AutoSilentPrefs.KEY_PER_PRAYER_JUMMAH, 40).toString()) }
    val suspended = remember { mutableStateOf(AutoSilentPrefs.isSuspended(ctx)) }

    ElevatedCard(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)),
        elevation = CardDefaults.elevatedCardElevation(3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(S.autoSilentTitle, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(6.dp))
            Text(S.autoSilentDesc, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f))

            Spacer(Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(S.autoSilentEnableLabel, style = MaterialTheme.typography.bodyLarge)
                Switch(checked = enabledState.value, onCheckedChange = {
                    enabledState.value = it
                    AutoSilentPrefs.setEnabled(ctx, it)
                })
            }

            Spacer(Modifier.height(8.dp))
            if (!nm.isNotificationPolicyAccessGranted) {
                Text(S.autoSilentPermissionExplain, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(6.dp))
                Button(
                    onClick = {
                        ctx.startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(S.autoSilentGrantPermission) }
                Spacer(Modifier.height(8.dp))
            }

            Text(S.autoSilentDurationLabel, style = MaterialTheme.typography.bodyLarge)
            TextField(
                value = defaultDuration.value,
                onValueChange = { v -> if (v.length <= 3 && v.all { it.isDigit() }) defaultDuration.value = v },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
            )

            Spacer(Modifier.height(8.dp))
            Text(S.autoSilentPerPrayer, style = MaterialTheme.typography.bodyLarge)

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                TextField(
                    value = perFajr.value, onValueChange = { if (it.all(Char::isDigit)) perFajr.value = it },
                    label = { Text(S.fajr) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                )
                TextField(
                    value = perDhuhr.value, onValueChange = { if (it.all(Char::isDigit)) perDhuhr.value = it },
                    label = { Text(S.dhuhr) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                TextField(
                    value = perAsr.value, onValueChange = { if (it.all(Char::isDigit)) perAsr.value = it },
                    label = { Text(S.asr) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                )
                TextField(
                    value = perMaghrib.value, onValueChange = { if (it.all(Char::isDigit)) perMaghrib.value = it },
                    label = { Text(S.maghrib) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                TextField(
                    value = perIsha.value, onValueChange = { if (it.all(Char::isDigit)) perIsha.value = it },
                    label = { Text(S.isha) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                )
                TextField(
                    value = perJummah.value, onValueChange = { if (it.all(Char::isDigit)) perJummah.value = it },
                    label = { Text(S.jummah) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                )
            }

            Spacer(Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(S.suspendToday)
                Switch(checked = suspended.value, onCheckedChange = {
                    suspended.value = it
                    AutoSilentPrefs.setSuspended(ctx, it)
                })
            }

            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        val p = AutoSilentPrefs.prefs(ctx).edit()
                        val def = defaultDuration.value.toIntOrNull() ?: 20
                        p.putInt(AutoSilentPrefs.KEY_DEFAULT_DURATION, def)
                        p.putInt(AutoSilentPrefs.KEY_PER_PRAYER_FAJR, perFajr.value.toIntOrNull() ?: def)
                        p.putInt(AutoSilentPrefs.KEY_PER_PRAYER_DHUHR, perDhuhr.value.toIntOrNull() ?: def)
                        p.putInt(AutoSilentPrefs.KEY_PER_PRAYER_ASR, perAsr.value.toIntOrNull() ?: def)
                        p.putInt(AutoSilentPrefs.KEY_PER_PRAYER_MAGHRIB, perMaghrib.value.toIntOrNull() ?: def)
                        p.putInt(AutoSilentPrefs.KEY_PER_PRAYER_ISHA, perIsha.value.toIntOrNull() ?: def)
                        p.putInt(AutoSilentPrefs.KEY_PER_PRAYER_JUMMAH, perJummah.value.toIntOrNull() ?: 40)
                        p.apply()
                        // Reschedule for today
                        val durations = AutoSilentPrefs.getPerPrayerDurations(ctx, def)
                        val times = PrayerTimeProvider.getTodayPrayerTimes(ctx)
                        AutoSilentScheduler.scheduleForDay(ctx, times, def, durations)
                        // Also schedule 10-min reminders
                        ReminderManager.scheduleToday(ctx)
                    },
                    modifier = Modifier.weight(1f)
                ) { Text(S.save) }

                Button(
                    onClick = {
                        val def = AutoSilentPrefs.getDefaultDuration(ctx, 20)
                        val durations = AutoSilentPrefs.getPerPrayerDurations(ctx, def)
                        val times = PrayerTimeProvider.getTodayPrayerTimes(ctx)
                        AutoSilentScheduler.scheduleForDay(ctx, times, def, durations)
                        // And reminders
                        ReminderManager.scheduleToday(ctx)
                    },
                    modifier = Modifier.weight(1f)
                ) { Text(S.scheduleToday) }
            }
        }
    }
}

@Composable
private fun OutlinedInput(label: String, state: MutableState<String>, modifier: Modifier = Modifier) {
    TextField(
        value = state.value,
        onValueChange = { state.value = it },
        label = { Text(label) },
        singleLine = true,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
    )
}

// ============== Helpers & Dialogs ==============
private fun toBnDigits(s: String): String {
    val en = charArrayOf('0','1','2','3','4','5','6','7','8','9')
    val bn = arrayOf('০','১','২','৩','৪','৫','৬','৭','৮','৯')
    var out = StringBuilder()
    s.forEach { ch ->
        val idx = en.indexOf(ch)
        out.append(if (idx >= 0) bn[idx] else ch)
    }
    return out.toString()
}

@Composable
private fun AutoSilentQuickDialog(onDismiss: () -> Unit) {
    val S = LocalStrings.current
    val ctx = LocalContext.current
    val nm = ctx.getSystemService(android.content.Context.NOTIFICATION_SERVICE) as NotificationManager
    val enabled = remember { mutableStateOf(AutoSilentPrefs.isEnabled(ctx)) }
    val modeAuto = remember { mutableStateOf(true) } // auto by prayer times vs manual
    val minutes = remember { mutableStateOf("30") }
    val jummahMinutes = remember { mutableStateOf("60") }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(S.autoSilentTitle) },
        text = {
            Column {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(S.autoSilentEnableLabel)
                    Switch(checked = enabled.value, onCheckedChange = {
                        enabled.value = it
                        AutoSilentPrefs.setEnabled(ctx, it)
                    })
                }
                Spacer(Modifier.height(8.dp))
                Row {
                    TextButton(
                        onClick = { modeAuto.value = true },
                        modifier = Modifier.weight(1f)
                    ) { Text(if (LocalLang.current == Lang.EN) "Automatic" else "স্বয়ংক্রিয়") }
                    TextButton(
                        onClick = { modeAuto.value = false },
                        modifier = Modifier.weight(1f)
                    ) { Text(if (LocalLang.current == Lang.EN) "Manual" else "ম্যানুয়াল") }
                }
                Spacer(Modifier.height(8.dp))

                if (!nm.isNotificationPolicyAccessGranted) {
                    Text(S.autoSilentPermissionExplain, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(6.dp))
                    Button(onClick = {
                        ctx.startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }) { Text(S.autoSilentGrantPermission) }
                }

                if (modeAuto.value) {
                    Text(S.autoSilentDurationLabel)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextField(
                            value = minutes.value,
                            onValueChange = { v -> if (v.all { it.isDigit() }) minutes.value = v },
                            label = { Text(if (LocalLang.current == Lang.EN) "Default" else "ডিফল্ট") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        TextField(
                            value = jummahMinutes.value,
                            onValueChange = { v -> if (v.all { it.isDigit() }) jummahMinutes.value = v },
                            label = { Text(S.jummah) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Text(if (LocalLang.current == Lang.EN) "Manual Silent (minutes)" else "ম্যানুয়াল সাইলেন্ট (মিনিট)")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(10,15,20,30,40,50,60,120,180,240).forEach { m ->
                            TextButton(onClick = { minutes.value = m.toString() }) { Text(if (LocalLang.current==Lang.EN) "$m" else toBnDigits("$m")) }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (modeAuto.value) {
                    val def = minutes.value.toIntOrNull() ?: 30
                    val jum = jummahMinutes.value.toIntOrNull() ?: 60
                    val p = AutoSilentPrefs.prefs(ctx).edit()
                    p.putInt(AutoSilentPrefs.KEY_DEFAULT_DURATION, def)
                    p.putInt(AutoSilentPrefs.KEY_PER_PRAYER_JUMMAH, jum)
                    p.apply()
                    val durations = AutoSilentPrefs.getPerPrayerDurations(ctx, def)
                    val times = PrayerTimeProvider.getTodayPrayerTimes(ctx)
                    AutoSilentScheduler.scheduleForDay(ctx, times, def, durations)
                } else {
                    val now = System.currentTimeMillis()
                    val dur = (minutes.value.toIntOrNull() ?: 30) * 60 * 1000L
                    // Schedule immediate silent window
                    val times = listOf(0 to now) // dummy idx
                    AutoSilentScheduler.scheduleForDay(ctx, times, (dur/60000).toInt(), emptyMap())
                }
                onDismiss()
            }) { Text(S.save) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(if (LocalLang.current == Lang.EN) "Close" else "বন্ধ করুন") } }
    )
}

@Composable
private fun EditPrayerTimesDialog(onDismiss: () -> Unit) {
    val S = LocalStrings.current
    val ctx = LocalContext.current
    val fields = remember {
        mutableStateOf(
            mutableMapOf(
                0 to (AutoSilentPrefs.getOverrideTime(ctx, 0) ?: "04:15"),
                1 to (AutoSilentPrefs.getOverrideTime(ctx, 1) ?: "12:03"),
                2 to (AutoSilentPrefs.getOverrideTime(ctx, 2) ?: "15:34"),
                3 to (AutoSilentPrefs.getOverrideTime(ctx, 3) ?: "18:42"),
                4 to (AutoSilentPrefs.getOverrideTime(ctx, 4) ?: "19:58"),
                5 to (AutoSilentPrefs.getOverrideTime(ctx, 5) ?: "13:15")
            )
        )
    }
    fun label(idx: Int) = when (idx) {
        0 -> S.fajr; 1 -> S.dhuhr; 2 -> S.asr; 3 -> S.maghrib; 4 -> S.isha; else -> S.jummah
    }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (LocalLang.current == Lang.EN) "Edit Prayer Times (HH:mm)" else "নামাজের সময় সম্পাদনা (HH:mm)") },
        text = {
            Column {
                listOf(0,1,2,3,4,5).forEach { idx ->
                    TextField(
                        value = fields.value[idx] ?: "",
                        onValueChange = { v -> if (v.length <= 5) fields.value[idx] = v },
                        label = { Text(label(idx)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    )
                }
                Text(
                    if (LocalLang.current == Lang.EN) "24-hour format HH:mm" else "২৪-ঘণ্টা ফরম্যাট HH:mm",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                fields.value.forEach { (idx, v) -> AutoSilentPrefs.setOverrideTime(ctx, idx, v) }
                onDismiss()
            }) { Text(if (LocalLang.current == Lang.EN) "Save" else "সংরক্ষণ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(if (LocalLang.current == Lang.EN) "Close" else "বন্ধ করুন") } }
    )
}

 // Simple clickable without ripple for icon background chip
 @Composable
 private fun Modifier.clickableNoRipple(onClick: () -> Unit): Modifier =
     this.clickable(indication = null, interactionSource = MutableInteractionSource()) { onClick() }

// Onboarding overlay (3–4 slides)
@Composable
private fun OnboardingOverlay(onFinish: () -> Unit) {
    val S = LocalStrings.current
    val step = remember { mutableIntStateOf(0) }
    val titles = listOf(S.tutorialTitle1, S.tutorialTitle2, S.tutorialTitle3, S.tutorialTitle4)
    val bodies = listOf(S.tutorialBody1, S.tutorialBody2, S.tutorialBody3, S.tutorialBody4)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.4f)),
        contentAlignment = Alignment.Center
    ) {
        ElevatedCard(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.elevatedCardElevation(6.dp),
            modifier = Modifier
                .fillMaxWidth(0.9f)
        ) {
            Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(titles[step.intValue], style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(8.dp))
                Text(bodies[step.intValue], style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = onFinish) { Text(S.tutorialSkip) }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        repeat(titles.size) { i ->
                            Box(
                                modifier = Modifier
                                    .size(if (i == step.intValue) 10.dp else 8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (i == step.intValue) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                                    )
                            )
                            Spacer(Modifier.size(4.dp))
                        }
                    }
                    TextButton(onClick = {
                        if (step.intValue < titles.lastIndex) step.intValue++ else onFinish()
                    }) { Text(if (step.intValue < titles.lastIndex) S.tutorialNext else S.tutorialDone) }
                }
            }
        }
    }
}
@Preview(showBackground = true, name = "EN Light")
@Composable
fun PreviewDeenCompanion_En_Light() {
    DeenCompanionApp(initialLang = Lang.EN, forceDark = false)
}

@Preview(showBackground = true, name = "BN Light")
@Composable
fun PreviewDeenCompanion_Bn_Light() {
    DeenCompanionApp(initialLang = Lang.BN, forceDark = false)
}

@Preview(showBackground = true, name = "EN Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun PreviewDeenCompanion_En_Dark() {
    DeenCompanionApp(initialLang = Lang.EN, forceDark = true)
}

@Preview(showBackground = true, name = "BN Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun PreviewDeenCompanion_Bn_Dark() {
    DeenCompanionApp(initialLang = Lang.BN, forceDark = true)
}