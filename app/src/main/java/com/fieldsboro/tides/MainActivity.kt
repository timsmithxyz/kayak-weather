package com.fieldsboro.tides

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.fieldsboro.tides.ui.CalendarScreen
import com.fieldsboro.tides.ui.DayDetailScreen
import com.fieldsboro.tides.ui.TideViewModel
import com.fieldsboro.tides.ui.theme.FieldsboroTidesTheme
import java.time.LocalDate

private const val ROUTE_CALENDAR = "calendar"
private const val ARG_DATE = "date"
private const val ROUTE_DETAIL = "detail/{$ARG_DATE}"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FieldsboroTidesTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    TideApp()
                }
            }
        }
    }
}

@Composable
private fun TideApp() {
    val navController = rememberNavController()
    val viewModel: TideViewModel = viewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    NavHost(navController = navController, startDestination = ROUTE_CALENDAR) {
        composable(ROUTE_CALENDAR) {
            CalendarScreen(
                state = state,
                onPreviousMonth = viewModel::showPreviousMonth,
                onNextMonth = viewModel::showNextMonth,
                onRetry = viewModel::retry,
                onDayClick = { date ->
                    navController.navigate("detail/$date")
                },
            )
        }
        composable(
            route = ROUTE_DETAIL,
            arguments = listOf(navArgument(ARG_DATE) { type = NavType.StringType }),
        ) { backStackEntry ->
            val date = backStackEntry.arguments
                ?.getString(ARG_DATE)
                ?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            DayDetailScreen(
                day = date?.let { viewModel.dayFor(it) },
                onBack = { navController.popBackStack() },
            )
        }
    }
}
