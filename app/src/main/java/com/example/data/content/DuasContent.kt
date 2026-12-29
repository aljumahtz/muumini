package com.example.data.content

import com.example.data.model.AppLanguage
import com.example.data.model.DuaItem
import com.example.data.model.DuaSourceType

object DuasContent {
    val categories = listOf(
        "All",
        "Morning",
        "Evening",
        "After Salah",
        "Sleeping",
        "Waking Up",
        "Eating",
        "Travelling",
        "Home",
        "Protection",
        "Forgiveness",
        "Parents & Family",
        "Healing",
        "Distress",
        "Knowledge",
        "Provision",
        "Ramadan & Iftar",
        "Hajj & Umrah",
        "Rain"
    )

    fun categoryLabel(category: String, lang: AppLanguage): String {
        if (lang != AppLanguage.KISWAHILI) return category
        return when (category) {
            "All" -> "Zote"
            "Morning" -> "Asubuhi"
            "Evening" -> "Jioni"
            "After Salah" -> "Baada ya Swala"
            "Sleeping" -> "Kulala"
            "Waking Up" -> "Kuamka"
            "Eating" -> "Kula"
            "Travelling" -> "Safari"
            "Home" -> "Nyumbani"
            "Protection" -> "Kinga"
            "Forgiveness" -> "Msamaha"
            "Parents & Family" -> "Wazazi & Familia"
            "Healing" -> "Uponyaji"
            "Distress" -> "Dhiki"
            "Knowledge" -> "Elimu"
            "Provision" -> "Riziki"
            "Ramadan & Iftar" -> "Ramadhani & Futari"
            "Hajj & Umrah" -> "Hijja & Umra"
            "Rain" -> "Mvua"
            else -> category
        }
    }

    val allDuas: List<DuaItem> = listOf(
        DuaItem(
            "d_morning_1", "Morning", "Morning Gratitude", "Dua ya Asubuhi", "أَذْكَارُ الصَّبَاح",
            "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ",
            "Asbahna wa asbahal-mulku lillah, walhamdu lillah, la ilaha illallahu wahdahu la sharika lah.",
            "We have reached the morning and at this very time all sovereignty belongs to Allah, and all praise is for Allah. None has the right to be worshipped except Allah alone, without partner.",
            "Tumeingia asubuhi na ufalme wote ni wa Mwenyezi Mungu, na sifa njema ni za Mwenyezi Mungu. Hapana mola apasaye kuabudiwa ila Mwenyezi Mungu peke yake.",
            "Sahih Muslim 2723",
            "Recited every morning to begin the day with tawhid, gratitude, and reliance on Allah.",
            DuaSourceType.PROPHETIC,
            "Husomwa kila asubuhi kuanza siku kwa Tawhid, shukrani na kumtegemea Allah."
        ),
        DuaItem(
            "d_evening_1", "Evening", "Evening Remembrance", "Dua ya Jioni", "أَذْكَارُ المَسَاء",
            "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ",
            "Amsayna wa amsal-mulku lillah, walhamdu lillah, la ilaha illallahu wahdahu la sharika lah.",
            "We have reached the evening and at this very time all sovereignty belongs to Allah, and all praise is for Allah. None has the right to be worshipped except Allah alone, without partner.",
            "Tumeingia jioni na ufalme wote ni wa Mwenyezi Mungu, na sifa njema ni za Mwenyezi Mungu.",
            "Sahih Muslim 2723",
            "Mirror of the morning dhikr, recited between Asr and sunset/early evening.",
            DuaSourceType.PROPHETIC,
            "Husomwa kati ya Alasiri na jioni baada ya kuzama jua."
        ),
        DuaItem(
            "d_sleep_1", "Sleeping", "Before Sleeping", "Kabla ya Kulala", "قَبْلَ النَّوْم",
            "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا",
            "Bismika Allahumma amutu wa ahya.",
            "In Your name, O Allah, I die and I live.",
            "Kwa jina Lako Ewe Mwenyezi Mungu ninakufa na ninahuika.",
            "Sahih al-Bukhari 6324",
            "Recited upon lying down to sleep, recognizing sleep as a minor death and waking as renewal.",
            DuaSourceType.PROPHETIC,
            "Husomwa unapolala kitandani ukimkabidhi Allah roho yako."
        ),
        DuaItem(
            "d_wake_1", "Waking Up", "Upon Waking Up", "Baada ya Kuamka", "عِنْدَ الاسْتِيقَاظ",
            "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ",
            "Alhamdu lillahil-ladhi ahyana ba'da ma amatana wa ilayhin-nushur.",
            "All praise is for Allah who gave us life after having taken it from us, and unto Him is the resurrection.",
            "Sifa njema zote ni za Mwenyezi Mungu ambaye ametuhuisha baada ya kutufisha, na Kwake ndio kufufuliwa.",
            "Sahih al-Bukhari 6312",
            "First expression of gratitude upon waking up each morning.",
            DuaSourceType.PROPHETIC,
            "Shukrani ya kwanza mara tu unapoamka kutoka usingizini."
        ),
        DuaItem(
            "d_salah_1", "After Salah", "Seeking Forgiveness After Salah", "Baada ya Swala", "بَعْدَ الصَّلَاة",
            "أَسْتَغْفِرُ اللَّهَ (ثَلَاثًا) اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ",
            "Astaghfirullah (3x). Allahumma Antas-Salam wa minkas-salam, tabarakta ya Dhal-Jalali wal-Ikram.",
            "I seek the forgiveness of Allah (three times). O Allah, You are Peace and from You comes peace. Blessed are You, O Possessor of Majesty and Honor.",
            "Namuomba msamaha Mwenyezi Mungu (mara 3). Ewe Mwenyezi Mungu Wewe ndiye Amani na amani inatoka Kwako. Umetukuka Ewe Mwenye utukufu na ukarimu.",
            "Sahih Muslim 591",
            "Recited immediately after concluding the obligatory prayers with salam.",
            DuaSourceType.PROPHETIC,
            "Husomwa mara baada ya kutoa salamu katika Swala za faradhi."
        ),
        DuaItem(
            "d_eat_1", "Eating", "Before Eating", "Kabla ya Kula", "قَبْلَ الطَّعَام",
            "بِسْمِ اللَّهِ",
            "Bismillah.",
            "In the name of Allah.",
            "Kwa jina la Mwenyezi Mungu.",
            "Sahih al-Bukhari 5376",
            "If one forgets at the start, say: Bismillahi awwalahu wa akhirahu (Sunan Abu Dawud 3767).",
            DuaSourceType.PROPHETIC,
            "Ukisahau mwanzoni sema: Bismillahi awwalahu wa akhirahu (Abu Dawud 3767)."
        ),
        DuaItem(
            "d_eat_2", "Eating", "After Eating", "Baada ya Kula", "بَعْدَ الطَّعَام",
            "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنِي هَٰذَا وَرَزَقَنِيهِ مِنْ غَيْرِ حَوْلٍ مِنِّي وَلَا قُوَّةٍ",
            "Alhamdu lillahil-ladhi at'amani hadha wa razaqanihi min ghayri hawlin minni wa la quwwah.",
            "All praise is due to Allah who has fed me this and provided it for me without any might or power from myself.",
            "Sifa njema ni za Mwenyezi Mungu aliyenilisha chakula hiki na kuniruzuku bila uwezo wala nguvu zangu.",
            "Jami' at-Tirmidhi 3458 (Hasan)",
            "Teaches humility and gratitude for every meal.",
            DuaSourceType.PROPHETIC,
            "Hufundisha unyenyekevu na shukrani baada ya kila mlo."
        ),
        DuaItem(
            "d_travel_1", "Travelling", "Supplication for Travel", "Dua ya Safari", "دُعَاءُ السَّفَر",
            "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَٰذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَىٰ رَبِّنَا لَمُنْقَلِبُونَ",
            "Subhanal-ladhi sakhkhara lana hadha wa ma kunna lahu muqrinin, wa inna ila Rabbina lamunqalibun.",
            "Exalted is He who has subjected this to us, and we could not have [otherwise] subdued it. And indeed we, to our Lord, will surely return.",
            "Ametakasika aliye tudhalilishia hiki, na sisi hatukuwa wenye kukiweza. Na hakika sisi kwa Mola wetu tutarejea.",
            "Quran 43:13–14 / Sahih Muslim 1342",
            "Recited when boarding a vehicle or beginning a journey.",
            DuaSourceType.QURANIC,
            "Husomwa unapopanda chombo cha usafiri au kuanza safari."
        ),
        DuaItem(
            "d_home_1", "Home", "Leaving the Home", "Unapotoka Nyumbani", "عِنْدَ الخُرُوج",
            "بِسْمِ اللَّهِ، تَوَكَّلْتُ عَلَى اللَّهِ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            "Bismillah, tawakkaltu 'alallah, wa la hawla wa la quwwata illa billah.",
            "In the name of Allah, I place my trust in Allah, and there is no might nor power except with Allah.",
            "Kwa jina la Mwenyezi Mungu, namtegemea Mwenyezi Mungu, na hakuna uwezo wala nguvu ila kwa Mwenyezi Mungu.",
            "Sunan Abu Dawud 5095",
            "The one who recites this is guided, protected, and defended.",
            DuaSourceType.PROPHETIC,
            "Anayeisoma anapotoka huongozwa, hulindwa na kuepushwa na shari."
        ),
        DuaItem(
            "d_prot_1", "Protection", "Protection from All Harm", "Dua ya Kinga", "لِلْحِفْظِ وَالوِقَايَة",
            "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            "Bismillahil-ladhi la yadurru ma'asmihi shay'un fil-ardi wa la fis-sama'i wa Huwas-Sami'ul-'Alim.",
            "In the name of Allah with whose name nothing is harmed on earth nor in the heavens, and He is the All-Hearing, the All-Knowing.",
            "Kwa jina la Mwenyezi Mungu ambaye kwa jina Lake hakidhuru kitu ardhini wala mbinguni, Naye ni Mwenye kusikia, Mjuzi.",
            "Sunan Abu Dawud 5088 / Jami' at-Tirmidhi 3388",
            "Recommended to recite three times each morning and evening.",
            DuaSourceType.PROPHETIC,
            "Inapendekezwa kuisoma mara tatu kila asubuhi na jioni."
        ),
        DuaItem(
            "d_forgive_1", "Forgiveness", "Sayyid al-Istighfar", "Bwana wa Istighfar", "سَيِّدُ الاسْتِغْفَار",
            "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَٰهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَىٰ عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            "Allahumma Anta Rabbi la ilaha illa Anta, khalaqtani wa ana 'abduka...",
            "O Allah, You are my Lord, none has the right to be worshipped except You. You created me and I am Your servant, and I abide to Your covenant and promise as best I can. I seek refuge in You from the evil of what I have done. I acknowledge Your favor upon me and I acknowledge my sin, so forgive me, for verily none can forgive sins except You.",
            "Ewe Mwenyezi Mungu Wewe ndiye Mola wangu, hapana mola ila Wewe. Umeniumba nami ni mja Wako... basi nisamehe kwani hakuna anayesamehe dhambi ila Wewe.",
            "Sahih al-Bukhari 6306",
            "The supreme supplication for seeking forgiveness, morning and evening.",
            DuaSourceType.PROPHETIC,
            "Dua bora zaidi ya kuomba msamaha kila asubuhi na jioni."
        ),
        DuaItem(
            "d_parents_1", "Parents & Family", "Mercy for Parents", "Dua kwa Wazazi", "دُعَاءٌ لِلْوَالِدَيْن",
            "رَّبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا",
            "Rabbir-hamhuma kama rabbayani saghira.",
            "My Lord, have mercy upon them as they brought me up [when I was] small.",
            "Mola wangu Mlezi! Warehemu kama walivyonilea utotoni.",
            "Quran 17:24",
            "Quranic supplication honoring both mother and father with mercy and kindness.",
            DuaSourceType.QURANIC,
            "Dua tukufu ya Qur'ani ya kuwaombea wazazi wetu rehema."
        ),
        DuaItem(
            "d_family_1", "Parents & Family", "Righteous Spouse & Children", "Dua kwa Familia", "قُرَّةُ أَعْيُن",
            "رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِينَ إِمَامًا",
            "Rabbana hab lana min azwajina wa dhurriyyatina qurrata a'yunin waj'alna lil-muttaqina imama.",
            "Our Lord, grant us from among our wives and offspring comfort to our eyes and make us an example for the righteous.",
            "Mola wetu Mlezi! Tupe katika wake zetu na vizazi vyetu yaburudishayo macho, na utufanye tuwe waongozi kwa wachamungu.",
            "Quran 25:74",
            "Beloved Quranic dua for harmony, faith, and joy within the home.",
            DuaSourceType.QURANIC,
            "Dua ya Qur'ani ya kuomba amani, maelewano na kizazi chema nyumbani."
        ),
        DuaItem(
            "d_healing_1", "Healing", "Seeking Healing", "Dua ya Shifaa (Uponyaji)", "دُعَاءُ الشِّفَاء",
            "اللَّهُمَّ رَبَّ النَّاسِ أَذْهِبِ الْبَأْسَ، اشْفِهِ وَأَنْتَ الشَّافِي، لَا شِفَاءَ إِلَّا شِفَاؤُكَ، شِفَاءً لَا يُغَادِرُ سَقَمًا",
            "Allahumma Rabban-nasi adh-hibil-ba's, ishfi wa Antash-Shafi, la shifa'a illa shifa'uka, shifa'an la yughadiru saqama.",
            "O Allah, Lord of mankind, remove the affliction. Heal, for You are the Healer. There is no healing except Your healing — a healing that leaves no illness behind.",
            "Ewe Mwenyezi Mungu, Mola wa watu, ondoa maumivu. Ponya na Wewe ndiye Mponyaji; hakuna uponyaji ila uponyaji Wako usiowacha maradhi.",
            "Sahih al-Bukhari 5743",
            "Recited when visiting the sick or praying for recovery.",
            DuaSourceType.PROPHETIC,
            "Husomwa unapomtembelea mgonjwa au unapoomba afya na shifaa."
        ),
        DuaItem(
            "d_distress_1", "Distress", "Relief from Anxiety & Grief", "Wakati wa Dhiki", "عِنْدَ الهَمِّ وَالكَرْب",
            "لَا إِلَٰهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ",
            "La ilaha illa Anta subhanaka inni kuntu minaz-zalimin.",
            "There is no deity except You; exalted are You. Indeed, I have been of the wrongdoers.",
            "Hapana mungu ila Wewe, Umetakasika! Hakika mimi nilikuwa miongoni mwa wenye kudhulumu.",
            "Quran 21:87",
            "The prayer of Prophet Yunus (peace be upon him) during deep distress.",
            DuaSourceType.QURANIC,
            "Dua ya Nabii Yunus (A.S.) alipokuwa katika shida kubwa."
        ),
        DuaItem(
            "d_know_1", "Knowledge", "Increase in Knowledge", "Dua ya Elimu", "طَلَبُ العِلْم",
            "رَّبِّ زِدْنِي عِلْمًا",
            "Rabbi zidni 'ilma.",
            "My Lord, increase me in knowledge.",
            "Mola wangu Mlezi! Nizidishie ilimu.",
            "Quran 20:114",
            "Concise Quranic prayer for beneficial understanding and wisdom.",
            DuaSourceType.QURANIC,
            "Dua fupi ya Qur'ani ya kuomba elimu yenye manufaa na hekima."
        ),
        DuaItem(
            "d_prov_1", "Provision", "Good in This World & Hereafter", "Kheri za Dunia na Akhera", "رَبَّنَا آتِنَا",
            "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            "Rabbana atina fid-dunya hasanatan wa fil-akhirati hasanatan wa qina 'adhaban-nar.",
            "Our Lord, give us in this world [that which is] good and in the Hereafter [that which is] good and protect us from the punishment of the Fire.",
            "Mola wetu Mlezi! Tupe duniani mema, na Akhera mema, na utulinde na adhabu ya Moto.",
            "Quran 2:201",
            "The most frequently recited comprehensive supplication of the Prophet ﷺ.",
            DuaSourceType.QURANIC,
            "Dua kamilifu iliyokuwa ikisomwa mara nyingi zaidi na Mtume ﷺ."
        ),
        DuaItem(
            "d_ramadan_1", "Ramadan & Iftar", "Upon Breaking the Fast (Iftar)", "Dua ya Kufuturu", "عِنْدَ الإِفْطَار",
            "ذَهَبَ الظَّمَأُ وَابْتَلَّتِ الْعُرُوقُ وَثَبَتَ الْأَجْرُ إِنْ شَاءَ اللَّهُ",
            "Dhahabaz-zama'u wabtallatil-'uruqu wa thabatal-ajru in sha Allah.",
            "The thirst has gone, the veins are moistened, and the reward is assured, if Allah wills.",
            "Kiu imeondoka, mishipa imelowa, na ujira umethibiti akipenda Mwenyezi Mungu.",
            "Sunan Abu Dawud 2357",
            "Authentic supplication recited right after breaking fast at Maghrib.",
            DuaSourceType.PROPHETIC,
            "Dua sahihi inayosomwa wakati wa kufungua swaumu (Magharibi)."
        ),
        DuaItem(
            "d_qadr_1", "Ramadan & Iftar", "Laylat al-Qadr Supplication", "Dua ya Laylatul Qadr", "دُعَاءُ لَيْلَةِ القَدْر",
            "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي",
            "Allahumma innaka 'Afuwwun tuhibbul-'afwa fa'fu 'anni.",
            "O Allah, You are Pardoning and love to pardon, so pardon me.",
            "Ewe Mwenyezi Mungu, hakika Wewe ni Mwingi wa kusamehe na unapenda kusamehe, basi nisamehe.",
            "Jami' at-Tirmidhi 3513 (Sahih)",
            "Taught by the Prophet ﷺ to Aishah (may Allah be pleased with her) for the Night of Decree.",
            DuaSourceType.PROPHETIC,
            "Alifundishwa Mama Aisha (R.A.) na Mtume ﷺ kwa ajili ya usiku wa Laylatul Qadr."
        ),
        DuaItem(
            "d_hajj_1", "Hajj & Umrah", "The Talbiyah", "Talbiyah ya Hijja na Umra", "التَّلْبِيَة",
            "لَبَّيْكَ اللَّهُمَّ لَبَّيْكَ، لَبَّيْكَ لَا شَرِيكَ لَكَ لَبَّيْكَ، إِنَّ الْحَمْدَ وَالنِّعْمَةَ لَكَ وَالْمُلْكَ، لَا شَرِيكَ لَكَ",
            "Labbayk Allahumma labbayk, labbayka la sharika laka labbayk. Innal-hamda wan-ni'mata laka wal-mulk, la sharika lak.",
            "Here I am, O Allah, here I am. Here I am, You have no partner, here I am. Verily all praise and blessings are Yours, and all sovereignty. You have no partner.",
            "Naitikia Ewe Mwenyezi Mungu, naitikia. Huna mshirika. Hakika sifa njema, neema na ufalme ni Vyako. Huna mshirika.",
            "Sahih al-Bukhari 1549",
            "Proclaimed upon entering Ihram for Hajj or Umrah.",
            DuaSourceType.PROPHETIC,
            "Hutamkwa unapoingia kwenye Ihram kwa Hijja au Umra."
        ),
        DuaItem(
            "d_rain_1", "Rain", "When It Rains", "Mvua Inaponyesha", "عِنْدَ نُزُولِ المَطَر",
            "اللَّهُمَّ صَيِّبًا نَافِعًا",
            "Allahumma sayyiban nafi'a.",
            "O Allah, [make it] a beneficial rain.",
            "Ewe Mwenyezi Mungu, ijalie iwe mvua yenye manufaa.",
            "Sahih al-Bukhari 1032",
            "Rain is a time of mercy and a precious occasion to make supplication.",
            DuaSourceType.PROPHETIC,
            "Wakati wa mvua ni muda wa rehema na fursa nzuri ya kuomba dua."
        )
    )
}
