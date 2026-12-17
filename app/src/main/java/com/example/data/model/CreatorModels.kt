package com.example.data.model

enum class PlatformCategory(
    val label: String,
    val shortLabel: String,
    val helperHint: String,
    val recommendedLimit: Int,
    val formats: List<String>,
    val bestTimes: List<String>
) {
    INSTAGRAM(
        label = "Instagram",
        shortLabel = "IG",
        helperHint = "Cocok untuk visual kuat, Reels cepat, dan Carousel yang bikin orang save.",
        recommendedLimit = 2200,
        formats = listOf("Reels", "Carousel", "Single Post", "Story"),
        bestTimes = listOf("08:00", "12:00", "19:00", "20:30")
    ),
    WHATSAPP(
        label = "WhatsApp",
        shortLabel = "WA",
        helperHint = "Hangat dan personal. Cocok untuk cerita harian, promo akrab, dan info Saluran.",
        recommendedLimit = 700,
        formats = listOf("Status WA", "Saluran (Channel)", "Broadcast / Chat"),
        bestTimes = listOf("07:30", "12:30", "17:30", "20:00")
    ),
    THREADS(
        label = "Threads",
        shortLabel = "Threads",
        helperHint = "Ngobrol santai, opini singkat, atau utas bersambung yang mengundang balasan.",
        recommendedLimit = 500,
        formats = listOf("Utas Tunggal", "Utas Bersambung", "Tanya Jawab"),
        bestTimes = listOf("09:00", "13:00", "18:30", "21:00")
    )
}

enum class ContentStage(
    val label: String,
    val description: String
) {
    IDEA("Baru Kepikiran", "Catat dulu biar nggak lupa"),
    DRAFTING("Lagi Digarap", "Sedang tulis naskah atau edit"),
    READY("Siap Posting", "Tinggal unggah sesuai jadwal"),
    PUBLISHED("Sudah Tayang", "Sudah dipublikasikan")
}

enum class ContentPillar(
    val label: String,
    val description: String
) {
    EDUKASI("Tips & Edukasi", "Beri ilmu praktis yang layak disimpan"),
    CERITA("Cerita & Relate", "Kisah nyata yang bikin audiens merasa nyambung"),
    HIBURAN("Hiburan & Tren", "Konten ringan, seru, atau ikut tren"),
    DISKUSI("Tanya & Diskusi", "Pancing komentar dan obrolan dua arah"),
    PROMOSI("Jualan Halus", "Kenalkan produk atau jasa tanpa terasa memaksa")
}

enum class PresetType(val label: String) {
    HOOK("Hook Pembuka"),
    CTA("Ajakan (CTA)"),
    HASHTAG("Paket Tagar")
}

enum class ThemeMode(val label: String, val subtitle: String) {
    SYSTEM("Ikuti Sistem", "Otomatis menyesuaikan pengaturan HP"),
    LIGHT("Mode Terang", "Bersih dan cerah untuk siang hari"),
    DARK("Mode Gelap", "Nyaman di mata saat merancang konten malam hari")
}

data class ProductionStep(
    val bit: Int,
    val label: String
)

val CreatorProductionSteps = listOf(
    ProductionStep(1, "Riset & cari referensi"),
    ProductionStep(2, "Tulis hook & naskah inti"),
    ProductionStep(4, "Siapkan foto, video, atau desain"),
    ProductionStep(8, "Edit & cek ejaan caption"),
    ProductionStep(16, "Pasang CTA, tagar & jadwal tayang")
)
