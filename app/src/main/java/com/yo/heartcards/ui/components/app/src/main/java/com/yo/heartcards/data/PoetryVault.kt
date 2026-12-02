package com.yo.heartcards.data

import com.yo.heartcards.model.WishItem
import kotlin.random.Random

object PoetryVault {

    val categories = listOf(
        "All", "Love & Affection", "Romantic Shayari", "Cute Flirt",
        "Birthday", "Anniversary", "Miss You", "Friendship", "Sorry & Care"
    )

    val allItems: List<WishItem> = listOf(
        WishItem("p1", "Love & Affection", "My Safe Place",
            "Tum sirf meri pasand nahi, meri har dua ka sabse khoobsurat jawab ho. Jab bhi thak jaata hoon, bas tumhari aawaz sun kar sukoon mil jaata hai. ❤️", true),
        WishItem("p2", "Love & Affection", "Dil Ki Dhadkan",
            "Chaand taare toh sab maangte hain, par mujhe bas har subah tumhari muskaan aur har raat tumhara haath chahiye. Forever yours! 💕", true),
        WishItem("p3", "Love & Affection", "Endless Care",
            "I don't need a special day to remind you how deeply I care for you — every heartbeat of mine already whispers your name. 💖", true),
        WishItem("p4", "Love & Affection", "Always Beside You",
            "Chahe din ache hon ya mushkil, main hamesha tumhare saath khada rahunga — haath thaam kar, bina kisi shart ke. 🤍", true),
        WishItem("p5", "Love & Affection", "Pure Affection",
            "You are the warmth in my mornings, the smile behind my phone screen, and the calmest feeling in my chaotic world. ✨", true),
        WishItem("p6", "Romantic Shayari", "Chaandni Raat",
            "Chaand se pyaari chaandni,\nChaandni se pyaari raat,\nRaat se pyaari zindagi,\nAur zindagi se pyaare tum ho saath ❤️", true),
        WishItem("p7", "Romantic Shayari", "Teri Muskaan",
            "Teri ek muskaan pe hum apna sab kuch haar jaate hain,\nTu paas na ho phir bhi har pal tujhe hi paate hain ✨", true),
        WishItem("p8", "Romantic Shayari", "Khamosh Ishq",
            "Lafzon mein kaise bayaan karoon ke tum kya ho mere liye,\nBas itna samajh lo, dhadkan ki pehli wajah tum ho 💕", true),
        WishItem("p9", "Romantic Shayari", "Aankhon Ki Baat",
            "Teri aankhon mein kuch toh jaadu zaroor hai,\nWarna har kisi ko dekh kar yeh dil itna bechain nahi hota 🥺❤️", true),
        WishItem("p10", "Romantic Shayari", "Humsafar",
            "Haath thaam lo mera jab tak saansein chalti hain,\nTumhare bina yeh zindagi bhi adhoori si lagti hai 💍", true),
        WishItem("p11", "Cute Flirt", "Meri Pyari Chipkali",
            "Tu jitni bhi nakhre dikhaye, sabse cute lagti hai! Sach bolun toh tere bina mera ek din bhi boring lagta hai 😜❤️", true),
        WishItem("p12", "Cute Flirt", "Chori Ho Gaya Dil",
            "Ek complaint likhwani thi... kisi ne apni cute si smile se mera poora dil chura liya hai! Aur woh tum ho 😘💖", true),
        WishItem("p13", "Cute Flirt", "Battery Full",
            "Mera mood kitna bhi off ho, tera bas ek 'Hii' padh kar 100% charge ho jaata hoon! ⚡❤️", true),
        WishItem("p14", "Birthday", "Birthday Shayari",
            "Phoolon ne amrit ka jaam bheja hai,\nSooraj ne gagan se salaam bheja hai,\nMubarak ho aapko yeh pyaara sa janamdin,\nHumne dil se yeh paigaam bheja hai 🎂", true),
        WishItem("p15", "Birthday", "Special Birthday",
            "Happy Birthday my favorite human! May your life always glow with happiness, endless laughter, and every dream coming true! 🎉💖", false),
        WishItem("p16", "Anniversary", "Saath Hamesha",
            "Happy Anniversary! Waqt kitna bhi guzar jaaye, tumhare saath bitaya har pal aaj bhi bilkul naya aur khaas lagta hai. 💍🌹", false),
        WishItem("p17", "Anniversary", "Forever Chapter",
            "Through every season and every storm, choosing you remains the sweetest decision of my life. Happy Anniversary! 💕", false),
        WishItem("p18", "Miss You", "Yaad Aati Hai",
            "Dooriyan sirf milon ki hain, warna har khayal aur har muskaan mein aaj bhi sirf tum ho. Missing you extra right now! 🌙❤️", true),
        WishItem("p19", "Miss You", "Thinking Of You",
            "Whenever I see something cute or funny, my first thought is always: 'I need to tell you about this!' Miss you! 🥺✨", false),
        WishItem("p20", "Friendship", "Dosti Ki Shayari",
            "Waqt badal jaata hai zindagi ke saath,\nZindagi badal jaati hai waqt ke saath,\nDost nahi badalte waqt ke saath,\nBas waqt guzar jaata hai pyaare doston ke saath 🤝", true),
        WishItem("p21", "Friendship", "Crazy Bestie",
            "Real friends don't judge you — they laugh with you, roast you, and still protect you from the whole world! Love you bestie! 😂❤️", false),
        WishItem("p22", "Sorry & Care", "Maaf Kar Do",
            "Galti meri thi, par dil se maafi maangta hoon. Tumhari khamoshi mujhe bilkul achi nahi lagti... ek baar muskura do na 🥺❤️", true),
        WishItem("p23", "Sorry & Care", "Take Care",
            "Apna khayal rakha karo, kyunki tumhare bina mera koi bhi din poora nahi hota. Always smiling for you! 🌸", false)
    )

    private val openings = listOf(
        "Meri jaan", "Suno na", "Mere dil ki sabse pyaari wajah", "To my favorite person", "Pyari si muskaan wali"
    )
    private val middles = listOf(
        "tumhare bina har lamha adhoora lagta hai, tum paas ho toh har gham chhota lagta hai.",
        "teri ek hassi se poora din ban jaata hai, aur teri fikar mein mera har pal guzar jaata hai.",
        "chahe duniya kitni bhi busy ho jaaye, mere dil ki pehli aur aakhri jagah hamesha tumhari rahegi.",
        "you are the sweetest blessing in my life — my comfort, my laughter, and my forever home.",
        "har dua mein bas itna maangta hoon ki tum hamesha khush raho aur mera haath kabhi na chhootey."
    )
    private val endings = listOf(
        "Hamesha tumhara ❤️", "Forever & always yours 💖", "Sending you the warmest hug 🤗💕", "Dil se sirf tumhare liye ✨"
    )

    fun generateUnlimitedPoem(name: String, category: String): WishItem {
        val open = openings.random()
        val mid = middles.random()
        val end = endings.random()
        val target = name.ifBlank { "Sweetheart" }
        val text = "$open $target,\n\n${mid.replaceFirstChar { it.uppercase() }}\n\n$end"
        return WishItem(
            id = "gen_${Random.nextInt(100000)}",
            category = if (category == "All") "Love & Affection" else category,
            title = "Dil Se For $target ✨",
            text = text,
            isPoetry = true
        )
    }
}
