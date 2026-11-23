package ru.serg.composeweatherapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import ru.serg.language_selection.LanguageSelectionScreen
import ru.serg.navigation.nav3.LanguageSelectionScreenNav

@Composable
fun EntryProviderScope<NavKey>.LanguageSelectionScreenNavigation(
    navigateBack: () -> Unit
) =
    entry<LanguageSelectionScreenNav> {
        LanguageSelectionScreen(
            navigateBack = navigateBack
        )
    }
