package axg8935.rit.edu.quizit.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import axg8935.rit.edu.quizit.R
import axg8935.rit.edu.quizit.data.local.Chapter
import axg8935.rit.edu.quizit.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterListScreen(
    navController: NavHostController,
    viewModel: ChapterViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    var showHowToPlayDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Quiz Chapters") })
        }
    ) { innerPadding ->

        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                item {
                    Image(
                        painter = painterResource(id = R.drawable.icon),
                        contentDescription = "App Logo",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp)
                            .height(150.dp)
                    )
                }
                if (uiState.chaptersWithProgress.isEmpty()) {
                    item {
                        Text(
                            text = "No chapters found...",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(top = 32.dp)
                        )
                    }
                } else {
                    items(
                        items = uiState.chaptersWithProgress,
                        key = { (chapter, _) -> chapter.chapterId }) { (chapter, isComplete) ->
                        ChapterItem(
                            chapter = chapter,
                            isComplete = isComplete,
                            onClick = {
                                navController.navigate(Screen.PartList.createRoute(chapter.chapterId))
                            }
                        )
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }

                item {
                    Button(
                        onClick = { navController.navigate(Screen.Leaderboard.route) },
                        modifier = Modifier.fillMaxWidth(0.8f)
                    ) { Text("View Leaderboard") }
                }

                item {
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { navController.navigate(Screen.QrScanner.route) },
                        modifier = Modifier.fillMaxWidth(0.8f)
                    ) { Text("Scan Reward QR Code") }
                }

                item {
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { showHowToPlayDialog = true },
                        modifier = Modifier.fillMaxWidth(0.8f)
                    ) { Text("How to Play") }
                }
            }

            if (showHowToPlayDialog) {
                HowToPlayDialog(
                    onDismiss = { showHowToPlayDialog = false }
                )
            }

        }
    }
}

@Composable
private fun ChapterItem(
    chapter: Chapter,
    isComplete: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = chapter.title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Start
            )
            if (isComplete) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Chapter Complete",
                    tint = Color.Green,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun HowToPlayDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("How to Play") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("• Select a chapter, then a part to start a quiz.")
                Text("• Answer all questions in a part correctly to unlock one letter of the chapter's 6-letter key.")
                Text("• The unlocked letter will appear next to the completed part.")
                Text("• Complete all 6 parts successfully to get the final key and the chapter's wisdom reward (quote & QR code).")
                Text("• Track your progress on the Leaderboard!")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Got It!")
            }
        }
    )
}
