package ru.serg.language_selection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.serg.datastore.DataStoreDataSource
import ru.serg.model.enums.Language
import javax.inject.Inject

@HiltViewModel
class LanguageSelectionViewModel @Inject constructor(
    private val dataStoreDataSource: DataStoreDataSource
) : ViewModel() {

    private val _selectedLanguage = MutableStateFlow(Language.SYSTEM)
    val selectedLanguage: StateFlow<Language> = _selectedLanguage.asStateFlow()

    init {
        viewModelScope.launch {
            dataStoreDataSource.selectedLanguage.collect { languageCode ->
                _selectedLanguage.value = Language.fromCode(languageCode)
            }
        }
    }

    fun onLanguageSelected(languageCode: String) {
        viewModelScope.launch {
            dataStoreDataSource.saveLanguage(languageCode)
        }
    }
}
