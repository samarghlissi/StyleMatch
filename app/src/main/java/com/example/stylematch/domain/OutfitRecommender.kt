package com.example.stylematch.domain

import com.example.stylematch.data.Cat
import com.example.stylematch.data.ClothingItem
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.max
import kotlin.random.Random

data class Outfit(val items: List<ClothingItem>, val score: Double)

object OutfitRecommender {

    private val accessoryCategories = setOf(Cat.SHOES, Cat.BAG, Cat.HIJAB)

    // Neutres + métalliques : vont avec toutes les couleurs
    private val neutrals = setOf("Noir", "Blanc", "Gris", "Beige", "Argent", "Doré")
    private val goodPairs = setOf(
        setOf("Bleu", "Beige"), setOf("Bleu", "Marron"), setOf("Vert", "Beige"),
        setOf("Rouge", "Noir"), setOf("Jaune", "Bleu"), setOf("Rose", "Gris"),
        setOf("Marron", "Beige"), setOf("Vert", "Marron"),
        setOf("Orange", "Bleu"), setOf("Orange", "Marron"),
        setOf("Violet", "Rose"), setOf("Violet", "Jaune"),
        setOf("Bleu", "Rose"), setOf("Marron", "Jaune")
    )

    /** Harmonie de deux couleurs : neutres et paires classiques = bon, identiques = moyen, sinon = mauvais. */
    fun colorScore(a: String, b: String): Double = when {
        a in neutrals || b in neutrals -> 2.0
        setOf(a, b) in goodPairs -> 2.0
        a == b -> 1.0
        else -> -1.0
    }

    /** Niveau de chaleur visé selon la température. */
    fun targetWarmth(temp: Double): Int = when {
        temp >= 24 -> 1
        temp >= 14 -> 2
        else -> 3
    }

    /** Un short = catégorie « Short », ou un « Bas » dont le nom contient « short ». */
    private fun isShorts(i: ClothingItem) =
        i.category == Cat.SHORTS || (i.category == Cat.BOTTOM && i.name.contains("short", ignoreCase = true))

    /** Les pièces de la même occasion sont idéales ; le « Casual » peut dépanner pour Travail et Soirée. */
    private fun occasionPenalty(i: ClothingItem, occasion: String): Double? = when {
        i.occasion == occasion -> 0.0
        i.occasion == "Casual" && (occasion == "Travail" || occasion == "Soirée") -> 0.7
        else -> null
    }

    private fun weight(i: ClothingItem) = when (i.category) {
        Cat.SHOES -> 0.7
        Cat.BAG, Cat.HIJAB -> 0.5
        else -> 1.0
    }

    /**
     * Harmonie globale de TOUTES les pièces (et plus seulement quelques paires) :
     * moyenne pondérée des paires, pénalité pour chaque paire qui jure
     * et pour plus de 2 couleurs vives différentes.
     */
    fun harmony(pieces: List<ClothingItem>): Double {
        var sum = 0.0
        var weights = 0.0
        var clashes = 0
        for (i in pieces.indices) for (j in i + 1 until pieces.size) {
            val w = weight(pieces[i]) * weight(pieces[j])
            val s = colorScore(pieces[i].color, pieces[j].color)
            sum += s * w
            weights += w
            if (s < 0) clashes++
        }
        val avg = if (weights == 0.0) 2.0 else sum / weights
        val vivid = pieces.map { it.color }.filter { it !in neutrals }.distinct().size
        return avg * 2 - clashes * 1.0 - max(0, vivid - 2) * 1.5
    }

    /**
     * Tenues recommandées : (haut + bas/jupe/short) ou robe, + chaussures,
     * + veste (obligatoire s'il fait froid ou s'il pleut, facultative par temps doux,
     * jamais par forte chaleur), + sac et hijab s'ils existent.
     * Les meilleures sont choisies de façon à rester DIFFÉRENTES les unes des autres.
     */
    fun recommend(
        items: List<ClothingItem>,
        temp: Double,
        rainy: Boolean,
        occasion: String,
        limit: Int = 5,
        seed: Long = LocalDate.now().toEpochDay(),
        prefs: Map<Long, Int> = emptyMap()   // goûts appris : identifiant du vêtement -> score (-5 à +5)
    ): List<Outfit> {
        val cand = items.mapNotNull { i -> occasionPenalty(i, occasion)?.let { i to it } }
        val penalty = cand.toMap()
        val c = cand.map { it.first }

        val tops = c.filter { it.category == Cat.TOP }
        // Pantalons, jupes et shorts (shorts seulement s'il fait assez chaud)
        val bottoms = c.filter {
            (it.category == Cat.BOTTOM || it.category == Cat.SKIRT || it.category == Cat.SHORTS) &&
                !(isShorts(it) && temp < 20)
        }
        val dresses = c.filter { it.category == Cat.DRESS }
        val shoes = c.filter { it.category == Cat.SHOES }
        val outers = c.filter { it.category == Cat.OUTER }
        val bags = c.filter { it.category == Cat.BAG }
        val hijabs = c.filter { it.category == Cat.HIJAB }

        val mustOuter = temp < 14 || rainy
        val optionalOuter = !mustOuter && temp < 22
        val outerOptions: List<ClothingItem?> = when {
            outers.isEmpty() -> listOf(null)
            mustOuter -> outers
            optionalOuter -> listOf<ClothingItem?>(null) + outers
            else -> listOf(null)
        }
        val target = targetWarmth(temp)

        val bases = mutableListOf<List<ClothingItem>>()
        for (t in tops) for (b in bottoms) bases += listOf(t, b)
        for (d in dresses) bases += listOf(d)

        fun bestMatch(list: List<ClothingItem>, ref: List<ClothingItem>): ClothingItem? =
            list.maxByOrNull { x ->
                ref.sumOf { colorScore(it.color, x.color) * weight(it) } +
                    Random(seed + x.id).nextDouble() * 0.5
            }

        val result = mutableListOf<Outfit>()
        for (base in bases) for (s in shoes) for (o in outerOptions) {
            val core = listOfNotNull(*base.toTypedArray(), s, o)
            val bag = bestMatch(bags, core)
            val hijab = bestMatch(hijabs, core)
            val pieces = core + listOfNotNull(bag, hijab)

            // 1) Météo
            val clothes = pieces.filter { it.category !in accessoryCategories }
            var score = -abs(clothes.map { it.warmth }.average() - target) * 1.5
            if (o != null && optionalOuter && temp < 18) score += 0.4
            if (o != null && temp < 10 && o.warmth < 2) score -= 1.5
            val first = base.first()
            val isDress = first.category == Cat.DRESS
            val isSkirt = base.any { it.category == Cat.SKIRT }
            val isShort = base.any { isShorts(it) }
            if (temp >= 24) {
                if (isDress) score += 0.7
                if (isSkirt) score += 0.5
                if (isShort) score += 0.8
            }
            if (temp < 8 && o == null && (isDress || isSkirt)) score -= 1.0

            // 2) Couleurs (toutes les pièces)
            score += harmony(pieces)

            // 3) Occasion et petit aléa quotidien
            score -= pieces.sumOf { penalty[it] ?: 0.0 }
            score += Random(seed + pieces.sumOf { it.id }).nextDouble() * 0.3

            // 4) Goûts appris (J'aime / Je n'aime pas)
            score += pieces.sumOf { prefs[it.id] ?: 0 } * 0.3

            result += Outfit(pieces, score)
        }

        // Sélection variée : on pénalise les pièces déjà proposées
        val sorted = result.sortedByDescending { it.score }
        // On garde les meilleures de chaque type pour que robes/jupes/shorts ne soient pas écartés d'avance
        val remaining = (sorted.take(300) + sorted.groupBy { kind(it) }.values.flatMap { it.take(60) })
            .distinct().toMutableList()
        val chosen = mutableListOf<Outfit>()
        while (chosen.size < limit && remaining.isNotEmpty()) {
            // Au plus 2 tenues avec la même base (haut + bas / robe + chaussures) : pas 5 fois la même tenue avec une autre veste
            val eligible = remaining.filter { o -> chosen.count { baseKey(it) == baseKey(o) } < 2 }
            if (eligible.isEmpty()) break
            val next = eligible.maxByOrNull { o -> o.score - overlap(o, chosen) + kindBonus(o, chosen) }!!
            chosen += next
            remaining.remove(next)
        }
        return chosen
    }

    /** Base d'une tenue : pièces principales + chaussures (sans veste, sac ni hijab). */
    private fun baseKey(o: Outfit): Set<Long> =
        o.items.filter { it.category != Cat.OUTER && it.category != Cat.BAG && it.category != Cat.HIJAB }
            .map { it.id }.toSet()

    /** Type de tenue : robe, jupe, short ou pantalon. */
    private fun kind(o: Outfit): String = when {
        o.items.any { it.category == Cat.DRESS } -> "robe"
        o.items.any { it.category == Cat.SKIRT } -> "jupe"
        o.items.any { isShorts(it) } -> "short"
        else -> "pantalon"
    }

    /** Bonus si ce type de tenue n'a pas encore été proposé : on voit des robes, jupes et shorts. */
    private fun kindBonus(o: Outfit, chosen: List<Outfit>): Double =
        if (chosen.none { kind(it) == kind(o) }) 0.8 else 0.0

    private fun overlap(o: Outfit, chosen: List<Outfit>): Double {
        var p = 0.0
        for (c in chosen) for (it in o.items) {
            if (c.items.any { x -> x.id == it.id }) {
                p += when (it.category) {
                    Cat.SHOES -> 0.3
                    Cat.BAG, Cat.HIJAB -> 0.1
                    else -> 0.8
                }
            }
        }
        return p
    }
}
