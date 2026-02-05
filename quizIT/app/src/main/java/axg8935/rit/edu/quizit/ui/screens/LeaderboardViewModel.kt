package axg8935.rit.edu.quizit.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import axg8935.rit.edu.quizit.QuizItApplication
import axg8935.rit.edu.quizit.data.local.LeaderboardEntry
import axg8935.rit.edu.quizit.data.local.QuizDao
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LeaderboardViewModel(application: Application) : AndroidViewModel(application) {

    private val quizDao: QuizDao = (application as QuizItApplication).database.quizDao()

    val leaderboardEntries: StateFlow<List<LeaderboardEntry>> = quizDao.getLeaderboard()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    fun clearLeaderboard() {
        viewModelScope.launch {
            quizDao.clearLeaderboard()
        }
    }
}
