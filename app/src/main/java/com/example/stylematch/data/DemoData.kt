package com.example.stylematch.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import java.io.File

private class Demo(
    val name: String, val category: String, val color: String,
    val hex: String, val warmth: Int, val occasion: String
)

private val demos = listOf(
    Demo("T-shirt blanc", Cat.TOP, "Blanc", "#FFFFFF", 1, "Casual"),
    Demo("Pull gris", Cat.TOP, "Gris", "#9E9E9E", 3, "Casual"),
    Demo("Jean bleu", Cat.BOTTOM, "Bleu", "#1E5AA8", 2, "Casual"),
    Demo("Pantalon beige", Cat.BOTTOM, "Beige", "#D9C7A3", 2, "Casual"),
    Demo("Baskets noires", Cat.SHOES, "Noir", "#212121", 2, "Casual"),
    Demo("Veste marron", Cat.OUTER, "Marron", "#6D4C41", 3, "Casual"),
    Demo("Chemise bleue", Cat.TOP, "Bleu", "#1E5AA8", 2, "Travail"),
    Demo("Pantalon noir", Cat.BOTTOM, "Noir", "#212121", 2, "Travail"),
    Demo("Mocassins noirs", Cat.SHOES, "Noir", "#212121", 2, "Travail"),
    Demo("Blazer gris", Cat.OUTER, "Gris", "#9E9E9E", 2, "Travail"),
    Demo("Jupe beige", Cat.SKIRT, "Beige", "#D9C7A3", 2, "Casual"),
    Demo("Robe bleue", Cat.DRESS, "Bleu", "#1E5AA8", 1, "Casual"),
    Demo("Robe en laine grise", Cat.DRESS, "Gris", "#9E9E9E", 3, "Casual"),
    Demo("Short blanc", Cat.SHORTS, "Blanc", "#FFFFFF", 1, "Casual"),
    Demo("Sac marron", Cat.BAG, "Marron", "#6D4C41", 2, "Casual"),
    Demo("Robe noire", Cat.DRESS, "Noir", "#212121", 1, "Soirée"),
    Demo("Escarpins rouges", Cat.SHOES, "Rouge", "#C62828", 2, "Soirée"),
    Demo("Sac noir", Cat.BAG, "Noir", "#212121", 2, "Soirée"),
    Demo("Hijab beige", Cat.HIJAB, "Beige", "#D9C7A3", 1, "Casual"),
    Demo("Hijab noir", Cat.HIJAB, "Noir", "#212121", 1, "Soirée")
)

private fun makeImage(context: Context, d: Demo, index: Int): String {
    val bmp = Bitmap.createBitmap(400, 400, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    canvas.drawColor(Color.parseColor("#EEEEEE"))
    val shape = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor(d.hex) }
    canvas.drawRoundRect(60f, 60f, 340f, 340f, 40f, 40f, shape)
    val c = Color.parseColor(d.hex)
    val lum = (Color.red(c) * 299 + Color.green(c) * 587 + Color.blue(c) * 114) / 1000
    val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (lum > 140) Color.BLACK else Color.WHITE
        textSize = 34f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }
    canvas.drawText(d.name, 200f, 210f, text)
    val file = File(context.filesDir, "demo_${index}_${System.currentTimeMillis()}.png")
    file.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    return file.absolutePath
}

/** Insère 18 vêtements de démonstration (images générées par le code). */
suspend fun insertDemoItems(context: Context, dao: ClothingDao) {
    demos.forEachIndexed { i, d ->
        dao.insert(
            ClothingItem(
                name = d.name, category = d.category, color = d.color,
                warmth = d.warmth, occasion = d.occasion,
                imagePath = makeImage(context, d, i)
            )
        )
    }
}
