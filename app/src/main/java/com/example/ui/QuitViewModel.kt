package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Craving
import com.example.data.QuitRepository
import com.example.data.QuitSession
import com.example.data.GeminiClient
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// Helper class for UI presentation of health recovery milestones
data class HealthMilestone(
    val id: Int,
    val titleBn: String,
    val titleEn: String,
    val infoBn: String,
    val infoEn: String,
    val durationMs: Long
)

class QuitViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = QuitRepository(application)

    // Dynamic states
    var quitTimestamp = MutableStateFlow(repository.preferences.quitTimestamp)
    var dailyCigarettes = MutableStateFlow(repository.preferences.dailyCigarettes)
    var pricePerCigarette = MutableStateFlow(repository.preferences.pricePerCigarette)
    var currencySymbol = MutableStateFlow(repository.preferences.currencySymbol)
    var userName = MutableStateFlow(repository.preferences.userName)

    // Current elapsed time in milliseconds (updated dynamically via ticker)
    private val _elapsedTimeMs = MutableStateFlow(0L)
    val elapsedTimeMs: StateFlow<Long> = _elapsedTimeMs.asStateFlow()

    // Room database flows mapping directly
    val cravingsList: StateFlow<List<Craving>> = repository.allCravings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quitSessionsList: StateFlow<List<QuitSession>> = repository.allQuitSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // AI Motivational states
    private val _aiRecommendation = MutableStateFlow<String?>(null)
    val aiRecommendation: StateFlow<String?> = _aiRecommendation.asStateFlow()

    private val _aiLoading = MutableStateFlow(false)
    val aiLoading: StateFlow<Boolean> = _aiLoading.asStateFlow()

    private var tickerJob: Job? = null

    init {
        startTicker()
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            while (true) {
                _elapsedTimeMs.value = System.currentTimeMillis() - quitTimestamp.value
                delay(1000)
            }
        }
    }

    fun updateQuitTimestamp(timestamp: Long) {
        repository.preferences.quitTimestamp = timestamp
        quitTimestamp.value = timestamp
        _elapsedTimeMs.value = System.currentTimeMillis() - timestamp
    }

    fun updateProfileSettings(name: String, cigarettes: Int, price: Float, currency: String) {
        repository.preferences.userName = name
        repository.preferences.dailyCigarettes = cigarettes
        repository.preferences.pricePerCigarette = price
        repository.preferences.currencySymbol = currency

        userName.value = name
        dailyCigarettes.value = cigarettes
        pricePerCigarette.value = price
        currencySymbol.value = currency
    }

    fun logCraving(intensity: Int, trigger: String, notes: String) {
        viewModelScope.launch {
            repository.logCraving(intensity, trigger, notes)
        }
    }

    fun deleteCraving(id: Int) {
        viewModelScope.launch {
            repository.deleteCraving(id)
        }
    }

    fun clearCravings() {
        viewModelScope.launch {
            repository.clearCravings()
        }
    }

    fun triggerAiCoach(intensity: Int, trigger: String) {
        viewModelScope.launch {
            _aiLoading.value = true
            _aiRecommendation.value = null
            val days = elapsedTimeMs.value.toDouble() / (24 * 3600 * 1000L)
            val advice = GeminiClient.getMotivationalMessage(days, trigger, intensity)
            _aiRecommendation.value = advice
            _aiLoading.value = false
        }
    }

    fun clearAiMessage() {
        _aiRecommendation.value = null
    }

    fun recordRelapse(notes: String) {
        viewModelScope.launch {
            // Record current session in historical room sessions
            repository.recordRelapse(quitTimestamp.value, notes)
            // Reset current quit mark to immediately now
            val now = System.currentTimeMillis()
            updateQuitTimestamp(now)
        }
    }

    fun clearSessionsHistory() {
        viewModelScope.launch {
            repository.clearSessions()
        }
    }

    // List of standard WHO Recovery milestones
    val healthMilestones = listOf(
        HealthMilestone(
            id = 1,
            titleBn = "হৃদস্পন্দন স্বাভাবিক হওয়া",
            titleEn = "Blood Pressure & Heart Rate Normalizes",
            infoBn = "ধূমপান ছড়ার মাত্র ২০ মিনিটের মধ্যে রক্তচাপ ও পালস রেট স্বাভাবিক অবস্থায় ফিরে আসে।",
            infoEn = "Within just 20 minutes, your heart rate and blood pressure drop back to normal.",
            durationMs = 20 * 60 * 1000L // 20 minutes
        ),
        HealthMilestone(
            id = 2,
            titleBn = "কার্বন মনোক্সাইড নির্গমন",
            titleEn = "Carbon Monoxide Drops to Normal",
            infoBn = "১২ ঘণ্টার মধ্যে রক্তের ক্ষতিকর কার্বন মনোক্সাইড লেভেল স্বাভাবিক হয়ে আসে এবং অক্সিজেন লেভেল বৃদ্ধি পায়।",
            infoEn = "In 12 hours, carbon monoxide levels in your bloodstream plummet, letting oxygen thrive.",
            durationMs = 12 * 3600 * 1000L // 12 hours
        ),
        HealthMilestone(
            id = 3,
            titleBn = "হার্ট অ্যাটাকের ঝুঁকি কমা",
            titleEn = "Heart Attack Risk Drops",
            infoBn = "২৪ ঘণ্টার মধ্যে ফুসফুস পুনরায় বিশুদ্ধ হতে শুরু করে এবং কার্ডিয়াক স্পাজম এর ঝুঁকি কমতে থাকে।",
            infoEn = "In 24 hours, nicotine levels in the body drop and anxiety starts fading as circulation recovers.",
            durationMs = 24 * 3600 * 1000L // 24 hours
        ),
        HealthMilestone(
            id = 4,
            titleBn = "স্বাদ ও ঘ্রাণশক্তি ফিরে আসা",
            titleEn = "Taste & Smell Regeneration",
            infoBn = "৪৮ ঘণ্টার মধ্যে স্নায়ু প্রান্তগুলি মেরামতি লাভ করে। আপনার খাদ্য চেনার স্বাদ ও ঘ্রাণ দ্বিগুণ উন্নত হয়।",
            infoEn = "In 48 hours, damaged nerve endings start regrowing, dramatically enhancing taste and smell.",
            durationMs = 48 * 3600 * 1000L // 48 hours
        ),
        HealthMilestone(
            id = 5,
            titleBn = "ফুসফুসের শ্বাস প্রশ্বাস সহজ হওয়া",
            titleEn = "Bronchial Tubes Relax",
            infoBn = "৭২ ঘণ্টার মধ্যে ব্রোঙ্কিয়াল টিউবগুলি রিল্যাক্স হতে থাকে। ফুসফুসে বায়ু চলাচলের ক্ষমতা ব্যাপকভাবে বাড়ে।",
            infoEn = "In 72 hours, breathing becomes notably easier as airways open up and energy levels spike.",
            durationMs = 72 * 3600 * 1000L // 72 hours
        ),
        HealthMilestone(
            id = 6,
            titleBn = "রক্ত সঞ্চালন ও ফুসফুসের ক্ষমতা",
            titleEn = "Circulation & Lung Function",
            infoBn = "২ সপ্তাহ থেকে ৩ মাসের মধ্যে আপনার রক্ত চলাচল ব্যবস্থার অবিশ্বাস্য উন্নতি ঘটে। হাঁটার গতি বাড়ে।",
            infoEn = "In 2 weeks to 3 months, walking becomes easier, circulation spikes, and lung function grows by 30%.",
            durationMs = 14 * 24 * 3600 * 1000L // 2 weeks
        ),
        HealthMilestone(
            id = 7,
            titleBn = "ফুসফুসের ধূলিকণা পরিষ্কার ক্ষমতা",
            titleEn = "Sooting Coughs Subside",
            infoBn = "১ থেকে ৯ মাসের মধ্যে ফুসফুসের সিলিয়া পুনর্গঠিত হয় যা ফুসফুসের কণা ও ইনফেকশন কমানোর কাজ করে।",
            infoEn = "In 1 to 9 months, airways are fully cleared of heavy congestion; coughing and fatigue fade completely.",
            durationMs = 90 * 24 * 3600 * 1000L // 3 months (90 days approximation)
        ),
        HealthMilestone(
            id = 8,
            titleBn = "হৃদরোগের ঝুঁকি অর্ধেক হওয়া",
            titleEn = "Coronary Heart Disease Risk Cut in Half",
            infoBn = "১ বছরে আপনার হার্ট অ্যাটাক ও করোনারি হার্ট ডিজিজের ঝুঁকি একজন সক্রিয় ধূমপায়ীর চেয়ে ঠিক অর্ধেক কমে আসবে।",
            infoEn = "In 1 year, your added risk of coronary heart disease drops to exactly half of that of a smoker.",
            durationMs = 365 * 24 * 3600 * 1000L // 1 year (365 days)
        )
    )

    override fun onCleared() {
        super.onCleared()
        tickerJob?.cancel()
    }
}
