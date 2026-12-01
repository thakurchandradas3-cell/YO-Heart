package com.yo.heartcards.model

import java.util.UUID

enum class ExperienceType(
    val title: String,
    val subtitle: String,
    val emoji: String,
    val description: String
) {
    BIRTHDAY("Birthday", "A celebration in a link", "🎂", "Pop balloons, blow candles, cute bear-panda cake, rose bouquet & personal letter."),
    ANNIVERSARY("Anniversary", "Celebrate your timeless bond", "💍", "Countdown, heart lock, rose bouquet, photo memories & romantic letter."),
    ROMANTIC("Love Letter", "Straight from the heart", "❤️", "Floating hearts, cute poetry, sealed envelope & love memories."),
    PROPOSAL("Proposal", "Pop the cutest question", "💐", "Playful Yes/No surprise, rose notes & heartfelt proposal letter."),
    SORRY("Sorry", "Make up with warmth", "🥺", "Cute apology bear, balloon pop & sincere sorry note."),
    FRIENDSHIP("Friendship", "For your crazy bestie", "🤝", "Fun memories, bestie bond tags, confetti & friendship wish."),
    PUZZLE("Love Puzzle", "Unlock a sweet surprise", "🧩", "Passcode & playful mini interactions leading to your secret letter."),
    PERSONALISED_SONG("Music Special", "Dedicate a melody & note", "🎧", "Custom phone music, memories & poetic dedication.")
}

enum class CardThemeStyle(
    val title: String,
    val emoji: String,
    val bgTopHex: Long,
    val bgBottomHex: Long,
    val accentHex: Long
) {
    CUTE_AND_SWEET("Cute and Sweet", "🎈", 0xFFFFF0F4, 0xFFFFD6E2, 0xFFE91E63),
    MILES_APART("Miles Apart", "🌃", 0xFF2D1B3D, 0xFF5D2A42, 0xFFFF758F),
    MIDNIGHT_LANTERN("Lantern Glow", "🏮", 0xFF3E1F2B, 0xFF7B2843, 0xFFFFB3C1),
    ROSE_GARDEN("Rose Garden", "🌹", 0xFFFFF5F7, 0xFFFFC2D1, 0xFFC9184A),
    GOLDEN_CREAM("Warm Cream", "✨", 0xFFFFF9F0, 0xFFFFE5EC, 0xFFD81B60)
}

enum class CardFontStyle(val label: String) {
    ROMANTIC_SCRIPT("Romantic Cursive"),
    CLASSIC_SERIF("Classic Serif"),
    CUTE_ROUNDED("Clean Modern")
}

data class CardTemplate(
    val id: String,
    val type: ExperienceType,
    val badge: String,
    val defaultTheme: CardThemeStyle,
    val defaultTitle: String,
    val defaultLetter: String
)

data class WishItem(
    val id: String,
    val category: String,
    val title: String,
    val text: String,
    val isPoetry: Boolean = false
)

data class CardData(
    val id: String = UUID.randomUUID().toString(),
    val recipientName: String = "Meri Pyari Bestie",
    val senderName: String = "Your Special Someone",
    val day: Int = 14,
    val month: String = "February",
    val experienceType: ExperienceType = ExperienceType.BIRTHDAY,
    val themeStyle: CardThemeStyle = CardThemeStyle.CUTE_AND_SWEET,
    val fontStyle: CardFontStyle = CardFontStyle.ROMANTIC_SCRIPT,
    val cakeName: String = "Princess Double Storey",
    val bondTags: List<String> = listOf("Sweet Soul", "Always There", "Kind Heart"),
    val mascotName: String = "Bunny",
    val showCountdown: Boolean = true,
    val usePasscode: Boolean = true,
    val passcode: String = "2627",
    val letterText: String = "",
    val roseNotes: List<String> = listOf(
        "Forever yours 🤍",
        "You make my world beautiful",
        "You are my sunshine ☀️",
        "So lucky to have you 💖",
        "My favorite person 💕",
        "Always keep smiling ✨"
    ),
    val photoUris: List<String> = emptyList(),
    val musicUri: String? = null,
    val musicTitle: String = "Built-in Sweet Melody",
    val customAccentHex: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

data class ReminderItem(
    val id: String = UUID.randomUUID().toString(),
    val personName: String,
    val occasion: String,
    val day: Int,
    val monthIndex: Int
)

data class StaticCardDesign(
    val id: String = UUID.randomUUID().toString(),
    val category: String,
    val headline: String,
    val bodyText: String,
    val sender: String,
    val theme: CardThemeStyle,
    val font: CardFontStyle,
    val photoUri: String? = null
)
