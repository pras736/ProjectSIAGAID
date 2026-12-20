# Checklist Penerapan Fitur — SIAGA ID (`com.example.project_prasetio`)

Dokumen ini merangkum hasil pengecekan seluruh proyek terhadap daftar komponen dan fitur yang diminta.

## Ringkasan Status

| No | Fitur / Komponen | Status | Lokasi / Keterangan Singkat |
| --- | --- | --- | --- |
| 1 | Toolbar | Masih Sebagian | Baru ada `MaterialToolbar` di `fragment_bantuan.xml`; layar lain memakai `LinearLayout` |
| 2 | SplashScreen & hubungkan ke Login | Sudah Dibuat | `SplashActivity.kt`, `activity_splash.xml`, `AndroidManifest.xml` |
| 3 | SharedPreferences `isLogin` saat autentikasi berhasil | Sudah Dibuat | `SharedPrefManager.kt`, `LoginActivity.kt` |
| 4 | Auto-login dari SplashScreen saat aplikasi dibuka kembali | Sudah Dibuat | `SplashActivity.kt` (`checkLoginStatus()`) |
| 5 | Bottom Navigation | Sudah Dibuat | `activity_main.xml`, `bottom_nav_menu.xml`, `MainActivity.kt` |
| 6 | ListView (Simple List Item) | Sudah Dibuat | `BantuanFragment.kt`, `fragment_bantuan.xml` (`SimpleAdapter` + `simple_list_item_2`) |
| 7 | ListView (Custom Adapter) | Belum Dibuat | Diganti `RecyclerView` (`PanduanAdapter.kt`); belum ada `ListView` custom adapter |
| 8 | Chip Group | Belum Dibuat | Tidak ada `ChipGroup` / `Chip` di layout maupun Kotlin (hanya sisa resource warna/drawable) |
| 9 | `bg_header_wafe` | Sudah Dibuat | `bg_header_wafe.xml` dipakai di `fragment_home.xml` & `fragment_tutorial_1..3.xml` |
| 10 | Grid Layout | Sudah Dibuat | `androidx.gridlayout.widget.GridLayout` di `fragment_home.xml` |
| 11 | Tutorial Screen | Sudah Dibuat | `TutorialActivity.kt`, `activity_tutorial.xml`, `TutorialPagerAdapter.kt`, `Tutorial1..3Fragment` |
| 12 | TabLayout | Sudah Dibuat | `fragment_panduan.xml` (`PanduanFragment.kt`) & `fragment_tas_siaga.xml` (`TasSiagaFragment.kt`) |
| 13 | RecyclerView | Sudah Dibuat | `PanduanFragment.kt`, `KartuFragment.kt`, `TasSiagaFragment.kt` |
| 14 | Room Database | Sudah Dibuat | `AppDatabase.kt`, `MedicalDao.kt`, `MedicalProfile.kt`, `EmergencyContact.kt` |
| 15 | REST API menggunakan Supabase | Sudah Dibuat | `SupabaseClient.kt`, `SupabaseApiService.kt`, `PanduanCacheManager.kt`, `TasSiagaFragment.kt` |

---

## Sudah Dibuat

- [x] **SplashScreen & terhubung ke Login**
  - `app/src/main/java/com/example/project_prasetio/SplashActivity.kt` & `app/src/main/res/layout/activity_splash.xml` terdaftar sebagai `LAUNCHER` di `app/src/main/AndroidManifest.xml`.
  - Setelah jeda 2 detik, mengarahkan ke `TutorialActivity` (bila belum pernah dilihat) atau ke `LoginActivity` (`app/src/main/java/com/example/project_prasetio/LoginActivity.kt`).

- [x] **SharedPreferences `isLogin` saat autentikasi berhasil**
  - Dikelola di `app/src/main/java/com/example/project_prasetio/SharedPrefManager.kt` dengan key `"isLogin"`.
  - Disimpan melalui `prefManager.saveLoginSession(usernameInput)` di `LoginActivity.kt` ketika validasi login berhasil.

- [x] **Auto-login dari SplashScreen saat aplikasi dibuka kembali**
  - Pada `SplashActivity.kt` (`checkLoginStatus()`), jika `prefManager.isTutorialSeen` bernilai `true` dan `prefManager.isLogin` bernilai `true`, aplikasi langsung menuju `MainActivity` (`app/src/main/java/com/example/project_prasetio/MainActivity.kt`) tanpa melewati layar login.

- [x] **Bottom Navigation**
  - Diterapkan pada `app/src/main/res/layout/activity_main.xml`, `app/src/main/res/menu/bottom_nav_menu.xml`, dan `MainActivity.kt` dengan 3 menu utama: **Beranda**, **Kartu Saya**, dan **Panduan**.

- [x] **ListView (Simple List Item)**
  - Diterapkan pada `app/src/main/res/layout/fragment_bantuan.xml` dan `app/src/main/java/com/example/project_prasetio/fragment/BantuanFragment.kt` menggunakan `SimpleAdapter` dengan `android.R.layout.simple_list_item_2` untuk daftar Nomor Penting Darurat Indonesia.

- [x] **`bg_header_wafe`**
  - Drawable `app/src/main/res/drawable/bg_header_wafe.xml` sudah dibuat dan aktif dipakai pada `app/src/main/res/layout/fragment_home.xml` serta `fragment_tutorial_1.xml`, `fragment_tutorial_2.xml`, dan `fragment_tutorial_3.xml`.

- [x] **Grid Layout**
  - Menggunakan `androidx.gridlayout.widget.GridLayout` (2 kolom × 3 baris) di `app/src/main/res/layout/fragment_home.xml` untuk 6 kartu panggilan cepat nomor darurat (112, Ambulans 118/119, Pemadam 113, Polisi 110, BPBD 117, Basarnas 115).

- [x] **Tutorial Screen**
  - Menggunakan `ViewPager2`, `DotsIndicator`, dan 3 slide fragment pada `app/src/main/java/com/example/project_prasetio/tutorial/TutorialActivity.kt`, `app/src/main/res/layout/activity_tutorial.xml`, `TutorialPagerAdapter.kt`, serta `Tutorial1Fragment`–`Tutorial3Fragment`.

- [x] **TabLayout**
  - `app/src/main/res/layout/fragment_panduan.xml` & `PanduanFragment.kt` (filter kategori panduan).
  - `app/src/main/res/layout/fragment_tas_siaga.xml` & `TasSiagaFragment.kt` (filter kategori perlengkapan tas siaga).

- [x] **RecyclerView**
  - `PanduanFragment.kt` + `app/src/main/java/com/example/project_prasetio/adapter/PanduanAdapter.kt`
  - `KartuFragment.kt` + `app/src/main/java/com/example/project_prasetio/adapter/EmergencyContactAdapter.kt`
  - `TasSiagaFragment.kt` + `app/src/main/java/com/example/project_prasetio/adapter/TasSiagaAdapter.kt`

- [x] **Room Database**
  - `app/src/main/java/com/example/project_prasetio/database/AppDatabase.kt`, `MedicalDao.kt`, `model/MedicalProfile.kt`, dan `model/EmergencyContact.kt` untuk penyimpanan dan CRUD lokal Kartu Medis serta Kontak Darurat.

- [x] **REST API menggunakan Supabase**
  - Konfigurasi Retrofit + OkHttp + `SUPABASE_URL`/`SUPABASE_KEY` di `app/build.gradle.kts`, `network/SupabaseClient.kt`, dan `network/SupabaseApiService.kt`.
  - Terhubung ke 2 tabel: `panduan_darurat` (`GET` + cache luring di `network/PanduanCacheManager.kt`) dan `tas_siaga_items` (CRUD penuh `GET`, `POST`, `PATCH`, `DELETE` di `TasSiagaFragment.kt` & `TasSiagaBottomSheetDialogFragment.kt`).

---

## Belum Dibuat / Masih Sebagian

- [ ] **Chip Group (Belum Dibuat)**
  - Tidak ada komponen `com.google.android.material.chip.ChipGroup` maupun `Chip` di seluruh layout XML dan kode Kotlin.
  - Saat ini hanya tersisa resource lama yang belum terpasang (`app/src/main/res/color/chip_background_selector.xml`, `app/src/main/res/drawable/bg_chip_selected.xml`, dan `dimens.xml`), karena filter kategori seluruhnya menggunakan `TabLayout`.

- [ ] **ListView Custom Adapter (Belum Dibuat)**
  - Saat ini baru tersedia `ListView` dengan **Simple List Item** (`SimpleAdapter` + `android.R.layout.simple_list_item_2`) di `BantuanFragment.kt`.
  - Komentar di `MainActivity.kt` masih menyebut `PanduanFragment (Custom Adapter ListView)`, namun implementasi aslinya di `fragment_panduan.xml` dan `PanduanAdapter.kt` sudah menggunakan `RecyclerView.Adapter`, sehingga belum ada `ListView` yang memakai Custom Adapter (`BaseAdapter`/`ArrayAdapter` custom).

- [ ] **Toolbar (Masih Sebagian — baru di 1 halaman)**
  - `MaterialToolbar` baru diterapkan di `app/src/main/res/layout/fragment_bantuan.xml` (`toolbarBantuan`).
  - Halaman lain (`MainActivity`, `HomeFragment`, `KartuFragment`, `PanduanFragment`, `DetailFragment`, `TasSiagaFragment`, `EditKartuMedisFragment`, `RescuerFragment`) masih memakai `LinearLayout` biasa sebagai header dan belum menggunakan widget `Toolbar` / `MaterialToolbar` maupun `setSupportActionBar(...)`.
