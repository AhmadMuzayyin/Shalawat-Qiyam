package com.qiyam.ustad.dev;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertTrue;

import java.io.DataInputStream;
import java.io.EOFException;
import java.io.FileInputStream;
import java.io.IOException;
import org.junit.Test;

public class ReadingSectionTest {

    /** Membaca tinggi gambar dari segmen Start Of Frame (SOF) pada file JPEG. */
    private static int jpegHeight(String assetFile) throws IOException {
        // Unit test Gradle berjalan dari folder modul app.
        try (DataInputStream in = new DataInputStream(new FileInputStream("src/main/assets/" + assetFile))) {
            if (in.readUnsignedByte() != 0xFF || in.readUnsignedByte() != 0xD8) {
                throw new IOException("Bukan file JPEG valid: " + assetFile);
            }
            while (true) {
                int prefix = in.readUnsignedByte();
                while (prefix != 0xFF) {
                    prefix = in.readUnsignedByte();
                }
                int marker = in.readUnsignedByte();
                while (marker == 0xFF) {
                    marker = in.readUnsignedByte();
                }
                if (marker == 0xD9 || marker == 0xDA) {
                    throw new EOFException("Header ukuran JPEG tidak ditemukan: " + assetFile);
                }
                if (marker == 0x01 || (marker >= 0xD0 && marker <= 0xD7)) {
                    continue;
                }
                int length = in.readUnsignedShort();
                if (isSofMarker(marker)) {
                    in.readUnsignedByte(); // precision
                    return in.readUnsignedShort();
                }
                in.skipBytes(length - 2);
            }
        }
    }

    private static boolean isSofMarker(int marker) {
        return (marker >= 0xC0 && marker <= 0xCF)
                && marker != 0xC4
                && marker != 0xC8
                && marker != 0xCC;
    }

    @Test
    public void menuFollowsReadingOrder() {
        assertArrayEquals(
                new ReadingSection[] {
                    ReadingSection.DIBA,
                    ReadingSection.LAQAD_JAAAKUM,
                    ReadingSection.THALAAL_BADRU,
                    ReadingSection.MAHALLUL_QIYAM,
                    ReadingSection.DOA
                },
                ReadingSection.values());
    }

    @Test
    public void everyPageExistsAndIsValidJpeg() throws IOException {
        assertTrue("PAGES tidak boleh kosong", ReadingSection.PAGES.length > 0);
        for (String assetFile : ReadingSection.PAGES) {
            int height = jpegHeight(assetFile);
            assertTrue(assetFile + " tinggi gambar tidak valid", height > 0);
        }
    }

    @Test
    public void everySectionPointsInsidePagesInOrder() throws IOException {
        int prevPageIndex = -1;
        int prevOffsetY = -1;
        for (ReadingSection section : ReadingSection.values()) {
            assertTrue(section + " pageIndex di luar batas",
                    section.pageIndex >= 0 && section.pageIndex < ReadingSection.PAGES.length);
            int height = jpegHeight(ReadingSection.PAGES[section.pageIndex]);
            assertTrue(section + " offsetY di luar gambar",
                    section.offsetY >= 0 && section.offsetY < height);
            assertTrue(section + " urutan posisi mundur",
                    section.pageIndex > prevPageIndex
                            || (section.pageIndex == prevPageIndex && section.offsetY > prevOffsetY));
            prevPageIndex = section.pageIndex;
            prevOffsetY = section.offsetY;
        }
    }
}
