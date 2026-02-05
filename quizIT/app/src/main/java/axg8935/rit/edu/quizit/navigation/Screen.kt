package axg8935.rit.edu.quizit.navigation

sealed class Screen(val route: String) {

    object Welcome : Screen("welcome_screen")

    object ChapterList : Screen("chapter_list")

    object PartList : Screen("part_list/{chapterId}") {
        fun createRoute(chapterId: Int) = "part_list/$chapterId"
    }

    object Quiz : Screen("quiz/{partId}") {
        fun createRoute(partId: Int) = "quiz/$partId"
    }

    object Reward : Screen("reward/{chapterId}") {
        fun createRoute(chapterId: Int) = "reward/$chapterId"
    }

    object Leaderboard : Screen("leaderboard")

    object QrScanner : Screen("qr_scanner")

}

const val ARG_CHAPTER_ID = "chapterId"
const val ARG_PART_ID = "partId"

