# Pemetaan OOP — Animal War

Dokumen ini merangkum konsep OOP yang terlihat langsung di source code proyek.

## Hubungan Kelas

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

## Empat Konsep OOP

| Konsep | Contoh di proyek |
|---|---|
| Abstraksi | `Animal` adalah kelas abstrak untuk data dan perilaku bersama unit. `Attackable` mendefinisikan operasi yang dimiliki hewan dan markas. |
| Pewarisan | `MeleeAnimal`, `RangedAnimal`, dan `HeavyAnimal` mewarisi `Animal`. Kelas hewan konkret mewarisi role yang sesuai. |
| Enkapsulasi | Field penting seperti HP, level, uang, dan EXP bersifat `private`. Perubahan state dilakukan melalui method, misalnya `takeDamage`, `upgrade`, dan `spendMoney`. |
| Polimorfisme | `BattleLane` memanggil `attack()` pada unit. Implementasi subclass menentukan serangannya, tanpa `BattleLane` memilih perilaku berdasarkan nama hewan. |

## Interface

- `Attackable` digunakan oleh `Animal` dan `Base` agar keduanya dapat menerima serangan.
- `Upgradable` diterapkan oleh `Base` untuk operasi peningkatan level.
- `SpecialAbility` diterapkan oleh hewan agar UI dapat menampilkan nama kemampuannya.

## Hewan dan Kemampuannya

| Role | Kelas | Kemampuan |
|---|---|---|
| Melee | `Ayam` | Peluang 20% menyerang dua kali. |
| Melee | `Harimau` | Peluang 30% memberi damage dua kali lipat. |
| Melee | `Godzilla` | Menyerang musuh lain dalam radius 2 unit dari target. |
| Ranged | `Landak` | Jangkauan serangan bertambah 1 unit. |
| Ranged | `Monyet` | Memberi setengah damage ke satu musuh di belakang target utama. |
| Ranged | `Naga` | Memberi 1,5 kali damage terhadap unit `HeavyAnimal`. |
| Heavy | `KuraKura` | Mengurangi damage masuk 20%, dengan minimum 1 damage. |
| Heavy | `Badak` | Mendorong unit lawan sejauh 1 unit setelah menyerang. |
| Heavy | `Centaur` | Memberi tambahan 50% damage jika HP target di bawah 30%. |

`UnitFactory` juga memiliki dua method `create` dengan parameter berbeda: satu membuat satu unit, satu membuat beberapa unit. Ini contoh *method overloading*.
