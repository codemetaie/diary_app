package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.DiaryDatabase
import com.example.data.DiaryEntry
import com.example.data.DiaryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class DiaryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: DiaryRepository

    init {
        val database = DiaryDatabase.getDatabase(application)
        repository = DiaryRepository(database.diaryDao())
        
        // Seed database if empty - collects only the first emission then finishes
        viewModelScope.launch {
            val entries = repository.allEntries.first()
            if (entries.isEmpty()) {
                seedDummyEntries()
            }
        }
    }

    // State Flows
    val allEntries: StateFlow<List<DiaryEntry>> = repository.allEntries
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // UI Navigation State: "Home", "Calendar", "Stats", "Write"
    private val _currentTab = MutableStateFlow("Home")
    val currentTab: StateFlow<String> = _currentTab.asStateFlow()

    // Mode Option: Interactive UI vs Smartphone Mockup Presentation/Showcase
    private val _showcaseMode = MutableStateFlow(true)
    val showcaseMode: StateFlow<Boolean> = _showcaseMode.asStateFlow()

    // Presentation Layout Choice: Side-by-Side Light and Dark previews
    private val _showcaseIsSideBySide = MutableStateFlow(true)
    val showcaseIsSideBySide: StateFlow<Boolean> = _showcaseIsSideBySide.asStateFlow()

    // App Theme State: Light Mode / Dark Mode inside the mockups
    private val _isMockupDarkMode = MutableStateFlow(false)
    val isMockupDarkMode: StateFlow<Boolean> = _isMockupDarkMode.asStateFlow()

    // Active Edit / Detail ID
    private val _selectedId = MutableStateFlow<Int?>(null)
    val selectedId: StateFlow<Int?> = _selectedId.asStateFlow()

    // Theme customization states
    val selectedThemeName = MutableStateFlow("Sunset Violet") // "Sunset Violet", "Emerald Sage", "Rose Quartz", "Ocean Calm", "Honey Peach"
    val selectedFontName = MutableStateFlow("Sans-Serif")    // "Sans-Serif", "Serif", "Monospace", "Cursive"
    val isCustomAccentEnabled = MutableStateFlow(false)
    val customAccentColorHex = MutableStateFlow("#7C3AED") // Custom chosen accent color hex

    // Temporary values for draft/new entry
    val draftTitle = MutableStateFlow("")
    val draftContent = MutableStateFlow("")
    val draftMood = MutableStateFlow("Good") // Default mood: "Good"
    val draftLocation = MutableStateFlow("My Desk")
    val draftTagline = MutableStateFlow("Daily")
    val draftMediaUris = MutableStateFlow<List<String>>(emptyList()) // Pictures/videos attached

    fun selectTab(tab: String) {
        _currentTab.value = tab
    }

    fun setShowcaseMode(enabled: Boolean) {
        _showcaseMode.value = enabled
    }

    fun setShowcaseSideBySide(enabled: Boolean) {
        _showcaseIsSideBySide.value = enabled
    }

    fun toggleMockupDarkMode() {
        _isMockupDarkMode.value = !_isMockupDarkMode.value
    }

    fun setMockupDarkMode(enabled: Boolean) {
        _isMockupDarkMode.value = enabled
    }

    fun startNewEntry() {
        _selectedId.value = null
        draftTitle.value = ""
        draftContent.value = ""
        draftMood.value = "Good"
        draftLocation.value = ""
        draftTagline.value = ""
        draftMediaUris.value = emptyList()
        _currentTab.value = "Write"
    }

    fun startEditEntry(entry: DiaryEntry) {
        _selectedId.value = entry.id
        draftTitle.value = entry.title
        draftContent.value = entry.content
        draftMood.value = entry.mood
        draftLocation.value = entry.location ?: ""
        draftTagline.value = entry.tagline ?: ""
        draftMediaUris.value = entry.mediaUris?.split(",")?.filter { it.isNotBlank() } ?: emptyList()
        _currentTab.value = "Write"
    }

    fun saveDraft() {
        val title = draftTitle.value.ifBlank { "Untitled Entry" }
        val content = draftContent.value.ifBlank { "No content written" }
        val mood = draftMood.value
        val location = draftLocation.value.ifBlank { null }
        val tagline = draftTagline.value.ifBlank { null }
        val mediaUrisStr = draftMediaUris.value.joinToString(",").ifBlank { null }
        val timestamp = System.currentTimeMillis()

        viewModelScope.launch {
            val id = _selectedId.value
            if (id != null) {
                // Update
                val updatedEntry = DiaryEntry(
                    id = id,
                    title = title,
                    content = content,
                    timestamp = timestamp,
                    mood = mood,
                    location = location,
                    tagline = tagline,
                    mediaUris = mediaUrisStr
                )
                repository.update(updatedEntry)
            } else {
                // Create New
                val newEntry = DiaryEntry(
                    title = title,
                    content = content,
                    timestamp = timestamp,
                    mood = mood,
                    location = location,
                    tagline = tagline,
                    mediaUris = mediaUrisStr
                )
                repository.insert(newEntry)
            }
            _currentTab.value = "Home"
        }
    }

    fun deleteEntry(entry: DiaryEntry) {
        viewModelScope.launch {
            repository.delete(entry)
            if (_selectedId.value == entry.id) {
                _selectedId.value = null
            }
        }
    }

    // Stats calculations
    fun getMoodStreak(entries: List<DiaryEntry>): Int {
        if (entries.isEmpty()) return 0
        // Standard streak logic based on entries on sequential days
        val sdf = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        val days = entries.map { sdf.format(Date(it.timestamp)) }.distinct().sortedDescending()
        
        var streak = 1
        val cal = Calendar.getInstance()
        
        for (i in 0 until days.size - 1) {
            val format1 = sdf.parse(days[i])
            val format2 = sdf.parse(days[i+1])
            if (format1 != null && format2 != null) {
                val diff = (format1.time - format2.time) / (1000 * 60 * 60 * 24)
                if (diff <= 1) {
                    streak++
                } else {
                    break
                }
            }
        }
        return streak
    }

    private suspend fun seedDummyEntries() {
        val cal = Calendar.getInstance()
        
        // Let's create timestamps matching the image: May 20, May 18, May 15, May 10
        cal.set(2026, Calendar.MAY, 20, 22, 30, 0)
        val t20 = cal.timeInMillis

        cal.set(2026, Calendar.MAY, 18, 21, 15, 0)
        val t18 = cal.timeInMillis

        cal.set(2026, Calendar.MAY, 15, 20, 45, 0)
        val t15 = cal.timeInMillis

        cal.set(2026, Calendar.MAY, 10, 23, 20, 0)
        val t10 = cal.timeInMillis

        val d1 = DiaryEntry(
            title = "A beautiful day",
            content = "Today was amazing. I woke up feeling grateful for another beautiful day. I spent time with my family, went for a walk, and enjoyed the little things. It's the little moments that make life so special.",
            timestamp = t20,
            mood = "Good",
            location = "Sunset Park",
            tagline = "Family"
        )
        val d2 = DiaryEntry(
            title = "Grateful moments",
            content = "I'm so thankful for the people around me who support me every day. Had a great sync with the design team and got to finish checking off all requirements for the presentation.",
            timestamp = t18,
            mood = "Great",
            location = "Co-working Space",
            tagline = "Gratitude"
        )
        val d3 = DiaryEntry(
            title = "Learning new things",
            content = "Learnt something new today. Progress is progress, no matter how small. I spent two hours studying visual layout principles and glassmorphic overlay depth rendering. Extremely exciting!",
            timestamp = t15,
            mood = "Okay",
            location = "Home Library",
            tagline = "Study"
        )
        val d4 = DiaryEntry(
            title = "Weekend vibes",
            content = "Relaxed, recharged, and ready for the new week. Went on a long hike in the hills, saw some beautiful nature, and cleared my mind of all secondary noise.",
            timestamp = t10,
            mood = "Great",
            location = "Mountain Trails",
            tagline = "Nature"
        )

        repository.insert(d1)
        repository.insert(d2)
        repository.insert(d3)
        repository.insert(d4)
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(DiaryViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return DiaryViewModel(application) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
