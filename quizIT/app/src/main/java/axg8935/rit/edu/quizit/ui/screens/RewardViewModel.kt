package axg8935.rit.edu.quizit.ui.screens

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import axg8935.rit.edu.quizit.QuizItApplication
import axg8935.rit.edu.quizit.data.local.ChapterProgress
import axg8935.rit.edu.quizit.data.local.QuizDao
import axg8935.rit.edu.quizit.data.local.Reward
import axg8935.rit.edu.quizit.navigation.ARG_CHAPTER_ID
import axg8935.rit.edu.quizit.util.QrCodeGenerator
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class RewardUiState(
    val reward: Reward? = null,
    val progress: ChapterProgress? = null,
    val qrCodeBitmap: Bitmap? = null,
    val isLoading: Boolean = true,
    val error: String? = null
)

class RewardViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val quizDao: QuizDao = (application as QuizItApplication).database.quizDao()
    private val chapterId: Int = savedStateHandle[ARG_CHAPTER_ID] ?: -1

    private val _uiState = MutableStateFlow(RewardUiState(isLoading = true))
    val uiState: StateFlow<RewardUiState> = _uiState.asStateFlow()

    init {
        loadRewardData()
    }

    private fun loadRewardData() {
        if (chapterId == -1) {
            _uiState.value = RewardUiState(isLoading = false, error = "Invalid Chapter ID.")
            return
        }

        viewModelScope.launch {
            try {
                val rewardData = quizDao.getRewardForChapter(chapterId)
                val progressData = quizDao.getChapterProgress(chapterId).firstOrNull()

                if (rewardData == null) {
                    _uiState.value = RewardUiState(
                        isLoading = false,
                        error = "Could not load reward for Chapter $chapterId."
                    )
                } else {
                    val bitmap = QrCodeGenerator.generateQrCodeBitmap(rewardData.quote)

                    _uiState.value = RewardUiState(
                        reward = rewardData,
                        progress = progressData,
                        qrCodeBitmap = bitmap,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.value = RewardUiState(
                    isLoading = false,
                    error = "Error loading reward data: ${e.message}"
                )
            }
        }
    }
}
