# Qiyam — Aplikasi Bacaan Maulid

## Build APK (Signed Release)

### 1. Buat Keystore

```bash
# Tambahkan JDK ke PATH (jalankan sekali per sesi terminal)
export PATH="/usr/lib/jvm/java-25-openjdk/bin:$PATH"

keytool -genkeypair \
  -v \
  -storetype PKCS12 \
  -keystore qiyam-release.keystore \
  -alias qiyam \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000
```

Isi data yang diminta (nama, organisasi, dll). **Ingat password-nya!**

Pindahkan keystore ke folder android:

```bash
mv qiyam-release.keystore android/app/
```

> ⚠️ File keystore tidak masuk git. Simpan salinan keystore dan password-nya di luar laptop (misalnya password manager). Jika hilang, APK baru tidak bisa dipasang sebagai pembaruan APK lama; aplikasi lama harus dihapus dulu.

### 2. Isi Kredensial Signing

Buat file `android/keystore.properties` (tidak masuk git):

```properties
storeFile=qiyam-release.keystore
storePassword=PASSWORD_ANDA
keyAlias=qiyam
keyPassword=PASSWORD_ANDA
```

Ganti `PASSWORD_ANDA` dengan password dari langkah 1. Lokasi `storeFile` dihitung dari folder `android/app/`.

Tanpa file ini, build debug tetap berjalan, tetapi build rilis akan gagal dengan pesan yang menjelaskan apa yang kurang.

### 3. Build APK

Gradle 8.14.3 butuh JDK sampai versi 24, sedangkan Java bawaan sistem di mesin ini versi 25 dan tidak punya `javac`. Karena itu `JAVA_HOME` perlu diarahkan ke JDK 21:

```bash
cd android
JAVA_HOME=~/.jdks/jbr-21.0.11 ./gradlew assembleRelease
```

APK hasil build ada di:

```
android/app/build/outputs/apk/release/app-release.apk
```

### 4. Build AAB (untuk Play Store)

```bash
cd android
JAVA_HOME=~/.jdks/jbr-21.0.11 ./gradlew bundleRelease
```

Output:

```
android/app/build/outputs/bundle/release/app-release.aab
```

---

## Menu Bacaan

Daftar menu dan gambar tiap bacaan ada di `android/app/src/main/java/com/qiyam/ustad/dev/ReadingSection.java`.

Untuk menambah bacaan:

1. Letakkan gambarnya di `android/app/src/main/assets/`.
2. Tambahkan nama menunya di `android/app/src/main/res/values/strings.xml`.
3. Tambahkan satu entri di `ReadingSection.java`, sesuai urutan menu.

---

## Development

Buka folder `android/` di Android Studio, atau pasang ke emulator lewat terminal:

```bash
cd android
JAVA_HOME=~/.jdks/jbr-21.0.11 ./gradlew installDebug
```
