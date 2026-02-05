package axg8935.rit.edu.quizit.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import axg8935.rit.edu.quizit.QuizItApplication
import axg8935.rit.edu.quizit.data.local.*
import axg8935.rit.edu.quizit.navigation.ARG_PART_ID
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class QuizUiState(
    val questions: List<Question> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val selectedAnswerIndex: Int = -1,
    val isAnswerSubmitted: Boolean = false,
    val isCorrect: Boolean? = null,
    val correctAnswersCount: Int = 0,
    val quizFinished: Boolean = false,
    val isLoading: Boolean = true,
    val error: String? = null,
    val parentChapterId: Int? = null,

    val chapterJustCompleted: Boolean = false,
    val partJustCompletedSuccessfully: Boolean = false,
    val currentPartKeyLetter: String? = null
)

class QuizViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val quizDao: QuizDao = (application as QuizItApplication).database.quizDao()
    private val partId: Int = savedStateHandle[ARG_PART_ID] ?: -1

    private val _uiState = MutableStateFlow(QuizUiState(isLoading = true))
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    init {
        loadQuizData()
    }

    private fun loadQuizData() {
        if (partId == -1) {
            _uiState.value = QuizUiState(isLoading = false, error = "Invalid Part ID.")
            return
        }

        viewModelScope.launch {
            try {
                val questions = quizDao.getQuestionsForPart(partId)
                val part = quizDao.getPartById(partId)

                if (questions.isEmpty() || part == null) {
                    _uiState.value = QuizUiState(
                        isLoading = false,
                        error = "Could not load quiz questions or part details."
                    )
                } else {
                    val keyLetterForThisPart = questions.firstOrNull()?.keyPart

                    _uiState.value = QuizUiState(
                        questions = questions,
                        isLoading = false,
                        parentChapterId = part.parentChapterId,
                        currentPartKeyLetter = keyLetterForThisPart
                    )
                }
            } catch (e: Exception) {
                _uiState.value =
                    QuizUiState(isLoading = false, error = "Error loading quiz: ${e.message}")
            }
        }
    }

    fun selectAnswer(index: Int) {
        if (!_uiState.value.isAnswerSubmitted) {
            _uiState.update {
                it.copy(
                    selectedAnswerIndex = index,
                    partJustCompletedSuccessfully = false
                )
            }
        }
    }

    fun submitAnswer() {
        val currentState = _uiState.value
        if (currentState.selectedAnswerIndex == -1 || currentState.isAnswerSubmitted) {
            return
        }

        val currentQuestion = currentState.questions[currentState.currentQuestionIndex]
        val isAnswerCorrect = currentQuestion.correctAnswerIndex == currentState.selectedAnswerIndex

        _uiState.update {
            it.copy(
                isAnswerSubmitted = true,
                isCorrect = isAnswerCorrect,
                correctAnswersCount = if (isAnswerCorrect) it.correctAnswersCount + 1 else it.correctAnswersCount,
                partJustCompletedSuccessfully = false,
                chapterJustCompleted = false
            )
        }
    }

    fun nextQuestion() {
        val currentState = _uiState.value
        val nextIndex = currentState.currentQuestionIndex + 1

        if (nextIndex < currentState.questions.size) {
            _uiState.update {
                it.copy(
                    currentQuestionIndex = nextIndex,
                    selectedAnswerIndex = -1,
                    isAnswerSubmitted = false,
                    isCorrect = null,
                    partJustCompletedSuccessfully = false,
                    chapterJustCompleted = false
                )
            }
        } else {
            saveProgressAndFinish()
        }
    }

    private fun saveProgressAndFinish() {
        val currentState = _uiState.value
        val chapterId = currentState.parentChapterId
        val keyLetterForThisPart = currentState.currentPartKeyLetter

        if (chapterId == null) {
            _uiState.update {
                it.copy(
                    error = "Cannot save progress: Missing chapter information.",
                    quizFinished = true
                )
            }
            return
        }

        viewModelScope.launch {
            var chapterCompletionStatusChanged = false
            var partSuccessStatus = false
            var dbError: String? = null

            try {
                partSuccessStatus = currentState.correctAnswersCount == currentState.questions.size

                if (partSuccessStatus) {
                    val description = "Completed Part $partId (Ch $chapterId)"
                    quizDao.insertLeaderboardEntry(
                        LeaderboardEntry(
                            score = chapterId,
                            timestamp = System.currentTimeMillis(),
                            description = description
                        )
                    )
                }

                val currentProgress = quizDao.getChapterProgress(chapterId).firstOrNull()
                    ?: ChapterProgress(chapterId = chapterId)

                val updatedCompletedParts = currentProgress.completedParts + partId
                val updatedCollectedKeys = currentProgress.collectedKeyParts.toMutableMap()

                if (partSuccessStatus && keyLetterForThisPart != null) {
                    updatedCollectedKeys[partId] = keyLetterForThisPart
                }

                val requiredPartsCount = 6
                val isChapterNowComplete = updatedCompletedParts.size >= requiredPartsCount
                var finalChapterKey: String? = currentProgress.finalKey

                if (isChapterNowComplete && !currentProgress.isChapterComplete) {
                    finalChapterKey = updatedCollectedKeys
                        .toSortedMap()
                        .values
                        .joinToString("")

                    quizDao.insertLeaderboardEntry(
                        LeaderboardEntry(
                            score = chapterId,
                            timestamp = System.currentTimeMillis(),
                            description = "Completed Chapter $chapterId"
                        )
                    )
                    chapterCompletionStatusChanged = true
                }

                val updatedProgress = currentProgress.copy(
                    completedParts = updatedCompletedParts,
                    collectedKeyParts = updatedCollectedKeys,
                    isChapterComplete = isChapterNowComplete || currentProgress.isChapterComplete,
                    finalKey = finalChapterKey
                )

                quizDao.upsertChapterProgress(updatedProgress)

            } catch (e: Exception) {
                dbError = "Failed to save progress: ${e.message}"
            }

            _uiState.update {
                it.copy(
                    quizFinished = true,
                    partJustCompletedSuccessfully = partSuccessStatus && dbError == null,
                    chapterJustCompleted = chapterCompletionStatusChanged && dbError == null,
                    error = dbError ?: it.error
                )
            }
        }
    }
}
