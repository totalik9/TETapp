package bg.tet.elektrotehnika

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import bg.tet.elektrotehnika.data.StudyProgressStore
import bg.tet.elektrotehnika.ui.screens.ExamSimulatorScreen
import bg.tet.elektrotehnika.ui.screens.HomeScreen
import bg.tet.elektrotehnika.ui.screens.LessonScreen
import bg.tet.elektrotehnika.ui.screens.ReferenceScreen
import bg.tet.elektrotehnika.ui.screens.TestsHubScreen
import bg.tet.elektrotehnika.ui.screens.ToolsScreen
import bg.tet.elektrotehnika.ui.theme.TetTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val ctx = LocalContext.current
            val store = remember { StudyProgressStore(ctx) }
            TetTheme(darkTheme = store.darkThemeEnabled.value) {
                TetAppRoot(store = store)
            }
        }
    }
}

@Composable
private fun TetAppRoot(store: StudyProgressStore) {
    val navController = rememberNavController()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedToolTab by rememberSaveable { mutableIntStateOf(0) }

    NavHost(navController = navController, startDestination = "main") {
        composable("main") {
            Scaffold(
                bottomBar = {
                    NavigationBar {
                        NavigationBarItem(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = "Уроци") },
                            label = { Text("Уроци") }
                        )
                        NavigationBarItem(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            icon = { Icon(Icons.Default.Quiz, contentDescription = "Тестове") },
                            label = { Text("Тестове") }
                        )
                        NavigationBarItem(
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            icon = { Icon(Icons.Default.Calculate, contentDescription = "Инструменти") },
                            label = { Text("Инструменти") }
                        )
                        NavigationBarItem(
                            selected = selectedTab == 3,
                            onClick = { selectedTab = 3 },
                            icon = { Icon(Icons.AutoMirrored.Filled.LibraryBooks, contentDescription = "Справочник") },
                            label = { Text("Справочник") }
                        )
                    }
                }
            ) { innerPadding ->
                when (selectedTab) {
                    0 -> HomeScreen(
                        store = store,
                        onOpenLesson = { id -> navController.navigate("lesson/$id") },
                        onStartDiagnostic = { navController.navigate("exam/exam_diagnostic") },
                        onOpenBuildSimulator = {
                            selectedToolTab = 0
                            selectedTab = 2
                        },
                        onOpenInstallations = {
                            selectedToolTab = 1
                            selectedTab = 2
                        },
                        onOpenFullSchemas = {
                            selectedToolTab = 2
                            selectedTab = 2
                        },
                        modifier = Modifier.padding(innerPadding)
                    )
                    1 -> TestsHubScreen(
                        store = store,
                        onStartExam = { id -> navController.navigate("exam/$id") },
                        onOpenLesson = { id -> navController.navigate("lesson/$id") },
                        modifier = Modifier.padding(innerPadding)
                    )
                    2 -> ToolsScreen(
                        store = store,
                        selectedTool = selectedToolTab,
                        onSelectTool = { selectedToolTab = it },
                        onOpenLesson = { id -> navController.navigate("lesson/$id") },
                        modifier = Modifier.padding(innerPadding)
                    )
                    else -> ReferenceScreen(store = store, modifier = Modifier.padding(innerPadding))
                }
            }
        }

        composable(
            route = "lesson/{lessonId}",
            arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
        ) { backStackEntry ->
            val lessonId = backStackEntry.arguments?.getString("lessonId") ?: "l01_intro"
            LessonScreen(
                lessonId = lessonId,
                store = store,
                onBack = { navController.popBackStack("main", inclusive = false) },
                onNavigateToLesson = { targetId ->
                    navController.navigate("lesson/$targetId") {
                        popUpTo("main") { inclusive = false }
                    }
                },
                onOpenExam = { examId ->
                    navController.navigate("exam/$examId") {
                        popUpTo("main") { inclusive = false }
                    }
                }
            )
        }

        composable(
            route = "exam/{examId}",
            arguments = listOf(navArgument("examId") { type = NavType.StringType })
        ) { backStackEntry ->
            val examId = backStackEntry.arguments?.getString("examId") ?: "exam_v1"
            ExamSimulatorScreen(
                examId = examId,
                store = store,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
