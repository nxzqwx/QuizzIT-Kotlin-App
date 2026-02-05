package axg8935.rit.edu.quizit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import axg8935.rit.edu.quizit.navigation.ARG_CHAPTER_ID
import axg8935.rit.edu.quizit.navigation.ARG_PART_ID
import axg8935.rit.edu.quizit.navigation.Screen
import axg8935.rit.edu.quizit.ui.screens.ChapterListScreen
import axg8935.rit.edu.quizit.ui.screens.LeaderboardScreen
import axg8935.rit.edu.quizit.ui.screens.PartListScreen
import axg8935.rit.edu.quizit.ui.screens.QrScannerScreen
import axg8935.rit.edu.quizit.ui.screens.QuizScreen
import axg8935.rit.edu.quizit.ui.screens.RewardScreen
import axg8935.rit.edu.quizit.ui.screens.WelcomeScreen

import axg8935.rit.edu.quizit.ui.theme.QuizITTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {

            QuizITTheme {

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {

                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController: NavHostController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Welcome.route
    ) {
        composable(route = Screen.Welcome.route) {
            WelcomeScreen(navController = navController)
        }

        composable(route = Screen.ChapterList.route) {
            ChapterListScreen(navController = navController)
        }

        composable(
            route = Screen.PartList.route,
            arguments = listOf(navArgument(ARG_CHAPTER_ID) { type = NavType.IntType })
        ) { backStackEntry ->
            val chapterId = backStackEntry.arguments?.getInt(ARG_CHAPTER_ID) ?: -1
            PartListScreen(navController = navController, chapterId = chapterId)
        }

        composable(
            route = Screen.Quiz.route,
            arguments = listOf(navArgument(ARG_PART_ID) { type = NavType.IntType })
        ) { backStackEntry ->
            val partId = backStackEntry.arguments?.getInt(ARG_PART_ID) ?: -1
            QuizScreen(navController = navController, partId = partId)
        }

        composable(
            route = Screen.Reward.route,
            arguments = listOf(navArgument(ARG_CHAPTER_ID) { type = NavType.IntType })
        ) { backStackEntry ->
            val chapterId = backStackEntry.arguments?.getInt(ARG_CHAPTER_ID) ?: -1
            RewardScreen(navController = navController, chapterId = chapterId)
        }

        composable(route = Screen.Leaderboard.route) {
            LeaderboardScreen(navController = navController)
        }

        composable(route = Screen.QrScanner.route) {
            QrScannerScreen(navController = navController)
        }
    }
}

