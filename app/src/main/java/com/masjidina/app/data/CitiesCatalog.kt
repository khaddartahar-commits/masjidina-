package com.masjidina.app.data

/**
 * قاعدة مدن مدمجة تعمل بدون إنترنت بالكامل:
 * جميع ولايات الجزائر (58 ولاية) مع أبرز المدن العربية والعالمية.
 */
object CitiesCatalog {
    val all: List<CityEntry> = listOf(
        // ولايات الجزائر (01 - 58)
        CityEntry("أدرار", "الجزائر", 27.8742, -0.2939, "Africa/Algiers"),
        CityEntry("الشلف", "الجزائر", 36.1653, 1.3345, "Africa/Algiers"),
        CityEntry("الأغواط", "الجزائر", 33.8000, 2.8651, "Africa/Algiers"),
        CityEntry("أم البواقي", "الجزائر", 35.8754, 7.1135, "Africa/Algiers"),
        CityEntry("باتنة", "الجزائر", 35.5559, 6.1741, "Africa/Algiers"),
        CityEntry("بجاية", "الجزائر", 36.7525, 5.0556, "Africa/Algiers"),
        CityEntry("بسكرة", "الجزائر", 34.8504, 5.7280, "Africa/Algiers"),
        CityEntry("بشار", "الجزائر", 31.6167, -2.2167, "Africa/Algiers"),
        CityEntry("البليدة", "الجزائر", 36.4700, 2.8300, "Africa/Algiers"),
        CityEntry("البويرة", "الجزائر", 36.3749, 3.9020, "Africa/Algiers"),
        CityEntry("تمنراست", "الجزائر", 22.7850, 5.5228, "Africa/Algiers"),
        CityEntry("تبسة", "الجزائر", 35.4042, 8.1242, "Africa/Algiers"),
        CityEntry("تلمسان", "الجزائر", 34.8828, -1.3167, "Africa/Algiers"),
        CityEntry("تيارت", "الجزائر", 35.3710, 1.3170, "Africa/Algiers"),
        CityEntry("تيزي وزو", "الجزائر", 36.7118, 4.0459, "Africa/Algiers"),
        CityEntry("الجزائر العاصمة", "الجزائر", 36.7538, 3.0588, "Africa/Algiers"),
        CityEntry("الجلفة", "الجزائر", 34.6728, 3.2630, "Africa/Algiers"),
        CityEntry("جيجل", "الجزائر", 36.8206, 5.7667, "Africa/Algiers"),
        CityEntry("سطيف", "الجزائر", 36.1911, 5.4137, "Africa/Algiers"),
        CityEntry("سعيدة", "الجزائر", 34.8303, 0.1517, "Africa/Algiers"),
        CityEntry("سكيكدة", "الجزائر", 36.8762, 6.9092, "Africa/Algiers"),
        CityEntry("سيدي بلعباس", "الجزائر", 35.1899, -0.6309, "Africa/Algiers"),
        CityEntry("عنابة", "الجزائر", 36.9000, 7.7667, "Africa/Algiers"),
        CityEntry("قالمة", "الجزائر", 36.4621, 7.4261, "Africa/Algiers"),
        CityEntry("قسنطينة", "الجزائر", 36.3650, 6.6147, "Africa/Algiers"),
        CityEntry("المدية", "الجزائر", 36.2642, 2.7539, "Africa/Algiers"),
        CityEntry("مستغانم", "الجزائر", 35.9311, 0.0892, "Africa/Algiers"),
        CityEntry("المسيلة", "الجزائر", 35.7058, 4.5419, "Africa/Algiers"),
        CityEntry("معسكر", "الجزائر", 35.3966, 0.1403, "Africa/Algiers"),
        CityEntry("ورقلة", "الجزائر", 31.9493, 5.3250, "Africa/Algiers"),
        CityEntry("وهران", "الجزائر", 35.6971, -0.6308, "Africa/Algiers"),
        CityEntry("البيض", "الجزائر", 33.6832, 1.0193, "Africa/Algiers"),
        CityEntry("إليزي", "الجزائر", 26.4833, 8.4667, "Africa/Algiers"),
        CityEntry("برج بوعريريج", "الجزائر", 36.0732, 4.7611, "Africa/Algiers"),
        CityEntry("بومرداس", "الجزائر", 36.7664, 3.4772, "Africa/Algiers"),
        CityEntry("الطارف", "الجزائر", 36.7672, 8.3138, "Africa/Algiers"),
        CityEntry("تندوف", "الجزائر", 27.6711, -8.1474, "Africa/Algiers"),
        CityEntry("تيسمسيلت", "الجزائر", 35.6072, 1.8108, "Africa/Algiers"),
        CityEntry("الوادي", "الجزائر", 33.3683, 6.8674, "Africa/Algiers"),
        CityEntry("خنشلة", "الجزائر", 35.4358, 7.1433, "Africa/Algiers"),
        CityEntry("سوق أهراس", "الجزائر", 36.2864, 7.9511, "Africa/Algiers"),
        CityEntry("تيبازة", "الجزائر", 36.5897, 2.4475, "Africa/Algiers"),
        CityEntry("ميلة", "الجزائر", 36.4503, 6.2644, "Africa/Algiers"),
        CityEntry("عين الدفلى", "الجزائر", 36.2640, 1.9679, "Africa/Algiers"),
        CityEntry("النعامة", "الجزائر", 33.2667, -0.3167, "Africa/Algiers"),
        CityEntry("عين تموشنت", "الجزائر", 35.2975, -1.1404, "Africa/Algiers"),
        CityEntry("غرداية", "الجزائر", 32.4909, 3.6735, "Africa/Algiers"),
        CityEntry("غليزان", "الجزائر", 35.7373, 0.5560, "Africa/Algiers"),
        CityEntry("تيميمون", "الجزائر", 29.2639, 0.2310, "Africa/Algiers"),
        CityEntry("برج باجي مختار", "الجزائر", 21.3278, 0.9556, "Africa/Algiers"),
        CityEntry("أولاد جلال", "الجزائر", 34.4333, 5.0667, "Africa/Algiers"),
        CityEntry("بني عباس", "الجزائر", 30.1333, -2.1667, "Africa/Algiers"),
        CityEntry("عين صالح", "الجزائر", 27.1935, 2.4607, "Africa/Algiers"),
        CityEntry("عين قزام", "الجزائر", 19.5686, 5.7694, "Africa/Algiers"),
        CityEntry("تقرت", "الجزائر", 33.1053, 6.0580, "Africa/Algiers"),
        CityEntry("جانت", "الجزائر", 24.5542, 9.4844, "Africa/Algiers"),
        CityEntry("المغير", "الجزائر", 33.9506, 5.9242, "Africa/Algiers"),
        CityEntry("المنيعة", "الجزائر", 30.5833, 2.8833, "Africa/Algiers"),

        // مدن عربية وعالمية بارزة
        CityEntry("مكة المكرمة", "السعودية", 21.3891, 39.8579, "Asia/Riyadh"),
        CityEntry("المدينة المنورة", "السعودية", 24.5247, 39.5692, "Asia/Riyadh"),
        CityEntry("الرياض", "السعودية", 24.7136, 46.6753, "Asia/Riyadh"),
        CityEntry("تونس", "تونس", 36.8065, 10.1815, "Africa/Tunis"),
        CityEntry("الرباط", "المغرب", 34.0209, -6.8416, "Africa/Casablanca"),
        CityEntry("القاهرة", "مصر", 30.0444, 31.2357, "Africa/Cairo"),
        CityEntry("طرابلس", "ليبيا", 32.8872, 13.1913, "Africa/Tripoli"),
        CityEntry("القدس الشريف", "فلسطين", 31.7683, 35.2137, "Asia/Jerusalem"),
        CityEntry("عمّان", "الأردن", 31.9454, 35.9284, "Asia/Amman"),
        CityEntry("دبي", "الإمارات", 25.2048, 55.2708, "Asia/Dubai"),
        CityEntry("الدوحة", "قطر", 25.2854, 51.5310, "Asia/Qatar"),
        CityEntry("الكويت", "الكويت", 29.3759, 47.9774, "Asia/Kuwait"),
        CityEntry("إسطنبول", "تركيا", 41.0082, 28.9784, "Europe/Istanbul"),
        CityEntry("باريس", "فرنسا", 48.8566, 2.3522, "Europe/Paris"),
        CityEntry("لندن", "المملكة المتحدة", 51.5072, -0.1276, "Europe/London")
    )

    fun search(query: String): List<CityEntry> {
        val q = query.trim()
        if (q.isEmpty()) return all
        return all.filter { it.nameAr.contains(q) || it.regionAr.contains(q) }
    }
}
