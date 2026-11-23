@file:OptIn(ExperimentalMaterial3Api::class)

package ru.serg.language_selection

import android.app.LocaleManager
import android.content.Context
import android.os.Build
import android.os.LocaleList
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIos
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.os.LocaleListCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ru.serg.designsystem.theme.headerModifier
import ru.serg.designsystem.theme.headerStyle
import ru.serg.designsystem.top_item.TopBar
import ru.serg.designsystem.top_item.TopBarHolder
import ru.serg.model.enums.Language
import ru.serg.strings.R.string
import java.util.Locale

@Composable
fun LanguageSelectionScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LanguageSelectionViewModel = hiltViewModel()
) {
    val appBarState = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val header = stringResource(id = string.language_selection)

    val context = LocalContext.current
    val selectedLanguage = getLanguageCode(context)

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .consumeWindowInsets(
                WindowInsets.navigationBars
            )
            .imePadding(),
        topBar = {
            TopBar(
                holder = remember {
                    TopBarHolder(
                        header = header,
                        leftIconImageVector = Icons.AutoMirrored.Rounded.ArrowBackIos,
                        rightIconImageVector = null,
                        onLeftIconClick = { navigateBack() },
                        onRightIconClick = null,
                        appBarState = appBarState
                    )
                },
            )
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .nestedScroll(appBarState.nestedScrollConnection)
        ) {

            item {
                Text(
                    text = stringResource(id = string.choose_app_language),
                    style = headerStyle,
                    modifier = Modifier.headerModifier()
                )
            }

            items(Language.entries.toList()) { language ->
                LanguageItem(
                    language = language,
                    isSelected = selectedLanguage == language.code,
                    onLanguageSelected = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            context.getSystemService(LocaleManager::class.java).applicationLocales =
                                LocaleList.forLanguageTags(language.code)

                        } else {
                            AppCompatDelegate.setApplicationLocales(
                                LocaleListCompat.forLanguageTags(
                                    language.code
                                )
                            )
                        }

                        val langCode = if (language == Language.SYSTEM) {
//                            Resources.getSystem().configuration.locales[0].language
                            Locale.getDefault().language
                        } else {
                            language.code
                        }
                        viewModel.onLanguageSelected(langCode)
                    }
                )
            }

            item {
                Spacer(Modifier.padding(WindowInsets.navigationBars.asPaddingValues()))
            }
        }
    }
}

private fun getLanguageCode(context: Context): String {
    val locale = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        context.getSystemService(LocaleManager::class.java)
            ?.applicationLocales
            ?.get(0)
    } else {
        AppCompatDelegate.getApplicationLocales().get(0)
    }
    return locale?.language ?: "system"
}

