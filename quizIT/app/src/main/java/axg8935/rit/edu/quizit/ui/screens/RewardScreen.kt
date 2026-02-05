package axg8935.rit.edu.quizit.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import axg8935.rit.edu.quizit.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RewardScreen(
    navController: NavHostController,
    chapterId: Int,
    viewModel: RewardViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Chapter ${uiState.reward?.chapterId ?: chapterId} Complete!") },
                navigationIcon = {
                    IconButton(onClick = {
                        navController.navigate(Screen.ChapterList.route) {
                            popUpTo(Screen.ChapterList.route) { inclusive = true }
                        }
                    }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Chapters"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                uiState.isLoading -> CircularProgressIndicator()
                uiState.error != null -> Text(
                    "Error: ${uiState.error}",
                    color = MaterialTheme.colorScheme.error
                )

                uiState.reward == null -> Text("Reward information not found.")
                else -> {
                    RewardContent(
                        quote = uiState.reward!!.quote,
                        finalKey = uiState.progress?.finalKey,
                        qrBitmap = uiState.qrCodeBitmap
                    )
                }
            }
        }
    }
}

@Composable
private fun RewardContent(
    quote: String,
    finalKey: String?,
    qrBitmap: android.graphics.Bitmap?
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            text = "Congratulations!",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (finalKey != null) {
            Text(
                text = "Your Final Key: $finalKey",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        Text(
            text = "Wisdom Unlocked:",
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = "\"${quote}\"",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (qrBitmap != null) {
            Image(
                bitmap = qrBitmap.asImageBitmap(),
                contentDescription = "QR Code for Reward Quote",
                modifier = Modifier
                    .size(250.dp)
                    .padding(bottom = 16.dp)
            )
            Text(
                "Scan this QR code to reveal the wisdom.",
                style = MaterialTheme.typography.bodySmall
            )
        } else {
            Text(
                "Could not generate QR code.",
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}
