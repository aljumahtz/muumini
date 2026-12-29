package com.example.data.content

import com.example.data.model.AyahItem
import com.example.data.model.SurahInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object QuranContent {

    val allSurahs: List<SurahInfo> = listOf(
        SurahInfo(1, "الفَاتِحَة", "Al-Fatihah", "The Opening", "Ufunguzi", 7, "Makki", 1, true),
        SurahInfo(2, "البَقَرَة", "Al-Baqarah", "The Cow", "Ng'ombe", 286, "Madani", 1, true),
        SurahInfo(3, "آل عِمْرَان", "Ali 'Imran", "Family of Imran", "Familia ya Imran", 200, "Madani", 3),
        SurahInfo(4, "النِّسَاء", "An-Nisa", "The Women", "Wanawake", 176, "Madani", 4),
        SurahInfo(5, "المَائِدَة", "Al-Ma'idah", "The Table Spread", "Meza", 120, "Madani", 6),
        SurahInfo(6, "الأَنْعَام", "Al-An'am", "The Cattle", "Wanyama", 165, "Makki", 7),
        SurahInfo(7, "الأَعْرَاف", "Al-A'raf", "The Heights", "Sehemu za Juu", 206, "Makki", 8),
        SurahInfo(8, "الأَنْفَال", "Al-Anfal", "The Spoils of War", "Ngawira", 75, "Madani", 9),
        SurahInfo(9, "التَّوْبَة", "At-Tawbah", "The Repentance", "Toba", 129, "Madani", 10),
        SurahInfo(10, "يُونُس", "Yunus", "Jonah", "Yunus", 109, "Makki", 11),
        SurahInfo(11, "هُود", "Hud", "Hud", "Hud", 123, "Makki", 11),
        SurahInfo(12, "يُوسُف", "Yusuf", "Joseph", "Yusuf", 111, "Makki", 12),
        SurahInfo(13, "الرَّعْد", "Ar-Ra'd", "The Thunder", "Radi", 43, "Madani", 13),
        SurahInfo(14, "إِبْرَاهِيم", "Ibrahim", "Abraham", "Ibrahim", 52, "Makki", 13),
        SurahInfo(15, "الحِجْر", "Al-Hijr", "The Rocky Tract", "Al-Hijr", 99, "Makki", 14),
        SurahInfo(16, "النَّحْل", "An-Nahl", "The Bee", "Nyuki", 128, "Makki", 14),
        SurahInfo(17, "الإِسْرَاء", "Al-Isra", "The Night Journey", "Safari ya Usiku", 111, "Makki", 15),
        SurahInfo(18, "الكَهْف", "Al-Kahf", "The Cave", "Pango", 110, "Makki", 15),
        SurahInfo(19, "مَرْيَم", "Maryam", "Mary", "Maryam", 98, "Makki", 16),
        SurahInfo(20, "طه", "Ta-Ha", "Ta-Ha", "Ta-Ha", 135, "Makki", 16),
        SurahInfo(21, "الأَنْبِيَاء", "Al-Anbiya", "The Prophets", "Manabii", 112, "Makki", 17),
        SurahInfo(22, "الحَجّ", "Al-Hajj", "The Pilgrimage", "Hijja", 78, "Madani", 17),
        SurahInfo(23, "المُؤْمِنُون", "Al-Mu'minun", "The Believers", "Waumini", 118, "Makki", 18),
        SurahInfo(24, "النُّور", "An-Nur", "The Light", "Nuru", 64, "Madani", 18),
        SurahInfo(25, "الفُرْقَان", "Al-Furqan", "The Criterion", "Kipambanuzi", 77, "Makki", 18),
        SurahInfo(26, "الشُّعَرَاء", "Ash-Shu'ara", "The Poets", "Washairi", 227, "Makki", 19),
        SurahInfo(27, "النَّمْل", "An-Naml", "The Ant", "Sisimizi", 93, "Makki", 19),
        SurahInfo(28, "القَصَص", "Al-Qasas", "The Stories", "Visa", 88, "Makki", 20),
        SurahInfo(29, "العَنْكَبُوت", "Al-'Ankabut", "The Spider", "Buibui", 69, "Makki", 20),
        SurahInfo(30, "الرُّوم", "Ar-Rum", "The Romans", "Warumi", 60, "Makki", 21),
        SurahInfo(31, "لُقْمَان", "Luqman", "Luqman", "Luqman", 34, "Makki", 21),
        SurahInfo(32, "السَّجْدَة", "As-Sajdah", "The Prostration", "Sujuda", 30, "Makki", 21),
        SurahInfo(33, "الأَحْزَاب", "Al-Ahzab", "The Combined Forces", "Makundi", 73, "Madani", 21),
        SurahInfo(34, "سَبَأ", "Saba", "Sheba", "Saba", 54, "Makki", 22),
        SurahInfo(35, "فَاطِر", "Fatir", "Originator", "Muumba", 45, "Makki", 22),
        SurahInfo(36, "يس", "Ya-Sin", "Ya Sin", "Ya-Sin", 83, "Makki", 22),
        SurahInfo(37, "الصَّافَّات", "As-Saffat", "Those in Ranks", "Waliojipanga", 182, "Makki", 23),
        SurahInfo(38, "ص", "Sad", "Sad", "Sad", 88, "Makki", 23),
        SurahInfo(39, "الزُّمَر", "Az-Zumar", "The Troops", "Makundi", 75, "Makki", 23),
        SurahInfo(40, "غَافِر", "Ghafir", "The Forgiver", "Msamehevu", 85, "Makki", 24),
        SurahInfo(41, "فُصِّلَت", "Fussilat", "Explained in Detail", "Zilizopambanuliwa", 54, "Makki", 24),
        SurahInfo(42, "الشُّورَى", "Ash-Shuraa", "The Consultation", "Ushauriano", 53, "Makki", 25),
        SurahInfo(43, "الزُّخْرُف", "Az-Zukhruf", "Ornaments of Gold", "Mapambo", 89, "Makki", 25),
        SurahInfo(44, "الدُّخَان", "Ad-Dukhan", "The Smoke", "Moshi", 59, "Makki", 25),
        SurahInfo(45, "الجَاثِيَة", "Al-Jathiyah", "The Crouching", "Walioinama", 37, "Makki", 25),
        SurahInfo(46, "الأَحْقَاف", "Al-Ahqaf", "Wind-Curved Sandhills", "Vichuguu vya Mchanga", 35, "Makki", 26),
        SurahInfo(47, "مُحَمَّد", "Muhammad", "Muhammad", "Muhammad ﷺ", 38, "Madani", 26),
        SurahInfo(48, "الفَتْح", "Al-Fath", "The Victory", "Ushindi", 29, "Madani", 26),
        SurahInfo(49, "الحُجُرَات", "Al-Hujurat", "The Rooms", "Vyumba", 18, "Madani", 26),
        SurahInfo(50, "ق", "Qaf", "Qaf", "Qaf", 45, "Makki", 26),
        SurahInfo(51, "الذَّارِيَات", "Adh-Dhariyat", "The Winnowing Winds", "Zinazotawanya", 60, "Makki", 26),
        SurahInfo(52, "الطُّور", "At-Tur", "The Mount", "Mlima", 49, "Makki", 27),
        SurahInfo(53, "النَّجْم", "An-Najm", "The Star", "Nyota", 62, "Makki", 27),
        SurahInfo(54, "القَمَر", "Al-Qamar", "The Moon", "Mwezi", 55, "Makki", 27),
        SurahInfo(55, "الرَّحْمٰن", "Ar-Rahman", "The Most Merciful", "Mwingi wa Rehema", 78, "Madani", 27),
        SurahInfo(56, "الوَاقِعَة", "Al-Waqi'ah", "The Inevitable", "Tukio Kubwa", 96, "Makki", 27),
        SurahInfo(57, "الحَدِيد", "Al-Hadid", "The Iron", "Chuma", 29, "Madani", 27),
        SurahInfo(58, "المُجَادِلَة", "Al-Mujadila", "The Pleading Woman", "Mwenye Kujadiliana", 22, "Madani", 28),
        SurahInfo(59, "الحَشْر", "Al-Hashr", "The Exile", "Mkusanyiko", 24, "Madani", 28),
        SurahInfo(60, "المُمْتَحَنَة", "Al-Mumtahanah", "She To Be Examined", "Mwenye Kujaribiwa", 13, "Madani", 28),
        SurahInfo(61, "الصَّفّ", "As-Saf", "The Ranks", "Safu", 14, "Madani", 28),
        SurahInfo(62, "الجُمُعَة", "Al-Jumu'ah", "Friday", "Ijumaa", 11, "Madani", 28),
        SurahInfo(63, "المُنَافِقُون", "Al-Munafiqun", "The Hypocrites", "Wanafiki", 11, "Madani", 28),
        SurahInfo(64, "التَّغَابُن", "At-Taghabun", "Mutual Disillusion", "Kupunja", 18, "Madani", 28),
        SurahInfo(65, "الطَّلَاق", "At-Talaq", "Divorce", "Talaka", 12, "Madani", 28),
        SurahInfo(66, "التَّحْرِيم", "At-Tahrim", "Prohibition", "Kuharamisha", 12, "Madani", 28),
        SurahInfo(67, "المُلْك", "Al-Mulk", "The Sovereignty", "Ufalme", 30, "Makki", 29),
        SurahInfo(68, "القَلَم", "Al-Qalam", "The Pen", "Kalamu", 52, "Makki", 29),
        SurahInfo(69, "الحَاقَّة", "Al-Haqqah", "The Reality", "Kiyama cha Kweli", 52, "Makki", 29),
        SurahInfo(70, "المَعَارِج", "Al-Ma'arij", "Ascending Stairways", "Ngazi za Kupandia", 44, "Makki", 29),
        SurahInfo(71, "نُوح", "Nuh", "Noah", "Nuhu", 28, "Makki", 29),
        SurahInfo(72, "الجِنّ", "Al-Jinn", "The Jinn", "Majini", 28, "Makki", 29),
        SurahInfo(73, "المُزَّمِّل", "Al-Muzzammil", "The Enshrouded One", "Aliyejifunika", 20, "Makki", 29),
        SurahInfo(74, "المُدَّثِّر", "Al-Muddaththir", "The Cloaked One", "Aliyejizonga", 56, "Makki", 29),
        SurahInfo(75, "القِيَامَة", "Al-Qiyamah", "The Resurrection", "Kiyama", 40, "Makki", 29),
        SurahInfo(76, "الإِنْسَان", "Al-Insan", "The Man", "Mwanadamu", 31, "Madani", 29),
        SurahInfo(77, "المُرْسَلَات", "Al-Mursalat", "The Emissaries", "Waliotumwa", 50, "Makki", 29),
        SurahInfo(78, "النَّبَأ", "An-Naba", "The Tidings", "Habari Kubwa", 40, "Makki", 30),
        SurahInfo(79, "النَّازِعَات", "An-Nazi'at", "Those Who Drag Forth", "Wanaochomoa", 46, "Makki", 30),
        SurahInfo(80, "عَبَسَ", "'Abasa", "He Frowned", "Alikunja Uso", 42, "Makki", 30),
        SurahInfo(81, "التَّكْوِير", "At-Takwir", "The Overthrowing", "Kukunja", 29, "Makki", 30),
        SurahInfo(82, "الانْفِطَار", "Al-Infitar", "The Cleaving", "Kupasuka", 19, "Makki", 30),
        SurahInfo(83, "المُطَفِّفِين", "Al-Mutaffifin", "The Defrauding", "Wapunjaji", 36, "Makki", 30),
        SurahInfo(84, "الانْشِقَاق", "Al-Inshiqaq", "The Sundering", "Kuchanika", 25, "Makki", 30),
        SurahInfo(85, "البُرُوج", "Al-Buruj", "Mansions of the Stars", "Sayari", 22, "Makki", 30),
        SurahInfo(86, "الطَّارِق", "At-Tariq", "The Morning Star", "Nyota ya Usiku", 17, "Makki", 30),
        SurahInfo(87, "الأَعْلَى", "Al-A'la", "The Most High", "Aliye Juu Zaidi", 19, "Makki", 30),
        SurahInfo(88, "الغَاشِيَة", "Al-Ghashiyah", "The Overwhelming", "Mwenye Kufunika", 26, "Makki", 30),
        SurahInfo(89, "الفَجْر", "Al-Fajr", "The Dawn", "Alfajiri", 30, "Makki", 30),
        SurahInfo(90, "البَلَد", "Al-Balad", "The City", "Mji", 20, "Makki", 30),
        SurahInfo(91, "الشَّمْس", "Ash-Shams", "The Sun", "Jua", 15, "Makki", 30),
        SurahInfo(92, "اللَّيْل", "Al-Layl", "The Night", "Usiku", 21, "Makki", 30),
        SurahInfo(93, "الضُّحَى", "Ad-Duha", "The Morning Hours", "Mchana", 11, "Makki", 30),
        SurahInfo(94, "الشَّرْح", "Ash-Sharh", "The Relief", "Kufarijika", 8, "Makki", 30, true),
        SurahInfo(95, "التِّين", "At-Tin", "The Fig", "Tini", 8, "Makki", 30),
        SurahInfo(96, "العَلَق", "Al-'Alaq", "The Clot", "Pandekande la Damu", 19, "Makki", 30),
        SurahInfo(97, "القَدْر", "Al-Qadr", "The Power", "Cheo", 5, "Makki", 30, true),
        SurahInfo(98, "البَيِّنَة", "Al-Bayyinah", "The Clear Proof", "Hoja Iliyo Wazi", 8, "Madani", 30),
        SurahInfo(99, "الزَّلْزَلَة", "Az-Zalzalah", "The Earthquake", "Tetemeko", 8, "Madani", 30),
        SurahInfo(100, "العَادِيَات", "Al-'Adiyat", "The Coursers", "Wanaokimbia", 11, "Makki", 30),
        SurahInfo(101, "القَارِعَة", "Al-Qari'ah", "The Calamity", "Mlipuko", 11, "Makki", 30),
        SurahInfo(102, "التَّكَاثُر", "At-Takathur", "Rivalry in Increase", "Kushindana Wingi", 8, "Makki", 30, true),
        SurahInfo(103, "العَصْر", "Al-'Asr", "The Declining Day", "Zama", 3, "Makki", 30, true),
        SurahInfo(104, "الهُمَزَة", "Al-Humazah", "The Traducer", "Msengenyaji", 9, "Makki", 30, true),
        SurahInfo(105, "الفِيل", "Al-Fil", "The Elephant", "Tembo", 5, "Makki", 30, true),
        SurahInfo(106, "قُرَيْش", "Quraysh", "Quraysh", "Maquraishi", 4, "Makki", 30, true),
        SurahInfo(107, "المَاعُون", "Al-Ma'un", "Small Kindnesses", "Msaada Mdogo", 7, "Makki", 30, true),
        SurahInfo(108, "الكَوْثَر", "Al-Kawthar", "The Abundance", "Wingi wa Kheri", 3, "Makki", 30, true),
        SurahInfo(109, "الكَافِرُون", "Al-Kafirun", "The Disbelievers", "Makafiri", 6, "Makki", 30, true),
        SurahInfo(110, "النَّصْر", "An-Nasr", "The Divine Support", "Nusura", 3, "Madani", 30, true),
        SurahInfo(111, "المَسَد", "Al-Masad", "The Palm Fiber", "Kamba ya Makumbi", 5, "Makki", 30, true),
        SurahInfo(112, "الإِخْلَاص", "Al-Ikhlas", "The Sincerity", "Utakaso wa Imani", 4, "Makki", 30, true),
        SurahInfo(113, "الفَلَق", "Al-Falaq", "The Daybreak", "Mapambazuko", 5, "Makki", 30, true),
        SurahInfo(114, "النَّاس", "An-Nas", "Mankind", "Watu", 6, "Makki", 30, true)
    )

    val offlineBundledAyahs: Map<Int, List<AyahItem>> = mapOf(
        1 to listOf(
            AyahItem(1, 1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "In the name of Allah, the Entirely Merciful, the Especially Merciful.", "Kwa jina la Mwenyezi Mungu, Mwingi wa rehema, Mwenye kurehemu."),
            AyahItem(1, 2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "[All] praise is [due] to Allah, Lord of the worlds.", "Sifa njema zote ni za Mwenyezi Mungu, Mola Mlezi wa walimwengu wote."),
            AyahItem(1, 3, "الرَّحْمَٰنِ الرَّحِيمِ", "The Entirely Merciful, the Especially Merciful.", "Mwingi wa rehema, Mwenye kurehemu."),
            AyahItem(1, 4, "مَالِكِ يَوْمِ الدِّينِ", "Sovereign of the Day of Recompense.", "Mwenye kumiliki Siku ya Malipo."),
            AyahItem(1, 5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "It is You we worship and You we ask for help.", "Wewe tu tunakuabudu, na Wewe tu tunakuomba msaada."),
            AyahItem(1, 6, "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "Guide us to the straight path.", "Tuongoze njia iliyonyooka."),
            AyahItem(1, 7, "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ", "The path of those upon whom You have bestowed favor, not of those who have evoked [Your] anger or of those who are astray.", "Njia ya uliowaneemesha, siyo ya waliokasirikiwa, wala waliopotea.")
        ),
        2 to listOf(
            AyahItem(2, 255, "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ", "Allah — there is no deity except Him, the Ever-Living, the Sustainer of [all] existence. Neither drowsiness overtakes Him nor sleep. To Him belongs whatever is in the heavens and whatever is on the earth. Who is it that can intercede with Him except by His permission? He knows what is [presently] before them and what will be after them, and they encompass not a thing of His knowledge except for what He wills. His Kursi extends over the heavens and the earth, and their preservation tires Him not. And He is the Most High, the Most Great.", "Mwenyezi Mungu — hapana mungu ila Yeye Aliye hai, Msimamia mambo yote milele. Hashikwi na usingizi wala kulala. Ni vyake vyote viliomo mbinguni na viliomo ardhini. Ni nani huyo awezaye kuombea mbele yake bila ya idhini yake? Anayajua yaliyo mbele yao na yaliyo nyuma yao; wala wao hawajui chochote katika ilimu yake ila kwa alitakalo. Enzi yake imetanda mbinguni na ardhini; wala haemewi na kuvilinda hivyo. Na Yeye ndiye aliye juu, na ndiye Mkuu."),
            AyahItem(2, 286, "لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا ۚ لَهَا مَا كَسَبَتْ وَعَلَيْهَا مَا اكْتَسَبَتْ ۗ رَبَّنَا لَا تُؤَاخِذْنَا إِن نَّسِينَا أَوْ أَخْطَأْنَا", "Allah does not charge a soul except [with that within] its capacity. It will have [the consequence of] what [good] it has gained, and it will bear [the consequence of] what [evil] it has earned. Our Lord, do not impose blame upon us if we have forgotten or erred.", "Mwenyezi Mungu haikalifishi nafsi yoyote ila kwa kadiri ya iwezavyo. Faida ya iliyoyachuma ni yake, na hasara ya iliyoyachuma ni juu yake pia. Mola wetu Mlezi! Usituchukulie tukisahau au tukikosea.")
        ),
        94 to listOf(
            AyahItem(94, 1, "أَلَمْ نَشْرَحْ لَكَ صَدْرَكَ", "Did We not expand for you, [O Muhammad], your breast?", "Hatukukukunjulia kifua chako?"),
            AyahItem(94, 2, "وَوَضَعْنَا عَنكَ وِزْرَكَ", "And We removed from you your burden", "Na tukakuondolea mzigo wako,"),
            AyahItem(94, 3, "الَّذِي أَنقَضَ ظَهْرَكَ", "Which had weighed upon your back", "Uliovunja mgongo wako?"),
            AyahItem(94, 4, "وَرَفَعْنَا لَكَ ذِكْرَكَ", "And raised high for you your repute.", "Na tukakunyanyulia utajo wako?"),
            AyahItem(94, 5, "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا", "For indeed, with hardship [will be] ease.", "Basi kwa hakika pamoja na uzito upo wepesi,"),
            AyahItem(94, 6, "إِنَّ مَعَ الْعُسْرِ يُسْرًا", "Indeed, with hardship [will be] ease.", "Hakika pamoja na uzito upo wepesi."),
            AyahItem(94, 7, "فَإِذَا فَرَغْتَ فَانصَبْ", "So when you have finished [your duties], then stand up [for worship].", "Basi ukipata faragha, fanya juhudi."),
            AyahItem(94, 8, "وَإِلَىٰ رَبِّكَ فَارْغَب", "And to your Lord direct [your] longing.", "Na kwa Mola wako Mlezi ndio uelekee.")
        ),
        97 to listOf(
            AyahItem(97, 1, "إِنَّا أَنزَلْنَاهُ فِي لَيْلَةِ الْقَدْرِ", "Indeed, We sent the Quran down during the Night of Decree.", "Hakika Sisi tumeiteremsha Qur'ani katika Laylatul Qadri."),
            AyahItem(97, 2, "وَمَا أَدْرَاكَ مَا لَيْلَةُ الْقَدْرِ", "And what can make you know what is the Night of Decree?", "Na nini kitakacho kujulisha nini Laylatul Qadri?"),
            AyahItem(97, 3, "لَيْلَةُ الْقَدْرِ خَيْرٌ مِّنْ أَلْفِ شَهْرٍ", "The Night of Decree is better than a thousand months.", "Laylatul Qadri ni bora kuliko miezi elfu."),
            AyahItem(97, 4, "تَنَزَّلُ الْمَلَائِكَةُ وَالرُّوحُ فِيهَا بِإِذْنِ رَبِّهِم مِّن كُلِّ أَمْرٍ", "The angels and the Spirit descend therein by permission of their Lord for every matter.", "Huteremka Malaika na Roho katika usiku huo kwa idhini ya Mola wao Mlezi kwa kila jambo."),
            AyahItem(97, 5, "سَلَامٌ هِيَ حَتَّىٰ مَطْلَعِ الْفَجْرِ", "Peace it is until the emergence of dawn.", "Amani usiku huo mpaka mapambazuko ya alfajiri.")
        ),
        102 to listOf(
            AyahItem(102, 1, "أَلْهَاكُمُ التَّكَاثُرُ", "Competition in [worldly] increase diverts you", "Kushindana kwa wingi wa mali kumekushughulisheni,"),
            AyahItem(102, 2, "حَتَّىٰ زُرْتُمُ الْمَقَابِرَ", "Until you visit the graveyards.", "Mpaka mkaingia makaburini."),
            AyahItem(102, 3, "كَلَّا سَوْفَ تَعْلَمُونَ", "No! You are going to know.", "Hasha! Karibuni mtajua!"),
            AyahItem(102, 4, "ثُمَّ كَلَّا سَوْفَ تَعْلَمُونَ", "Then no! You are going to know.", "Tena hasha! Karibuni mtajua!"),
            AyahItem(102, 5, "كَلَّا لَوْ تَعْلَمُونَ عِلْمَ الْيَقِينِ", "No! If you only knew with knowledge of certainty...", "Hasha! Lau mngelijua kwa ilimu ya yakini!"),
            AyahItem(102, 6, "لَتَرَوُنَّ الْجَحِيمَ", "You will surely see the Hellfire.", "Bila shaka mtauona Moto wa Jahannamu!"),
            AyahItem(102, 7, "ثُمَّ لَتَرَوُنَّهَا عَيْنَ الْيَقِينِ", "Then you will surely see it with the eye of certainty.", "Tena bila shaka mtauona kwa jicho la yakini!"),
            AyahItem(102, 8, "ثُمَّ لَتُسْأَلُنَّ يَوْمَئِذٍ عَنِ النَّعِيمِ", "Then you will surely be asked that Day about pleasure.", "Kisha Siku hiyo mtaulizwa juu ya neema zote!")
        ),
        103 to listOf(
            AyahItem(103, 1, "وَالْعَصْرِ", "By time,", "Naapa kwa Zama!"),
            AyahItem(103, 2, "إِنَّ الْإِنسَانَ لَفِي خُسْرٍ", "Indeed, mankind is in loss,", "Hakika binaadamu bila ya shaka yumo katika khasara,"),
            AyahItem(103, 3, "إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ", "Except for those who have believed and done righteous deeds and advised each other to truth and advised each other to patience.", "Ila wale walioamini, na wakatenda mema, na wakausiana kwa haki, na wakausiana kusubiri.")
        ),
        104 to listOf(
            AyahItem(104, 1, "وَيْلٌ لِّكُلِّ هُمَزَةٍ لُّمَزَةٍ", "Woe to every scorner and mocker", "Ole wake kila msengenyaji na mtukanaji!"),
            AyahItem(104, 2, "الَّذِي جَمَعَ مَالًا وَعَدَّدَهُ", "Who collects wealth and [continuously] counts it.", "Aliyekusanya mali na kuyahisabu."),
            AyahItem(104, 3, "يَحْسَبُ أَنَّ مَالَهُ أَخْلَدَهُ", "He thinks that his wealth will make him immortal.", "Anadhani ya kuwa mali yake yatambakisha milele!"),
            AyahItem(104, 4, "كَلَّا ۖ لَيُنبَذَنَّ فِي الْحُطَمَةِ", "No! He will surely be thrown into the Crusher.", "Hasha! Atatupwa katika Hutama!"),
            AyahItem(104, 5, "وَمَا أَدْرَاكَ مَا الْحُطَمَةُ", "And what can make you know what is the Crusher?", "Na ni nini kitakacho kujulisha ni nini Hutama?"),
            AyahItem(104, 6, "نَارُ اللَّهِ الْمُوقَدَةُ", "It is the fire of Allah, [eternally] fueled,", "Ni Moto wa Mwenyezi Mungu ulio washwa,"),
            AyahItem(104, 7, "الَّتِي تَطَّلِعُ عَلَى الْأَفْئِدَةِ", "Which mounts directed at the hearts.", "Ambao unapanda mpaka nyoyoni."),
            AyahItem(104, 8, "إِنَّهَا عَلَيْهِم مُّؤْصَدَةٌ", "Indeed, Hellfire will be closed down upon them", "Hakika huo utafungwa juu yao,"),
            AyahItem(104, 9, "فِي عَمَدٍ مُّمَدَّدَةٍ", "In extended columns.", "Katika nguzo zilizo nyoshwa.")
        ),
        105 to listOf(
            AyahItem(105, 1, "أَلَمْ تَرَ كَيْفَ فَعَلَ رَبُّكَ بِأَصْحَابِ الْفِيلِ", "Have you not considered, [O Muhammad], how your Lord dealt with the companions of the elephant?", "Kwani hukuona jinsi Mola wako Mlezi alivyowafanya wale wenye tembo?"),
            AyahItem(105, 2, "أَلَمْ يَجْعَلْ كَيْدَهُمْ فِي تَضْلِيلٍ", "Did He not make their plan into misguidance?", "Kwani hakujaalia vitimbi vyao kuharibika?"),
            AyahItem(105, 3, "وَأَرْسَلَ عَلَيْهِمْ طَيْرًا أَبَابِيلَ", "And He sent against them birds in flocks,", "Na akawapelekea ndege makundi kwa makundi,"),
            AyahItem(105, 4, "تَرْمِيهِم بِحِجَارَةٍ مِّن سِجِّيلٍ", "Striking them with stones of hard clay,", "Wakiwatupia mawe ya udongo wa motoni,"),
            AyahItem(105, 5, "فَجَعَلَهُمْ كَعَصْفٍ مَّأْكُولٍ", "And He made them like eaten straw.", "Akawafanya kama majani yaliyoliwa.")
        ),
        106 to listOf(
            AyahItem(106, 1, "لِإِيلَافِ قُرَيْشٍ", "For the accustomed security of the Quraysh —", "Kwa ajili ya kuzowea Maquraishi,"),
            AyahItem(106, 2, "إِيلَافِهِمْ رِحْلَةَ الشِّتَاءِ وَالصَّيْفِ", "Their accustomed security [in] the caravan of winter and summer —", "Kuzowea kwao safari za wakati wa baridi na wakati wa kaskazi."),
            AyahItem(106, 3, "فَلْيَعْبُدُوا رَبَّ هَٰذَا الْبَيْتِ", "Let them worship the Lord of this House,", "Basi na wamuabudu Mola Mlezi wa Nyumba hii,"),
            AyahItem(106, 4, "الَّذِي أَطْعَمَهُم مِّن جُوعٍ وَآمَنَهُم مِّنْ خَوْفٍ", "Who has fed them, [saving them] from hunger and made them safe, [saving them] from fear.", "Ambaye anawalisha wasiwe na njaa, na anawapa amani wasiwe na khofu.")
        ),
        107 to listOf(
            AyahItem(107, 1, "أَرَأَيْتَ الَّذِي يُكَذِّبُ بِالدِّينِ", "Have you seen the one who denies the Recompense?", "Je! Umemwona anayekadhibisha Malipo ya Siku ya Mwisho?"),
            AyahItem(107, 2, "فَذَٰلِكَ الَّذِي يَدُعُّ الْيَتِيمَ", "For that is the one who drives away the orphan", "Huyo ndiye anayemsukuma yatima,"),
            AyahItem(107, 3, "وَلَا يَحُضُّ عَلَىٰ طَعَامِ الْمِسْكِينِ", "And does not encourage the feeding of the poor.", "Wala hahimizi kumlisha maskini."),
            AyahItem(107, 4, "فَوَيْلٌ لِّلْمُصَلِّينَ", "So woe to those who pray", "Basi ole wao wanaoswali,"),
            AyahItem(107, 5, "الَّذِينَ هُمْ عَن صَلَاتِهِمْ سَاهُونَ", "[But] who are heedless of their prayer —", "Ambao wanapuuza Swala zao,"),
            AyahItem(107, 6, "الَّذِينَ هُمْ يُرَاءُونَ", "Those who make show [of their deeds]", "Ambao wanajionyesha,"),
            AyahItem(107, 7, "وَيَمْنَعُونَ الْمَاعُونَ", "And withhold [simple] assistance.", "Na wanazuia misaada midogo midogo.")
        ),
        108 to listOf(
            AyahItem(108, 1, "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ", "Indeed, We have granted you, [O Muhammad], al-Kawthar.", "Hakika tumekupa kheri nyingi."),
            AyahItem(108, 2, "فَصَلِّ لِرَبِّكَ وَانْحَرْ", "So pray to your Lord and sacrifice [to Him alone].", "Basi swali na uchinje kwa ajili ya Mola wako Mlezi."),
            AyahItem(108, 3, "إِنَّ شَانِئَكَ هُوَ الْأَبْتَرُ", "Indeed, your enemy is the one cut off.", "Hakika anayekuchukia ndiye aliye katikiwa.")
        ),
        109 to listOf(
            AyahItem(109, 1, "قُلْ يَا أَيُّهَا الْكَافِرُونَ", "Say, \"O disbelievers,", "Sema: Enyi makafiri!"),
            AyahItem(109, 2, "لَا أَعْبُدُ مَا تَعْبُدُونَ", "I do not worship what you worship.", "Siabudu mnacho kiabudu;"),
            AyahItem(109, 3, "وَلَا أَنتُمْ عَابِدُونَ مَا أَعْبُدُ", "Nor are you worshippers of what I worship.", "Wala nyinyi hamuabudu ninaye muabudu."),
            AyahItem(109, 4, "وَلَا أَنَا عَابِدٌ مَّا عَبَدتُّمْ", "Nor will I be a worshipper of what you worship.", "Wala sitaabudu mnacho abudu."),
            AyahItem(109, 5, "وَلَا أَنتُمْ عَابِدُونَ مَا أَعْبُدُ", "Nor will you be worshippers of what I worship.", "Wala nyinyi hamuabudu ninaye muabudu."),
            AyahItem(109, 6, "لَكُمْ دِينُكُمْ وَلِيَ دِينِ", "For you is your religion, and for me is my religion.\"", "Nyinyi mna dini yenu, nami nina dini yangu.")
        ),
        110 to listOf(
            AyahItem(110, 1, "إِذَا جَاءَ نَصْرُ اللَّهِ وَالْفَتْحُ", "When the victory of Allah has come and the conquest,", "Itakapokuja nusura ya Mwenyezi Mungu na ushindi,"),
            AyahItem(110, 2, "وَرَأَيْتَ النَّاسَ يَدْخُلُونَ فِي دِينِ اللَّهِ أَفْوَاجًا", "And you see the people entering into the religion of Allah in multitudes,", "Na ukawaona watu wanaingia katika dini ya Mwenyezi Mungu kwa makundi,"),
            AyahItem(110, 3, "فَسَبِّحْ بِحَمْدِ رَبِّكَ وَاسْتَغْفِرْهُ ۚ إِنَّهُ كَانَ تَوَّابًا", "Then exalt [Him] with praise of your Lord and ask forgiveness of Him. Indeed, He is ever Accepting of repentance.", "Zitakase sifa za Mola wako Mlezi, na umwombe msamaha; hakika Yeye ni Mwenye kupokea toba.")
        ),
        111 to listOf(
            AyahItem(111, 1, "تَبَّتْ يَدَا أَبِي لَهَبٍ وَتَبَّ", "May the hands of Abu Lahab be ruined, and ruined is he.", "Imeangamia mikono ya Abu Lahab, na yeye mwenyewe ameangamia!"),
            AyahItem(111, 2, "مَا أَغْنَىٰ عَنْهُ مَالُهُ وَمَا كَسَبَ", "His wealth will not avail him or that which he gained.", "Hayakumfaa mali yake wala aliyoyachuma."),
            AyahItem(111, 3, "سَيَصْلَىٰ نَارًا ذَاتَ لَهَبٍ", "He will [enter to] burn in a Fire of [blazing] flame", "Ataingia Moto wenye mwako,"),
            AyahItem(111, 4, "وَامْرَأَتُهُ حَمَّالَةَ الْحَطَبِ", "And his wife [as well] — the carrier of firewood.", "Na mkewe, mchukuzi wa kuni,"),
            AyahItem(111, 5, "فِي جِيدِهَا حَبْلٌ مِّن مَّسَدٍ", "Around her neck is a rope of [twisted] fiber.", "Shingoni mwake ina kamba iliyosokotwa.")
        ),
        112 to listOf(
            AyahItem(112, 1, "قُلْ هُوَ اللَّهُ أَحَدٌ", "Say, \"He is Allah, [who is] One,", "Sema: Yeye Mwenyezi Mungu ni wa pekee."),
            AyahItem(112, 2, "اللَّهُ الصَّمَدُ", "Allah, the Eternal Refuge.", "Mwenyezi Mungu Mkusudiwa."),
            AyahItem(112, 3, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "He neither begets nor is born,", "Hakuzaa wala hakuzaliwa."),
            AyahItem(112, 4, "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", "Nor is there to Him any equivalent.\"", "Wala hana anayefanana naye hata mmoja.")
        ),
        113 to listOf(
            AyahItem(113, 1, "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "Say, \"I seek refuge in the Lord of daybreak", "Sema: Najikinga kwa Mola Mlezi wa mapambazuko,"),
            AyahItem(113, 2, "مِن شَرِّ مَا خَلَقَ", "From the evil of that which He created", "Na shari ya alivyoviumba,"),
            AyahItem(113, 3, "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", "And from the evil of darkness when it settles", "Na shari ya giza la usiku liingiapo,"),
            AyahItem(113, 4, "وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ", "And from the evil of the blowers in knots", "Na shari ya wanao puliza mafundoni,"),
            AyahItem(113, 5, "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", "And from the evil of an envier when he envies.\"", "Na shari ya hasidi anapohusudu.")
        ),
        114 to listOf(
            AyahItem(114, 1, "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "Say, \"I seek refuge in the Lord of mankind,", "Sema: Najikinga kwa Mola Mlezi wa watu,"),
            AyahItem(114, 2, "مَلِكِ النَّاسِ", "The Sovereign of mankind,", "Mfalme wa watu,"),
            AyahItem(114, 3, "إِلَٰهِ النَّاسِ", "The God of mankind,", "Mungu wa watu,"),
            AyahItem(114, 4, "مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ", "From the evil of the retreating whisperer —", "Na shari ya wasiwasi wa Shetani, Khannas,"),
            AyahItem(114, 5, "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ", "Who whispers [evil] into the breasts of mankind —", "Anayetia wasiwasi katika vifua vya watu,"),
            AyahItem(114, 6, "مِنَ الْجِنَّةِ وَالنَّاسِ", "From among the jinn and mankind.\"", "Kutokana na majini na watu.")
        )
    )

    val dailyAyahPool: List<Pair<SurahInfo, AyahItem>> = listOf(
        allSurahs[93] to offlineBundledAyahs[94]!![4],
        allSurahs[93] to offlineBundledAyahs[94]!![5],
        allSurahs[0] to offlineBundledAyahs[1]!![0],
        allSurahs[1] to offlineBundledAyahs[2]!![0],
        allSurahs[102] to offlineBundledAyahs[103]!![2],
        allSurahs[96] to offlineBundledAyahs[97]!![2],
        allSurahs[111] to offlineBundledAyahs[112]!![0]
    )

    /**
     * Fetches the complete verified Surah from Al Quran Cloud API (Uthmani Arabic + Sahih Intl + Barwani Kiswahili)
     * so users can read and cache ALL 114 Surahs offline.
     */
    suspend fun fetchFullSurahOnline(surahNumber: Int): List<AyahItem> = withContext(Dispatchers.IO) {
        val url = URL("https://api.alquran.cloud/v1/surah/$surahNumber/editions/quran-uthmani,en.sahih,sw.barwani")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 20_000
            requestMethod = "GET"
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("Quran server returned HTTP $code")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val dataArr = JSONObject(body).getJSONArray("data")
            val arAyahs = dataArr.getJSONObject(0).getJSONArray("ayahs")
            val enAyahs = dataArr.getJSONObject(1).getJSONArray("ayahs")
            val swAyahs = dataArr.getJSONObject(2).getJSONArray("ayahs")
            val result = mutableListOf<AyahItem>()
            for (i in 0 until arAyahs.length()) {
                val ar = arAyahs.getJSONObject(i)
                val en = enAyahs.optJSONObject(i)
                val sw = swAyahs.optJSONObject(i)
                result.add(
                    AyahItem(
                        surahNumber = surahNumber,
                        ayahNumber = ar.getInt("numberInSurah"),
                        arabic = ar.getString("text"),
                        english = en?.optString("text", "") ?: "",
                        swahili = sw?.optString("text", "") ?: ""
                    )
                )
            }
            result
        } finally {
            conn.disconnect()
        }
    }

    /**
     * Fetches one complete Quran edition (all 114 Surahs / 6,236 Ayahs) in a single HTTP request.
     */
    suspend fun fetchFullEditionQuran(edition: String): Map<Int, List<Pair<Int, String>>> = withContext(Dispatchers.IO) {
        val url = URL("https://api.alquran.cloud/v1/quran/$edition")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 25_000
            readTimeout = 45_000
            requestMethod = "GET"
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("Quran edition server returned HTTP $code")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val surahsArr = JSONObject(body).getJSONObject("data").getJSONArray("surahs")
            val result = LinkedHashMap<Int, List<Pair<Int, String>>>(114)
            for (s in 0 until surahsArr.length()) {
                val surahObj = surahsArr.getJSONObject(s)
                val surahNum = surahObj.getInt("number")
                val ayahsArr = surahObj.getJSONArray("ayahs")
                val list = ArrayList<Pair<Int, String>>(ayahsArr.length())
                for (i in 0 until ayahsArr.length()) {
                    val ay = ayahsArr.getJSONObject(i)
                    list.add(ay.getInt("numberInSurah") to ay.getString("text"))
                }
                result[surahNum] = list
            }
            result
        } finally {
            conn.disconnect()
        }
    }
}
