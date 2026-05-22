package rpg.model;

public class Warrior extends Character {
    // Constructor: Bymla data el Warrior (HP 3aly, Damage 3aly)
    public Warrior(String name) {
        super(name, 150, 20, 10, 0.10,
                "Tank (High HP). Special: FIRE SLASH");
    }

    @Override
    public String specialMove(Character target) {
        this.defending = false;
        resetCharge(); // Esta3ml el charge

        int damage = 45; // Fixed Damage 3aly
        String status = "";

        // Check law el 3ado sod
        if (target.isDefending()) {
            damage = (int)(damage * 0.10);
            target.defending = false;
            status = " (BLOCKED)";
        }

        target.takeDamage(damage);
        return name + " uses FLAMING SLASH for " + damage + status + " damage!";
    }
}