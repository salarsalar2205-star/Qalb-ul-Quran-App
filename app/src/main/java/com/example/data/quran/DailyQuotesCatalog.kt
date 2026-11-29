package com.example.data.quran

import java.util.Calendar

data class DailyQuote(
    val id: Int,
    val arabicText: String,
    val pashtoTranslation: String,
    val reference: String,
    val isHadith: Boolean = false
)

object DailyQuotesCatalog {

    val quotes: List<DailyQuote> = listOf(
        DailyQuote(
            id = 1,
            arabicText = "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا",
            pashtoTranslation = "بېشکه د هرې سختۍ سره آساني ده، یقیناً د هرې سختۍ سره آساني شته.",
            reference = "سورة الشرح (۹۴:۵-۶)"
        ),
        DailyQuote(
            id = 2,
            arabicText = "وَمَن يَتَوَكَّلْ عَلَى اللَّهِ فَهُوَ حَسْبُهُ",
            pashtoTranslation = "او څوک چې پر الله توکل وکړي، نو هغه ورته کافي دی.",
            reference = "سورة الطلاق (۶۵:۳)"
        ),
        DailyQuote(
            id = 3,
            arabicText = "فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ",
            pashtoTranslation = "نو تاسو ما یاد کړئ، زه به تاسو یاد کړم؛ او زما شکر وباسئ او ناشکري مه کوئ.",
            reference = "سورة البقرة (۲:۱۵۲)"
        ),
        DailyQuote(
            id = 4,
            arabicText = "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ",
            pashtoTranslation = "ستاسو تر ټولو غوره هغه څوک دی چې قرآن زده کړي او نورو ته یې وښيي.",
            reference = "صحيح البخاري",
            isHadith = true
        ),
        DailyQuote(
            id = 5,
            arabicText = "لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا",
            pashtoTranslation = "الله پر هېڅ نفس باندې د هغه له وس نه زیات بار نه اچوي.",
            reference = "سورة البقرة (۲:۲۸۶)"
        ),
        DailyQuote(
            id = 6,
            arabicText = "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
            pashtoTranslation = "خبر اوسئ! یوازې د الله په یاد زړونه ډاډ او سکون مومي.",
            reference = "سورة الرعد (۱۳:۲۸)"
        ),
        DailyQuote(
            id = 7,
            arabicText = "وَاسْتَعِينُوا بِالصَّبْرِ وَالصَّلَاةِ",
            pashtoTranslation = "او د صبر او لمانځه له لارې مرسته وغواړئ.",
            reference = "سورة البقرة (۲:۴۵)"
        ),
        DailyQuote(
            id = 8,
            arabicText = "إِنَّ اللَّهَ مَعَ الصَّابِرِينَ",
            pashtoTranslation = "بېشکه الله د صبر کوونکو ملګری دی.",
            reference = "سورة البقرة (۲:۱۵۳)"
        ),
        DailyQuote(
            id = 9,
            arabicText = "إِنَّمَا الْأَعْمَالُ بِالنِّيَّاتِ",
            pashtoTranslation = "بېشکه د ټولو عملونو دارومدار په نیتونو پورې دی.",
            reference = "صحيح البخاري ومسلم",
            isHadith = true
        ),
        DailyQuote(
            id = 10,
            arabicText = "وَرَحْمَتِي وَسِعَتْ كُلَّ شَيْءٍ",
            pashtoTranslation = "او زما رحمت پر هر څه خپور شوی دی.",
            reference = "سورة الأعراف (۷:۱۵۶)"
        ),
        DailyQuote(
            id = 11,
            arabicText = "وَقُل رَّبِّ زِدْنِي عِلْمًا",
            pashtoTranslation = "او ووایه: اې زما ربه! زما علم نور هم زیات کړه.",
            reference = "سورة طه (۲۰:۱۱۴)"
        ),
        DailyQuote(
            id = 12,
            arabicText = "لَئِن شَكَرْتُمْ لَأَزِيدَنَّكُمْ",
            pashtoTranslation = "که تاسو شکر وباسئ، نو خامخا به درته نعمتونه نور هم زیات کړم.",
            reference = "سورة إبراهيم (۱۴:۷)"
        ),
        DailyQuote(
            id = 13,
            arabicText = "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ",
            pashtoTranslation = "د خپل ورور په مخ کې ستا موسکا کول ستا لپاره صدقه ده.",
            reference = "جامع الترمذي",
            isHadith = true
        ),
        DailyQuote(
            id = 14,
            arabicText = "وَهُوَ مَعَكُمْ أَيْنَ مَا كُنتُمْ",
            pashtoTranslation = "او هغه له تاسو سره دی هر چیرې چې تاسو یاست.",
            reference = "سورة الحديد (۵۷:۴)"
        ),
        DailyQuote(
            id = 15,
            arabicText = "ادْعُونِي أَسْتَجِبْ لَكُمْ",
            pashtoTranslation = "ما وبولئ (دعا راته وکړئ)، زه به ستاسو دعا قبوله کړم.",
            reference = "سورة غافر (۴۰:۶۰)"
        ),
        DailyQuote(
            id = 16,
            arabicText = "وَمَا تَوْفِيقِي إِلَّا بِاللَّهِ ۚ عَلَيْهِ تَوَكَّلْتُ",
            pashtoTranslation = "او زما توفیق یوازې د الله په مرسته دی، همده ته مې توکل کړی دی.",
            reference = "سورة هود (۱۱:۸۸)"
        ),
        DailyQuote(
            id = 17,
            arabicText = "الدُّعَاءُ هُوَ الْعِبَادَةُ",
            pashtoTranslation = "دعا کول پخپله عبادت دی.",
            reference = "سنن أبي داود والترمذي",
            isHadith = true
        ),
        DailyQuote(
            id = 18,
            arabicText = "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ",
            pashtoTranslation = "موږ ته الله کافي دی او هغه تر ټولو غوره کارساز دی.",
            reference = "سورة آل عمران (۳:۱۷۳)"
        ),
        DailyQuote(
            id = 19,
            arabicText = "وَلَسَوْفَ يُعْطِيكَ رَبُّكَ فَتَرْضَىٰ",
            pashtoTranslation = "او ډېر ژر به ستا رب تاته دومره درکړي چې ته به خوښ شې.",
            reference = "سورة الضحى (۹۳:۵)"
        ),
        DailyQuote(
            id = 20,
            arabicText = "مَنْ سَلَكَ طَرِيقًا يَلْتَمِسُ فِيهِ عِلْمًا سَهَّلَ اللَّهُ لَهُ بِهِ طَرِيقًا إِلَى الْجَنَّةِ",
            pashtoTranslation = "څوک چې د علم د لټون په لاره روان شي، الله به ورته د جنت لاره اسانه کړي.",
            reference = "صحيح مسلم",
            isHadith = true
        ),
        DailyQuote(
            id = 21,
            arabicText = "إِنَّ اللَّهَ يُحِبُّ الْمُتَوَكِّلِينَ",
            pashtoTranslation = "بېشکه الله پر هغه چا باندې مینه لري چې توکل کوونکي وي.",
            reference = "سورة آل عمران (۳:۱۵۹)"
        ),
        DailyQuote(
            id = 22,
            arabicText = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً",
            pashtoTranslation = "اې زموږ ربه! موږ ته په دنیا کې هم ښېګڼه راکړه او په آخرت کې هم ښېګڼه.",
            reference = "سورة البقرة (۲:۲۰۱)"
        ),
        DailyQuote(
            id = 23,
            arabicText = "إِنَّ أَكْرَمَكُمْ عِندَ اللَّهِ أَتْقَاكُمْ",
            pashtoTranslation = "بېشکه د الله په نزد ستاسو تر ټولو عزتمن هغه څوک دی چې ډېر پرهېزګار وي.",
            reference = "سورة الحجرات (۴۹:۱۳)"
        ),
        DailyQuote(
            id = 24,
            arabicText = "أَحَبُّ الْأَعْمَالِ إِلَى اللَّهِ أَدْوَمُهَا وَإِنْ قَلَّ",
            pashtoTranslation = "د الله په نزد تر ټولو غوره عمل هغه دی چې تل وي، که څه هم لږ وي.",
            reference = "صحيح البخاري ومسلم",
            isHadith = true
        ),
        DailyQuote(
            id = 25,
            arabicText = "قُلْ يَا عِبَادِيَ الَّذِينَ أَسْرَفُوا عَلَىٰ أَنفُسِهِمْ لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ",
            pashtoTranslation = "ووایه: اې زما هغو بندګانو چې پر خپلو ځانونو مو زیاتی کړی، د الله له رحمته مه ناهيلي کېږئ.",
            reference = "سورة الزمر (۳۹:۵۳)"
        ),
        DailyQuote(
            id = 26,
            arabicText = "وَتَعَاوَنُوا عَلَى الْبِرِّ وَالتَّقْوَىٰ",
            pashtoTranslation = "او په نېکۍ او تقوا کې له یو بل سره مرسته وکړئ.",
            reference = "سورة المائدة (۵:۲)"
        ),
        DailyQuote(
            id = 27,
            arabicText = "مَا نَقَصَتْ صَدَقَةٌ مِنْ مَالٍ",
            pashtoTranslation = "صدقه ورکول هېڅکله مال نه کموي.",
            reference = "صحيح مسلم",
            isHadith = true
        ),
        DailyQuote(
            id = 28,
            arabicText = "إِنَّ اللَّهَ غَفُورٌ رَّحِيمٌ",
            pashtoTranslation = "بېشکه الله ډېر بښونکی او خورا مهربان دی.",
            reference = "سورة البقرة (۲:۱۷۳)"
        ),
        DailyQuote(
            id = 29,
            arabicText = "رَبِّ اشْرَحْ لِي صَدْرِي ۝ وَيَسِّرْ لِي أَمْرِي",
            pashtoTranslation = "اې زما ربه! زما سینه راته پراخه کړه او زما کار راته اسانه کړه.",
            reference = "سورة طه (۲۰:۲۵-۲۶)"
        ),
        DailyQuote(
            id = 30,
            arabicText = "الْكَلِمَةُ الطَّيِّبَةُ صَدَقَةٌ",
            pashtoTranslation = "خوږه او ښه خبره کول صدقه ده.",
            reference = "صحيح البخاري ومسلم",
            isHadith = true
        )
    )

    fun quoteForToday(nowMillis: Long = System.currentTimeMillis()): DailyQuote {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val index = (dayOfYear - 1).coerceAtLeast(0) % quotes.size
        return quotes[index]
    }
}
