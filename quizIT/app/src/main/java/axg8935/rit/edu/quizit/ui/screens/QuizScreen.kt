package axg8935.rit.edu.quizit.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import kotlinx.coroutines.launch
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import axg8935.rit.edu.quizit.data.local.Question
import axg8935.rit.edu.quizit.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    navController: NavHostController,
    partId: Int,
    viewModel: QuizViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val currentQuestion = uiState.questions.getOrNull(uiState.currentQuestionIndex)
    val canSubmit = uiState.selectedAnswerIndex != -1 && !uiState.isAnswerSubmitted
    val showNextButton = uiState.isAnswerSubmitted && !uiState.quizFinished

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(uiState.quizFinished, uiState.error) {
        if (uiState.quizFinished && uiState.error == null) {
            if (uiState.partJustCompletedSuccessfully) {
                val keyLetter = uiState.currentPartKeyLetter
                if (keyLetter != null) {
                    snackbarHostState.showSnackbar(
                        message = "Key Part Unlocked: \"$keyLetter\"",
                        duration = SnackbarDuration.Short
                    )
                }
            }

            val chapterId = uiState.parentChapterId
            if (uiState.chapterJustCompleted && chapterId != null) {
                navController.navigate(Screen.Reward.createRoute(chapterId)) {
                    popUpTo(Screen.ChapterList.route) { inclusive = false }
                }
            } else {
                navController.popBackStack()
            }
        } else if (uiState.quizFinished && uiState.error != null) {
            scope.launch {
                snackbarHostState.showSnackbar(
                    message = "Error: ${uiState.error}",
                    duration = SnackbarDuration.Long
                )
            }
            navController.popBackStack()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (currentQuestion != null) "Question ${uiState.currentQuestionIndex + 1} of ${uiState.questions.size}" else "Quiz"
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
            contentAlignment = Alignment.TopCenter
        ) {
            when {
                uiState.isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                uiState.error != null && !uiState.quizFinished -> Text(
                    "Error: ${uiState.error}",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center)
                )

                currentQuestion == null && !uiState.quizFinished -> Text(
                    "No questions found.",
                    modifier = Modifier.align(Alignment.Center)
                )

                currentQuestion != null -> {
                    QuizContent(
                        question = currentQuestion,
                        selectedAnswerIndex = uiState.selectedAnswerIndex,
                        isAnswerSubmitted = uiState.isAnswerSubmitted,
                        isCorrect = uiState.isCorrect,
                        canSubmit = canSubmit,
                        showNextButton = showNextButton,
                        onAnswerSelected = { index -> viewModel.selectAnswer(index) },
                        onSubmit = { viewModel.submitAnswer() },
                        onNext = { viewModel.nextQuestion() }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizContent(
    question: Question,
    selectedAnswerIndex: Int,
    isAnswerSubmitted: Boolean,
    isCorrect: Boolean?,
    canSubmit: Boolean,
    showNextButton: Boolean,
    onAnswerSelected: (Int) -> Unit,
    onSubmit: () -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = question.text,
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            question.options.forEachIndexed { index, text ->
                AnswerOption(
                    text = text,
                    index = index,
                    selected = selectedAnswerIndex == index,
                    isAnswerSubmitted = isAnswerSubmitted,
                    isCorrectOption = question.correctAnswerIndex == index,
                    onClick = { onAnswerSelected(index) }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }


        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (isAnswerSubmitted) {
                Text(
                    text = if (isCorrect == true) "Correct!" else "Incorrect",
                    color = if (isCorrect == true) Color.Green else Color.Red,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }

            Button(
                onClick = if (showNextButton) onNext else onSubmit,
                enabled = if (showNextButton) true else canSubmit,
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(48.dp)
            ) {
                Text(if (showNextButton) "Next" else "Submit")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}


@Composable
private fun AnswerOption(
    text: String,
    index: Int,
    selected: Boolean,
    isAnswerSubmitted: Boolean,
    isCorrectOption: Boolean,
    onClick: () -> Unit
) {
    val borderColor = when {
        isAnswerSubmitted && isCorrectOption -> Color.Green
        isAnswerSubmitted && selected && !isCorrectOption -> Color.Red
        selected -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outline
    }
    val backgroundColor =
        if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f) else Color.Transparent

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = selected,
                onClick = onClick,
                enabled = !isAnswerSubmitted,
                role = Role.RadioButton
            ),
        border = BorderStroke(1.dp, borderColor),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = selected,
                onClick = null,
                enabled = !isAnswerSubmitted
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = text, style = MaterialTheme.typography.bodyLarge)
        }
    }
}


