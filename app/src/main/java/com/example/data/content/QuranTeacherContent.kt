package com.example.data.content

data class ArabicLetterLesson(
    val number: Int,
    val letter: String,
    val nameAr: String,
    val nameSw: String,
    val phonetic: String,
    val makhrajSw: String,
    val makhrajEn: String,
    val tipSw: String,
    val tipEn: String
)

data class HarakahMark(
    val id: String,
    val symbol: String,
    val nameSw: String,
    val nameEn: String,
    val soundHint: String,
    val descSw: String,
    val descEn: String
)

data class TajweedLesson(
    val id: String,
    val titleSw: String,
    val titleEn: String,
    val titleAr: String,
    val lettersBadge: String,
    val summarySw: String,
    val summaryEn: String,
    val exampleAr: String,
    val exampleTranslit: String,
    val exampleNoteSw: String,
    val exampleNoteEn: String
)

data class QuranTeacherQuestion(
    val id: String,
    val questionSw: String,
    val questionEn: String,
    val arabicSnippet: String,
    val optionsSw: List<String>,
    val optionsEn: List<String>,
    val correctIndex: Int,
    val explanationSw: String,
    val explanationEn: String
)

object QuranTeacherContent {

    val harakati: List<HarakahMark> = listOf(
        HarakahMark("fatha", "َ", "Fatha (َ)", "Fatha (a)", "a", "Alama ya mstari mdogo juu ya herufi; hutoa sauti ya 'a' (kama ba, ta).", "Short diagonal line above; gives an 'a' sound."),
        HarakahMark("kasra", "ِ", "Kasra (ِ)", "Kasra (i)", "i", "Alama ya mstari mdogo chini ya herufi; hutoa sauti ya 'i' (kama bi, ti).", "Short diagonal line below; gives an 'i' sound."),
        HarakahMark("damma", "ُ", "Damma (ُ)", "Damma (u)", "u", "Alama kama 'waw' ndogo juu ya herufi; hutoa sauti ya 'u' (kama bu, tu).", "Small loop above; gives a 'u' sound."),
        HarakahMark("sukun", "ْ", "Sukun (ْ)", "Sukun (silent)", "", "Kiduara kidogo juu; husimamisha sauti ya herufi bila irabu (mfano ab, at).", "Small circle above; stops the consonant cleanly."),
        HarakahMark("shaddah", "َّ", "Shaddah + Fatha (َّ)", "Shaddah (double)", "aa", "Huashiria mkazo/kuzidisha herufi mara mbili (mfano Rabb).", "Doubles and emphasizes the consonant."),
        HarakahMark("tanwin", "ً", "Fathatan / Tanwin (ً)", "Tanwin (an)", "an", "Alama mbili juu ya herufi; hutoa sauti ya 'n' mwishoni (mfano ban, tan).", "Double vowel adding an 'n' sound at the end.")
    )

    val arabicAlphabet: List<ArabicLetterLesson> = listOf(
        ArabicLetterLesson(1, "ا", "أَلِف", "Alif", "aa", "Koo / Uwazi wa Kinywa (Al-Jawf)", "Empty mouth & throat", "Huvuta sauti ya Fatha ikiwa na madd, na hubeba Hamza.", "Elongates 'a' when unvoweled or carries Hamza."),
        ArabicLetterLesson(2, "ب", "بَاء", "Baa", "b", "Midomo Miwili (Ash-Shafatan)", "Both lips pressed", "Bana midomo yote miwili kisha fungua kwa nguvu; ina Qalqalah ikiwa na Sukun.", "Close both lips gently; bounces (Qalqalah) on Sukun."),
        ArabicLetterLesson(3, "ت", "تَاء", "Taa", "t", "Ncha ya Ulimi + Meno ya Juu", "Tip of tongue on upper gum", "Sauti nyepesi ya 't' pamoja na pumzi ndogo mwishoni (Hams).", "Soft 't' sound with slight breath release."),
        ArabicLetterLesson(4, "ث", "ثَاء", "Thaa", "th", "Ncha ya Ulimi Baina ya Meno", "Tip of tongue between teeth", "Toa ncha ya ulimi kidogo kati ya meno ya mbele (kama 'th' ya Kiswahili 'thelathini').", "Place tongue tip lightly between front teeth ('thin')."),
        ArabicLetterLesson(5, "ج", "جِيم", "Jiim", "j", "Katikati ya Ulimi + Kaakaa", "Middle of tongue & palate", "Tamka kwa mkazo kama 'j' ya 'Juma' (sio 'zh'); ina Qalqalah na Sukun.", "Crisp 'j' from mid-tongue; bounces on Sukun."),
        ArabicLetterLesson(6, "ح", "حَاء", "Haa (Koo)", "h", "Katikati ya Koo (Wasat al-Halq)", "Middle throat", "Haa safi ya koo bila kukwaruza (kama kupumua kwenye kioo). Usiichanganye na هـ.", "Smooth, breathy 'h' from middle throat."),
        ArabicLetterLesson(7, "خ", "خَاء", "Khaa", "kh", "Juu ya Koo (Adna al-Halq)", "Upper throat", "Kwaruza kidogo juu ya koo (kama 'kh' ya 'kheri' au 'Alhamdulillah').", "Deep guttural 'kh' from upper throat."),
        ArabicLetterLesson(8, "د", "دَال", "Daal", "d", "Ncha ya Ulimi + Meno ya Juu", "Tongue tip on upper teeth ridge", "Sauti imara ya 'd'; ina Qalqalah ikiwa na Sukun.", "Clear 'd'; bounces (Qalqalah) on Sukun."),
        ArabicLetterLesson(9, "ذ", "ذَال", "Dhaal", "dh", "Ncha ya Ulimi Baina ya Meno", "Tongue tip between teeth", "Toa ulimi kidogo baina ya meno kwa mtetemo (kama 'dh' ya 'dhahabu').", "Voiced 'dh' like 'this' with tongue tip out."),
        ArabicLetterLesson(10, "ر", "رَاء", "Raa", "r", "Ncha ya Ulimi + Fizi za Juu", "Tongue tip tapping gum", "Husomwa kwa unene ikiwa na Fatha/Damma, na kwa wepesi ikiwa na Kasra.", "Heavy with Fatha/Damma, light with Kasra."),
        ArabicLetterLesson(11, "ز", "زَاي", "Zay", "z", "Ncha ya Ulimi + Meno ya Chini", "Tip near lower incisors", "Sauti ya mtetemo kama nyuki ('z' ya 'zuri').", "Buzzed 'z' sound behind lower teeth."),
        ArabicLetterLesson(12, "س", "سِين", "Siin", "s", "Ncha ya Ulimi + Meno ya Chini", "Tip near lower teeth", "Sauti nyembamba ya mbinja ('s' ya 'salamu').", "Light whistling 's' sound."),
        ArabicLetterLesson(13, "ش", "شِين", "Shiin", "sh", "Katikati ya Ulimi + Kaakaa", "Middle tongue & palate", "Sauti inayotawanyika kinywani ('sh' ya 'shukrani').", "Spreading 'sh' sound across palate."),
        ArabicLetterLesson(14, "ص", "صَاد", "Saad", "S", "Ncha ya Ulimi (Kwa Unene)", "Tip near lower teeth (heavy)", "Sauti nzito na nene ya 's' ukinyanyua nyuma ya ulimi.", "Heavy, full-mouth 'S' sound."),
        ArabicLetterLesson(15, "ض", "ضَاد", "Daad", "D", "Ubavu wa Ulimi + Magego ya Juu", "Side of tongue on upper molars", "Herufi ya kipekee ya Kiarabu: bonyeza ubavu wa ulimi kwenye magego ya juu kwa unene.", "Pressed side of tongue against upper molars (heavy)."),
        ArabicLetterLesson(16, "ط", "طَاء", "Taa (Nene)", "T", "Ncha ya Ulimi + Meno (Kwa Unene)", "Tongue tip & upper gum (heavy)", "Sauti nene na imara ya 'T'; ina Qalqalah na Sukun.", "Heavy 'T' raising back of tongue; bounces on Sukun."),
        ArabicLetterLesson(17, "ظ", "ظَاء", "Dhaa (Nene)", "DH", "Ncha ya Ulimi Baina ya Meno (Nene)", "Tongue tip between teeth (heavy)", "Kama 'dh' lakini nzito zaidi na mdomo umejaa sauti (mfano 'Dhuhr').", "Heavy 'DH' between front teeth."),
        ArabicLetterLesson(18, "ع", "عَيْن", "Ayn", "'a", "Katikati ya Koo (Mkazo)", "Middle throat constriction", "Hoka katikati ya koo kwa sauti safi ya Kiarabu.", "Deep voiced constriction from middle throat."),
        ArabicLetterLesson(19, "غ", "غَيْن", "Ghayn", "gh", "Juu ya Koo (Kama Kusukutua)", "Upper throat", "Kama sauti ya maji kooni au 'gh' ya Kiswahili ('ghali').", "Smooth gargling 'gh' from upper throat."),
        ArabicLetterLesson(20, "ف", "فَاء", "Faa", "f", "Meno ya Juu + Mdomo wa Chini", "Upper teeth on inner lower lip", "Gusa meno ya mbele ya juu kwenye tumbo la mdomo wa chini ('f').", "Light 'f' with upper front teeth on lower lip."),
        ArabicLetterLesson(21, "ق", "قَاف", "Qaf", "q", "Mzizi wa Ulimi + Kaakaa Laini", "Deep back of tongue & soft palate", "Sauti nzito kutoka mwisho wa ulimi; ina Qalqalah na Sukun (mfano 'Qul').", "Deep 'q' from back of tongue; Qalqalah on Sukun."),
        ArabicLetterLesson(22, "ك", "كَاف", "Kaf", "k", "Nyuma ya Ulimi (Mbele ya Qaf)", "Back of tongue & hard palate", "Sauti nyepesi ya 'k' ikiwa na pumzi kidogo mwishoni.", "Crisp 'k' slightly forward from Qaf."),
        ArabicLetterLesson(23, "ل", "لَام", "Laam", "l", "Ukingo wa Mbele wa Ulimi + Fizi", "Front edge of tongue on gums", "Nyepesi kawaida, lakini nene kwenye jina la Allah likitanguliwa na Fatha/Damma.", "Light 'l'; heavy only in 'Allah' after a/u."),
        ArabicLetterLesson(24, "م", "مِيم", "Miim", "m", "Midomo Miwili (Na Ghunnah)", "Both lips closed", "Funga midomo miwili; ikivaa Shaddah (مّ) vuma puani kwa haraka 2.", "Close both lips; hum 2 counts when doubled (مّ)."),
        ArabicLetterLesson(25, "ن", "نُون", "Nuun", "n", "Ncha ya Ulimi + Fizi + Pua", "Tongue tip on gums + nasal", "Sauti ya 'n' inayotoka puani kidogo; ikivaa Shaddah (نّ) vuma haraka 2.", "Clear 'n'; hold nasal hum 2 counts when doubled (نّ)."),
        ArabicLetterLesson(26, "ه", "هَاء", "Haa (Kifua)", "h", "Chini ya Koo (Aqsa al-Halq)", "Deepest throat", "Sauti laini kutoka chini kabisa ya koo (kama 'h' ya 'haya').", "Soft 'h' from deepest part of the throat."),
        ArabicLetterLesson(27, "و", "وَاو", "Waaw", "w", "Kuviringa Midomo Miwili", "Rounding both lips", "Viringa midomo mbele kwa umbo la duara (w); au vuta Damma ikiwa na madd.", "Round both lips forward for 'w' or stretch 'uu'."),
        ArabicLetterLesson(28, "ي", "يَاء", "Yaa", "y", "Katikati ya Ulimi + Kaakaa", "Middle of tongue", "Sauti nyepesi ya 'y'; au vuta Kasra ikiwa na madd (ii).", "Light 'y' or stretches 'ii' vowel.")
    )

    val tajweedLessons: List<TajweedLesson> = listOf(
        TajweedLesson(
            "izhar",
            "1. Idh-har (Kudhihirisha wazi)",
            "1. Izhar (Clear Pronunciation)",
            "الإِظْهَارُ الْحَلْقِيُّ",
            "ء هـ ع ح غ خ",
            "Nun Sakinah (نْ) au Tanwin (ً ٍ ٌ) ikikutana na mojawapo ya herufi 6 za koo, isome waziwazi bila kuificha wala kuvuta ghunnah.",
            "When Nun Sakinah or Tanwin precedes any of the 6 throat letters, pronounce 'n' clearly without nasalization.",
            "مَنْ آمَنَ • سَلَامٌ هِيَ • عَلِيمٌ حَكِيمٌ",
            "Man amana • Salamun hiya • 'Alimun Hakim",
            "Sikiza: 'Man' imesomwa wazi kabla ya Hamza.",
            "Notice clear 'n' before Hamza, Haa, and Ha."
        ),
        TajweedLesson(
            "idgham",
            "2. Idgham (Kuunganisha Herufi)",
            "2. Idgham (Merging)",
            "الإِدْغَامُ (يَرْمَلُونَ)",
            "ي ر م ل و ن",
            "Nun Sakinah/Tanwin ikifuatiwa na 'ي م ن و' huunganishwa kwa ghunnah (kuvuma puani haraka 2). Ikifuatiwa na 'ل ر' huunganishwa bila ghunnah.",
            "Merge Nun Sakinah/Tanwin into Ya, Mim, Nun, Waw with a 2-count nasal hum; merge into Lam/Ra without hum.",
            "مَنْ يَعْمَلْ • مِنْ رَبِّهِمْ • غَفُورٌ رَحِيمٌ",
            "May-ya'mal • Mir-Rabbihim • Ghafurur-Rahim",
            "Kumbuka: Neno 'يَرْمَلُونَ' (Yarmaluna) linakusanya herufi zote 6.",
            "Remember the mnemonic 'Yarmaluna' for all 6 letters."
        ),
        TajweedLesson(
            "iqlab",
            "3. Iqlab (Kugeuza Nun Kuwa Mim)",
            "3. Iqlab (Conversion to Mim)",
            "الإِقْلَابُ",
            "ب",
            "Nun Sakinah au Tanwin ikifuatiwa na herufi ya Baa (ب), sauti ya 'n' hugeuzwa kuwa 'm' laini pamoja na ghunnah ya haraka 2.",
            "When Nun Sakinah or Tanwin precedes Baa (ب), convert the 'n' sound into a light 'm' with a 2-count hum.",
            "مِنْ بَعْدِ • سَمِيعٌ بَصِيرٌ • أَنْبِئْهُمْ",
            "Mim-ba'di • Sami'um-Basir • Am-bi'hum",
            "Mara nyingi kwenye Msahafu huwekwa 'م' ndogo juu ya Nun kuonyesha Iqlab.",
            "Notice the small 'م' indicator printed in Mushafs."
        ),
        TajweedLesson(
            "ikhfa",
            "4. Ikhfa (Kuficha Sauti ya Nun)",
            "4. Ikhfa (Concealing)",
            "الإِخْفَاءُ الْحَقِيقِيُّ",
            "Herufi 15 zilizobaki (ت ث ج د ذ ز س ش ص ض ط ظ ف ق ك)",
            "Ukiondoa herufi za Idh-har, Idgham na Iqlab, zilizobaki 15 huleta Ikhfa: ulimi haugusi ufizi bali huvuma puani kwa ulaini haraka 2.",
            "Before the remaining 15 letters, soften and conceal the 'n' sound with a 2-count nasal hum.",
            "مِنْ شَرِّ • الْإِنْسَانَ • كُنْتُمْ",
            "Min sharri • Al-insana • Kuntum",
            "Ulimi unabaki karibu na herufi inayofuata huku ukivuma puani.",
            "Prepare the tongue near the next letter while humming."
        ),
        TajweedLesson(
            "qalqalah",
            "5. Qalqalah (Mdundo wa Herufi)",
            "5. Qalqalah (Echoing Bounce)",
            "الْقَلْقَلَةُ (قُطْبُ جَدٍّ)",
            "ق ط ب ج د",
            "Herufi 5 (Qutbu Jad: ق ط ب ج د) zikiwa na Sukun (katikati ya neno au ukisimama mwisho wa aya) husomwa kwa mdundo mwepesi bila kufungua irabu.",
            "The 5 letters ق ط ب ج د echo with a clean bounce whenever they carry Sukun or when pausing on them.",
            "قُلْ هُوَ اللَّهُ أَحَدْ • لَمْ يَلِدْ وَلَمْ يُولَدْ • الْفَلَقْ",
            "Qul Huwallahu Ahad(d) • Lam yalid(d) wa lam yulad(d)",
            "Mdundo mkubwa zaidi huwa ukisimama mwishoni mwa aya (Qalqalah Kubra).",
            "Stronger bounce when stopping at the end of a verse."
        ),
        TajweedLesson(
            "ghunnah",
            "6. Ghunnah (Kuvuma Puani haraka 2)",
            "6. Ghunnah (2-Count Nasal Hum)",
            "الْغُنَّةُ فِي النُّونِ وَالْمِيمِ الْمُشَدَّدَتَيْنِ",
            "نّ • مّ",
            "Wakati wowote herufi Nun (نّ) au Mim (مّ) ikivaa Shaddah, lazima ushikilie mvumo wa puani kwa kipimo cha haraka 2 (sekunde ~1).",
            "Whenever Nun (نّ) or Mim (مّ) carries a Shaddah, hold a gentle nasal resonance for 2 full counts.",
            "إِنَّا أَعْطَيْنَاكَ • عَمَّ يَتَسَاءَلُونَ • مِنَ الْجِنَّةِ وَالنَّاسِ",
            "In-naa a'taynaka • 'Am-ma yatasa'alun • Minal-jinnati wan-nas",
            "Usikimbilie kupita نّ na مّ; ipe muda wake wa kuvuma.",
            "Never rush past a doubled Nun or Mim."
        ),
        TajweedLesson(
            "madd",
            "7. Madd (Kuvuta Sauti za Irabu)",
            "7. Madd (Elongation)",
            "أَحْكَامُ الْمَدِّ",
            "ا • و • ي",
            "Madd Tabi'i (kawaida) huvutwa haraka 2; ikikutana na Hamza kwenye neno moja (Madd Muttasil) huvutwa haraka 4–5; ikikutana na Shaddah/Sukun (Madd Lazim) huvutwa haraka 6.",
            "Natural Madd stretches 2 counts; before Hamza in one word 4–5 counts; before Shaddah 6 full counts.",
            "قَالَ (٢) • السَّمَاءِ (٤-٥) • وَلَا الضَّالِّينَ (٦)",
            "Qala (2) • As-samaa'i (4-5) • Wa lad-daaaallin (6)",
            "Katika 'Walad-daallin' mwisho wa Al-Fatihah, vuta 'Daa' haraka 6 kabla ya kukazia Lam.",
            "In Al-Fatihah, stretch 'daa' 6 counts before the doubled Lam."
        ),
        TajweedLesson(
            "allah_lam",
            "8. Lam ya Jina Tukufu (اللَّه)",
            "8. Heavy vs Light Lam in Allah",
            "تَفْخِيمُ وَتَرْقِيقُ لَامِ لَفْظِ الْجَلَالَةِ",
            "اللَّهُ",
            "Jina 'Allah' likitanguliwa na Fatha (a) au Damma (u) husomwa kwa unene (Tafkhim: Allaahu). Likitanguliwa na Kasra (i) husomwa kwa wepesi (Tarqiq: Bisma-llaahi).",
            "Pronounce 'Allah' heavily after Fatha/Damma, and lightly after Kasra.",
            "قُلْ هُوَ اللَّهُ (Nene) • بِسْمِ اللَّهِ (Nyepesi)",
            "Qul Huwa-LLAAHU (Heavy) • Bismi-llaahi (Light)",
            "Kosa maarufu ni kusoma 'Bismillaaahi' kwa unene; sahihi ni nyepesi kwa sababu ya Kasra ya 'mi'.",
            "Keep 'Bismillahi' light because of the Kasra on Mim."
        )
    )

    val quizQuestions: List<QuranTeacherQuestion> = listOf(
        QuranTeacherQuestion(
            "q1",
            "Herufi 5 za Qalqalah (Mdundo) hukusanywa katika neno lipi?",
            "Which phrase gathers the 5 Qalqalah (bouncing) letters?",
            "ق • ط • ب • ج • د",
            listOf("Yarmaluna (يَرْمَلُونَ)", "Qutbu Jad (قُطْبُ جَدٍّ)", "Huroof al-Halq (حُرُوفُ الْحَلْقِ)", "Madd Tabi'i"),
            listOf("Yarmaluna", "Qutbu Jad (ق ط ب ج د)", "Throat letters", "Madd Tabi'i"),
            1,
            "Sahihi! Herufi za Qalqalah ni ق ط ب ج د (Qutbu Jad) zinapokuwa na Sukun.",
            "Correct! ق ط ب ج د bounce cleanly when carrying Sukun."
        ),
        QuranTeacherQuestion(
            "q2",
            "Katika 'إِنَّا أَعْطَيْنَاكَ' (Innaa), ni hukumu gani iko juu ya herufi نّ?",
            "In 'إِنَّا أَعْطَيْنَاكَ', which Tajweed rule applies to نّ?",
            "إِنَّا",
            listOf("Idh-har", "Ghunnah (Kuvuma puani haraka 2)", "Qalqalah", "Iqlab"),
            listOf("Izhar", "Ghunnah (2-count nasal hum)", "Qalqalah", "Iqlab"),
            1,
            "Sahihi! Nun yenye Shaddah (نّ) na Mim yenye Shaddah (مّ) hupewa Ghunnah ya haraka 2.",
            "Correct! Doubled Nun (نّ) and Mim (مّ) always carry a 2-count Ghunnah."
        ),
        QuranTeacherQuestion(
            "q3",
            "Katika 'مِنْ بَعْدِ' (Min ba'di), sauti ya Nun hugeuzwa kuwa sauti ipi?",
            "In 'مِنْ بَعْدِ', what does the Nun sound convert into?",
            "مِنْ بَعْدِ",
            listOf("Sauti ya 'L' (Idgham)", "Sauti ya 'M' laini (Iqlab)", "Sauti ya 'S'", "Inabaki 'N' kali"),
            listOf("'L' sound", "Soft 'M' sound (Iqlab)", "'S' sound", "Hard 'N'"),
            1,
            "Sahihi! Nun Sakinah/Tanwin ikikutana na ب (Baa) hugeuka kuwa Mim (Iqlab).",
            "Correct! Before ب, Nun Sakinah turns into a soft Mim (Iqlab)."
        ),
        QuranTeacherQuestion(
            "q4",
            "Katika 'بِسْمِ اللَّهِ', Lam ya jina la Allah husomwaje?",
            "In 'بِسْمِ اللَّهِ', how is the Lam in Allah pronounced?",
            "بِسْمِ اللَّهِ",
            listOf("Kwa unene (Tafkhim)", "Kwa wepesi/nyembamba (Tarqiq)", "Kwa Qalqalah", "Bila Lam"),
            listOf("Heavy (Tafkhim)", "Light (Tarqiq)", "With Qalqalah", "Silent Lam"),
            1,
            "Sahihi! Kwa kuwa imetanguliwa na Kasra ('mi'), husomwa kwa wepesi: Bismi-llaahi.",
            "Correct! Preceded by a Kasra ('mi'), the Lam is pronounced lightly."
        ),
        QuranTeacherQuestion(
            "q5",
            "Herufi 'ض' (Daad) hutamkiwa wapi?",
            "Where is the letter 'ض' (Daad) articulated?",
            "ض",
            listOf("Midomo miwili", "Ubavu wa ulimi ukigusa magego ya juu", "Katikati ya koo", "Ncha ya ulimi na meno ya chini"),
            listOf("Both lips", "Side of tongue against upper molars", "Middle throat", "Lower teeth"),
            1,
            "Sahihi! Herufi ض hutoka kwa kubonyeza ubavu wa ulimi kwenye magego ya juu.",
            "Correct! Daad uses the lateral edge of the tongue on the upper molars."
        ),
        QuranTeacherQuestion(
            "q6",
            "Neno 'وَلَا الضَّالِّينَ' mwishoni mwa Al-Fatihah lina Madd gani ya haraka 6?",
            "Which 6-count elongation appears in 'وَلَا الضَّالِّينَ'?",
            "وَلَا الضَّالِّينَ",
            listOf("Madd Tabi'i (haraka 2)", "Madd Lazim Kalimi Muthaqqal (haraka 6)", "Iqlab", "Izhar"),
            listOf("Madd Tabi'i (2 counts)", "Madd Lazim (6 counts)", "Iqlab", "Izhar"),
            1,
            "Sahihi! Alif ikifuatiwa na herufi yenye Shaddah (لّ) huvutwa haraka 6 kamili.",
            "Correct! When Madd is followed by a Shaddah, stretch for 6 counts (Madd Lazim)."
        ),
        QuranTeacherQuestion(
            "q7",
            "Surah Al-Ikhlas ina Aya ngapi na ina uzito gani wa Qur'ani?",
            "How many Ayahs are in Surah Al-Ikhlas and what is its virtue?",
            "قُلْ هُوَ اللَّهُ أَحَدٌ",
            listOf("Aya 3 — sawa na nusu ya Qur'ani", "Aya 4 — sawa na theluthi moja (1/3) ya Qur'ani", "Aya 5 — sawa na robo ya Qur'ani", "Aya 6"),
            listOf("3 Ayahs — half of Quran", "4 Ayahs — equal to 1/3 of the Quran", "5 Ayahs — 1/4 of Quran", "6 Ayahs"),
            1,
            "Sahihi! Surah Al-Ikhlas ina Aya 4 na thibitisho la Mtume ﷺ ni sawa na theluthi moja (1/3) ya Qur'ani katika thawabu.",
            "Correct! 4 Ayahs, equal in reward to one-third of the Quran."
        ),
        QuranTeacherQuestion(
            "q8",
            "Makhraj ya herufi 6 za Idh-har (ء هـ ع ح غ خ) iko wapi?",
            "Where do the 6 Izhar letters (ء هـ ع ح غ خ) originate?",
            "ء • هـ • ع • ح • غ • خ",
            listOf("Midomoni", "Kooni (Al-Halq)", "Puani", "Kwenye meno ya mbele"),
            listOf("Lips", "The Throat (Al-Halq)", "Nasal passage", "Front teeth"),
            1,
            "Sahihi! Zote sita zinatoka kooni (chini, kati, na juu ya koo).",
            "Correct! All six letters originate from the lower, middle, and upper throat."
        )
    )
}
