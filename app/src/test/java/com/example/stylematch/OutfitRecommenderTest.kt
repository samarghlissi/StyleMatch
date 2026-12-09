package com.example.stylematch

import com.example.stylematch.data.Cat
import com.example.stylematch.data.ClothingItem
import com.example.stylematch.domain.OutfitRecommender
import com.example.stylematch.domain.AgendaOccasion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OutfitRecommenderTest {

    private fun item(id: Long, cat: String, color: String, warmth: Int, occasion: String = "Casual") =
        ClothingItem(id, "x$id", cat, color, warmth, occasion, "")

    @Test
    fun neutralColorsScoreHigherThanClashingColors() {
        assertTrue(
            OutfitRecommender.colorScore("Noir", "Rouge") >
                OutfitRecommender.colorScore("Rouge", "Vert")
        )
    }

    @Test
    fun coldWeatherPrefersWarmClothes() {
        val items = listOf(
            item(1, Cat.TOP, "Noir", 1), item(2, Cat.TOP, "Noir", 3),
            item(3, Cat.BOTTOM, "Bleu", 2), item(4, Cat.SHOES, "Noir", 2)
        )
        val best = OutfitRecommender.recommend(items, temp = 5.0, rainy = false, occasion = "Casual").first()
        assertTrue(best.items.any { it.id == 2L })
    }

    @Test
    fun hotWeatherPrefersLightClothes() {
        val items = listOf(
            item(1, Cat.TOP, "Blanc", 1), item(2, Cat.TOP, "Blanc", 3),
            item(3, Cat.BOTTOM, "Beige", 1), item(4, Cat.SHOES, "Noir", 1)
        )
        val best = OutfitRecommender.recommend(items, temp = 32.0, rainy = false, occasion = "Casual").first()
        assertTrue(best.items.any { it.id == 1L })
    }

    @Test
    fun rainAddsAJacketWhenAvailable() {
        val items = listOf(
            item(1, Cat.TOP, "Noir", 2), item(2, Cat.BOTTOM, "Bleu", 2),
            item(3, Cat.SHOES, "Noir", 2), item(4, Cat.OUTER, "Noir", 2)
        )
        val best = OutfitRecommender.recommend(items, temp = 20.0, rainy = true, occasion = "Casual").first()
        assertTrue(best.items.any { it.category == Cat.OUTER })
    }

    @Test
    fun noOutfitWithoutShoes() {
        val items = listOf(item(1, Cat.TOP, "Noir", 2), item(2, Cat.BOTTOM, "Bleu", 2))
        assertTrue(OutfitRecommender.recommend(items, 20.0, false, "Casual").isEmpty())
    }

    @Test
    fun occasionFilterIsApplied() {
        val items = listOf(
            item(1, Cat.TOP, "Noir", 2, "Travail"), item(2, Cat.BOTTOM, "Gris", 2, "Travail"),
            item(3, Cat.SHOES, "Noir", 2, "Travail")
        )
        assertTrue(OutfitRecommender.recommend(items, 20.0, false, "Sport").isEmpty())
        assertEquals(1, OutfitRecommender.recommend(items, 20.0, false, "Travail").size)
    }

    @Test
    fun dressReplacesTopAndBottom() {
        val items = listOf(item(1, Cat.DRESS, "Noir", 1), item(2, Cat.SHOES, "Noir", 1))
        val best = OutfitRecommender.recommend(items, 30.0, false, "Casual").first()
        assertEquals(2, best.items.size)
        assertTrue(best.items.any { it.category == Cat.DRESS })
    }

    @Test
    fun skirtIsUsedAsABottom() {
        val items = listOf(
            item(1, Cat.TOP, "Blanc", 1), item(2, Cat.SKIRT, "Beige", 1), item(3, Cat.SHOES, "Noir", 1)
        )
        val best = OutfitRecommender.recommend(items, 30.0, false, "Casual").first()
        assertTrue(best.items.any { it.category == Cat.SKIRT })
    }

    @Test
    fun handbagIsAddedWhenAvailable() {
        val items = listOf(
            item(1, Cat.DRESS, "Noir", 1), item(2, Cat.SHOES, "Noir", 1), item(3, Cat.BAG, "Rouge", 1)
        )
        val best = OutfitRecommender.recommend(items, 30.0, false, "Casual").first()
        assertTrue(best.items.any { it.category == Cat.BAG })
    }

    @Test
    fun metallicColorsMatchEverything() {
        assertEquals(2.0, OutfitRecommender.colorScore("Argent", "Violet"), 0.0)
        assertEquals(2.0, OutfitRecommender.colorScore("Orange", "Doré"), 0.0)
    }

    @Test
    fun orangeGoesWithBlueButClashesWithPink() {
        assertTrue(
            OutfitRecommender.colorScore("Orange", "Bleu") >
                OutfitRecommender.colorScore("Orange", "Rose")
        )
    }

    @Test
    fun hijabIsAddedWhenAvailable() {
        val items = listOf(
            item(1, Cat.DRESS, "Noir", 1), item(2, Cat.SHOES, "Noir", 1),
            item(3, Cat.HIJAB, "Beige", 1)
        )
        val best = OutfitRecommender.recommend(items, 30.0, false, "Casual").first()
        assertTrue(best.items.any { it.category == Cat.HIJAB })
    }

    @Test
    fun outfitWorksWithoutHijab() {
        val items = listOf(item(1, Cat.DRESS, "Noir", 1), item(2, Cat.SHOES, "Noir", 1))
        assertEquals(1, OutfitRecommender.recommend(items, 30.0, false, "Casual").size)
    }

    @Test
    fun agendaDeducesOccasionFromKeywords() {
        assertEquals("Travail", AgendaOccasion.fromTitles(listOf("Réunion d'équipe")))
        assertEquals("Sport", AgendaOccasion.fromTitles(listOf("Yoga à 18h")))
        assertEquals("Soirée", AgendaOccasion.fromTitles(listOf("Mariage de Sara")))
        assertNull(AgendaOccasion.fromTitles(listOf("Courses")))
    }

    @Test
    fun likedItemsAreRankedFirst() {
        val items = listOf(
            item(1, Cat.DRESS, "Noir", 1), item(2, Cat.DRESS, "Noir", 1), item(3, Cat.SHOES, "Noir", 1)
        )
        val best = OutfitRecommender.recommend(
            items, 20.0, false, "Casual", seed = 1L, prefs = mapOf(2L to 5)
        ).first()
        assertTrue(best.items.any { it.id == 2L })
    }

    // ---------- Nouvelles règles ----------

    @Test
    fun coldWeatherForcesAJacket() {
        val items = listOf(
            item(1, Cat.TOP, "Noir", 3), item(2, Cat.BOTTOM, "Gris", 3),
            item(3, Cat.SHOES, "Noir", 2), item(4, Cat.OUTER, "Noir", 3)
        )
        val all = OutfitRecommender.recommend(items, temp = 6.0, rainy = false, occasion = "Casual")
        assertTrue(all.isNotEmpty() && all.all { o -> o.items.any { it.category == Cat.OUTER } })
    }

    @Test
    fun jacketIsOptionalWhenMild() {
        val items = listOf(
            item(1, Cat.TOP, "Noir", 2), item(2, Cat.BOTTOM, "Gris", 2),
            item(3, Cat.SHOES, "Noir", 2), item(4, Cat.OUTER, "Noir", 2)
        )
        val all = OutfitRecommender.recommend(items, temp = 18.0, rainy = false, occasion = "Casual")
        assertTrue(all.any { o -> o.items.any { it.category == Cat.OUTER } })
        assertTrue(all.any { o -> o.items.none { it.category == Cat.OUTER } })
    }

    @Test
    fun noJacketWhenHot() {
        val items = listOf(
            item(1, Cat.TOP, "Blanc", 1), item(2, Cat.BOTTOM, "Beige", 1),
            item(3, Cat.SHOES, "Noir", 1), item(4, Cat.OUTER, "Noir", 2)
        )
        val all = OutfitRecommender.recommend(items, temp = 30.0, rainy = false, occasion = "Casual")
        assertTrue(all.all { o -> o.items.none { it.category == Cat.OUTER } })
    }

    @Test
    fun shortsAreNotWornInTheCold() {
        val items = listOf(
            item(1, Cat.TOP, "Blanc", 2), item(2, Cat.SHORTS, "Bleu", 1),
            ClothingItem(3, "Short en jean", Cat.BOTTOM, "Bleu", 1, "Casual", ""),
            item(4, Cat.BOTTOM, "Noir", 2), item(5, Cat.SHOES, "Noir", 2)
        )
        val all = OutfitRecommender.recommend(items, temp = 8.0, rainy = false, occasion = "Casual")
        assertTrue(all.isNotEmpty())
        assertTrue(all.all { o -> o.items.none { it.id == 2L || it.id == 3L } })
    }

    @Test
    fun shortsAreChosenInTheHeat() {
        val items = listOf(
            item(1, Cat.TOP, "Blanc", 1), item(2, Cat.SHORTS, "Beige", 1),
            item(3, Cat.BOTTOM, "Beige", 1), item(4, Cat.SHOES, "Noir", 1)
        )
        val best = OutfitRecommender.recommend(items, temp = 32.0, rainy = false, occasion = "Casual").first()
        assertTrue(best.items.any { it.id == 2L })
    }

    @Test
    fun dressSkirtAndPantsAllAppearInTheHeat() {
        val items = listOf(
            item(1, Cat.TOP, "Blanc", 1), item(2, Cat.BOTTOM, "Bleu", 1),
            item(3, Cat.SKIRT, "Beige", 1), item(4, Cat.DRESS, "Noir", 1),
            item(5, Cat.SHOES, "Noir", 1)
        )
        val all = OutfitRecommender.recommend(items, temp = 30.0, rainy = false, occasion = "Casual")
        assertTrue(all.any { o -> o.items.any { it.category == Cat.DRESS } })
        assertTrue(all.any { o -> o.items.any { it.category == Cat.SKIRT } })
        assertTrue(all.any { o -> o.items.any { it.category == Cat.BOTTOM } })
    }

    @Test
    fun clashingColorsAreAvoided() {
        val items = listOf(
            item(1, Cat.TOP, "Beige", 2), item(2, Cat.BOTTOM, "Beige", 2),
            item(3, Cat.SHOES, "Rouge", 2), item(4, Cat.SHOES, "Noir", 2),
            item(5, Cat.OUTER, "Vert", 3)
        )
        val best = OutfitRecommender.recommend(items, temp = 10.0, rainy = false, occasion = "Casual").first()
        assertTrue(best.items.none { it.color == "Rouge" })
    }

    @Test
    fun proposedOutfitsAreDifferent() {
        val items = listOf(
            item(1, Cat.TOP, "Blanc", 2), item(2, Cat.TOP, "Noir", 2),
            item(3, Cat.BOTTOM, "Gris", 2), item(4, Cat.BOTTOM, "Beige", 2),
            item(5, Cat.SHOES, "Noir", 2), item(6, Cat.SHOES, "Blanc", 2)
        )
        val all = OutfitRecommender.recommend(items, temp = 20.0, rainy = false, occasion = "Casual", limit = 3)
        assertEquals(3, all.map { o -> o.items.map { it.id }.toSet() }.distinct().size)
        assertTrue(all.map { o -> o.items.first { it.category == Cat.TOP }.id }.distinct().size >= 2)
    }

    @Test
    fun casualPiecesCanCompleteAWorkOutfit() {
        val items = listOf(
            item(1, Cat.TOP, "Blanc", 2, "Travail"), item(2, Cat.BOTTOM, "Noir", 2, "Travail"),
            item(3, Cat.SHOES, "Noir", 2, "Casual")
        )
        assertEquals(1, OutfitRecommender.recommend(items, 20.0, false, "Travail").size)
        assertTrue(OutfitRecommender.recommend(items, 20.0, false, "Sport").isEmpty())
    }

    @Test
    fun dressWithJacketIsProposedInTheCold() {
        val items = listOf(
            item(1, Cat.TOP, "Noir", 2), item(2, Cat.TOP, "Blanc", 2), item(3, Cat.TOP, "Gris", 2),
            item(4, Cat.BOTTOM, "Noir", 2), item(5, Cat.BOTTOM, "Gris", 2),
            item(6, Cat.DRESS, "Noir", 1), item(7, Cat.SKIRT, "Gris", 2),
            item(8, Cat.SHOES, "Noir", 2), item(9, Cat.SHOES, "Beige", 2),
            item(10, Cat.OUTER, "Noir", 3)
        )
        val all = OutfitRecommender.recommend(items, temp = 6.9, rainy = false, occasion = "Casual")
        assertTrue(all.any { o -> o.items.any { it.category == Cat.DRESS } })
        assertTrue(all.any { o -> o.items.any { it.category == Cat.SKIRT } })
        assertTrue(all.all { o -> o.items.any { it.category == Cat.OUTER } })
    }

    @Test
    fun sameBaseIsLimitedToTwoOutfits() {
        val items = listOf(
            item(1, Cat.TOP, "Beige", 3), item(2, Cat.SKIRT, "Marron", 2), item(3, Cat.SHOES, "Marron", 2),
            item(4, Cat.OUTER, "Noir", 3), item(5, Cat.OUTER, "Beige", 3), item(6, Cat.OUTER, "Gris", 3)
        )
        val all = OutfitRecommender.recommend(items, temp = 8.4, rainy = false, occasion = "Casual")
        assertTrue(all.size <= 2)
        assertTrue(all.all { o -> o.items.any { it.category == Cat.OUTER } })
    }

    @Test
    fun differentBasesAreProposedWhenAvailable() {
        val items = listOf(
            item(1, Cat.TOP, "Beige", 3), item(2, Cat.TOP, "Blanc", 3),
            item(3, Cat.SKIRT, "Marron", 2), item(4, Cat.BOTTOM, "Noir", 2),
            item(5, Cat.SHOES, "Marron", 2), item(6, Cat.SHOES, "Noir", 2),
            item(7, Cat.OUTER, "Noir", 3), item(8, Cat.OUTER, "Beige", 3)
        )
        val all = OutfitRecommender.recommend(items, temp = 8.4, rainy = false, occasion = "Casual")
        val bases = all.map { o -> o.items.filter { it.category != Cat.OUTER }.map { it.id }.toSet() }.distinct()
        assertTrue(bases.size >= 3)
    }
}
