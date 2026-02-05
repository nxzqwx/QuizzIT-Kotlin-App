package axg8935.rit.edu.quizit

import android.app.Application
import axg8935.rit.edu.quizit.data.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class QuizItApplication : Application() {

    val applicationScope = CoroutineScope(SupervisorJob())

    val database: AppDatabase by lazy {
        AppDatabase.getDatabase(this, applicationScope)
    }
}
