package com.alforjadigital.ultimatealarm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.BeachAccess
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.alforjadigital.ultimatealarm.core.designsystem.UltimateAlarmTheme
import com.alforjadigital.ultimatealarm.diagnostics.DiagnosticsScreen
import com.alforjadigital.ultimatealarm.feature.alarms.AlarmEditorScreen
import com.alforjadigital.ultimatealarm.feature.alarms.AlarmEditorViewModel
import com.alforjadigital.ultimatealarm.feature.alarms.AlarmListScreen
import com.alforjadigital.ultimatealarm.feature.alarms.ExceptionsScreen
import com.alforjadigital.ultimatealarm.feature.alarms.TAG_ADD_ALARM
import com.alforjadigital.ultimatealarm.feature.alarms.VacationsScreen
import com.alforjadigital.ultimatealarm.feature.backup.BackupScreen
import com.alforjadigital.ultimatealarm.feature.clock.StopwatchScreen
import com.alforjadigital.ultimatealarm.feature.clock.TimerScreen
import com.alforjadigital.ultimatealarm.feature.onboarding.OnboardingScreen
import com.alforjadigital.ultimatealarm.feature.onboarding.OnboardingStore
import com.alforjadigital.ultimatealarm.feature.ringing.Rescheduler
import com.alforjadigital.ultimatealarm.settings.HolidaySettingsScreen
import com.alforjadigital.ultimatealarm.settings.SettingsScreen
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            UltimateAlarmTheme {
                // Test tags as resource ids: lets UI Automator (store screenshots, scripts/screenshots.sh) find buttons.
                // A themed surface under every screen: without it, screens with no Scaffold showed the dark window background.
                Surface(Modifier.fillMaxSize().semantics { testTagsAsResourceId = true }, color = MaterialTheme.colorScheme.background) { AppNavHost() }
            }
        }
    }
}

private object Routes {
    const val MAIN = "main"
    const val EDITOR = "editor/{${AlarmEditorViewModel.ARG_ALARM_ID}}"
    const val DIAGNOSTICS = "diagnostics"
    const val SETTINGS = "settings"
    const val HOLIDAYS = "settings/holidays"
    const val VACATIONS = "vacations"
    const val BACKUP = "settings/backup"
    const val ONBOARDING = "onboarding"
    const val EXCEPTIONS = "exceptions/{${AlarmEditorViewModel.ARG_ALARM_ID}}"

    fun exceptions(id: Long) = "exceptions/$id"

    fun editor(id: Long) = "editor/$id"
}

@Composable
private fun AppNavHost() {
    val nav = rememberNavController()
    val context = LocalContext.current
    val start = remember { if (OnboardingStore.isDone(context)) Routes.MAIN else Routes.ONBOARDING }
    NavHost(nav, startDestination = start) {
        composable(Routes.ONBOARDING) {
            Scaffold { padding ->
                OnboardingScreen(
                    onStartAutotest = { Rescheduler.startAutotest(context) },
                    onFinish = {
                        OnboardingStore.markDone(context)
                        if (!nav.popBackStack()) nav.navigate(Routes.MAIN) { popUpTo(Routes.ONBOARDING) { inclusive = true } }
                    },
                    modifier = Modifier.padding(padding)
                )
            }
        }
        composable(Routes.MAIN) {
            MainScreen(
                onEdit = { nav.navigate(Routes.editor(it)) },
                onDiagnostics = { nav.navigate(Routes.DIAGNOSTICS) },
                onSettings = { nav.navigate(Routes.SETTINGS) },
                onVacations = { nav.navigate(Routes.VACATIONS) }
            )
        }
        composable(Routes.EDITOR, arguments = listOf(navArgument(AlarmEditorViewModel.ARG_ALARM_ID) { type = NavType.LongType })) {
            AlarmEditorScreen(onDone = { _, _ -> nav.popBackStack() }, onBack = { nav.popBackStack() }, onExceptions = { nav.navigate(Routes.exceptions(it)) })
        }
        composable(Routes.SETTINGS) {
            BackScaffold(stringResource(R.string.settings), onBack = {
                nav.popBackStack()
            }) {
                SettingsScreen(
                    onHolidays = { nav.navigate(Routes.HOLIDAYS) },
                    onBackup = { nav.navigate(Routes.BACKUP) },
                    onAssistant = { nav.navigate(Routes.ONBOARDING) },
                    modifier = it
                )
            }
        }
        composable(Routes.HOLIDAYS) {
            BackScaffold(stringResource(R.string.settings_holidays), onBack = { nav.popBackStack() }) { HolidaySettingsScreen(it) }
        }
        composable(Routes.EXCEPTIONS, arguments = listOf(navArgument(AlarmEditorViewModel.ARG_ALARM_ID) { type = NavType.LongType })) {
            BackScaffold(stringResource(com.alforjadigital.ultimatealarm.feature.alarms.R.string.exceptions_open), onBack = {
                nav.popBackStack()
            }) { ExceptionsScreen(it) }
        }
        composable(Routes.BACKUP) {
            BackScaffold(stringResource(R.string.settings_backup), onBack = { nav.popBackStack() }) { BackupScreen(it) }
        }
        composable(Routes.VACATIONS) {
            BackScaffold(stringResource(com.alforjadigital.ultimatealarm.feature.alarms.R.string.vacations), onBack = {
                nav.popBackStack()
            }) { VacationsScreen(it) }
        }
        composable(Routes.DIAGNOSTICS) {
            BackScaffold(stringResource(R.string.diagnostics), onBack = { nav.popBackStack() }) { DiagnosticsScreen(it) }
        }
    }
}

/** Top-level destinations of the bottom navigation (§10; holidays live in Settings, D-14). */
private enum class Destination(@StringRes val label: Int, val icon: ImageVector) {
    ALARMS(R.string.nav_alarms, Icons.Outlined.Alarm),
    TIMER(R.string.nav_timer, Icons.Outlined.HourglassEmpty),
    STOPWATCH(R.string.nav_stopwatch, Icons.Outlined.Timer)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainScreen(onEdit: (Long) -> Unit, onDiagnostics: () -> Unit, onSettings: () -> Unit, onVacations: () -> Unit) {
    // Sections are pages: swipe sideways or tap the navigation (the pager keeps its page across rotation).
    val pager = rememberPagerState { Destination.entries.size }
    val scope = rememberCoroutineScope()
    val current = Destination.entries[pager.currentPage]
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(current.label)) },
                actions = {
                    if (current == Destination.ALARMS) {
                        IconButton(onClick = onVacations) {
                            Icon(
                                Icons.Outlined.BeachAccess,
                                contentDescription = stringResource(com.alforjadigital.ultimatealarm.feature.alarms.R.string.vacations)
                            )
                        }
                    }
                    IconButton(onClick = onDiagnostics) { Icon(Icons.Outlined.MonitorHeart, contentDescription = stringResource(R.string.diagnostics)) }
                    IconButton(onClick = onSettings) { Icon(Icons.Outlined.Settings, contentDescription = stringResource(R.string.settings)) }
                }
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(top = padding.calculateTopPadding())) {
            Column(Modifier.fillMaxSize()) {
                PermissionBanner(onFix = onDiagnostics)
                HorizontalPager(pager, Modifier.weight(1f), beyondViewportPageCount = 1) { page ->
                    when (Destination.entries[page]) {
                        // The list scrolls under the floating navigation; the clock screens stop above it.
                        Destination.ALARMS -> AlarmListScreen(onEdit = onEdit)
                        Destination.TIMER -> TimerScreen(Modifier.fillMaxSize().navigationBarsPadding().padding(bottom = NAV_CLEARANCE))
                        Destination.STOPWATCH -> StopwatchScreen(Modifier.fillMaxSize().navigationBarsPadding().padding(bottom = NAV_CLEARANCE))
                    }
                }
            }
            val entries = Destination.entries.map { NavEntry(stringResource(it.label), it.icon) }
            FloatingNav(
                entries = entries,
                selected = current.ordinal,
                onSelect = { scope.launch { pager.animateScrollToPage(it) } },
                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 16.dp)
            ) {
                if (current == Destination.ALARMS) {
                    NavAction(
                        Icons.Filled.Add,
                        stringResource(com.alforjadigital.ultimatealarm.feature.alarms.R.string.add_alarm),
                        onClick = { onEdit(0) },
                        modifier = Modifier.testTag(TAG_ADD_ALARM)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BackScaffold(title: String, onBack: () -> Unit, content: @Composable (Modifier) -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back)) }
                }
            )
        }
    ) { padding -> content(Modifier.padding(padding)) }
}

/** Room the floating navigation takes at the bottom of the main screen. */
private val NAV_CLEARANCE = 96.dp
