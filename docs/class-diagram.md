# Diagram Kelas — Animal War

```mermaid
classDiagram
    class Attackable {
        <<interface>>
    }
    class Upgradable {
        <<interface>>
    }
    class SpecialAbility {
        <<interface>>
    }
    class Animal {
        <<abstract>>
    }
    class MeleeAnimal {
        <<abstract>>
    }
    class RangedAnimal {
        <<abstract>>
    }
    class HeavyAnimal {
        <<abstract>>
    }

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

    SpecialAbility <|.. Ayam
    SpecialAbility <|.. Harimau
    SpecialAbility <|.. Godzilla
    SpecialAbility <|.. Landak
    SpecialAbility <|.. Monyet
    SpecialAbility <|.. Naga
    SpecialAbility <|.. KuraKura
    SpecialAbility <|.. Badak
    SpecialAbility <|.. Centaur

    Base *-- Turret
    GameController --> BattleLane
    GameController --> Base
    GameController --> MoneyExp
    GameController --> EnemyAIController
    EnemyAIController ..> UnitFactory
    UnitFactory ..> Animal
    GameFrame --> GameController
    GameFrame *-- GamePanel
    GameFrame *-- HUDPanel
    GameFrame *-- UnitCard
```

`Animal` berisi state dan perilaku yang dipakai semua hewan. Tiga kelas role
menambahkan aturan dasar melee, ranged, dan heavy. Kelas hewan konkret mengubah
`attack()` atau `takeDamage()` sesuai kemampuannya.

`BattleLane` mengatur pergerakan dan serangan. `GameController` menghubungkan
model pertandingan, sementara `GameFrame` menampilkan game dan menerima input.
