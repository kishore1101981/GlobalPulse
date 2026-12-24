package com.example.ui.components

/**
 * Curated collection of 40 pure Tanglish (Tamil in English script) Easter egg lines
 * shown when the user taps the WorldPulse logo 3 times.
 */
object TanglishEasterEggs {

    val lines: List<String> = listOf(
        "Semma macha! Kanakku pakkaa irukku! 😎",
        "Thalaivaa, ellaam sariyaa mudinjiduchu! 🔥",
        "Kalakitta machi! Vera maari! 🚀",
        "Kaasu bathiramaa irukku da, kavalai vendaam!",
        "Aama saami, selavu ellam kattula irukku!",
        "Chumma kizhi! Gethu da nee!",
        "Vaanga macha, oru chaya poduvoma?",
        "Mass da! Kannu padama irukkanum!",
        "Pudhu kanakku podalamaa nanbaa?",
        "Kudumi pudikkama ellam pirichidalaam!",
        "Kaasu vasool da! Arumai!",
        "Aaha! Intha vaatti thappichitta macha!",
        "Sollama kollama selavu pannita pola!",
        "Machi, innaikki nee dhaan rajaa!",
        "Vaa thala, kanakku neramaa aachu!",
        "Nallaa selavu pannirukka, balaa!",
        "Enna da ithu, romba sulabamaa mudinjiduchu!",
        "Nanban irukka, bayam ethukku?",
        "Oru rubai kooda thappala da!",
        "Kattura kaasu ellam kanakkula irukku!",
        "Sema jor-aa irukku pa intha kanakku!",
        "Vetti selavu illa, romba nalladhu!",
        "Aiyo paavam, yaar kaasu kodukka poraa?",
        "Kovapadadha macha, appuram tharen!",
        "Oru vaatti paaru, thunbame illa!",
        "Sollunga thala, adutha selavu enna?",
        "Dhaaraalamaa selavu pannu, pirichikalaam!",
        "Vaazhga valamudan! Kaasu perugattum!",
        "Ulagathulaye nalla nanban nee dhaan!",
        "Intha maasam nalla micham irukku da!",
        "Namma pasanga ellam pakkaa!",
        "Aaha ooho! Romba azhagaa irukku da!",
        "Sari vidunga, adutha thadava paathukalaam!",
        "Kaasu vanthaa santhosham, ponaa kanakku!",
        "Nalla vishayam da, thodarnthu pannu!",
        "Macha, nee romba nalla manushan pa!",
        "Kanakku podarathula nee oru puli!",
        "Saapadu selavu yaarukku da?",
        "Ippo dhaan manasukku nimmathiyaa irukku!",
        "Kettaalum koduppom, ellaam natpu dhaan!"
    )

    fun pickNext(lastIndex: Int): Pair<Int, String> {
        if (lines.size <= 1) return 0 to lines.first()
        val candidates = lines.indices.filter { it != lastIndex }
        val chosen = candidates.random()
        return chosen to lines[chosen]
    }
}
