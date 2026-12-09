package com.example.stylematch.data

import androidx.room.Entity
import androidx.room.PrimaryKey

object Cat {
    const val TOP = "Haut"
    const val BOTTOM = "Bas"
    const val SHOES = "Chaussures"
    const val OUTER = "Veste"
    const val DRESS = "Robe"
    const val SHORTS = "Short"
    const val SKIRT = "Jupe"
    const val BAG = "Sac à main"
    const val HIJAB = "Hijab"
    val all = listOf(TOP, BOTTOM, SHORTS, SKIRT, DRESS, SHOES, OUTER, BAG, HIJAB)
}

object Options {
    val colors = listOf("Noir", "Blanc", "Gris", "Beige", "Bleu", "Rouge", "Vert", "Jaune", "Marron", "Rose",
        "Orange", "Violet", "Argent", "Doré")
    val occasions = listOf("Casual", "Travail", "Sport", "Soirée")
    val warmthLabels = mapOf(1 to "Léger", 2 to "Moyen", 3 to "Chaud")
}

@Entity(tableName = "clothes")
data class ClothingItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val color: String,
    val warmth: Int,       // 1 = léger, 2 = moyen, 3 = chaud
    val occasion: String,
    val imagePath: String
)
