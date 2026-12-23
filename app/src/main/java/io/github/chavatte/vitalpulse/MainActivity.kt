package io.github.chavatte.vitalpulse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MedicalInformation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MedicalInformation
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import io.github.chavatte.vitalpulse.data.CardioRepository
import io.github.chavatte.vitalpulse.data.isFirebaseConfigured
import io.github.chavatte.vitalpulse.data.attemptAutoSignIn
import io.github.chavatte.vitalpulse.data.signOutUser
import io.github.chavatte.vitalpulse.model.Measurement
import io.github.chavatte.vitalpulse.notifications.AlertNotifier
import io.github.chavatte.vitalpulse.ui.components.AddMeasurementSheet
import io.github.chavatte.vitalpulse.ui.components.OutOfRangeAlertDialog
import io.github.chavatte.vitalpulse.ui.screens.AboutScreen
import io.github.chavatte.vitalpulse.ui.screens.AlertsAndSettingsScreen
import io.github.chavatte.vitalpulse.ui.screens.AuthScreen
import io.github.chavatte.vitalpulse.ui.screens.ChartsScreen
import io.github.chavatte.vitalpulse.ui.screens.ConditionsScreen
import io.github.chavatte.vitalpulse.ui.screens.DashboardScreen
import io.github.chavatte.vitalpulse.ui.screens.SplashScreen
import io.github.chavatte.vitalpulse.ui.state.CardioViewModel
import io.github.chavatte.vitalpulse.ui.state.UiState
import io.github.chavatte.vitalpulse.ui.theme.PulsoVitalTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class PulsoTab(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
) {
  HOME("dashboard", "Início", Icons.Filled.Home, Icons.Outlined.Home),
  CHARTS("charts", "Gráficos", Icons.Filled.ShowChart, Icons.Outlined.ShowChart),
  CONDITIONS("conditions", "Condições", Icons.Filled.MedicalInformation, Icons.Outlined.MedicalInformation),
  ALERTS("alerts", "Alertas", Icons.Filled.NotificationsActive, Icons.Outlined.NotificationsActive),
  ABOUT("about", "Sobre", Icons.Filled.Info, Icons.Outlined.Info),
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    AlertNotifier.ensureChannel(this)
    setContent {
      PulsoVitalTheme {
        AppRoot()
      }
    }
  }
}

@Composable
fun AppRoot() {
  var showSplash by remember { mutableStateOf(true) }
  LaunchedEffect(Unit) {
    kotlinx.coroutines.delay(1600)
    showSplash = false
  }
  if (showSplash) {
    SplashScreen()
    return
  }
  val context = LocalContext.current
  if (!isFirebaseConfigured(context)) {
    FirebaseSetupRequiredScreen()
    return
  }
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

  DisposableEffect(Unit) {
    val listener = FirebaseAuth.AuthStateListener { auth ->
      currentUser = auth.currentUser
    }
    Firebase.auth.addAuthStateListener(listener)
    onDispose { Firebase.auth.removeAuthStateListener(listener) }
  }

  LaunchedEffect(Unit) {
    if (Firebase.auth.currentUser == null) {
      attemptAutoSignIn(
        context = context,
        credentialManager = credentialManager,
        onAuthSuccess = { currentUser = Firebase.auth.currentUser },
        onUnauthenticated = {},
        scope = scope,
      )
    }
  }

  val user = currentUser
  if (user == null) {
    AuthScreen(
      onAuthSuccess = { currentUser = Firebase.auth.currentUser },
    )
  } else {
    key(user.uid) {
      PulsoMainApp(
        currentUserId = user.uid,
        userEmail = user.email,
        onSignOut = {
          signOutUser(
            credentialManager = credentialManager,
            scope = scope,
            onSignOutComplete = { currentUser = null },
          )
        },
      )
    }
  }
}

@Composable
private fun PulsoMainApp(
  currentUserId: String,
  userEmail: String?,
  onSignOut: () -> Unit,
) {
  val context = LocalContext.current
  val viewModel: CardioViewModel = viewModel(
    key = currentUserId,
    factory = viewModelFactory {
      initializer {

        val db = FirebaseFirestore.getInstance()
        CardioViewModel(CardioRepository(db), currentUserId)
      }
    },
  )

  val measurementsState by viewModel.measurementsState.collectAsStateWithLifecycle()
  val thresholds by viewModel.thresholdsState.collectAsStateWithLifecycle()
  val insights by viewModel.conditionInsights.collectAsStateWithLifecycle()
  val chartRange by viewModel.chartRange.collectAsStateWithLifecycle()
  val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
  val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()
  val triggeredAlert by viewModel.triggeredAlert.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route ?: PulsoTab.HOME.route

  var showAddSheet by remember { mutableStateOf(false) }
  var editingMeasurement by remember { mutableStateOf<Measurement?>(null) }

  val pendingAlertCount = remember(measurementsState) {
    val list = (measurementsState as? UiState.Success)?.data ?: emptyList()
    list.count { it.hasAlert && !it.alertAcknowledged }
  }

  LaunchedEffect(feedbackMessage) {
    val msg = feedbackMessage ?: return@LaunchedEffect
    snackbarHostState.showSnackbar(msg)
    viewModel.clearFeedback()
  }

  fun navigateToTab(route: String) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) {
        saveState = true
      }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        if (!useRail) {
          NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
            PulsoTab.entries.forEach { tab ->
              val selected = currentRoute == tab.route
              NavigationBarItem(
                selected = selected,
                onClick = { navigateToTab(tab.route) },
                icon = {
                  TabIconWithBadge(
                    tab = tab,
                    selected = selected,
                    pendingAlertCount = pendingAlertCount,
                  )
                },
                label = { Text(tab.label) },
                modifier = Modifier.testTag("nav_${tab.route}"),
              )
            }
          }
        }
      },
      floatingActionButton = {
        if (currentRoute == PulsoTab.HOME.route || currentRoute == PulsoTab.CHARTS.route) {
          ExtendedFloatingActionButton(
            onClick = {
              editingMeasurement = null
              showAddSheet = true
            },
            icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
            text = { Text("Aferir") },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.testTag("fab_add_measurement"),
          )
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (useRail) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxHeight(),
          ) {
            PulsoTab.entries.forEach { tab ->
              val selected = currentRoute == tab.route
              NavigationRailItem(
                selected = selected,
                onClick = { navigateToTab(tab.route) },
                icon = {
                  TabIconWithBadge(
                    tab = tab,
                    selected = selected,
                    pendingAlertCount = pendingAlertCount,
                  )
                },
                label = { Text(tab.label) },
                modifier = Modifier.testTag("rail_${tab.route}"),
              )
            }
          }
        }

        Box(
          contentAlignment = Alignment.TopCenter,
          modifier = Modifier.fillMaxSize(),
        ) {
          NavHost(
            navController = navController,
            startDestination = PulsoTab.HOME.route,
            modifier = Modifier
              .widthIn(max = 760.dp)
              .fillMaxSize(),
          ) {
            composable(PulsoTab.HOME.route) {
              DashboardScreen(
                measurementsState = measurementsState,
                onAddClick = {
                  editingMeasurement = null
                  showAddSheet = true
                },
                onEditMeasurement = { m ->
                  editingMeasurement = m
                  showAddSheet = true
                },
                onDeleteMeasurement = { id -> viewModel.deleteMeasurement(id) },
                onAcknowledgeAlert = { id -> viewModel.acknowledgeAlert(id) },
                onOpenCharts = { navigateToTab(PulsoTab.CHARTS.route) },
                onOpenConditions = { navigateToTab(PulsoTab.CONDITIONS.route) },
                onOpenAlerts = { navigateToTab(PulsoTab.ALERTS.route) },
              )
            }
            composable(PulsoTab.CHARTS.route) {
              ChartsScreen(
                measurementsState = measurementsState,
                thresholds = thresholds,
                selectedRange = chartRange,
                onSelectRange = viewModel::setChartRange,
              )
            }
            composable(PulsoTab.CONDITIONS.route) {
              ConditionsScreen(insights = insights)
            }
            composable(PulsoTab.ABOUT.route) {
              AboutScreen(versionName = BuildConfig.VERSION_NAME)
            }
            composable(PulsoTab.ALERTS.route) {
              AlertsAndSettingsScreen(
                measurementsState = measurementsState,
                thresholds = thresholds,
                isSaving = isSaving,
                userEmail = userEmail,
                onAcknowledgeAlert = viewModel::acknowledgeAlert,
                onSaveThresholds = viewModel::saveThresholds,
                onSignOut = onSignOut,
              )
            }
          }
        }
      }
    }
  }

  if (showAddSheet) {
    AddMeasurementSheet(
      initialMeasurement = editingMeasurement,
      thresholds = thresholds,
      isSaving = isSaving,
      onDismiss = {
        showAddSheet = false
        editingMeasurement = null
      },
      onSave = { sys, dia, hr, arm, posture, symptoms, notes ->
        val target = editingMeasurement
        if (target == null) {
          viewModel.addMeasurement(
            systolic = sys,
            diastolic = dia,
            heartRate = hr,
            arm = arm,
            posture = posture,
            symptoms = symptoms,
            notes = notes,
          ) { alertEvent ->
            showAddSheet = false
            editingMeasurement = null
            if (alertEvent != null) {
              AlertNotifier.emitOutOfRangeNotification(
                context = context,
                systolic = alertEvent.systolic,
                diastolic = alertEvent.diastolic,
                heartRate = alertEvent.heartRate,
                evaluation = alertEvent.evaluation,
              )
            }
          }
        } else {
          viewModel.updateMeasurement(
            measurementId = target.id,
            systolic = sys,
            diastolic = dia,
            heartRate = hr,
            arm = arm,
            posture = posture,
            symptoms = symptoms,
            notes = notes,
          ) { alertEvent ->
            showAddSheet = false
            editingMeasurement = null
            if (alertEvent != null) {
              AlertNotifier.emitOutOfRangeNotification(
                context = context,
                systolic = alertEvent.systolic,
                diastolic = alertEvent.diastolic,
                heartRate = alertEvent.heartRate,
                evaluation = alertEvent.evaluation,
              )
            }
          }
        }
      },
    )
  }

  triggeredAlert?.let { alertEvent ->
    OutOfRangeAlertDialog(
      alertEvent = alertEvent,
      onDismiss = viewModel::dismissAlertModal,
      onViewConditions = { navigateToTab(PulsoTab.CONDITIONS.route) },
    )
  }
}

@Composable
private fun TabIconWithBadge(
  tab: PulsoTab,
  selected: Boolean,
  pendingAlertCount: Int,
) {
  val icon = if (selected) tab.selectedIcon else tab.unselectedIcon
  if (tab == PulsoTab.ALERTS && pendingAlertCount > 0) {
    BadgedBox(
      badge = {
        Badge {
          Text(if (pendingAlertCount > 9) "9+" else "$pendingAlertCount")
        }
      },
    ) {
      Icon(imageVector = icon, contentDescription = tab.label)
    }
  } else {
    Icon(imageVector = icon, contentDescription = tab.label)
  }
}

@Composable
private fun FirebaseSetupRequiredScreen() {
  Box(
    modifier = Modifier.fillMaxSize().padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = "root@vital-pulse:~$ firebase --status",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = "Configuração do Firebase pendente",
        style = MaterialTheme.typography.headlineSmall,
      )
      Text(
        text = "Este build foi gerado sem o google-services.json, então o " +
          "login e a sincronização ainda não estão ativos. O app abre " +
          "normalmente assim que o arquivo do Firebase Console for " +
          "adicionado em app/ e uma nova versão for publicada.",
        style = MaterialTheme.typography.bodyMedium,
      )
      Text(
        text = "Vital Pulse " + BuildConfig.VERSION_NAME,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
