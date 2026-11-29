package lamana.model.animal.heavy;

import lamana.contract.SpecialAbility;

public class KuraKura extends HeavyAnimal implements SpecialAbility {

    public KuraKura() {
        super("Kura-kura", 220, 10, 2, 50, 18, 15, 1);
    }

    @Override
    public void takeDamage(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("Damage harus > 0.");
        int effectiveDmg = Math.max(1, (int)(amount * 0.80));
        super.takeDamage(effectiveDmg);
    }

    @Override
    public String getAbilityName() {
        return "Hard Shell (dmg -20%)";
    }
}
