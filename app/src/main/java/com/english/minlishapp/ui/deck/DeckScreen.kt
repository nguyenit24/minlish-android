package com.english.minlishapp.ui.deck

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.english.minlishapp.ui.word.WordListScreen
import com.english.minlishapp.ui.word.WordViewModel

@Composable
fun DeckScreen(
    deckViewModel: DeckViewModel,
    wordViewModel: WordViewModel,
    onBackToMain: () -> Unit,
    onStartFlashcard: (String) -> Unit
) {
    val deckNavController = rememberNavController()

    NavHost(
        navController = deckNavController,
        startDestination = "deck_list"
    ) {
        composable("deck_list") {
            DeckListScreen(
                viewModel = deckViewModel,
                onDeckClick = { deckId ->
                    deckNavController.navigate("word_list/$deckId") {
                        launchSingleTop = true
                    }
                },
                onBack = onBackToMain
            )
        }

        composable(
            route = "word_list/{deckId}",
            arguments = listOf(navArgument("deckId") { type = NavType.StringType })
        ) { backStackEntry ->
            val deckId = backStackEntry.arguments?.getString("deckId").orEmpty()
            WordListScreen(
                deckId = deckId,
                viewModel = wordViewModel,
                onBack = {
                    deckNavController.popBackStack()
                },
                onStartFlashcard = {
                    onStartFlashcard(deckId)
                }
            )
        }
    }
}
