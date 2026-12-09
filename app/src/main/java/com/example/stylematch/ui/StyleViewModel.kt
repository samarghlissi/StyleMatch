package com.example.stylematch.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.stylematch.data.AppDatabase
import com.example.stylematch.data.ClothingItem
import com.example.stylematch.data.ItemPreference
import com.example.stylematch.data.PlannedOutfit
import com.example.stylematch.data.WeatherService
import com.example.stylematch.data.cancelMorningNotification
import com.example.stylematch.data.lastKnownPosition
import com.example.stylematch.data.scheduleMorningNotification
import com.example.stylematch.data.copyToInternalStorage
import com.example.stylematch.data.insertDemoItems
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface WeatherUi {
    data object Loading : WeatherUi
    data class Ok(val temp: Double, val rainy: Boolean) : WeatherUi
    data object Error : WeatherUi
}

class StyleViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.get(app).dao()

    private val plannedDao = AppDatabase.get(app).planned()

    val planned = plannedDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val items = dao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    var weather by mutableStateOf<WeatherUi>(WeatherUi.Loading)
        private set

    var occasion by mutableStateOf("Casual")

    // --- Goûts appris (J'aime / Je n'aime pas) ---
    private val prefDao = AppDatabase.get(app).prefs()

    val prefs = prefDao.observeAll()
        .map { list -> list.associate { it.itemId to it.score } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    /** delta = +1 (J'aime) ou -1 (Je n'aime pas) pour chaque pièce de la tenue. */
    fun rate(outfitItems: List<ClothingItem>, delta: Int) {
        viewModelScope.launch {
            val current = prefs.value
            outfitItems.forEach {
                val score = ((current[it.id] ?: 0) + delta).coerceIn(-5, 5)
                prefDao.upsert(ItemPreference(it.id, score))
            }
        }
    }

    // --- Position (Tunis par défaut, ou GPS) ---
    var placeLabel by mutableStateOf("Tunis")
        private set
    private var currentLat = 36.8065
    private var currentLon = 10.1815

    /** Utilise la dernière position connue du téléphone. Retourne false si elle est introuvable. */
    fun useCurrentLocation(): Boolean {
        val position = lastKnownPosition(getApplication()) ?: return false
        placeLabel = "Position GPS"
        loadWeather(position.first, position.second)
        return true
    }

    fun useDefaultLocation() {
        placeLabel = "Tunis"
        loadWeather(36.8065, 10.1815)
    }

    // --- Notification du matin ---
    private val store = app.getSharedPreferences("stylematch", Context.MODE_PRIVATE)

    var morningNotif by mutableStateOf(store.getBoolean("morning", false))
        private set

    fun setMorningNotification(enabled: Boolean) {
        morningNotif = enabled
        store.edit().putBoolean("morning", enabled).apply()
        if (enabled) scheduleMorningNotification(getApplication())
        else cancelMorningNotification(getApplication())
    }

    init { loadWeather() }

    fun loadWeather(lat: Double = currentLat, lon: Double = currentLon) {
        currentLat = lat
        currentLon = lon
        weather = WeatherUi.Loading
        viewModelScope.launch {
            weather = try {
                val c = WeatherService.api.getWeather(lat, lon).current
                WeatherUi.Ok(c.temperature_2m, c.precipitation > 0.0)
            } catch (e: Exception) {
                WeatherUi.Error
            }
        }
    }

    fun addItem(
        name: String, category: String, color: String,
        warmth: Int, occasion: String, imageUri: Uri
    ) {
        viewModelScope.launch {
            val path = withContext(Dispatchers.IO) {
                copyToInternalStorage(getApplication(), imageUri)
            }
            dao.insert(
                ClothingItem(
                    name = name, category = category, color = color,
                    warmth = warmth, occasion = occasion, imagePath = path
                )
            )
        }
    }

    fun addDemoData() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { insertDemoItems(getApplication(), dao) }
        }
    }

    /** Planifie une tenue pour un jour (date au format AAAA-MM-JJ). */
    fun plan(date: String, outfitItems: List<ClothingItem>) {
        viewModelScope.launch {
            plannedDao.upsert(
                PlannedOutfit(date, outfitItems.joinToString(",") { it.id.toString() })
            )
        }
    }

    fun unplan(date: String) {
        viewModelScope.launch { plannedDao.delete(date) }
    }

    fun delete(item: ClothingItem) {
        viewModelScope.launch { dao.delete(item) }
    }
}
