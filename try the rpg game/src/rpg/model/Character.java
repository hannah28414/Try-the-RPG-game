package rpg.model;

// Mfeesh imports hena 3shan bnstkhdm basic Java types (String, int, boolean)

public abstract class Character {
    protected String name;
    protected int hp;
    protected int maxHp;
    protected int attackPower;
    protected int defense;
    protected double critChance;
    protected boolean defending = false;
    protected int potions = 3;

    protected int charge = 0;
    public static final int MAX_CHARGE = 3;
    protected String description;

    // Constructor: Bybniii el character bel data bta3to
    public Character(String name, int hp, int attackPower, int defense, double critChance, String description) {
        this.name = name;
        this.hp = hp;
        this.maxHp = hp;
        this.attackPower = attackPower;
        this.defense = defense;
        this.critChance = critChance;
        this.description = description;
    }

    // Hena el darb el 3ady
    public String attack(Character target) {
        this.defending = false; // Law knt daf3 sheel el shield
        addCharge(); // Zwd el charge 1

        int damage = this.attackPower;
        boolean isCrit = false;

        // E7tmal eno ydrb darba 7lwa (Crit)
        if (Math.random() < this.critChance) {
            damage = (int)(damage * 1.5);
            isCrit = true;
        }

        boolean wasBlocked = false;
        // Law el 3ado rafe3 el shield, el damage by2l gdan
        if (target.defending) {
            damage = (int)(damage * 0.10);
            target.defending = false; // El shield byro7 b3d awl darba
            wasBlocked = true;
        } else {
            damage -= target.defense; // Law msh rafe3, n2s el defense el 3ady
        }

        if (damage < 0) damage = 0; //Makes sure damage can’t be less than zero.
        target.takeDamage(damage); // Na2s health el 3ado

        String status = "";
        if (isCrit) status += " [CRIT!]";
        if (wasBlocked) status += " (BLOCKED)";

        return name + " hits " + target.name + " for " + damage + status + " damage!";
    }

    // Hena lma ydafe3
    public String defend() {
        addCharge();
        defending = true; // Erfa3 el shield
        return name + " holds ground! (90% Resistance)";
    }

    // Helper: byzwd el charge l7ad 3
    private void addCharge() {
        if (charge < MAX_CHARGE) charge++;
    }

    // Hena shrp el potion
    public String usePotion() {
        this.defending = false;
        if (potions > 0) {
            int healAmount = 50;
            hp += healAmount;
            if (hp > maxHp)
                hp = maxHp; // Mat3dish el Max HP
            potions--;
            return name + " heals. HP is now " + hp + "/" + maxHp + ". (Potions: " + potions + ")";
        } else {
            return name + " has no Potions left!";
        }
    }

    // Lma yksb round, byakhod potion hdya
    public void addPotion() {
        potions+=3;
    }

    // By2ll el HP lma ytdrb
    public void takeDamage(int amount) {
        hp -= amount;
        if (hp < 0) hp = 0;
    }

    // Getters simple (btgblna ma3lomat)
    public boolean isDead() { return hp <= 0; }
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public String getName() { return name; }
    public int getPotions() { return potions; }

    public int getCharge() { return charge; }
    public boolean isSpecialReady() { return charge >= MAX_CHARGE; }
    public void resetCharge() { charge = 0; }
    public String getDescription() { return description; }
    public boolean isDefending() { return defending; }

    // Di Abstract, ya3ny kol Character (Mage/Warrior/Archer) lazm y3mlha b tari2to
    public abstract String specialMove(Character target);
}