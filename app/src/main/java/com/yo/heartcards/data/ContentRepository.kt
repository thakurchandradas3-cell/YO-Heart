package com.yo.heartcards.data

import com.yo.heartcards.model.*

object ContentRepository {

    val cakeOptions = listOf(
        "Princess Double Storey",
        "Strawberry Heart Cake",
        "Chocolate Truffle Bear Cake",
        "Vanilla Cloud Sprinkle Cake"
    )

    val mascotOptions = listOf("Bunny", "Bear & Panda", "Cute Kitty", "Love Birds")

    val availableBondTags = listOf(
        "Sweet Soul", "Always There", "Kind Heart", "My Sunshine",
        "Partner in Crime", "Pure Magic", "Forever Bestie", "Heart Stealer"
    )

    val months = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    val templates: List<CardTemplate> = listOf(
        CardTemplate(
            "t1", ExperienceType.BIRTHDAY, "Interactive Birthday", CardThemeStyle.CUTE_AND_SWEET,
            "Happy Birthday!",
            "Happy Birthday to someone truly special! 🎂\nYou bring so much warmth and sweetness into my life. Every moment with you is precious.\nMay this year bring you countless beautiful moments and wonderful memories!"
        ),
        CardTemplate(
            "t2", ExperienceType.ROMANTIC, "Romantic Heart", CardThemeStyle.ROSE_GARDEN,
            "You Mean Everything",
            "Tere bina har din adhoora sa lagta hai,\nTeri ek muskaan se poora jahaan roshan lagta hai ❤️\nThank you for filling my life with endless love and peace."
        ),
        CardTemplate(
            "t3", ExperienceType.ANNIVERSARY, "Anniversary", CardThemeStyle.MILES_APART,
            "Happy Anniversary!",
            "Another year of laughter, late-night talks, and growing together. No matter how many years pass, you will always be my favorite chapter. 💕"
        ),
        CardTemplate(
            "t4", ExperienceType.PROPOSAL, "Sweet Proposal", CardThemeStyle.CUTE_AND_SWEET,
            "Will You Be Mine?",
            "Chaand taare toh nahi la sakta, par har subah aur har shaam tumhara haath thaam kar chalne ka waada karta hoon. Will you stay with me forever? 💍"
        ),
        CardTemplate(
            "t5", ExperienceType.FRIENDSHIP, "Bestie Special", CardThemeStyle.GOLDEN_CREAM,
            "To My Crazy Bestie!",
            "Dosti sirf saath rehne ka naam nahi, bina kahe sab samajh jaane ka ehsaas hai! Thank you for being my safe place and partner-in-crime always. 🤝"
        ),
        CardTemplate(
            "t6", ExperienceType.SORRY, "Cute Apology", CardThemeStyle.CUTE_AND_SWEET,
            "I'm Really Sorry 🥺",
            "Galti meri thi, par dil se maafi maangta hoon. Tumhari khamoshi mujhe bilkul achi nahi lagti. Please forgive me and smile again!"
        ),
        CardTemplate(
            "t7", ExperienceType.BIRTHDAY, "Midnight Surprise", CardThemeStyle.MIDNIGHT_LANTERN,
            "Make A Birthday Wish",
            "Close your eyes, blow the candle, and wish for the stars — because you deserve every single happiness in this universe! ✨"
        ),
        CardTemplate(
            "t8", ExperienceType.ROMANTIC, "Miles Apart", CardThemeStyle.MILES_APART,
            "Distance Can't Stop Us",
            "Dooriyan sirf milon ki hain, dil toh aaj bhi wahin dhadakta hai jahan tum muskurati ho. Missing you extra today! 🌙"
        ),
        CardTemplate(
            "t9", ExperienceType.PERSONALISED_SONG, "Song & Letter", CardThemeStyle.ROSE_GARDEN,
            "A Song For You",
            "Whenever this melody plays, remember there is someone who smiles just thinking about your name. 🎧❤️"
        ),
        CardTemplate(
            "t10", ExperienceType.PUZZLE, "Secret Passcode", CardThemeStyle.CUTE_AND_SWEET,
            "Secret Love Note",
            "You unlocked my heart! Every little thing about you makes my ordinary days feel like a fairytale. 💖"
        ),
        CardTemplate(
            "t11", ExperienceType.ANNIVERSARY, "Rose Bouquet", CardThemeStyle.ROSE_GARDEN,
            "Roses For My Love",
            "Sending you a digital bouquet that never fades — just like my feelings for you. Happy Anniversary, my love! 🌹"
        ),
        CardTemplate(
            "t12", ExperienceType.FRIENDSHIP, "Chipkali / Nickname", CardThemeStyle.GOLDEN_CREAM,
            "Hey Pyari Chipkali!",
            "Tu jitni bhi tang kare, tere bina maza hi nahi aata! Hamesha aise hi hasti aur muskurati reh. 🎉"
        ),
        CardTemplate(
            "t13", ExperienceType.ROMANTIC, "Good Morning Love", CardThemeStyle.CUTE_AND_SWEET,
            "My Daily Sunshine",
            "Subah ki pehli kiran jaisi ho tum, din shuru hote hi dil ko sukoon mil jaata hai. Have a magical day ahead! ☀️"
        )
    )

    val wishCategories = listOf(
        "All", "Poetry", "Romantic", "Birthday", "Anniversary", "Love Quotes", "Friendship"
    )

    val wishesAndPoetry: List<WishItem> = listOf(
        WishItem("w1", "Poetry", "Dil Ki Baat",
            "Chaand se pyaari chaandni,\nChaandni se pyaari raat,\nRaat se pyaari zindagi,\nAur zindagi se pyaare tum ho saath ❤️", true),
        WishItem("w2", "Poetry", "Teri Muskaan",
            "Teri ek muskaan pe hum apna sab kuch haar jaate hain,\nTu paas na ho phir bhi har pal tujhe hi paate hain ✨", true),
        WishItem("w3", "Poetry", "Khamosh Ishq",
            "Lafzon mein kaise bayaan karoon ke tum kya ho mere liye,\nBas itna samajh lo, dhadkan ki pehli wajah tum ho 💕", true),
        WishItem("w4", "Poetry", "Birthday Shayari",
            "Phoolon ne amrit ka jaam bheja hai,\nSooraj ne gagan se salaam bheja hai,\nMubarak ho aapko yeh pyaara sa janamdin,\nHumne dil se yeh paigaam bheja hai 🎂", true),
        WishItem("w5", "Poetry", "Dosti Ki Shayari",
            "Waqt badal jaata hai zindagi ke saath,\nZindagi badal jaati hai waqt ke saath,\nDost nahi badalte waqt ke saath,\nBas waqt guzar jaata hai pyaare doston ke saath 🤝", true),
        WishItem("w6", "Romantic", "My Forever Home",
            "Out of all the places in this world, my favorite place to be is right next to you. Thank you for being my peace and my favorite story. ❤️"),
        WishItem("w7", "Romantic", "Little Things",
            "I fell in love with the way you laugh, the kindness in your eyes, and how effortlessly you make my worst days brighter. 💖"),
        WishItem("w8", "Birthday", "Warm Birthday Wish",
            "Happy Birthday! May your day be filled with sweet surprises, warm hugs, loud laughter, and all the love your heart can hold! 🎉🎂"),
        WishItem("w9", "Birthday", "Shine Bright",
            "Wishing the happiest birthday to my favorite human! Keep shining, dreaming big, and spreading your adorable magic everywhere. ✨"),
        WishItem("w10", "Anniversary", "Timeless Love",
            "Happy Anniversary! Every day with you feels like a blessing. Here’s to a million more memories hand-in-hand. 💍🌹"),
        WishItem("w11", "Anniversary", "Growing Together",
            "Through every season and every storm, choosing you remains the best decision of my life. Happy Anniversary, love! 💕"),
        WishItem("w12", "Love Quotes", "Soul Connection",
            "“Whatever our souls are made of, yours and mine are the same.” — Forever grateful for us. 🤍"),
        WishItem("w13", "Love Quotes", "True Love",
            "“In a sea of people, my eyes will always search for you.” — You are always my first thought. 💫"),
        WishItem("w14", "Friendship", "Real Bestie",
            "Real friends don’t get offended when you insult them — they smile and call you something even worse! Love you forever, bestie! 😂❤️"),
        WishItem("w15", "Friendship", "Always Grateful",
            "Distance, busy schedules, or crazy days can never change what we share. Thank you for always having my back! 🌟")
    )
}
