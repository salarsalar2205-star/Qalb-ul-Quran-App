package com.example.data.quran

object BundledSurahs {

    private val surahMap: Map<Int, List<AyahItem>> = mapOf(
        1 to listOf(
            AyahItem(
                1,
                "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                "In the name of Allah, the Entirely Merciful, the Especially Merciful.",
                "Bismillāhir-Raḥmānir-Raḥīm",
                "د ډېر مهربان او خورا رحم کوونکي الله په نامه (شروع کوم).",
                "شروع الله کا نام لے کر جو بڑا مہربان نہایت رحم والا ہے۔"
            ),
            AyahItem(
                2,
                "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
                "[All] praise is [due] to Allah, Lord of the worlds —",
                "Al-ḥamdu lillāhi Rabbil-'ālamīn",
                "ټولې ستاینې یوازې الله لره دي چې د ټولو عالمونو پالونکی دی.",
                "سب طرح کی تعریف خدا ہی کو (سزاوار) ہے جو تمام مخلوقات کا پروردگار ہے۔"
            ),
            AyahItem(
                3,
                "الرَّحْمَٰنِ الرَّحِيمِ",
                "The Entirely Merciful, the Especially Merciful,",
                "Ar-Raḥmānir-Raḥīm",
                "هغه ډېر مهربان او خورا رحم کوونکی دی.",
                "بڑا مہربان نہایت رحم والا۔"
            ),
            AyahItem(
                4,
                "مَالِكِ يَوْمِ الدِّينِ",
                "Sovereign of the Day of Recompense.",
                "Māliki yawmid-dīn",
                "د جزا (قیامت) د ورځې واکمن دی.",
                "انصاف کے دن کا حاکم۔"
            ),
            AyahItem(
                5,
                "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ",
                "It is You we worship and You we ask for help.",
                "Iyyāka na'budu wa iyyāka nasta'īn",
                "موږ یوازې ستا عبادت کوو او یوازې له تا نه مرسته غواړو.",
                "(اے پروردگار) ہم تیری ہی عبادت کرتے ہیں اور تجھ ہی سے مدد مانگتے ہیں۔"
            ),
            AyahItem(
                6,
                "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ",
                "Guide us to the straight path —",
                "Ihdinaṣ-ṣirāṭal-mustaqīm",
                "موږ ته سمه لار وښیه.",
                "ہم کو سیدھے رستے چلا۔"
            ),
            AyahItem(
                7,
                "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ",
                "The path of those upon whom You have bestowed favor, not of those who have evoked [Your] anger or of those who are astray.",
                "Ṣirāṭallaḏīna an'amta 'alayhim ġayril-maġḍūbi 'alayhim wa laḍ-ḍāllīn",
                "د هغو کسانو لار چې تا پرې خپله لورېینه کړې ده، نه د هغو چې غضب پرې شوی او نه د بې لارو شویو.",
                "ان لوگوں کے رستے جن پر تو اپنا فضل وکرم کرتا رہا نہ ان کے جن پر غصے ہوتا رہا اور نہ گمراہوں کے۔"
            )
        ),
        93 to listOf(
            AyahItem(1, "وَالضُّحَىٰ", "By the morning brightness", "Waḍ-ḍuḥā"),
            AyahItem(2, "وَاللَّيْلِ إِذَا سَجَىٰ", "And [by] the night when it covers with darkness,", "Wal-layli iḏā sajā"),
            AyahItem(3, "مَا وَدَّعَكَ رَبُّكَ وَمَا قَلَىٰ", "Your Lord has not taken leave of you, [O Muhammad], nor has He detested [you].", "Mā wadda'aka Rabbuka wa mā qalā"),
            AyahItem(4, "وَلَلْآخِرَةُ خَيْرٌ لَّكَ مِنَ الْأُولَىٰ", "And the Hereafter is better for you than the first [life].", "Wa lal-ākhiratu khayrul-laka minal-ūlā"),
            AyahItem(5, "وَلَسَوْفَ يُعْطِيكَ رَبُّكَ فَتَرْضَىٰ", "And your Lord is going to give you, and you will be satisfied.", "Wa lasawfa yu'ṭīka Rabbuka fatarḍā"),
            AyahItem(6, "أَلَمْ يَجِدْكَ يَتِيمًا فَآوَىٰ", "Did He not find you an orphan and give [you] refuge?", "Alam yajidka yatīman fa-āwā"),
            AyahItem(7, "وَوَجَدَكَ ضَالًّا فَهَدَىٰ", "And He found you lost and guided [you],", "Wa wajadaka ḍāllan fahadā"),
            AyahItem(8, "وَوَجَدَكَ عَائِلًا فَأَغْنَىٰ", "And He found you poor and made [you] self-sufficient.", "Wa wajadaka 'ā'ilan fa-aġnā"),
            AyahItem(9, "فَأَمَّا الْيَتِيمَ فَلَا تَقْهَرْ", "So as for the orphan, do not oppress [him].", "Fa-ammal-yatīma falā taqhar"),
            AyahItem(10, "وَأَمَّا السَّائِلَ فَلَا تَنْهَرْ", "And as for the petitioner, do not repel [him].", "Wa ammas-sā'ila falā tanhar"),
            AyahItem(11, "وَأَمَّا بِنِعْمَةِ رَبِّكَ فَحَدِّثْ", "But as for the favor of your Lord, report [it].", "Wa ammā bini'mati Rabbika faḥaddiṯ")
        ),
        94 to listOf(
            AyahItem(1, "أَلَمْ نَشْرَحْ لَكَ صَدْرَكَ", "Did We not expand for you, [O Muhammad], your breast?", "Alam nashraḥ laka ṣadrak"),
            AyahItem(2, "وَوَضَعْنَا عَنكَ وِزْرَكَ", "And We removed from you your burden", "Wa waḍa'nā 'anka wizrak"),
            AyahItem(3, "الَّذِي أَنقَضَ ظَهْرَكَ", "Which had weighed upon your back", "Allaḏī anqaḍa ẓahrak"),
            AyahItem(4, "وَرَفَعْنَا لَكَ ذِكْرَكَ", "And raised high for you your repute.", "Wa rafa'nā laka ḏikrak"),
            AyahItem(5, "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا", "For indeed, with hardship [will be] ease.", "Fa-inna ma'al-'usri yusrā"),
            AyahItem(6, "إِنَّ مَعَ الْعُسْرِ يُسْرًا", "Indeed, with hardship [will be] ease.", "Inna ma'al-'usri yusrā"),
            AyahItem(7, "فَإِذَا فَرَغْتَ فَانصَبْ", "So when you have finished [your duties], then stand up [for worship].", "Fa-iḏā faraghta fanṣab"),
            AyahItem(8, "وَإِلَىٰ رَبِّكَ فَارْغَب", "And to your Lord direct [your] longing.", "Wa ilā Rabbika farġab")
        ),
        97 to listOf(
            AyahItem(1, "إِنَّا أَنزَلْنَاهُ فِي لَيْلَةِ الْقَدْرِ", "Indeed, We sent the Qur'an down during the Night of Decree.", "Innā anzalnāhu fī laylatil-qadr"),
            AyahItem(2, "وَمَا أَدْرَاكَ مَا لَيْلَةُ الْقَدْرِ", "And what can make you know what is the Night of Decree?", "Wa mā adrāka mā laylatul-qadr"),
            AyahItem(3, "لَيْلَةُ الْقَدْرِ خَيْرٌ مِّنْ أَلْفِ شَهْرٍ", "The Night of Decree is better than a thousand months.", "Laylatul-qadri khayrum-min alfi shahr"),
            AyahItem(4, "تَنَزَّلُ الْمَلَائِكَةُ وَالرُّوحُ فِيهَا بِإِذْنِ رَبِّهِم مِّن كُلِّ أَمْرٍ", "The angels and the Spirit descend therein by permission of their Lord for every matter.", "Tanazzalul-malā'ikatu war-rūḥu fīhā bi-iḏni Rabbihim min kulli amr"),
            AyahItem(5, "سَلَامٌ هِيَ حَتَّىٰ مَطْلَعِ الْفَجْرِ", "Peace it is until the emergence of dawn.", "Salāmun hiya ḥattā maṭla'il-fajr")
        ),
        103 to listOf(
            AyahItem(1, "وَالْعَصْرِ", "By time,", "Wal-'aṣr", "قسم دی په زمانې!", "زمانے کی قسم۔"),
            AyahItem(2, "إِنَّ الْإِنسَانَ لَفِي خُسْرٍ", "Indeed, mankind is in loss,", "Innal-insāna lafī khusr", "بېشکه انسان په یقیني توګه په تاوان کې دی،", "کہ انسان نقصان میں ہے۔"),
            AyahItem(3, "إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ", "Except for those who have believed and done righteous deeds and advised each other to truth and advised each other to patience.", "Illallaḏīna āmanū wa 'amiluṣ-ṣāliḥāti wa tawāṣaw bil-ḥaqqi wa tawāṣaw biṣ-ṣabr", "پرته له هغو کسانو چې ایمان یې راوړی، نېک عملونه یې کړي، او یو بل ته یې د حق او صبر وصیت کړی دی.", "مگر وہ لوگ جو ایمان لائے اور نیک عمل کرتے رہے اور آپس میں حق (بات) کی تلقین اور صبر کی تاکید کرتے رہے۔")
        ),
        108 to listOf(
            AyahItem(1, "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ", "Indeed, We have granted you, [O Muhammad], al-Kawthar.", "Innā a'ṭaynākal-kawṯar", "بېشکه موږ تاته کوثر (لویه ښېګڼه) درکړې ده.", "(اے محمدﷺ) ہم نے تم کو کوثر عطا فرمائی ہے۔"),
            AyahItem(2, "فَصَلِّ لِرَبِّكَ وَانْحَرْ", "So pray to your Lord and sacrifice [to Him alone].", "Faṣalli li-Rabbika wanḥar", "نو ته د خپل رب لپاره لمونځ کوه او قرباني کوه.", "تو اپنے پروردگار کے لیے نماز پڑھا کرو اور قربانی دیا کرو۔"),
            AyahItem(3, "إِنَّ شَانِئَكَ هُوَ الْأَبْتَرُ", "Indeed, your enemy is the one cut off.", "Inna shāni'aka huwal-abtar", "بېشکه ستا دښمن همدا بې نسله (بې نومه) دی.", "کچھ شک نہیں کہ تمہارا دشمن ہی بےنام ونشان رہے گا۔")
        ),
        109 to listOf(
            AyahItem(1, "قُلْ يَا أَيُّهَا الْكَافِرُونَ", "Say, \"O disbelievers,", "Qul yā ayyuhal-kāfirūn"),
            AyahItem(2, "لَا أَعْبُدُ مَا تَعْبُدُونَ", "I do not worship what you worship.", "Lā a'budu mā ta'budūn"),
            AyahItem(3, "وَلَا أَنتُمْ عَابِدُونَ مَا أَعْبُدُ", "Nor are you worshippers of what I worship.", "Wa lā antum 'ābidūna mā a'bud"),
            AyahItem(4, "وَلَا أَنَا عَابِدٌ مَّا عَبَدتُّمْ", "Nor will I be a worshipper of what you worship.", "Wa lā ana 'ābidum-mā 'abattum"),
            AyahItem(5, "وَلَا أَنتُمْ عَابِدُونَ مَا أَعْبُدُ", "Nor will you be worshippers of what I worship.", "Wa lā antum 'ābidūna mā a'bud"),
            AyahItem(6, "لَكُمْ دِينُكُمْ وَلِيَ دِينِ", "For you is your religion, and for me is my religion.\"", "Lakum dīnukum wa liya dīn")
        ),
        110 to listOf(
            AyahItem(1, "إِذَا جَاءَ نَصْرُ اللَّهِ وَالْفَتْحُ", "When the victory of Allah has come and the conquest,", "Iḏā jā'a naṣrullāhi wal-fatḥ"),
            AyahItem(2, "وَرَأَيْتَ النَّاسَ يَدْخُلُونَ فِي دِينِ اللَّهِ أَفْوَاجًا", "And you see the people entering into the religion of Allah in multitudes,", "Wa ra'aytan-nāsa yadkhulūna fī dīnillāhi afwājā"),
            AyahItem(3, "فَسَبِّحْ بِحَمْدِ رَبِّكَ وَاسْتَغْفِرْهُ ۚ إِنَّهُ كَانَ تَوَّابًا", "Then exalt [Him] with praise of your Lord and ask forgiveness of Him. Indeed, He is ever Accepting of repentance.", "Fasabbiḥ biḥamdi Rabbika wastaġfirh, innahu kāna tawwābā")
        ),
        112 to listOf(
            AyahItem(1, "قُلْ هُوَ اللَّهُ أَحَدٌ", "Say, \"He is Allah, [who is] One,", "Qul Huwallāhu Aḥad", "ووایه: هغه الله یو دی.", "کہو کہ وہ (ذات پاک جس کا نام) اللہ (ہے) ایک ہے۔"),
            AyahItem(2, "اللَّهُ الصَّمَدُ", "Allah, the Eternal Refuge.", "Allāhuṣ-Ṣamad", "الله بې نیازه دی (او ټول هغه ته اړ دي).", "معبود برحق جو بےنیاز ہے۔"),
            AyahItem(3, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "He neither begets nor is born,", "Lam yalid wa lam yūlad", "نه یې څوک زېږولي دي او نه دی له چا زېږېدلی دی،", "نہ کسی کا باپ ہے اور نہ کسی کا بیٹا۔"),
            AyahItem(4, "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", "Nor is there to Him any equivalent.\"", "Wa lam yakul-lahū kufuwan aḥad", "او هېڅوک د هغه سیال نه شته.", "اور کوئی اس کا ہمسر نہیں۔")
        ),
        113 to listOf(
            AyahItem(1, "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "Say, \"I seek refuge in the Lord of daybreak", "Qul a'ūḏu bi-Rabbil-falaq", "ووایه: زه د سباوون د رب پناه غواړم،", "کہو کہ میں صبح کے پیدا کرنے والے کی پناہ مانگتا ہوں۔"),
            AyahItem(2, "مِن شَرِّ مَا خَلَقَ", "From the evil of that which He created", "Min sharri mā khalaq", "د هر هغه شي له شره چې هغه پیدا کړی دی،", "ہر چیز کی برائی سے جو اس نے پیدا کی۔"),
            AyahItem(3, "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", "And from the evil of darkness when it settles", "Wa min sharri ġāsiqin iḏā waqab", "او د شپې د تیارې له شره کله چې خپره شي،", "اور شب تار کی برائی سے جب اس کا اندھیرا چھا جائے۔"),
            AyahItem(4, "وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ", "And from the evil of the blowers in knots", "Wa min sharrin-naffāṯāti fil-'uqad", "او په غوټو کې د پوکیو وهونکو (جادوګرو) له شره،", "اور گنڈوں پر پھونکنے والیوں کی برائی سے۔"),
            AyahItem(5, "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", "And from the evil of an envier when he envies.\"", "Wa min sharri ḥāsidin iḏā ḥasad", "او د حسد کوونکي له شره کله چې حسد کوي.", "اور حسد کرنے والے کی برائی سے جب حسد کرنے لگے۔")
        ),
        114 to listOf(
            AyahItem(1, "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "Say, \"I seek refuge in the Lord of mankind,", "Qul a'ūḏu bi-Rabbin-nās", "ووایه: زه د خلکو د رب پناه غواړم،", "کہو کہ میں لوگوں کے پروردگار کی پناہ مانگتا ہوں۔"),
            AyahItem(2, "مَلِكِ النَّاسِ", "The Sovereign of mankind.", "Malikin-nās", "د خلکو پاچا،", "(یعنی) لوگوں کے حقیقی بادشاہ کی۔"),
            AyahItem(3, "إِلَٰهِ النَّاسِ", "The God of mankind,", "Ilāhin-nās", "د خلکو حقیقي معبود،", "لوگوں کے معبود برحق کی۔"),
            AyahItem(4, "مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ", "From the evil of the retreating whisperer —", "Min sharril-waswāsil-khannās", "د هغه وسوسه اچوونکي (شیطان) له شره چې (د الله په یاد) شاته تښتي،", "(شیطان) وسوسہ انداز کی برائی سے جو (خدا کا نام سن کر) پیچھے ہٹ جاتا ہے۔"),
            AyahItem(5, "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ", "Who whispers [evil] into the breasts of mankind —", "Allaḏī yuwaswisu fī ṣudūrin-nās", "هغه چې د خلکو په سینو کې وسوسې اچوي،", "جو لوگوں کے دلوں میں وسوسے ڈالتا ہے۔"),
            AyahItem(6, "مِنَ الْجِنَّةِ وَالنَّاسِ", "From among the jinn and mankind.\"", "Minal-jinnati wan-nās", "که له پېریانو څخه وي او که له انسانانو څخه.", "خواہ وہ جنات میں سے ہو یا انسانوں میں سے۔")
        )
    )

    private val partialOfflineHighlights: Map<Int, List<AyahItem>> = mapOf(
        2 to listOf(
            AyahItem(1, "الم", "Alif, Lam, Meem.", "Alif-Lām-Mīm"),
            AyahItem(2, "ذَٰلِكَ الْكِتَابُ لَا رَيْبَ ۛ فِيهِ ۛ هُدًى لِّلْمُتَّقِينَ", "This is the Book about which there is no doubt, a guidance for those conscious of Allah —", "Ḏālikal-Kitābu lā rayba fīh, hudallil-muttaqīn"),
            AyahItem(3, "الَّذِينَ يُؤْمِنُونَ بِالْغَيْبِ وَيُقِيمُونَ الصَّلَاةَ وَمِمَّا رَزَقْنَاهُمْ يُنفِقُونَ", "Who believe in the unseen, establish prayer, and spend out of what We have provided for them,", "Allaḏīna yu'minūna bil-ġaybi wa yuqīmūnaṣ-ṣalāta wa mimmā razaqnāhum yunfiqūn"),
            AyahItem(255, "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ", "Allah — there is no deity except Him, the Ever-Living, the Sustainer of [all] existence. Neither drowsiness overtakes Him nor sleep. To Him belongs whatever is in the heavens and whatever is on the earth. Who is it that can intercede with Him except by His permission? He knows what is [presently] before them and what will be after them, and they encompass not a thing of His knowledge except for what He wills. His Kursi extends over the heavens and the earth, and their preservation tires Him not. And He is the Most High, the Most Great.", "Ayat al-Kursi (2:255)")
        ),
        36 to listOf(
            AyahItem(1, "يس", "Ya, Seen.", "Yā-Sīn"),
            AyahItem(2, "وَالْقُرْآنِ الْحَكِيمِ", "By the wise Qur'an,", "Wal-Qur'ānil-ḥakīm"),
            AyahItem(3, "إِنَّكَ لَمِنَ الْمُرْسَلِينَ", "Indeed you, [O Muhammad], are from among the messengers,", "Innaka laminal-mursalīn"),
            AyahItem(4, "عَلَىٰ صِرَاطٍ مُّسْتَقِيمٍ", "On a straight path.", "'Alā ṣirāṭim-mustaqīm")
        ),
        67 to listOf(
            AyahItem(1, "تَبَارَكَ الَّذِي بِيَدِهِ الْمُلْكُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ", "Blessed is He in whose hand is dominion, and He is over all things competent —", "Tabārakallaḏī biyadihil-mulku wa huwa 'alā kulli shay'in qadīr"),
            AyahItem(2, "الَّذِي خَلَقَ الْمَوْتَ وَالْحَيَاةَ لِيَبْلُوَكُمْ أَيُّكُمْ أَحْسَنُ عَمَلًا ۚ وَهُوَ الْعَزِيزُ الْغَفُورُ", "[He] who created death and life to test you [as to] which of you is best in deed — and He is the Exalted in Might, the Forgiving.", "Allaḏī khalaqal-mawta wal-ḥayāta liyabluwakum ayyukum aḥsanu 'amalā")
        )
    )

    fun getCompleteBundled(surahNumber: Int): List<AyahItem>? = surahMap[surahNumber]

    fun getOfflineFallback(surahNumber: Int): SurahContent {
        val meta = SurahCatalog.getByNumber(surahNumber)
        val full = surahMap[surahNumber]
        if (full != null) {
            return SurahContent(meta = meta, ayahs = full, isPartialOfflinePreview = false)
        }
        val highlights = partialOfflineHighlights[surahNumber] ?: emptyList()
        return SurahContent(meta = meta, ayahs = highlights, isPartialOfflinePreview = true)
    }
}
