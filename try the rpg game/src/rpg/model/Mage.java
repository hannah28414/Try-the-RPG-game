package rpg.model;

public class Mage extends Character {
    public Mage(String name) {
        super(name, 80, 25, 2, 0.20,
                "High Dmg. Special: FIREBALL (Ignores Armor)");
    }

    @Override
    public String specialMove(Character target) {
        this.defending = false;
        resetCharge();

        int damage = 55;
        String status = " (Ignores Armor)";

        // El Mage bytgahl el Block (Ignores Defense) - Heta momayza
        if (target.isDefending()) {
            damage = (int)(damage * 0.10); // Laken law shield, brdo bysod
            target.defending = false;
            status = " (BLOCKED)";
        }

        target.takeDamage(damage);
        return name + " casts ULTIMATE FIREBALL for " + damage + status + " damage!";
    }
}