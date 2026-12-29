package com.example.data.content

import com.example.data.model.AllahName
import com.example.data.model.AppLanguage
import com.example.data.model.HadithItem

object HadithAndNamesContent {

    val collections = listOf(
        "All",
        "Sahih al-Bukhari",
        "Sahih Muslim",
        "Sunan Abu Dawud",
        "Jami' at-Tirmidhi",
        "Sunan an-Nasa'i",
        "Sunan Ibn Majah"
    )

    fun collectionLabel(col: String, lang: AppLanguage): String {
        if (lang != AppLanguage.KISWAHILI) return col
        return when (col) {
            "All" -> "Zote"
            else -> col
        }
    }

    val allHadiths: List<HadithItem> = listOf(
        HadithItem(
            "h1", "Sahih al-Bukhari", "Book 1: Revelation", "Hadith 1",
            "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى",
            "Actions are but by intentions, and every person will have only what they intended.",
            "Hakika matendo huzingatiwa kwa nia, na kila mtu atapata kile alichokinuia.",
            "Sahih (Agreed Upon)", "Intention"
        ),
        HadithItem(
            "h2", "Sahih al-Bukhari", "Book 2: Belief", "Hadith 13",
            "لاَ يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ",
            "None of you will have complete faith until he loves for his brother what he loves for himself.",
            "Haamini mmoja wenu kikamilifu mpaka ampendelee ndugu yake anachojipendelea nafsi yake.",
            "Sahih (Agreed Upon)", "Brotherhood"
        ),
        HadithItem(
            "h3", "Sahih Muslim", "Book 45: Virtue & Good Manners", "Hadith 2564",
            "إِنَّ اللَّهَ لَا يَنْظُرُ إِلَى صُوَرِكُمْ وَأَمْوَالِكُمْ وَلَٰكِنْ يَنْظُرُ إِلَى قُلُوبِكُمْ وَأَعْمَالِكُمْ",
            "Verily, Allah does not look at your appearance or wealth, but rather He looks at your hearts and deeds.",
            "Hakika Mwenyezi Mungu haangalii sura zenu wala mali zenu, bali anaangalia nyoyo zenu na matendo yenu.",
            "Sahih", "Sincerity"
        ),
        HadithItem(
            "h4", "Sahih Muslim", "Book 2: Purification", "Hadith 223",
            "الطُّهُورُ شَطْرُ الإِيمَانِ، وَالْحَمْدُ لِلَّهِ تَمْلَأُ الْمِيزَانَ",
            "Cleanliness is half of faith, and saying Alhamdulillah fills the scale.",
            "Usafi ni nusu ya imani, na kusema Alhamdulillah hujaza mizani.",
            "Sahih", "Gratitude"
        ),
        HadithItem(
            "h5", "Jami' at-Tirmidhi", "Book 27: Righteousness", "Hadith 1956",
            "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ",
            "Your smiling in the face of your brother is an act of charity for you.",
            "Kutabasamu kwako usoni mwa ndugu yako ni sadaqa kwako.",
            "Hasan Sahih", "Kindness"
        ),
        HadithItem(
            "h6", "Sahih al-Bukhari", "Book 78: Good Manners", "Hadith 6018",
            "مَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الآخِرِ فَلْيَقُلْ خَيْرًا أَوْ لِيَصْمُتْ",
            "Whoever believes in Allah and the Last Day should speak good or remain silent.",
            "Mwenye kumuamini Mwenyezi Mungu na Siku ya Mwisho basi na aseme kheri au anyamaze.",
            "Sahih (Agreed Upon)", "Good Character"
        ),
        HadithItem(
            "h7", "Sunan Abu Dawud", "Book 43: General Behavior", "Hadith 4941",
            "الرَّاحِمُونَ يَرْحَمُهُمُ الرَّحْمَٰنُ، ارْحَمُوا مَنْ فِي الأَرْضِ يَرْحَمْكُمْ مَنْ فِي السَّمَاءِ",
            "The merciful are shown mercy by the Most Merciful. Be merciful to those on the earth and the One in the heavens will have mercy upon you.",
            "Wenye huruma hurehemiwa na Mwingi wa rehema. Wahurumieni waliomo ardhini ili aliye mbinguni akurehemuni.",
            "Sahih", "Mercy"
        ),
        HadithItem(
            "h8", "Sunan Ibn Majah", "Book 37: Asceticism", "Hadith 4100",
            "خَيْرُ النَّاسِ أَنْفَعُهُمْ لِلنَّاسِ",
            "The best of people are those who are most beneficial to others.",
            "Mbora wa watu ni yule mwenye manufaa zaidi kwa watu wengine.",
            "Hasan (Al-Albani / Al-Mu'jam al-Awsat)", "Service"
        ),
        HadithItem(
            "h9", "Sahih al-Bukhari", "Book 11: Friday", "Hadith 883",
            "خَيْرُ يَوْمٍ طَلَعَتْ عَلَيْهِ الشَّمْسُ يَوْمُ الْجُمُعَةِ",
            "The best day on which the sun has risen is Friday.",
            "Siku bora ambayo jua limechomoza juu yake ni siku ya Ijumaa.",
            "Sahih (Muslim 854)", "Friday"
        ),
        HadithItem(
            "h10", "Sunan an-Nasa'i", "Book 22: Fasting", "Hadith 2221",
            "مَنْ صَامَ رَمَضَانَ إِيمَانًا وَاحْتِسَابًا غُفِرَ لَهُ مَا تَقَدَّمَ مِنْ ذَنْبِهِ",
            "Whoever fasts Ramadan out of faith and seeking reward, his previous sins will be forgiven.",
            "Mwenye kufunga Ramadhani kwa imani na kutaraji malipo, atasamehewa dhambi zake zilizotangulia.",
            "Sahih (Agreed Upon)", "Ramadan"
        )
    )

    val all99Names: List<AllahName> = listOf(
        AllahName(1, "الرَّحْمَٰنُ", "Ar-Rahman", "The Most Gracious", "Mwingi wa Rehema", "Infinite mercy encompassing all creation."),
        AllahName(2, "الرَّحِيمُ", "Ar-Rahim", "The Most Merciful", "Mwenye Kurehemu", "Special enduring mercy for the believers."),
        AllahName(3, "الْمَلِكُ", "Al-Malik", "The Sovereign", "Mfalme wa Kweli", "Absolute Ruler and Owner of all worlds."),
        AllahName(4, "الْقُدُّوسُ", "Al-Quddus", "The Most Holy", "Mtakatifu Zaidi", "Free from every imperfection and flaw."),
        AllahName(5, "السَّلَامُ", "As-Salam", "The Source of Peace", "Amani na Salama", "Giver of peace, safety, and serenity."),
        AllahName(6, "الْمُؤْمِنُ", "Al-Mu'min", "The Granter of Security", "Mwenye Kutoa Amani", "One who grants faith and refuge from fear."),
        AllahName(7, "الْمُهَيْمِنُ", "Al-Muhaymin", "The Guardian", "Mlinzi Mkuu", "Ever-watchful Protector overseeing all creation."),
        AllahName(8, "الْعَزِيزُ", "Al-Aziz", "The Almighty", "Mwenye Nguvu", "Unconquerable, honored, and supreme in might."),
        AllahName(9, "الْجَبَّارُ", "Al-Jabbar", "The Compeller", "Mwenye Kutengeneza na Kushinda", "Restorer of the broken and Sovereign of will."),
        AllahName(10, "الْمُتَكَبِّرُ", "Al-Mutakabbir", "The Supreme", "Mkuu Mwenye Utukufu", "Supremely great beyond all comparison."),
        AllahName(11, "الْخَالِقُ", "Al-Khaliq", "The Creator", "Muumba", "Brings everything into existence from nothing."),
        AllahName(12, "الْبَارِئُ", "Al-Bari'", "The Evolver", "Mwanzilishi", "Fashions creation in harmony and proportion."),
        AllahName(13, "الْمُصَوِّرُ", "Al-Musawwir", "The Fashioner", "Mwenye Kutia Sura", "Gives distinct beauty and form to every being."),
        AllahName(14, "الْغَفَّارُ", "Al-Ghaffar", "The Great Forgiver", "Msamehevu Mno", "Repeatedly forgives those who turn back."),
        AllahName(15, "الْقَهَّارُ", "Al-Qahhar", "The Subduer", "Mshindi Mkuu", "Holds complete mastery over all existence."),
        AllahName(16, "الْوَهَّابُ", "Al-Wahhab", "The Bestower", "Mpaji Mkuu", "Grants abundant gifts freely without return."),
        AllahName(17, "الرَّزَّاقُ", "Ar-Razzaq", "The Provider", "Mruzukuji", "Sustains every living creature with provision."),
        AllahName(18, "الْفَتَّاحُ", "Al-Fattah", "The Opener", "Mfunguaji", "Opens doors of mercy, relief, and victory."),
        AllahName(19, "الْعَلِيمُ", "Al-Alim", "The All-Knowing", "Mjuzi wa Yote", "Knows every secret, thought, and unseen truth."),
        AllahName(20, "الْقَابِضُ", "Al-Qabid", "The Withholder", "Mwenye Kuzuia", "Restricts with wisdom and perfect measure."),
        AllahName(21, "الْبَاسِطُ", "Al-Basit", "The Extender", "Mwenye Kupanua", "Expands provision, ease, and mercy."),
        AllahName(22, "الْخَافِضُ", "Al-Khafid", "The Abaser", "Mwenye Kushusha", "Humbles arrogance and brings justice."),
        AllahName(23, "الرَّافِعُ", "Ar-Rafi'", "The Exalter", "Mwenye Kunyanyua", "Elevates the humble and faithful."),
        AllahName(24, "الْمُعِزُّ", "Al-Mu'izz", "The Honorer", "Mwenye Kutukuza", "Grants true dignity and honor."),
        AllahName(25, "الْمُذِلُّ", "Al-Mudhill", "The Dishonorer", "Mwenye Kudhalilisha", "Humbles the proud and unjust."),
        AllahName(26, "السَّمِيعُ", "As-Sami'", "The All-Hearing", "Msikivu wa Yote", "Hears every whisper and sincere prayer."),
        AllahName(27, "الْبَصِيرُ", "Al-Basir", "The All-Seeing", "Mwenye Kuona Yote", "Sees all things, apparent and hidden."),
        AllahName(28, "الْحَكَمُ", "Al-Hakam", "The Impartial Judge", "Hakimu wa Kweli", "Decides with absolute truth and justice."),
        AllahName(29, "الْعَدْلُ", "Al-Adl", "The Utterly Just", "Mwenye Uadilifu", "Never wrongs anyone even an atom's weight."),
        AllahName(30, "اللَّطِيفُ", "Al-Latif", "The Subtle One", "Mpole Mjuzi", "Kind in ways too gentle for eyes to notice."),
        AllahName(31, "الْخَبِيرُ", "Al-Khabir", "The All-Aware", "Mwenye Habari Zote", "Deeply aware of inner realities."),
        AllahName(32, "الْحَلِيمُ", "Al-Halim", "The Forbearing", "Mpole Mvumilivu", "Does not hasten punishment upon sinners."),
        AllahName(33, "الْعَظِيمُ", "Al-Azim", "The Magnificent", "Mtukufu Mkuu", "Vast in majesty beyond comprehension."),
        AllahName(34, "الْغَفُورُ", "Al-Ghafur", "The All-Forgiving", "Mwingi wa Msamaha", "Veils faults and erases sins completely."),
        AllahName(35, "الشَّكُورُ", "Ash-Shakur", "The Appreciative", "Mwenye Shukrani", "Rewards even small good deeds abundantly."),
        AllahName(36, "الْعَلِيُّ", "Al-Aliyy", "The Most High", "Aliye Juu Zaidi", "Supreme above all in status and essence."),
        AllahName(37, "الْكَبِيرُ", "Al-Kabir", "The Most Great", "Mkubwa Zaidi", "Incomparably greater than all creation."),
        AllahName(38, "الْحَفِيظُ", "Al-Hafiz", "The Preserver", "Mhifadhi Mkuu", "Safeguards the heavens, earth, and souls."),
        AllahName(39, "الْمُقِيتُ", "Al-Muqit", "The Sustainer", "Mwenye Kuruzuku", "Provides exact nourishment for body and soul."),
        AllahName(40, "الْحَسِيبُ", "Al-Hasib", "The Reckoner", "Mwenye Kuhesabu", "Sufficient protector and ultimate accountant."),
        AllahName(41, "الْجَلِيلُ", "Al-Jalil", "The Majestic", "Mwenye Utukufu", "Worthy of awe, reverence, and honor."),
        AllahName(42, "الْكَرِيمُ", "Al-Karim", "The Generous", "Mkarimu", "Limitlessly generous before even being asked."),
        AllahName(43, "الرَّقِيبُ", "Ar-Raqib", "The Watchful", "Mwangalizi", "Ever-present observer of all actions."),
        AllahName(44, "الْمُجِيبُ", "Al-Mujib", "The Responsive", "Mwenye Kujibu Dua", "Answers sincere supplications with wisdom."),
        AllahName(45, "الْوَاسِعُ", "Al-Wasi'", "The All-Encompassing", "Mwenye Wigo Mpana", "Boundless in mercy, knowledge, and bounty."),
        AllahName(46, "الْحَكِيمُ", "Al-Hakim", "The All-Wise", "Mwenye Hekima", "Places every decree with perfect purpose."),
        AllahName(47, "الْوَدُودُ", "Al-Wadud", "The Most Loving", "Mwingi wa Mapenzi", "Pure, affectionate love toward the righteous."),
        AllahName(48, "الْمَجِيدُ", "Al-Majid", "The Glorious", "Mtukufu Mwenye Heshima", "Overflowing with nobility and splendor."),
        AllahName(49, "الْبَاعِثُ", "Al-Ba'ith", "The Resurrector", "Mwenye Kufufua", "Revives hearts and raises all on the Last Day."),
        AllahName(50, "الشَّهِيدُ", "Ash-Shahid", "The Witness", "Shahidi Mkuu", "Present witness to every word and deed."),
        AllahName(51, "الْحَقُّ", "Al-Haqq", "The Truth", "Haki ya Kweli", "Absolute, unchanging reality and truth."),
        AllahName(52, "الْوَكِيلُ", "Al-Wakil", "The Trustee", "Mtegemewa", "Most reliable guardian to entrust all affairs."),
        AllahName(53, "الْقَوِيُّ", "Al-Qawiyy", "The All-Strong", "Mwenye Nguvu Zote", "Possesses inexhaustible strength and power."),
        AllahName(54, "الْمَتِينُ", "Al-Matin", "The Firm One", "Imara Mno", "Steadfast and unshakeable in resolve."),
        AllahName(55, "الْوَلِيُّ", "Al-Waliyy", "The Protecting Friend", "Mlinzi na Rafiki", "Close supporter and helper of the faithful."),
        AllahName(56, "الْحَمِيدُ", "Al-Hamid", "The Praiseworthy", "Mwenye Kuhimidiwa", "Worthy of all gratitude in every state."),
        AllahName(57, "الْمُحْصِي", "Al-Muhsi", "The Accounter", "Mwenye Kudhibiti Idadi", "Knows the exact count of everything created."),
        AllahName(58, "الْمُبْدِئُ", "Al-Mubdi'", "The Originator", "Mwanzilishi wa Kwanza", "Originates all life without prior model."),
        AllahName(59, "الْمُعِيدُ", "Al-Mu'id", "The Restorer", "Mwenye Kurejesha", "Brings back creation for eternal reckoning."),
        AllahName(60, "الْمُحْيِي", "Al-Muhyi", "The Giver of Life", "Mwenye Kuhuisha", "Grants physical and spiritual life."),
        AllahName(61, "الْمُمِيتُ", "Al-Mumit", "The Bringer of Death", "Mwenye Kufisha", "Decrees the appointed end of mortal life."),
        AllahName(62, "الْحَيُّ", "Al-Hayy", "The Ever-Living", "Aliye Hai Milele", "Eternal life without beginning or end."),
        AllahName(63, "الْقَيُّومُ", "Al-Qayyum", "The Sustainer", "Msimamizi wa Yote", "Self-subsisting; upholds all existence."),
        AllahName(64, "الْوَاجِدُ", "Al-Wajid", "The Finder", "Mwenye Kupata", "Finds and possesses all without lack."),
        AllahName(65, "الْمَاجِدُ", "Al-Majid", "The Illustrious", "Mwenye Utukufu", "Supremely noble and magnanimous."),
        AllahName(66, "الْوَاحِدُ", "Al-Wahid", "The One", "Mmoja wa Pekee", "Indivisible in essence and worship."),
        AllahName(67, "الْأَحَدُ", "Al-Ahad", "The Unique", "Peke Yake", "Unmatched with none like unto Him."),
        AllahName(68, "الصَّمَدُ", "As-Samad", "The Eternal Refuge", "Mkusudiwa", "All creation turns to Him in every need."),
        AllahName(69, "الْقَادِرُ", "Al-Qadir", "The Capable", "Muweza", "Able to accomplish all He wills."),
        AllahName(70, "الْمُقْتَدِرُ", "Al-Muqtadir", "The Omnipotent", "Mwenye Uwezo Kamili", "Absolute controller of all power."),
        AllahName(71, "الْمُقَدِّمُ", "Al-Muqaddim", "The Expediter", "Mwenye Kutanguliza", "Brings forward whatever is wise."),
        AllahName(72, "الْمُؤَخِّرُ", "Al-Mu'akhkhir", "The Delayer", "Mwenye Kuakhirisha", "Delays matters with perfect mercy and timing."),
        AllahName(73, "الْأَوَّلُ", "Al-Awwal", "The First", "Wa Kwanza", "Existed before everything began."),
        AllahName(74, "الْآخِرُ", "Al-Akhir", "The Last", "Wa Mwisho", "Remains eternally after all passes away."),
        AllahName(75, "الظَّاهِرُ", "Az-Zahir", "The Manifest", "Aliye Dhahiri", "Evident through His signs across creation."),
        AllahName(76, "الْبَاطِنُ", "Al-Batin", "The Hidden", "Aliye Siri", "Beyond mortal vision yet nearer than breath."),
        AllahName(77, "الْوَالِي", "Al-Wali", "The Governor", "Mtawala Mkuu", "Directs and manages the entire universe."),
        AllahName(78, "الْمُتَعَالِي", "Al-Muta'ali", "The Most Exalted", "Aliyetukuka Juu", "Far above every human limitation."),
        AllahName(79, "الْبَرُّ", "Al-Barr", "The Source of Goodness", "Mwema Mkuu", "Origin of kindness, faithfulness, and grace."),
        AllahName(80, "التَّوَّابُ", "At-Tawwab", "The Accepter of Repentance", "Mwenye Kupokea Toba", "Turns gently toward every repentant heart."),
        AllahName(81, "الْمُنْتَقِمُ", "Al-Muntaqim", "The Avenger", "Mwenye Kulipiza Haki", "Establishes justice against tyranny."),
        AllahName(82, "الْعَفُوُّ", "Al-Afuww", "The Pardoner", "Mwingi wa Msamaha", "Completely wipes away sins and traces."),
        AllahName(83, "الرَّءُوفُ", "Ar-Ra'uf", "The Compassionate", "Mpole Mwenye Huruma", "Tender mercy easing hardship."),
        AllahName(84, "مَالِكُ الْمُلْكِ", "Malik-ul-Mulk", "Owner of Sovereignty", "Mmiliki wa Ufalme", "Bestows and withdraws authority by wisdom."),
        AllahName(85, "ذُو الْجَلَالِ وَالْإِكْرَامِ", "Dhul-Jalali wal-Ikram", "Lord of Majesty & Honor", "Mwenye Utukufu na Ukarimu", "Unites awesome grandeur with boundless grace."),
        AllahName(86, "الْمُقْسِطُ", "Al-Muqsit", "The Equitable", "Mwenye Usawa", "Upholds fairness and balanced judgment."),
        AllahName(87, "الْجَامِعُ", "Al-Jami'", "The Gatherer", "Mkusanyaji", "Gathers hearts and gathers all on Judgment Day."),
        AllahName(88, "الْغَنِيُّ", "Al-Ghaniyy", "The Self-Sufficient", "Mkwasi / Mjitosheleza", "In need of nothing while all need Him."),
        AllahName(89, "الْمُغْنِي", "Al-Mughni", "The Enricher", "Mwenye Kutajirisha", "Fills souls with contentment and sufficiency."),
        AllahName(90, "الْمَانِعُ", "Al-Mani'", "The Preventer", "Mwenye Kuzuia", "Shields His servants from hidden harm."),
        AllahName(91, "الضَّارُّ", "Ad-Darr", "The Distresser", "Mwenye Kujaribu kwa Dhara", "Allows tests that awaken faith and humility."),
        AllahName(92, "النَّافِعُ", "An-Nafi'", "The Propitious", "Mwenye Kunufaisha", "Creates all true benefit and blessing."),
        AllahName(93, "النُّورُ", "An-Nur", "The Light", "Nuru", "Guides hearts from darkness into serene light."),
        AllahName(94, "الْهَادِي", "Al-Hadi", "The Guide", "Mwongozaji", "Leads sincere seekers to the straight path."),
        AllahName(95, "الْبَدِيعُ", "Al-Badi'", "The Incomparable", "Mbora wa Ubunifu", "Creates wondrous originality without equal."),
        AllahName(96, "الْبَاقِي", "Al-Baqi", "The Everlasting", "Mwenye Kubaki Milele", "Endures forever untouched by time."),
        AllahName(97, "الْوَارِثُ", "Al-Warith", "The Inheritor", "Mrithi Mkuu", "Ultimate inheritor of heavens and earth."),
        AllahName(98, "الرَّشِيدُ", "Ar-Rashid", "The Guide to Right Path", "Mwongozaji wa Busara", "Directs affairs with unerring wisdom."),
        AllahName(99, "الصَّبُورُ", "As-Sabur", "The Patient", "Mwingi wa Subira", "Gives people generous time to return to Him.")
    )
}
