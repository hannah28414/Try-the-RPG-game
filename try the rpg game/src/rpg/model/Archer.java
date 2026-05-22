package rpg.model;

public class Archer extends Character {
    public Archer(String name) {
        super(name, 100, 18, 5, 0.40, // 40% Crit Chance!
                "Sniper (High Crit). Special: FIRE ARROW");
    }

    @Override
    public String specialMove(Character target) {
        this.defending = false;
        resetCharge();

        int damage = 35; // Damage motawset
        String status = "";

        if (target.isDefending()) {
            damage = (int)(damage * 0.10);
            target.defending = false;
            status = " (BLOCKED)";
        }

        target.takeDamage(damage);
        return name + " fires a BLAZING ARROW for " + damage + status + " damage!";
    }
}