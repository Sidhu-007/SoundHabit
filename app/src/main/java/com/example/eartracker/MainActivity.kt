package com.example.eartracker

import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.eartracker.notification.MonitoringNotification
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.eartracker.data.database.EarTrackerDatabase
import com.example.eartracker.data.repository.ListeningSessionRepository
import com.example.eartracker.ui.history.HistoryScreen
import com.example.eartracker.ui.history.HistoryViewModel
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import com.example.eartracker.service.ListeningService
import com.example.eartracker.ui.theme.EarTrackerTheme
import com.example.eartracker.ui.dashboard.DashboardScreen
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.eartracker.monitoring.HeadphoneMonitor
import com.example.eartracker.ui.dashboard.DashboardViewModel
import com.example.eartracker.data.settings.MonitoringPreferences
import com.example.eartracker.monitoring.MediaVolumeReader
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.res.painterResource
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import com.example.eartracker.notification.BreakReminderNotification

class MainActivity : ComponentActivity() {

    private val dashboardViewModel: DashboardViewModel by lazy {
        val factory = viewModelFactory {
            initializer {
                val repository = ListeningSessionRepository(
                    EarTrackerDatabase
                        .getInstance(applicationContext)
                        .sessionDao()
                )

                DashboardViewModel(
                    repository = repository,
                    volumeReader = MediaVolumeReader(applicationContext)
                )
            }
        }

        ViewModelProvider(
            this,
            factory
        )[DashboardViewModel::class.java]
    }
    private val notificationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (!granted) {
                Toast.makeText(
                    this,
                    "Notification permission denied; drawer notification may be hidden.",
                    Toast.LENGTH_LONG
                ).show()
            }

            startMonitoringService()
        }

    private fun requestMonitoring() {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(
                Manifest.permission.POST_NOTIFICATIONS
            )
        } else {
            startMonitoringService()
        }
    }

    private fun startMonitoringService() {
        if (!lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            return
        }

        try {
            ContextCompat.startForegroundService(
                this,
                Intent(this, ListeningService::class.java)
            )
        } catch (error: RuntimeException) {
            Log.e("EarTracker", "Service launch failed", error)

            Toast.makeText(
                this,
                "Could not start monitoring. Try again while the app is open.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun stopMonitoringService() {
        MonitoringPreferences(this).enabled = false
        stopService(Intent(this, ListeningService::class.java))
    }

    private val historyViewModel: HistoryViewModel by lazy {
        val factory = viewModelFactory {
            initializer {
                val repository = ListeningSessionRepository(
                    EarTrackerDatabase
                        .getInstance(applicationContext)
                        .sessionDao()
                )

                HistoryViewModel(repository)
            }
        }

        ViewModelProvider(
            this,
            factory
        )[HistoryViewModel::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MonitoringNotification(applicationContext).createChannel()
        BreakReminderNotification(applicationContext).createChannel()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.dark(
                android.graphics.Color.TRANSPARENT
            )
        )

        setContent {
            var showHistory by rememberSaveable {
                mutableStateOf(false)
            }

            val headphoneState by dashboardViewModel.state
                .collectAsStateWithLifecycle()

            val elapsedMs by dashboardViewModel.elapsedMs
                .collectAsStateWithLifecycle()

            val isMonitoring by dashboardViewModel.running
                .collectAsStateWithLifecycle()

            val todayUsage by dashboardViewModel.todayUsage
                .collectAsStateWithLifecycle()

            val volumePercent by dashboardViewModel.volumePercent
                .collectAsStateWithLifecycle()
            LaunchedEffect(showHistory) {
                if (!showHistory) {
                    lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                        while (isActive) {
                            dashboardViewModel.refreshDuration()
                            delay(2_000L)
                        }
                    }
                }
            }
            BackHandler(enabled = showHistory) {
                showHistory = false
                dashboardViewModel.refreshDuration()
            }

            EarTrackerTheme(
                darkTheme = true,
                dynamicColor = false
            ) {
                val screenStateHolder = rememberSaveableStateHolder()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(
                                selected = !showHistory,
                                onClick = {
                                    showHistory = false
                                    dashboardViewModel.refreshDuration()
                                },
                                icon = {
                                    Icon(
                                        painter = painterResource(
                                            R.drawable.ic_dashboard
                                        ),
                                        contentDescription = null
                                    )
                                },
                                label = {
                                    Text("Dashboard")
                                }
                            )

                            NavigationBarItem(
                                selected = showHistory,
                                onClick = {
                                    showHistory = true
                                },
                                icon = {
                                    Icon(
                                        painter = painterResource(
                                            R.drawable.ic_history
                                        ),
                                        contentDescription = null
                                    )
                                },
                                label = {
                                    Text("History")
                                }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        val screenKey = if (showHistory) {
                            "history"
                        } else {
                            "dashboard"
                        }

                        screenStateHolder.SaveableStateProvider(screenKey) {
                            if (showHistory) {
                                val historyState by historyViewModel.uiState
                                    .collectAsStateWithLifecycle()

                                HistoryScreen(
                                    state = historyState
                                )
                            } else {
                                DashboardScreen(
                                    state = headphoneState,
                                    elapsedMs = elapsedMs,
                                    todayUsage = todayUsage,
                                    volumePercent = volumePercent,
                                    isMonitoring = isMonitoring,
                                    onStartMonitoring = {
                                        requestMonitoring()
                                    },
                                    onStopMonitoring = {
                                        stopMonitoringService()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
        override fun onStart() {
            super.onStart()
            dashboardViewModel.refreshDuration()

    }
}