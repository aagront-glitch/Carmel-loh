package com.example

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.domain.LiturgicalDate
import com.example.ui.CarmelViewModel
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.DirectoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ReaderScreen
import com.example.ui.theme.DailyCarmelPrayersTheme

object CarmelRoutes {
  const val HOME = "home"
  const val CALENDAR = "calendar"
  const val DIRECTORY = "directory"
  const val READER = "reader/{officeId}?note={note}&date={date}"

  fun readerRoute(
    officeId: String,
    note: String? = null,
    date: LiturgicalDate? = null,
  ): String {
    val encodedId = Uri.encode(officeId)
    val encodedNote = Uri.encode(note.orEmpty())
    val encodedDate = Uri.encode(date?.toIso().orEmpty())
    return "reader/$encodedId?note=$encodedNote&date=$encodedDate"
  }
}

private data class TopLevelDestination(
  val route: String,
  val labelRes: Int,
  val icon: ImageVector,
  val testTag: String,
)

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      DailyCarmelPrayersTheme {
        val context = LocalContext.current
        val carmelViewModel: CarmelViewModel =
          viewModel(factory = CarmelViewModel.Factory(context))
        DailyCarmelPrayersApp(viewModel = carmelViewModel)
      }
    }
  }
}

@Composable
fun DailyCarmelPrayersApp(viewModel: CarmelViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route

  val destinations =
    listOf(
      TopLevelDestination(
        route = CarmelRoutes.HOME,
        labelRes = R.string.nav_home,
        icon = Icons.Filled.Today,
        testTag = "nav_home_tab",
      ),
      TopLevelDestination(
        route = CarmelRoutes.CALENDAR,
        labelRes = R.string.nav_calendar,
        icon = Icons.Filled.CalendarMonth,
        testTag = "nav_calendar_tab",
      ),
      TopLevelDestination(
        route = CarmelRoutes.DIRECTORY,
        labelRes = R.string.nav_directory,
        icon = Icons.AutoMirrored.Filled.MenuBook,
        testTag = "nav_directory_tab",
      ),
    )

  val showTopLevelNav =
    currentRoute == CarmelRoutes.HOME ||
      currentRoute == CarmelRoutes.CALENDAR ||
      currentRoute == CarmelRoutes.DIRECTORY

  val navigateToTab: (String) -> Unit = { route ->
    navController.navigate(route) {
      popUpTo(CarmelRoutes.HOME) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  val openOffice: (String, String?, LiturgicalDate?) -> Unit = { officeId, note, date ->
    navController.navigate(CarmelRoutes.readerRoute(officeId, note, date))
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavigationRail = maxWidth >= 600.dp && showTopLevelNav

    Row(modifier = Modifier.fillMaxSize()) {
      if (useNavigationRail) {
        NavigationRail(
          containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
          destinations.forEach { dest ->
            val selected = currentRoute == dest.route
            NavigationRailItem(
              selected = selected,
              onClick = { navigateToTab(dest.route) },
              icon = { Icon(imageVector = dest.icon, contentDescription = null) },
              label = { Text(text = stringResource(dest.labelRes)) },
              modifier = Modifier.testTag(dest.testTag),
            )
          }
        }
      }

      Scaffold(
        modifier = Modifier.weight(1f).fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
          if (showTopLevelNav && !useNavigationRail) {
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
              destinations.forEach { dest ->
                val selected = currentRoute == dest.route
                NavigationBarItem(
                  selected = selected,
                  onClick = { navigateToTab(dest.route) },
                  icon = { Icon(imageVector = dest.icon, contentDescription = null) },
                  label = { Text(text = stringResource(dest.labelRes)) },
                  modifier = Modifier.testTag(dest.testTag),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        NavHost(
          navController = navController,
          startDestination = CarmelRoutes.HOME,
          modifier = Modifier.fillMaxSize().padding(innerPadding),
        ) {
          composable(CarmelRoutes.HOME) {
            HomeScreen(
              uiState = uiState,
              onOpenOffice = openOffice,
              onOpenCalendar = { navigateToTab(CarmelRoutes.CALENDAR) },
            )
          }

          composable(CarmelRoutes.CALENDAR) {
            CalendarScreen(
              uiState = uiState,
              onSelectDate = viewModel::selectDate,
              onPreviousMonth = viewModel::previousMonth,
              onNextMonth = viewModel::nextMonth,
              onJumpToToday = viewModel::jumpToTodayMonth,
              onOpenOffice = openOffice,
            )
          }

          composable(CarmelRoutes.DIRECTORY) {
            DirectoryScreen(
              uiState = uiState,
              onSearchQueryChange = viewModel::updateSearchQuery,
              onToggleBookmarksFilter = viewModel::toggleBookmarksFilter,
              onOpenOffice = { id, note -> openOffice(id, note, null) },
            )
          }

          composable(
            route = CarmelRoutes.READER,
            arguments =
              listOf(
                navArgument("officeId") { type = NavType.StringType },
                navArgument("note") {
                  type = NavType.StringType
                  nullable = true
                  defaultValue = ""
                },
                navArgument("date") {
                  type = NavType.StringType
                  nullable = true
                  defaultValue = ""
                },
              ),
          ) { entry ->
            val officeId = entry.arguments?.getString("officeId").orEmpty()
            val noteArg = entry.arguments?.getString("note")?.takeIf { it.isNotBlank() }
            val dateArg = LiturgicalDate.parseIso(entry.arguments?.getString("date"))
            val office = viewModel.getOfficeById(officeId)

            if (office != null) {
              val resolved = viewModel.getResolvedInfo(office, dateArg)
              val resolvedNote = noteArg ?: resolved?.transferredFromNote
              val dayContext = viewModel.getDayContextForOffice(office, dateArg)
              ReaderScreen(
                office = office,
                transferredFromNote = resolvedNote,
                dayContext = dayContext,
                observanceNote = resolved?.observanceNote,
                fontScale = uiState.fontScale,
                isBookmarked = uiState.bookmarkedIds.contains(office.id),
                onDecreaseFontSize = viewModel::decreaseFontScale,
                onIncreaseFontSize = viewModel::increaseFontScale,
                onToggleBookmark = { viewModel.toggleBookmark(office.id) },
                onOpenOffice = { targetId -> openOffice(targetId, null, null) },
                onNavigateBack = { navController.popBackStack() },
                onBackToHome = {
                  navController.navigate(CarmelRoutes.HOME) {
                    popUpTo(CarmelRoutes.HOME) { inclusive = false }
                    launchSingleTop = true
                  }
                },
              )
            }
          }
        }
      }
    }
  }
}
