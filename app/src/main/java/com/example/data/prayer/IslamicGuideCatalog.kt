package com.example.data.prayer

data class WuzuStep(
    val stepNumber: Int,
    val titleUrdu: String,
    val detailUrdu: String,
    val badgeUrdu: String = ""
)

data class PrayerRakaaOverview(
    val prayerUrdu: String,
    val prayerEnglish: String,
    val farzCount: Int,
    val sunnahSummaryUrdu: String,
    val breakdownUrdu: String
)

data class SalahStep(
    val stepNumber: Int,
    val titleUrdu: String,
    val detailUrdu: String,
    val arabicRecitation: String = ""
)

object IslamicGuideCatalog {

    const val wuzuNiyyahTitleUrdu: String = "نیت اور پاکیزگی"
    const val wuzuNiyyahNoteUrdu: String =
        "وضو شروع کرنے سے پہلے دل میں پاکیزگی اور نماز کے لیے وضو کی نیت کریں، پاک پانی استعمال کریں اور «بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِیْمِ» پڑھ کر ابتدا کریں۔"

    val wuzuSteps: List<WuzuStep> = listOf(
        WuzuStep(
            stepNumber = 1,
            titleUrdu = "دونوں ہاتھ دھونا",
            detailUrdu = "سب سے پہلے دونوں ہاتھ گٹوں تک تین مرتبہ اچھی طرح دھوئیں اور انگلیوں کے درمیان خلال کریں۔",
            badgeUrdu = "۳ مرتبہ"
        ),
        WuzuStep(
            stepNumber = 2,
            titleUrdu = "کلی کرنا",
            detailUrdu = "دائیں ہاتھ سے منہ میں پانی لے کر تین مرتبہ اچھی طرح کلی کریں؛ اگر روزہ نہ ہو تو غرغرہ بھی کریں اور ممکن ہو تو مسواک کریں۔",
            badgeUrdu = "۳ مرتبہ"
        ),
        WuzuStep(
            stepNumber = 3,
            titleUrdu = "ناک میں پانی ڈالنا",
            detailUrdu = "دائیں ہاتھ سے ناک کے نرم حصے تک تین مرتبہ پانی چڑھائیں اور بائیں ہاتھ کی چھوٹی انگلی سے ناک صاف کریں۔",
            badgeUrdu = "۳ مرتبہ"
        ),
        WuzuStep(
            stepNumber = 4,
            titleUrdu = "چہرہ دھونا",
            detailUrdu = "پیشانی کے بال اگنے کی جگہ سے ٹھوڑی کے نیچے تک اور ایک کان کی لو سے دوسرے کان کی لو تک پورا چہرہ تین مرتبہ دھوئیں۔",
            badgeUrdu = "فرض • ۳ مرتبہ"
        ),
        WuzuStep(
            stepNumber = 5,
            titleUrdu = "دونوں ہاتھ کہنیوں سمیت دھونا",
            detailUrdu = "پہلے دایاں ہاتھ اور پھر بایاں ہاتھ انگلیوں کے سروں سے لے کر کہنیوں سمیت تین تین مرتبہ اچھی طرح دھوئیں۔",
            badgeUrdu = "فرض • ۳ مرتبہ"
        ),
        WuzuStep(
            stepNumber = 6,
            titleUrdu = "سر کا مسح کرنا",
            detailUrdu = "دونوں ہاتھوں کو پانی سے تر کر کے پیشانی سے گدی تک اور پھر واپس پیشانی تک پورے سر کا ایک مرتبہ مسح کریں۔",
            badgeUrdu = "فرض • ۱ مرتبہ"
        ),
        WuzuStep(
            stepNumber = 7,
            titleUrdu = "کانوں کا مسح کرنا",
            detailUrdu = "شہادت کی انگلیوں سے کانوں کے اندرونی حصے اور انگوٹھوں سے کانوں کے پچھلے حصے کا ایک مرتبہ مسح کریں۔",
            badgeUrdu = "سنت • ۱ مرتبہ"
        ),
        WuzuStep(
            stepNumber = 8,
            titleUrdu = "دونوں پاؤں ٹخنوں سمیت دھونا",
            detailUrdu = "پہلے دایاں اور پھر بایاں پاؤں ٹخنوں سمیت تین تین مرتبہ اچھی طرح دھوئیں اور بائیں ہاتھ کی چھوٹی انگلی سے پاؤں کی انگلیوں کا خلال کریں۔",
            badgeUrdu = "فرض • ۳ مرتبہ"
        )
    )

    val fivePrayersOverview: List<PrayerRakaaOverview> = listOf(
        PrayerRakaaOverview(
            prayerUrdu = "فجر",
            prayerEnglish = "Fajr",
            farzCount = 2,
            sunnahSummaryUrdu = "۲ سنت مؤکدہ + ۲ فرض",
            breakdownUrdu = "کل ۴ رکعات (۲ سنت پہلے، ۲ فرض)"
        ),
        PrayerRakaaOverview(
            prayerUrdu = "ظہر",
            prayerEnglish = "Zuhr",
            farzCount = 4,
            sunnahSummaryUrdu = "۴ سنت مؤکدہ + ۴ فرض + ۲ سنت مؤکدہ",
            breakdownUrdu = "کل ۱۲ رکعات (۴ سنت، ۴ فرض، ۲ سنت، ۲ نفل)"
        ),
        PrayerRakaaOverview(
            prayerUrdu = "عصر",
            prayerEnglish = "Asr",
            farzCount = 4,
            sunnahSummaryUrdu = "۴ سنت غیر مؤکدہ + ۴ فرض",
            breakdownUrdu = "کل ۸ رکعات (۴ سنت پہلے، ۴ فرض)"
        ),
        PrayerRakaaOverview(
            prayerUrdu = "مغرب",
            prayerEnglish = "Maghrib",
            farzCount = 3,
            sunnahSummaryUrdu = "۳ فرض + ۲ سنت مؤکدہ",
            breakdownUrdu = "کل ۷ رکعات (۳ فرض، ۲ سنت، ۲ نفل)"
        ),
        PrayerRakaaOverview(
            prayerUrdu = "عشاء",
            prayerEnglish = "Isha",
            farzCount = 4,
            sunnahSummaryUrdu = "۴ سنت + ۴ فرض + ۲ سنت + ۳ وتر",
            breakdownUrdu = "کل ۱۷ رکعات (۴ سنت، ۴ فرض، ۲ سنت، ۲ نفل، ۳ وتر واجب، ۲ نفل)"
        )
    )

    val salahSteps: List<SalahStep> = listOf(
        SalahStep(
            stepNumber = 1,
            titleUrdu = "نیت کرنا",
            detailUrdu = "باوضو ہو کر قبلہ رخ کھڑے ہوں، دونوں پاؤں کے درمیان مناسب فاصلہ رکھیں اور دل میں متعلقہ نماز کی خالص نیت کریں۔"
        ),
        SalahStep(
            stepNumber = 2,
            titleUrdu = "تکبیرِ تحریمہ",
            detailUrdu = "دونوں ہاتھ کانوں کی لو (یا کندھوں) تک اٹھا کر «اللّٰهُ أَكْبَرُ» کہیں اور پھر ہاتھ باندھ کر قیام کی حالت میں کھڑے ہو جائیں۔",
            arabicRecitation = "اَللّٰهُ أَكْبَرُ"
        ),
        SalahStep(
            stepNumber = 3,
            titleUrdu = "ثناء پڑھنا",
            detailUrdu = "ہاتھ باندھنے کے بعد پہلی رکعت میں آہستہ آواز سے ثناء پڑھیں۔",
            arabicRecitation = "سُبْحَانَكَ اللّٰهُمَّ وَبِحَمْدِكَ وَتَبَارَكَ اسْمُكَ وَتَعَالٰى جَدُّكَ وَلَا إِلٰهَ غَيْرُكَ"
        ),
        SalahStep(
            stepNumber = 4,
            titleUrdu = "قیام (سورۃ الفاتحہ اور سورت)",
            detailUrdu = "«أَعُوذُ بِاللّٰهِ» اور «بِسْمِ اللّٰهِ» کے بعد مکمل سورۃ الفاتحہ پڑھیں، «آمِین» کہیں، اور پھر قرآن مجید کی کوئی سورت یا کم از کم تین چھوٹی آیات تلاوت کریں۔",
            arabicRecitation = "اَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَمِینَ..."
        ),
        SalahStep(
            stepNumber = 5,
            titleUrdu = "رکوع کرنا",
            detailUrdu = "«اللّٰهُ أَكْبَرُ» کہتے ہوئے رکوع میں جھکیں، دونوں ہاتھوں سے گھٹنے مضبوطی سے پکڑیں، کمر اور سر کو سیدھا رکھیں اور کم از کم تین بار رکوع کی تسبیح پڑھیں۔",
            arabicRecitation = "سُبْحَانَ رَبِّيَ الْعَظِیمِ"
        ),
        SalahStep(
            stepNumber = 6,
            titleUrdu = "قومہ (رکوع سے سیدھا کھڑا ہونا)",
            detailUrdu = "رکوع سے سیدھے کھڑے ہوتے ہوئے «سَمِعَ اللّٰهُ لِمَنْ حَمِدَهُ» کہیں اور مکمل سیدھا کھڑے ہو کر «رَبَّنَا وَلَكَ الْحَمْدُ» پڑھیں۔",
            arabicRecitation = "سَمِعَ اللّٰهُ لِمَنْ حَمِدَهُ • رَبَّنَا وَلَكَ الْحَمْدُ"
        ),
        SalahStep(
            stepNumber = 7,
            titleUrdu = "سجدہ کرنا",
            detailUrdu = "«اللّٰهُ أَكْبَرُ» کہتے ہوئے سجدے میں جائیں (پیشانی، ناک، دونوں ہتھیلیاں، گھٹنے اور پاؤں کی انگلیاں زمین پر لگیں) اور کم از کم تین بار سجدے کی تسبیح پڑھیں۔ اسی طرح ہر رکعت میں دو سجدے کریں۔",
            arabicRecitation = "سُبْحَانَ رَبِّيَ الْأَعْلٰى"
        ),
        SalahStep(
            stepNumber = 8,
            titleUrdu = "جلسہ اور تشہد",
            detailUrdu = "دونوں سجدوں کے درمیان تھوڑی دیر اطمینان سے بیٹھیں (جلسہ)۔ دوسری اور آخری رکعت کے دو سجدوں کے بعد قعدہ میں بیٹھ کر التحیات (تشہد) پڑھیں؛ «لَا إِلٰهَ» پر شہادت کی انگلی اٹھائیں اور «إِلَّا اللّٰهُ» پر نیچے کر دیں۔",
            arabicRecitation = "اَلتَّحِیَّاتُ لِلّٰهِ وَالصَّلَوَاتُ وَالطَّیِّبَاتُ..."
        ),
        SalahStep(
            stepNumber = 9,
            titleUrdu = "درودِ ابراہیمی",
            detailUrdu = "آخری قعدہ میں تشہد مکمل کرنے کے بعد درودِ ابراہیمی پڑھیں۔",
            arabicRecitation = "اَللّٰهُمَّ صَلِّ عَلٰى مُحَمَّدٍ وَعَلٰى آلِ مُحَمَّدٍ..."
        ),
        SalahStep(
            stepNumber = 10,
            titleUrdu = "دعائے ماثورہ",
            detailUrdu = "درود شریف کے بعد قرآن و سنت سے ثابت کوئی مسنون دعا پڑھیں۔",
            arabicRecitation = "رَبَّنَا آتِنَا فِي الدُّنْیَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ"
        ),
        SalahStep(
            stepNumber = 11,
            titleUrdu = "سلام پھیرنا",
            detailUrdu = "پہلے دائیں کندھے کی طرف اور پھر بائیں کندھے کی طرف منہ پھیر کر «السَّلَامُ عَلَیْكُمْ وَرَحْمَةُ اللّٰهِ» کہہ کر نماز مکمل کریں۔",
            arabicRecitation = "اَلسَّلَامُ عَلَیْكُمْ وَرَحْمَةُ اللّٰهِ"
        )
    )

    const val umrahIntroTitleUrdu: String = "عمرہ کی تیاری اور نیت"
    const val umrahIntroNoteUrdu: String =
        "عمرہ سال کے کسی بھی وقت ادا کیا جا سکتا ہے۔ روانگی سے پہلے پاکیزگی حاصل کریں، خالص نیت کریں اور تلبیہ پڑھتے ہوئے عاجزی کے ساتھ حرم شریف کی طرف روانہ ہوں۔"

    val umrahSteps: List<UmrahStep> = listOf(
        UmrahStep(
            stepNumber = 1,
            titleUrdu = "میقات سے احرام اور تلبیہ",
            detailUrdu = "میقات پر پہنچنے سے پہلے غسل یا وضو کر کے احرام کی چادریں باندھ لیں (خواتین اپنا سادہ شرعی لباس پہنیں)، دو رکعت نفل ادا کریں، دل میں عمرہ کی نیت کریں اور بلند آواز (خواتین آہستہ) سے تلبیہ پڑھنا شروع کریں۔",
            badgeUrdu = "میقات",
            arabicRecitation = "لَبَّیْكَ اللّٰهُمَّ لَبَّیْكَ، لَبَّیْكَ لَا شَرِیْكَ لَكَ لَبَّیْكَ، إِنَّ الْحَمْدَ وَالنِّعْمَةَ لَكَ وَالْمُلْكَ، لَا شَرِیْكَ لَكَ"
        ),
        UmrahStep(
            stepNumber = 2,
            titleUrdu = "طوافِ کعبہ (۷ چکر)",
            detailUrdu = "مسجد الحرام میں داخل ہو کر اضطباع کریں (مرد دایاں کندھا کھلا رکھیں)، حجرِ اسود کے سامنے آ کر «بِسْمِ اللّٰهِ اَللّٰهُ أَكْبَرُ» کہہ کر استلام کریں اور خانہ کعبہ کے گرد سات چکر لگائیں۔ پہلے تین چکروں میں مرد رمل (اکڑ کر تیز قدم) کریں اور ذکر و دعا کرتے رہیں۔",
            badgeUrdu = "۷ چکر",
            arabicRecitation = "رَبَّنَا آتِنَا فِي الدُّنْیَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ"
        ),
        UmrahStep(
            stepNumber = 3,
            titleUrdu = "مقامِ ابراہیم کے پیچھے دو رکعت",
            detailUrdu = "طواف کے سات چکر مکمل ہونے کے بعد دایاں کندھا ڈھانپ لیں اور مقامِ ابراہیم کے پیچھے (یا مسجد میں جہاں آسانی ہو) دو رکعت واجب الطواف ادا کریں۔ اس کے بعد زمزم کا پانی پی کر دعا مانگیں۔",
            badgeUrdu = "۲ رکعت"
        ),
        UmrahStep(
            stepNumber = 4,
            titleUrdu = "صفا اور مروہ کی سعی (۷ چکر)",
            detailUrdu = "اب صفا پہاڑی پر جا کر کعبہ کی طرف رخ کر کے دعا مانگیں اور مروہ کی طرف چلیں۔ صفا سے مروہ تک ایک چکر اور مروہ سے صفا تک دوسرا چکر ہوتا ہے؛ اس طرح کل سات چکر مکمل کریں۔ دونوں سبز ستونوں کے درمیان مرد حضرات ہلکی دوڑ لگائیں۔",
            badgeUrdu = "۷ چکر",
            arabicRecitation = "إِنَّ الصَّفَا وَالْمَرْوَةَ مِنْ شَعَائِرِ اللّٰهِ"
        ),
        UmrahStep(
            stepNumber = 5,
            titleUrdu = "حلق یا تقصیر",
            detailUrdu = "سعی مکمل ہونے کے بعد مرد پورا سر منڈوائیں (حلق، جو زیادہ افضل ہے) یا پورے سر کے بال کم از کم ایک پورے کے برابر کتروائیں (تقصیر)۔ خواتین اپنی چوٹی کے سرے سے ایک پورے کے برابر بال کاٹیں۔ اس کے ساتھ عمرہ مکمل ہو جاتا ہے اور احرام کی پابندیاں ختم ہو جاتی ہیں۔",
            badgeUrdu = "تکمیل"
        )
    )

    const val hajjIntroTitleUrdu: String = "حج کے ایام (۸ تا ۱۲ ذوالحجہ)"
    const val hajjIntroNoteUrdu: String =
        "حج کے بنیادی مناسک ۸ ذوالحجہ سے ۱۲ ذوالحجہ تک ادا کیے جاتے ہیں۔ تمام ایام میں صبر، اخلاص، ذکرِ الٰہی اور حاجیوں کے ساتھ حسنِ سلوک کا خاص خیال رکھیں۔"

    val hajjSteps: List<HajjDayStep> = listOf(
        HajjDayStep(
            stepNumber = 1,
            dayBadgeUrdu = "۸ ذوالحجہ (یومِ ترویہ)",
            titleUrdu = "احرام اور منیٰ میں قیام",
            detailUrdu = "مکہ مکرمہ میں اپنی قیام گاہ سے غسل و وضو کر کے حج کا احرام باندھیں، حج کی نیت کریں اور تلبیہ پڑھتے ہوئے منیٰ تشریف لے جائیں۔ منیٰ میں ظہر، عصر، مغرب، عشاء اور ۹ ذوالحجہ کی فجر کی نمازیں اپنے وقت پر ادا کریں۔",
            arabicRecitation = "اَللّٰهُمَّ إِنِّي أُرِیْدُ الْحَجَّ فَیَسِّرْهُ لِي وَتَقَبَّلْهُ مِنِّي"
        ),
        HajjDayStep(
            stepNumber = 2,
            dayBadgeUrdu = "۹ ذوالحجہ (یومِ عرفہ)",
            titleUrdu = "وقوفِ عرفات",
            detailUrdu = "فجر کے بعد تلبیہ پڑھتے ہوئے عرفات کی طرف روانہ ہوں۔ زوال کے بعد ظہر اور عصر کی نمازیں اکٹھی پڑھیں اور غروبِ آفتاب تک میدانِ عرفات میں خوب دعائیں، توبہ استغفار اور ذکرِ الٰہی کریں۔ وقوفِ عرفات حج کا سب سے اہم رکن ہے۔"
        ),
        HajjDayStep(
            stepNumber = 3,
            dayBadgeUrdu = "۹ ذوالحجہ کی رات",
            titleUrdu = "مزدلفہ میں شب بسری",
            detailUrdu = "غروبِ آفتاب کے فوراً بعد عرفات سے بغیر مغرب پڑھے مزدلفہ روانہ ہوں۔ مزدلفہ پہنچ کر عشاء کے وقت مغرب اور عشاء کی نمازیں جمع کر کے پڑھیں، رات کھلے آسمان تلے آرام اور عبادت میں گزاریں، اور رمی کے لیے چنے کے دانے کے برابر کنکریاں چن لیں۔"
        ),
        HajjDayStep(
            stepNumber = 4,
            dayBadgeUrdu = "۱۰ ذوالحجہ (یومِ نحر)",
            titleUrdu = "رمیِ جمرہ، قربانی اور حلق/تقصیر",
            detailUrdu = "فجر کی نماز اور وقوفِ مزدلفہ کے بعد منیٰ پہنچ کر بڑے شیطان (جمرۂ عقبہ) کو ۷ کنکریاں «بِسْمِ اللّٰهِ اَللّٰهُ أَكْبَرُ» کہتے ہوئے ماریں۔ اس کے بعد قربانی (دمِ شکر) ادا کریں اور پھر سر منڈوائیں (حلق) یا بال کتروائیں (تقصیر)؛ اس سے پہلا تحلل حاصل ہو کر احرام اتر جاتا ہے۔",
            arabicRecitation = "بِسْمِ اللّٰهِ اَللّٰهُ أَكْبَرُ رَغْماً لِلشَّیْطَانِ وَرِضاً لِلرَّحْمٰنِ"
        ),
        HajjDayStep(
            stepNumber = 5,
            dayBadgeUrdu = "۱۰ تا ۱۲ ذوالحجہ",
            titleUrdu = "طوافِ زیارت اور سعی",
            detailUrdu = "۱۰ ذوالحجہ کو (یا ۱۲ ذوالحجہ غروبِ آفتاب سے پہلے) مکہ مکرمہ جا کر فرض طوافِ زیارت (۷ چکر) اور دو رکعت نماز ادا کریں۔ اس کے بعد صفا و مروہ کے درمیان ۷ چکر حج کی سعی کریں (اگر حجِ قران یا افراد میں پہلے نہیں کی)۔ اس طواف سے حج کے تمام احرام کی پابندیاں ختم ہو جاتی ہیں۔"
        ),
        HajjDayStep(
            stepNumber = 6,
            dayBadgeUrdu = "۱۱ اور ۱۲ ذوالحجہ",
            titleUrdu = "جمرات کی رمی اور طوافِ وداع",
            detailUrdu = "منیٰ میں قیام کے دوران ۱۱ اور ۱۲ ذوالحجہ کو زوال کے بعد بالترتیب چھوٹے، درمیانے اور بڑے جمرے کو سات سات کنکریاں ماریں۔ ۱۲ ذوالحجہ کی رمی کے بعد غروبِ آفتاب سے پہلے منیٰ سے واپس آ جائیں اور مکہ مکرمہ سے رخصت ہوتے وقت طوافِ وداع ادا کریں۔"
        )
    )
}

data class UmrahStep(
    val stepNumber: Int,
    val titleUrdu: String,
    val detailUrdu: String,
    val badgeUrdu: String = "",
    val arabicRecitation: String = ""
)

data class HajjDayStep(
    val stepNumber: Int,
    val dayBadgeUrdu: String,
    val titleUrdu: String,
    val detailUrdu: String,
    val arabicRecitation: String = ""
)
