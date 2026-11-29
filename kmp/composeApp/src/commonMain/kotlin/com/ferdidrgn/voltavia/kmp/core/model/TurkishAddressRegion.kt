package com.ferdidrgn.voltavia.kmp.core.model

/** Returns the province only when the address ends in a known Turkey province. */
fun provinceFromTurkishAddress(address: String): String? {
    val suffix = address.substringAfterLast('/', "").trim()
    val normalizedSuffix = normalizeTurkishRegion(suffix)
    return TURKISH_PROVINCES.firstOrNull { normalizeTurkishRegion(it) == normalizedSuffix }
}

private fun normalizeTurkishRegion(value: String): String = value.trim().uppercase()
    .replace('İ', 'I').replace('Ç', 'C').replace('Ğ', 'G').replace('Ö', 'O').replace('Ş', 'S').replace('Ü', 'U')

private val TURKISH_PROVINCES = listOf(
    "Adana", "Adıyaman", "Afyonkarahisar", "Ağrı", "Amasya", "Ankara", "Antalya", "Artvin", "Aydın", "Balıkesir",
    "Bilecik", "Bingöl", "Bitlis", "Bolu", "Burdur", "Bursa", "Çanakkale", "Çankırı", "Çorum", "Denizli",
    "Diyarbakır", "Edirne", "Elazığ", "Erzincan", "Erzurum", "Eskişehir", "Gaziantep", "Giresun", "Gümüşhane", "Hakkari",
    "Hatay", "Isparta", "Mersin", "İstanbul", "İzmir", "Kars", "Kastamonu", "Kayseri", "Kırklareli", "Kırşehir",
    "Kocaeli", "Konya", "Kütahya", "Malatya", "Manisa", "Kahramanmaraş", "Mardin", "Muğla", "Muş", "Nevşehir",
    "Niğde", "Ordu", "Rize", "Sakarya", "Samsun", "Siirt", "Sinop", "Sivas", "Tekirdağ", "Tokat",
    "Trabzon", "Tunceli", "Şanlıurfa", "Uşak", "Van", "Yozgat", "Zonguldak", "Aksaray", "Bayburt", "Karaman",
    "Kırıkkale", "Batman", "Şırnak", "Bartın", "Ardahan", "Iğdır", "Yalova", "Karabük", "Kilis", "Osmaniye", "Düzce",
)
