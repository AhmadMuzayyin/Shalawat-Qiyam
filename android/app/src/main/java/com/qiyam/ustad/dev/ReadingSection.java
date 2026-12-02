package com.qiyam.ustad.dev;

import androidx.annotation.StringRes;

/**
 * Daftar pintasan menu utama menuju bagian tertentu pada rangkaian halaman bacaan.
 *
 * Seluruh halaman ({@link #PAGES}) ditampilkan menyambung menjadi satu kesatuan,
 * dan setiap entri menu mengarahkan tampilan ke halaman serta posisi awal bacaan terkait.
 */
enum ReadingSection {
    DIBA(R.string.menu_diba, 0, 0),
    LAQAD_JAAAKUM(R.string.menu_laqad_jaaakum, 1, 0),
    THALAAL_BADRU(R.string.menu_thalaal_badru, 2, 0),
    MAHALLUL_QIYAM(R.string.menu_mahallul_qiyam, 4, 0),
    DOA(R.string.menu_doa, 6, Cuts.DOA_START);

    /** Urutan lengkap seluruh halaman bacaan di assets, dari awal sampai akhir. */
    static final String[] PAGES = {
        "1.jpg",
        "2.jpg",
        "3.jpg",
        "4.jpg",
        "5.jpg",
        "6.jpg",
        "7.jpg",
        "8.jpg"
    };

    @StringRes
    final int titleRes;
    final int pageIndex;
    final int offsetY;

    ReadingSection(@StringRes int titleRes, int pageIndex, int offsetY) {
        this.titleRes = titleRes;
        this.pageIndex = pageIndex;
        this.offsetY = offsetY;
    }

    /** Posisi awal bagian di dalam satu gambar yang memuat dua bacaan. Hitung ulang jika gambar diganti. */
    static final class Cuts {
        static final int DOA_START = 1309;

        private Cuts() {
        }
    }
}
