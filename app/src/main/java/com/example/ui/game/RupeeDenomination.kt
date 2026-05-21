package com.example.ui.game

enum class RupeeDenomination(
    val value: Int,
    val colorHex: String,
    val darkColorHex: String,
    val label: String,
    val noteRatio: Float, // aspect ratio
    val prominentColorName: String,
    val artworkTheme: String,
    val releaseYear: String
) {
    R10(10, "#FFDEB4", "#7F4E24", "10", 2.2f, "Chocolate Brown", "Sun Temple, Konark", "2018"),
    R20(20, "#E8F0B6", "#5C6E12", "20", 2.2f, "Greenish Yellow", "Ellora Caves", "2019"),
    R50(50, "#BEEFFF", "#16627C", "50", 2.2f, "Fluorescent Blue", "Hampi Stone Chariot", "2017"),
    R100(100, "#E2D3FD", "#593FA0", "100", 2.22f, "Lavender", "Rani Ki Vav", "2018"),
    R200(200, "#FFEAA7", "#8A5B01", "200", 2.25f, "Bright Orange-Yellow", "Sanchi Stupa", "2017"),
    R500(500, "#DCE6DD", "#435244", "500", 2.27f, "Stone Grey", "Red Fort", "2016"),
    R2000(2000, "#FFD6EE", "#AF216B", "2000", 2.3f, "Magenta", "Mangalyaan Mars Mission", "2016")
}
