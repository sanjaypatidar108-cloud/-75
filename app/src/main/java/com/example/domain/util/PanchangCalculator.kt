package com.example.domain.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.floor

data class PanchangDayInfo(
    val dateLabel: String,
    val varaHindi: String,
    val pakshaHindi: String,
    val tithiHindi: String,
    val nakshatraHindi: String,
    val isPushyaNakshatra: Boolean,
    val isGuruPushya: Boolean,
    val isRaviPushya: Boolean,
    val abhijitMuhurat: String,
    val auspiciousTip: String
)

data class UpcomingPushyaDate(
    val dateMillis: Long,
    val dateFormatted: String,
    val dayName: String,
    val specialYoga: String,
    val daysAway: Int
)

/**
 * 100% Offline Vedic Panchang & Pushya Nakshatra astronomical approximation calculator.
 * Helps track auspicious Gold / Investment buying days (Guru Pushya, Ravi Pushya, Pushya Nakshatra).
 */
object PanchangCalculator {

    private val varas = listOf(
        "रविवार (Sunday)", "सोमवार (Monday)", "मंगलवार (Tuesday)",
        "बुधवार (Wednesday)", "गुरुवार (Thursday)", "शुक्रवार (Friday)", "शनिवार (Saturday)"
    )

    private val shuklaTithis = listOf(
        "प्रतिपदा", "द्वितीया", "तृतीया", "चतुर्थी", "पंचमी", "षष्ठी", "सप्तमी",
        "अष्टमी", "नवमी", "दशमी", "एकादशी", "द्वादशी", "त्रयोदशी", "चतुर्दशी", "पूर्णिमा"
    )

    private val krishnaTithis = listOf(
        "प्रतिपदा", "द्वितीया", "तृतीया", "चतुर्थी", "पंचमी", "षष्ठी", "सप्तमी",
        "अष्टमी", "नवमी", "दशमी", "एकादशी", "द्वादशी", "त्रयोदशी", "चतुर्दशी", "अमावस्या"
    )

    private val nakshatras = listOf(
        "अश्विनी", "भरणी", "कृत्तिका", "रोहिणी", "मृगशिरा", "आर्द्रा", "पुनर्वसु",
        "पुष्य (Pushya ★)", "आश्लेषा", "मघा", "पूर्वा फाल्गुनी", "उत्तरा फाल्गुनी",
        "हस्त", "चित्रा", "स्वाति", "विशाखा", "अनुराधा", "ज्येष्ठा", "मूल",
        "पूर्वाषाढ़ा", "उत्तराषाढ़ा", "श्रवण", "धनिष्ठा", "शतभिषा",
        "पूर्वा भाद्रपद", "उत्तरा भाद्रपद", "रेवती"
    )

    // Reference astronomical epochs (UTC days)
    // Synodic lunar month = 29.530588853 days; Sidereal lunar month = 27.321661 days
    private const val SYNODIC_MONTH = 29.530588853
    private const val SIDEREAL_MONTH = 27.321661
    // Known New Moon epoch: Jan 11, 2024 11:57 UTC (epoch day 19733.498)
    private const val NEW_MOON_EPOCH_DAYS = 19733.498
    // Known Ashwini start reference epoch day
    private const val ASHWINI_EPOCH_DAYS = 19738.15

    fun getPanchangForDate(timeMillis: Long = System.currentTimeMillis()): PanchangDayInfo {
        val cal = Calendar.getInstance().apply { timeInMillis = timeMillis }
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK) // 1=Sun .. 7=Sat
        val vara = varas[dayOfWeek - 1]
        val epochDays = timeMillis / 86_400_000.0

        val synodicPhase = positiveMod(epochDays - NEW_MOON_EPOCH_DAYS, SYNODIC_MONTH) / SYNODIC_MONTH
        val tithiIndex = floor(synodicPhase * 30.0).toInt().coerceIn(0, 29)
        val isShukla = tithiIndex < 15
        val paksha = if (isShukla) "शुक्ल पक्ष (Shukla)" else "कृष्ण पक्ष (Krishna)"
        val tithi = if (isShukla) shuklaTithis[tithiIndex] else krishnaTithis[tithiIndex - 15]

        val siderealPhase = positiveMod(epochDays - ASHWINI_EPOCH_DAYS, SIDEREAL_MONTH) / SIDEREAL_MONTH
        val nakIndex = floor(siderealPhase * 27.0).toInt().coerceIn(0, 26)
        val nakshatra = nakshatras[nakIndex]
        val isPushya = nakIndex == 7
        val isGuruPushya = isPushya && dayOfWeek == Calendar.THURSDAY
        val isRaviPushya = isPushya && dayOfWeek == Calendar.SUNDAY

        val tip = when {
            isGuruPushya -> "महाशुभ गुरु पुष्य योग! सोना, ETF या दीर्घकालिक निवेश के लिए सर्वोत्तम दिन।"
            isRaviPushya -> "शुभ रवि पुष्य योग! स्वर्ण व संपत्ति संचय हेतु अत्यंत मंगलकारी।"
            isPushya -> "आज पुष्य नक्षत्र है — बचत, सोना व नए वित्तीय संकल्प के लिए शुभ।"
            dayOfWeek == Calendar.FRIDAY -> "शुक्रवार — माँ लक्ष्मी पूजन व बचत समीक्षा के लिए उत्तम।"
            dayOfWeek == Calendar.THURSDAY -> "गुरुवार — दीर्घकालिक निवेश व ज्ञान/शिक्षा जार में योगदान हेतु शुभ।"
            else -> "दैनिक आय-व्यय पासबुक अपडेट करें और 9 मनी जार्स संतुलित रखें।"
        }

        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        return PanchangDayInfo(
            dateLabel = sdf.format(Date(timeMillis)),
            varaHindi = vara,
            pakshaHindi = paksha,
            tithiHindi = tithi,
            nakshatraHindi = nakshatra,
            isPushyaNakshatra = isPushya,
            isGuruPushya = isGuruPushya,
            isRaviPushya = isRaviPushya,
            abhijitMuhurat = "11:52 AM – 12:44 PM",
            auspiciousTip = tip
        )
    }

    fun getUpcomingPushyaDates(count: Int = 5): List<UpcomingPushyaDate> {
        val result = mutableListOf<UpcomingPushyaDate>()
        val cal = Calendar.getInstance()
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        var lastAddedDay = -10

        for (dayOffset in 0..160) {
            val checkCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, dayOffset) }
            val info = getPanchangForDate(checkCal.timeInMillis)
            if (info.isPushyaNakshatra && dayOffset - lastAddedDay > 15) {
                lastAddedDay = dayOffset
                val yoga = when {
                    info.isGuruPushya -> "गुरु पुष्य योग ★ (अति शुभ)"
                    info.isRaviPushya -> "रवि पुष्य योग ★ (शुभ)"
                    else -> "पुष्य नक्षत्र (स्वर्ण / निवेश शुभ)"
                }
                result.add(
                    UpcomingPushyaDate(
                        dateMillis = checkCal.timeInMillis,
                        dateFormatted = sdf.format(checkCal.time),
                        dayName = info.varaHindi,
                        specialYoga = yoga,
                        daysAway = dayOffset
                    )
                )
                if (result.size >= count) break
            }
        }
        return result
    }

    private fun positiveMod(a: Double, m: Double): Double {
        val r = a % m
        return if (r < 0) r + m else r
    }
}
