# Animal War — 2D Strategy Battle Game

Tugas Akhir Pemrograman Berorientasi Objek (PBO) — Semester 3  
**Stack:** Java 21, Swing, Java2D, Maven

---

## 1. Deskripsi Game

**Animal War** adalah game strategi pertarungan dua markas horizontal (*battle lane*) yang terinspirasi dari mekanisme *Age of War*. Dua markas (Player Base dan Enemy Base) saling berhadapan. Pemain mengerahkan pasukan hewan khas Indonesia untuk menyerang markas musuh, sementara kecerdasan buatan (Enemy AI) secara otomatis mengelola ekonomi dan mengerahkan pasukannya.

- Setiap unit bergerak otomatis di jalur pertempuran, bertarung jika musuh berada dalam jangkauan, dan memberikan hadiah Gold serta EXP saat dikalahkan.
- Markas memiliki pertahanan Turret terintegrasi yang otomatis menembak unit terdekat dalam jangkauannya.
- Kumpulkan EXP untuk melakukan **Upgrade Base** membuka era baru dengan hewan-hewan yang lebih kuat.
- Hancurkan markas musuh untuk memenangkan permainan!

---

## 2. Cara Menjalankan

### Jalankan versi terbaru

Setiap kali source code berubah, jalankan `run-game.cmd` dari folder proyek
(bisa dengan klik dua kali). Script ini mengompilasi source terbaru, menyalin
aset, memperbarui JAR, lalu membuka game. Script membutuhkan JDK 21.

```powershell
.\run-game.cmd
```

Tutup jendela game yang sedang terbuka sebelum menjalankan script lagi agar
hanya ada satu jendela game.

### Opsi A — Menggunakan Maven Wrapper (Direkomendasikan)

Proyek ini sudah dilengkapi dengan Maven Wrapper (`mvnw` / `mvnw.cmd`). Cukup buka terminal di folder proyek:

**Windows (PowerShell / Command Prompt):**
```powershell
# Build executable JAR
.\mvnw.cmd clean package

# Jalankan game dari JAR
java -jar target/animal-war-1.0.0.jar
```

**Linux / macOS:**
```bash
./mvnw clean package
java -jar target/animal-war-1.0.0.jar
```

---

### Opsi B — Kompilasi Manual (Tanpa Maven)

Jika Maven belum terpasang di sistem:

```powershell
# Kompilasi source code
$sources = Get-ChildItem src\main\java -Recurse -Filter *.java | ForEach-Object FullName
New-Item -ItemType Directory -Path target\classes -Force | Out-Null
javac --release 21 -encoding UTF-8 -d target\classes $sources
Copy-Item src\main\resources\* target\classes -Recurse -Force

# Jalankan aplikasi Swing
java -cp target\classes lamana.Main
```

### GUI dan aset

Layar game menampilkan arena yang mengikuti ukuran jendela, markas dan HP kedua tim,
antrean spawn, resource, serta kartu pasukan lengkap dengan statistik dan ability.
Simulasi berjalan pada kecepatan tetap 0.5×. Gunakan **Jeda/Lanjutkan**,
**Mulai ulang**, dan pilihan kesulitan AI untuk mencoba mekanik pertandingan.

Semua gambar game berada di `src/main/resources/assets/`. Kode membaca latar,
sprite sheet unit, markas, turret, dan ikon tombol dari lokasi berikut:

| Aset | Lokasi resource |
|------|-----------------|
| Latar arena | `assets/background/bg real.png` |
| Animasi unit | `assets/units/<nama-hewan>/{jalan,serang,mati,spawn}.png` |
| Markas | `assets/buildings/player-base-{1,2,3}.png`, `enemy-base-{1,2,3}.png` |
| Turret | `assets/buildings/turret.png` |
| Tombol | `assets/ui/buttons/` |

Setiap folder hewan berisi sprite sheet horizontal empat frame untuk aksi
`jalan`, `serang`, `mati`, dan `spawn`. GUI memilih animasi dari aksi unit di
battle lane; margin transparan tiap frame dipotong agar ukuran hewan tetap pas.
Animasi berjalan saat game aktif dan berhenti saat dijeda.

Semua gambar yang dirujuk oleh kode harus tersedia pada lokasi tersebut.

---

## 3. Daftar Unit

Game memiliki sembilan jenis unit dalam tiga era:

| Era | Hewan | Tipe Role | Kemampuan Khusus (*Polymorphic Trait*) |
|:---:|-------|:---------:|----------------------------------------|
| **1** | 🐓 **Ayam** | Melee | **Double Strike:** Peluang 20% melakukan serangan ganda. |
| **1** | 🦔 **Landak** | Ranged | **Quill Range +1:** Jangkauan efektif serangan bertambah +1 unit jarak. |
| **1** | 🐢 **Kura-kura** | Heavy | **Hard Shell:** Reduksi kerusakan masuk flat 20% (`takeDamage` override). |
| **2** | 🐆 **Harimau** | Melee | **Critical Claws:** Peluang 30% menghasilkan kerusakan ganda (2.0x DMG). |
| **2** | 🐒 **Monyet** | Ranged | **Banana Splash:** Serangan mengenai target utama dan unit di belakangnya. |
| **2** | 🦏 **Badak** | Heavy | **Horn Knockback:** Mendorong mundur unit lawan sejauh 1 slot jarak. |
| **3** | Godzilla | Melee | **Atomic Breath:** Menyerang juga musuh lain dalam radius 2 unit dari target. |
| **3** | Naga | Ranged | **Fireball:** Damage 1,5 kali lipat terhadap unit Heavy. |
| **3** | Centaur | Heavy | **Executioner Strike:** Damage bertambah 50% jika HP target di bawah 30%. |

---

## 4. Konsep OOP di Proyek

```mermaid
classDiagram
    Attackable <|.. Animal
    Attackable <|.. Base
    Upgradable <|.. Base
    Animal <|-- MeleeAnimal
    Animal <|-- RangedAnimal
    Animal <|-- HeavyAnimal
    MeleeAnimal <|-- Ayam
    MeleeAnimal <|-- Harimau
    MeleeAnimal <|-- Godzilla
    RangedAnimal <|-- Landak
    RangedAnimal <|-- Monyet
    RangedAnimal <|-- Naga
    HeavyAnimal <|-- KuraKura
    HeavyAnimal <|-- Badak
    HeavyAnimal <|-- Centaur
```

- **Abstraksi:** `Animal` menyimpan data dan perilaku umum hewan. `Attackable` menetapkan operasi yang dimiliki unit dan markas.
- **Pewarisan:** `MeleeAnimal`, `RangedAnimal`, dan `HeavyAnimal` mewarisi `Animal`; tiap hewan mewarisi salah satu role tersebut.
- **Enkapsulasi:** data seperti HP dan uang disimpan sebagai field `private`, lalu diubah melalui method kelasnya.
- **Polimorfisme:** `BattleLane` memanggil `attack()` pada hewan. Implementasi yang berjalan mengikuti jenis hewannya, seperti serangan area Godzilla atau bonus damage Naga terhadap unit Heavy.
- **Interface:** `Base` mengimplementasikan `Attackable` dan `Upgradable`; setiap hewan juga mengimplementasikan `SpecialAbility` untuk menyediakan nama kemampuannya.

Rincian kelas dan kemampuannya ada di [docs/mapping-oop.md](docs/mapping-oop.md).
Diagram lengkap ada di [docs/class-diagram.md](docs/class-diagram.md).

---

## 5. Struktur Proyek

```
src/main/java/lamana/
├── Main.java
├── contract/       (Attackable, Upgradable, SpecialAbility)
├── model/          (Animal, Base, Turret, MoneyExp, BattleLane)
├── factory/        (UnitFactory)
├── controller/     (GameController)
├── ai/             (EnemyAIController, EnemyDifficulty)
├── audio/          (BackgroundMusic)
└── view/           (GameFrame, GamePanel, GameArt, HUD dan kartu unit)
```
