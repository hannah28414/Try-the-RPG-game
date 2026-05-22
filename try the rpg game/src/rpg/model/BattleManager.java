package rpg.model;

public class BattleManager {

    private Character player;
    private Character enemy;
    private boolean playerTurn = true; // Flag: Meen aleeh el door?

    // Awl ma el fight tbda2
    public void startBattle(Character player, Character enemy) {
        this.player = player;
        this.enemy = enemy;
        playerTurn = true; // Player starts first dayman
    }

    // Checkers basita
    public boolean isPlayerTurn() { return playerTurn; }
    public Character getPlayer() { return player; }
    public Character getEnemy() { return enemy; }

    // --- ACTIONS (Kol action bynfz el logic w y2lb el door) ---

    public String performAttack() {
        // Bnshof meen el attacker w meen el defender
        Character attacker = playerTurn ? player : enemy; //estakhdmna character as el datatupe aashan el attacker w el defender momken ykon ay character mn el tlata (polumorphism)
        Character defender = playerTurn ? enemy : player;
        // E3ml el attack fel Character class
        String log = attacker.attack(defender);
        switchTurn(); // E2lb el door
        return log;
    }

    public String performDefend() {
        Character actor = playerTurn ? player : enemy;
        String log = actor.defend(); // Erfa3 el shield
        switchTurn();
        return log;
    }

    public String performSpecial() {
        Character attacker = playerTurn ? player : enemy;
        Character defender = playerTurn ? enemy : player;
        String log = attacker.specialMove(defender); // Kol hero lih darbto el khasa
        switchTurn();
        return log;
    }

    public String performHeal() {
        Character actor = playerTurn ? player : enemy;
        String log = actor.usePotion(); // Eshrab potion w zawed HP
        switchTurn(); // Hata el heal bydaya3 door
        return log;
    }

    // Function bt2lb el door (Player -> Enemy -> Player)
    private void switchTurn() {
        playerTurn = !playerTurn;
    }

    // Byshof law ay had fihom mat
    public boolean isBattleOver() {
        return player.isDead() || enemy.isDead();
    }
}