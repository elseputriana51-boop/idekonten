package com.example.data.catalog

import com.example.data.model.ContentPillar
import com.example.data.model.PlatformCategory

data class HookSuggestion(
    val id: String,
    val category: String,
    val hookText: String,
    val bestFor: PlatformCategory,
    val tip: String
)

data class ContentTemplate(
    val id: String,
    val name: String,
    val platform: PlatformCategory,
    val format: String,
    val pillar: ContentPillar,
    val hookExample: String,
    val bodyOutline: String,
    val ctaExample: String,
    val visualTip: String
)

data class StarterSnippet(
    val label: String,
    val text: String
)

object CreatorInspirationCatalog {
    val hookCategories = listOf(
        "Semua",
        "Bikin Penasaran",
        "Tips & Edukasi",
        "Cerita Nyata",
        "Pancing Diskusi",
        "Jualan Halus"
    )

    val hooks = listOf(
        HookSuggestion(
            id = "h1",
            category = "Bikin Penasaran",
            hookText = "Baru sadar hal kecil ini yang bikin konten sepi penonton...",
            bestFor = PlatformCategory.INSTAGRAM,
            tip = "Lanjutkan dengan 1 masalah utama lalu beri solusinya di slide atau detik ke-5."
        ),
        HookSuggestion(
            id = "h2",
            category = "Tips & Edukasi",
            hookText = "3 langkah simpel yang bisa langsung kamu praktikkan hari ini:",
            bestFor = PlatformCategory.INSTAGRAM,
            tip = "Bagus untuk Carousel 5 slide agar orang menekan tombol Save."
        ),
        HookSuggestion(
            id = "h3",
            category = "Cerita Nyata",
            hookText = "Jujur, dulu aku sempat hampir nyerah gara-gara...",
            bestFor = PlatformCategory.WHATSAPP,
            tip = "Cocok untuk Status WA beruntun (3 foto/teks) supaya pembaca merasa dekat."
        ),
        HookSuggestion(
            id = "h4",
            category = "Pancing Diskusi",
            hookText = "Menurut kalian, masih relevan nggak sih cara ini di tahun sekarang?",
            bestFor = PlatformCategory.THREADS,
            tip = "Tambahkan 2 sudut pandang singkat agar orang terpancing membalas utasmu."
        ),
        HookSuggestion(
            id = "h5",
            category = "Jualan Halus",
            hookText = "Banyak yang nanya di DM kenapa hasilnya bisa rapi kayak gini, ini rahasianya:",
            bestFor = PlatformCategory.WHATSAPP,
            tip = "Tutup dengan ajakan balas pesan langsung tanpa terkesan hard-selling."
        ),
        HookSuggestion(
            id = "h6",
            category = "Bikin Penasaran",
            hookText = "Jangan lakukan 2 kebiasaan ini sebelum mulai bikin konten:",
            bestFor = PlatformCategory.INSTAGRAM,
            tip = "Cocok untuk Reels 15–30 detik dengan teks besar di awal video."
        ),
        HookSuggestion(
            id = "h7",
            category = "Pancing Diskusi",
            hookText = "Unpopular opinion: kualitas ide jauh lebih penting daripada alat mahal.",
            bestFor = PlatformCategory.THREADS,
            tip = "Kalimat pembuka tegas di Threads membantu menaikkan interaksi komentar."
        ),
        HookSuggestion(
            id = "h8",
            category = "Cerita Nyata",
            hookText = "Catatan kecil dari balik layar hari ini yang jarang aku ceritakan...",
            bestFor = PlatformCategory.WHATSAPP,
            tip = "Pas untuk Status WA malam hari atau update Saluran WhatsApp."
        ),
        HookSuggestion(
            id = "h9",
            category = "Tips & Edukasi",
            hookText = "Simpan dulu biar nanti pas butuh nggak bingung nyari:",
            bestFor = PlatformCategory.INSTAGRAM,
            tip = "Efektif untuk daftar checklist, rekomendasi alat, atau rangkuman materi."
        ),
        HookSuggestion(
            id = "h10",
            category = "Jualan Halus",
            hookText = "Kemarin ada pelanggan yang cerita masalah ini, ternyata solusinya sesederhana...",
            bestFor = PlatformCategory.WHATSAPP,
            tip = "Gunakan testimoni atau studi kasus nyata di Broadcast/Status WA."
        )
    )

    val templates = listOf(
        ContentTemplate(
            id = "t1",
            name = "Carousel Edukasi 5 Slide",
            platform = PlatformCategory.INSTAGRAM,
            format = "Carousel",
            pillar = ContentPillar.EDUKASI,
            hookExample = "3 kesalahan sepele yang sering bikin hasil nggak maksimal",
            bodyOutline = "Slide 1: Judul besar + masalah yang relate\nSlide 2: Kesalahan #1 & cara benarnya\nSlide 3: Kesalahan #2 & cara benarnya\nSlide 4: Kesalahan #3 & contoh nyata\nSlide 5: Rangkuman singkat + ajakan simpan",
            ctaExample = "Simpan postingan ini biar gampang dicek lagi nanti!",
            visualTip = "Pakai font tebal di Slide 1, latar bersih kontras tinggi, maks 20 kata per slide."
        ),
        ContentTemplate(
            id = "t2",
            name = "Reels Tips Cepat 30 Detik",
            platform = PlatformCategory.INSTAGRAM,
            format = "Reels",
            pillar = ContentPillar.EDUKASI,
            hookExample = "Stop scroll! Ini cara cepat beresin masalah ini cuma dalam 1 menit:",
            bodyOutline = "0–3 dtk: Hook + teks judul di tengah layar\n3–15 dtk: Tunjukkan masalah lalu langkah #1 & #2\n15–25 dtk: Hasil akhir before-after\n25–30 dtk: Penutup singkat & ajakan komentar",
            ctaExample = "Mau part 2? Tulis \"MAU\" di kolom komentar ya!",
            visualTip = "Potong jeda napas saat editing, pakai subtitle jelas di area aman tengah."
        ),
        ContentTemplate(
            id = "t3",
            name = "Status WA Storytelling 3 Part",
            platform = PlatformCategory.WHATSAPP,
            format = "Status WA",
            pillar = ContentPillar.CERITA,
            hookExample = "Pagi ini kejadian lucu sekaligus jadi pelajaran penting buat aku...",
            bodyOutline = "Status 1 (Foto aktivitas): Ceritakan awal kejadiannya secara santai.\nStatus 2 (Teks latar polos): Masalah atau plot twist yang muncul.\nStatus 3 (Foto hasil/solusi): Pelajaran yang bisa diambil + tawaran ngobrol.",
            ctaExample = "Kamu pernah ngalamin hal yang sama juga? Balas status ini ya!",
            visualTip = "Hindari teks terlalu panjang dalam 1 slide Status WA agar nyaman dibaca dalam 5 detik."
        ),
        ContentTemplate(
            id = "t4",
            name = "Broadcast / Saluran Promo Akrab",
            platform = PlatformCategory.WHATSAPP,
            format = "Broadcast / Chat",
            pillar = ContentPillar.PROMOSI,
            hookExample = "Halo kak, izin berbagi kabar baik khusus minggu ini ya...",
            bodyOutline = "1. Sapa dengan ramah & sebutkan manfaat utama (bukan sekadar daftar harga).\n2. Ceritakan siapa yang paling cocok pakai produk/jasa ini.\n3. Beri info stok/waktu terbatas secara jujur.",
            ctaExample = "Kalau mau tanya-tanya dulu santai aja, tinggal balas pesan ini ya kak.",
            visualTip = "Gunakan paragraf pendek (1–2 kalimat per baris) agar enak dibaca di layar HP."
        ),
        ContentTemplate(
            id = "t5",
            name = "Utas Threads Opini & Pengalaman",
            platform = PlatformCategory.THREADS,
            format = "Utas Bersambung",
            pillar = ContentPillar.DISKUSI,
            hookExample = "Hal yang baru aku pahami setelah konsisten 6 bulan berkarya:",
            bodyOutline = "Post 1 (Utama): Pernyataan jujur + pancingan rasa penasaran.\nPost 2: Poin pertama + cerita singkat.\nPost 3: Poin kedua yang sering dilupakan orang.\nPost 4: Kesimpulan singkat + pertanyaan balik ke pembaca.",
            ctaExample = "Kalau versi kamu sendiri gimana? Share di balasan yuk!",
            visualTip = "Jaga tiap bagian di bawah 350–500 karakter supaya tetap ringkas dan ritmis."
        ),
        ContentTemplate(
            id = "t6",
            name = "Threads Tanya Jawab Singkat",
            platform = PlatformCategory.THREADS,
            format = "Tanya Jawab",
            pillar = ContentPillar.HIBURAN,
            hookExample = "Satu pertanyaan random tapi seru: tim kerja pagi sunyi atau lembur malam ditemani kopi?",
            bodyOutline = "Tulis 1 pertanyaan ringan yang dekat dengan keseharian audiensmu, lalu tambahkan jawaban versimu sendiri di baris bawah.",
            ctaExample = "Tulis tim kamu + alasannya di bawah ya!",
            visualTip = "Balas komentar pertama dalam 15 menit awal untuk memancing algoritma diskusi."
        )
    )

    val starterCtas = listOf(
        StarterSnippet("Simpan Konten (IG)", "Simpan dulu postingan ini biar nggak lupa saat butuh nanti!"),
        StarterSnippet("Komentar Kata Kunci (IG)", "Ketik \"INFO\" di komentar kalau kamu mau dibagikan detailnya."),
        StarterSnippet("Balas Status WA", "Pernah ngalamin juga? Balas status ini ya, kita ngobrol!"),
        StarterSnippet("Tanya via Chat (WA)", "Mau konsultasi santai dulu? Tinggal balas pesan ini ya kak."),
        StarterSnippet("Pancing Opini (Threads)", "Setuju atau punya pengalaman beda? Tulis di balasan yuk!")
    )

    val starterHashtags = listOf(
        StarterSnippet("Konten Kreator Umum", "#KontenKreator #TipsKonten #BelajarBareng #IdeKonten #KreatorIndonesia"),
        StarterSnippet("Edukasi & Produktivitas", "#TipsHarian #Produktif #SelfImprovementID #BelajarSetiapHari"),
        StarterSnippet("Bisnis & UMKM", "#UMKMIndonesia #TipsBisnis #JualanOnline #CeritaUsaha #BrandingLokal")
    )
}
