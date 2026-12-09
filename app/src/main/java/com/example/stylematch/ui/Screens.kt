package com.example.stylematch.ui

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.TextButton
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle as DateTextStyle
import java.util.Locale
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.stylematch.data.hasPermission
import com.example.stylematch.data.readEventTitles
import com.example.stylematch.domain.AgendaOccasion
import com.example.stylematch.data.Cat
import com.example.stylematch.data.ClothingItem
import com.example.stylematch.data.Options
import com.example.stylematch.domain.OutfitRecommender
import java.io.File

// ---------- Composants réutilisables ----------

@Composable
fun ChipRow(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach {
            FilterChip(selected = it == selected, onClick = { onSelect(it) }, label = { Text(it) })
        }
    }
}

@Composable
fun ItemImage(item: ClothingItem, modifier: Modifier = Modifier) {
    AsyncImage(
        model = File(item.imagePath),
        contentDescription = item.name,
        contentScale = ContentScale.Crop,
        modifier = modifier
    )
}

// ---------- Écran Garde-robe ----------

@Composable
fun WardrobeScreen(vm: StyleViewModel, onAdd: () -> Unit) {
    val items by vm.items.collectAsState()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(Icons.Default.Add, contentDescription = "Ajouter")
            }
        }
    ) { padding ->
        if (items.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("Votre garde-robe est vide.\nAppuyez sur + pour ajouter un vêtement.")
                    Button(onClick = { vm.addDemoData() }) { Text("Ajouter des vêtements de démo") }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(padding)
            ) {
                items(items, key = { it.id }) { item ->
                    Card {
                        Column {
                            ItemImage(item, Modifier.fillMaxWidth().height(140.dp))
                            Column(Modifier.padding(8.dp)) {
                                Text(item.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${item.category} · ${item.color}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(item.occasion, style = MaterialTheme.typography.labelSmall)
                                    IconButton(onClick = { vm.delete(item) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Supprimer")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------- Écran Ajout d'un vêtement ----------

@Composable
fun AddItemScreen(vm: StyleViewModel, onDone: () -> Unit) {
    var uri by remember { mutableStateOf<Uri?>(null) }
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(Cat.TOP) }
    var color by remember { mutableStateOf(Options.colors.first()) }
    var warmth by remember { mutableIntStateOf(2) }
    var occasion by remember { mutableStateOf(Options.occasions.first()) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) {
        uri = it
    }

    // Appareil photo : la photo est écrite dans un fichier partagé par FileProvider
    val context = LocalContext.current
    var cameraUri by remember { mutableStateOf<Uri?>(null) }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) uri = cameraUri
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Nouveau vêtement", style = MaterialTheme.typography.headlineSmall)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                picker.launch("image/*")
            }) { Text(if (uri == null) "Choisir une photo" else "Changer la photo") }

            Button(onClick = {
                val dir = File(context.cacheDir, "photos").apply { mkdirs() }
                val file = File(dir, "cam_${System.currentTimeMillis()}.jpg")
                val photoUri = FileProvider.getUriForFile(
                    context, "${context.packageName}.fileprovider", file
                )
                cameraUri = photoUri
                camera.launch(photoUri)
            }) { Text("Prendre une photo") }
        }

        uri?.let {
            AsyncImage(
                model = it,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(200.dp)
            )
        }

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nom (ex : Jean bleu)") },
            modifier = Modifier.fillMaxWidth()
        )

        Text("Catégorie")
        ChipRow(Cat.all, category) { category = it }

        Text("Couleur")
        ChipRow(Options.colors, color) { color = it }

        Text("Chaleur")
        ChipRow(Options.warmthLabels.values.toList(), Options.warmthLabels[warmth]!!) { label ->
            warmth = Options.warmthLabels.entries.first { it.value == label }.key
        }

        Text("Occasion")
        ChipRow(Options.occasions, occasion) { occasion = it }

        Button(
            enabled = uri != null && name.isNotBlank(),
            onClick = {
                vm.addItem(name.trim(), category, color, warmth, occasion, uri!!)
                onDone()
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Enregistrer") }
    }
}

// ---------- Écran Tenues ----------

@Composable
fun OutfitsScreen(vm: StyleViewModel) {
    val items by vm.items.collectAsState()
    val weather = vm.weather

    val temp: Double
    val rainy: Boolean
    if (weather is WeatherUi.Ok) {
        temp = weather.temp
        rainy = weather.rainy
    } else {
        temp = 20.0   // valeurs par défaut si la météo est indisponible
        rainy = false
    }

    val prefs by vm.prefs.collectAsState()
    val outfits = remember(items, temp, rainy, vm.occasion, prefs) {
        OutfitRecommender.recommend(items, temp, rainy, vm.occasion, prefs = prefs)
    }

    // Position GPS : demande la permission puis recharge la météo
    var gpsMessage by remember { mutableStateOf<String?>(null) }
    val locationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        gpsMessage = if (result.values.any { it }) {
            if (vm.useCurrentLocation()) null
            else "Position introuvable. Activez la localisation du téléphone (ou simulez-la dans l'émulateur)."
        } else "Permission de localisation refusée."
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Météo du jour · ${vm.placeLabel}", style = MaterialTheme.typography.titleMedium)
                        Text(
                            when (weather) {
                                WeatherUi.Loading -> "Chargement…"
                                WeatherUi.Error -> "Indisponible (20 °C par défaut)"
                                is WeatherUi.Ok ->
                                    "${weather.temp} °C" + if (weather.rainy) " · pluie" else ""
                            }
                        )
                    }
                    Row {
                        IconButton(onClick = {
                            locationPermission.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }) {
                            Icon(Icons.Default.LocationOn, contentDescription = "Ma position")
                        }
                        IconButton(onClick = { vm.loadWeather() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Actualiser")
                        }
                    }
                }
            }
        }

        if (gpsMessage != null) {
            item { Text(gpsMessage!!, style = MaterialTheme.typography.bodySmall) }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Occasion")
                ChipRow(Options.occasions, vm.occasion) { vm.occasion = it }
            }
        }

        if (outfits.isEmpty()) {
            item {
                Text(
                    "Aucune tenue possible pour cette occasion.\n" +
                        "Ajoutez au moins un haut, un bas et des chaussures."
                )
            }
        }

        items(outfits) { outfit ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    OutfitItemsRow(outfit.items)
                    Row {
                        TextButton(onClick = { vm.rate(outfit.items, 1) }) { Text("👍 J’aime") }
                        TextButton(onClick = { vm.rate(outfit.items, -1) }) { Text("👎 Bof") }
                    }
                }
            }
        }
    }
}


// ---------- Écran Calendrier ----------

private fun frMonth(month: java.time.Month): String =
    month.getDisplayName(DateTextStyle.FULL, Locale.FRENCH).replaceFirstChar { it.uppercase() }

@Composable
private fun OutfitItemsRow(list: List<ClothingItem>) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        list.forEach {
            Column(Modifier.width(80.dp)) {
                ItemImage(it, Modifier.fillMaxWidth().height(100.dp))
                Text(it.name, style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
        }
    }
}

@Composable
fun CalendarScreen(vm: StyleViewModel) {
    val items by vm.items.collectAsState()
    val planned by vm.planned.collectAsState()
    val weather = vm.weather
    val temp = if (weather is WeatherUi.Ok) weather.temp else 20.0
    val rainy = if (weather is WeatherUi.Ok) weather.rainy else false

    var month by remember { mutableStateOf(YearMonth.now()) }
    var selected by remember { mutableStateOf(LocalDate.now()) }
    val today = LocalDate.now()

    val plannedDates = planned.map { it.date }.toSet()
    val plannedForDay = planned.find { it.date == selected.toString() }
    val plannedItems = if (plannedForDay == null) emptyList() else {
        val ids = plannedForDay.itemIds.split(",").mapNotNull { it.toLongOrNull() }
        items.filter { it.id in ids }
    }
    val prefs by vm.prefs.collectAsState()
    val suggestions = remember(items, temp, rainy, vm.occasion, selected, prefs) {
        OutfitRecommender.recommend(
            items, temp, rainy, vm.occasion, seed = selected.toEpochDay(), prefs = prefs
        )
    }

    // Agenda du téléphone : lit les événements du jour et en déduit l'occasion
    val context = LocalContext.current
    var agendaMessage by remember(selected) { mutableStateOf<String?>(null) }
    fun loadAgenda() {
        val titles = readEventTitles(context, selected)
        val found = AgendaOccasion.fromTitles(titles)
        if (found != null) vm.occasion = found
        agendaMessage = when {
            titles.isEmpty() -> "Aucun événement dans l'agenda ce jour-là."
            found != null -> "Événements : ${titles.joinToString(", ")}\nOccasion choisie : $found"
            else -> "Événements : ${titles.joinToString(", ")}\nAucune occasion reconnue."
        }
    }
    val agendaPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) loadAgenda() else agendaMessage = "Permission de l'agenda refusée."
    }
    val label = "${selected.dayOfMonth} ${frMonth(selected.month)} ${selected.year}"

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // En-tête du mois
        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { month = month.minusMonths(1) }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Mois précédent")
                }
                Text(
                    "${frMonth(month.month)} ${month.year}",
                    style = MaterialTheme.typography.titleLarge
                )
                IconButton(onClick = { month = month.plusMonths(1) }) {
                    Icon(Icons.Default.ArrowForward, contentDescription = "Mois suivant")
                }
            }
        }

        // Grille des jours (lundi en premier)
        item {
            Column {
                Row(Modifier.fillMaxWidth()) {
                    listOf("L", "M", "M", "J", "V", "S", "D").forEach {
                        Text(
                            it, Modifier.weight(1f), textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
                val offset = month.atDay(1).dayOfWeek.value - 1
                val cells: List<LocalDate?> =
                    List(offset) { null } + (1..month.lengthOfMonth()).map { month.atDay(it) }
                val padded = cells + List((7 - cells.size % 7) % 7) { null }
                padded.chunked(7).forEach { week ->
                    Row(Modifier.fillMaxWidth()) {
                        week.forEach { d ->
                            val isSelected = d != null && d == selected
                            val textColor =
                                if (isSelected) MaterialTheme.colorScheme.onPrimary else Color.Unspecified
                            Box(
                                Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .padding(2.dp)
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary
                                        else Color.Transparent,
                                        CircleShape
                                    )
                                    .clickable(enabled = d != null) { if (d != null) selected = d },
                                contentAlignment = Alignment.Center
                            ) {
                                if (d != null) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            "${d.dayOfMonth}",
                                            color = textColor,
                                            fontWeight = if (d == today) FontWeight.Bold else FontWeight.Normal
                                        )
                                        Text(
                                            if (d.toString() in plannedDates) "•" else " ",
                                            color = if (isSelected) textColor
                                            else MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Tenue déjà planifiée pour le jour choisi
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Tenue du $label", style = MaterialTheme.typography.titleMedium)
                if (plannedItems.isEmpty()) {
                    Text("Aucune tenue planifiée pour ce jour.")
                } else {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            OutfitItemsRow(plannedItems)
                            TextButton(onClick = { vm.unplan(selected.toString()) }) {
                                Text("Retirer la tenue")
                            }
                        }
                    }
                }
            }
        }

        // Agenda du téléphone
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Button(onClick = {
                    if (hasPermission(context, Manifest.permission.READ_CALENDAR)) loadAgenda()
                    else agendaPermission.launch(Manifest.permission.READ_CALENDAR)
                }) { Text("Lire mon agenda") }
                agendaMessage?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            }
        }

        // Propositions pour planifier
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Planifier une tenue", style = MaterialTheme.typography.titleMedium)
                ChipRow(Options.occasions, vm.occasion) { vm.occasion = it }
            }
        }

        if (suggestions.isEmpty()) {
            item {
                Text(
                    "Aucune tenue possible pour cette occasion.\n" +
                        "Ajoutez au moins un haut, un bas et des chaussures."
                )
            }
        }

        items(suggestions) { outfit ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutfitItemsRow(outfit.items)
                    Button(onClick = { vm.plan(selected.toString(), outfit.items) }) {
                        Text("Planifier le ${selected.dayOfMonth} ${frMonth(selected.month)}")
                    }
                }
            }
        }
    }
}
