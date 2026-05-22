package rpg.presenter;

import rpg.view.GameView; // We will use it everywhere (Line 13 to 130) 3shan nt7km fel shasha
import rpg.model.*; // We will use it mostly in startRound & performAction (Line 40 to 100) 3shan el logic bta3 el heroes
import rpg.model.Character; // Used as a base type for player and enemy
import javax.swing.Timer; // We will use it in line 125 & 130 (3shan n3ml delay sghyr abl dor el AI)
import javax.swing.SwingUtilities; // We will use it in line 145 (3shan n-update el UI mn gwa thread tany)
import javax.swing.JOptionPane; // We will use it in line 165 (3shan ntl3 rsalet el Victory)

public class GamePresenter {

    private GameView view; //asscosiation
    private BattleManager manager = new BattleManager();//Composition or Aggregation
    private boolean isMultiplayer = false;
    private int currentRound = 1;
    private Character survivorPlayer;
    private int currentDifficulty = 1; // 0: Easy, 1: Medium, 2: Hard

    // Hena el Constructor, awl ma bn3ml Presenter gded
    public GamePresenter(GameView view) {
        this.view = view;

        // Hena bn-rbot kol zorar fel View bel function ely htshtghl lma ndos 3leh
        // Ya3ny lma ados Attack, ro7 nafez performAction("ATTACK")
        view.getAttackBtn().addActionListener(e -> performAction("ATTACK"));
        view.getDefendBtn().addActionListener(e -> performAction("DEFEND"));
        view.getSpecialBtn().addActionListener(e -> performAction("SPECIAL"));
        view.getHealBtn().addActionListener(e -> performAction("HEAL"));

        view.getStartBattleButton().addActionListener(e -> startRound());
        view.getGameBackButton().addActionListener(e -> returnToMenu());
    }

    // Bt2ol lel View ezhr el home screen
    public void startGame() {
        view.showIntro();
    }//ai o]wla multi

    // Btrg3na lel Menu el ra2iseya w t-reset el round
    private void returnToMenu() {
        view.showMenu();
        currentRound = 1;
        survivorPlayer = null;
    }

    // Di el function ely btbda2 el fight
    private void startRound() {
        // Bnshoof e7na hnla3eb sa7bna wala el AI w level kam
        isMultiplayer = view.isMultiplayerMode();
        String pType = view.getP1Selection();
        String eType = view.getP2Selection();
        currentDifficulty = view.getAiDifficulty();

        view.showGame(); // E2lb 3la shashat el le3ba

        Character player;
        // Law ana 3ayesh mn round fatet, bakhod nfs el stats w azwd potion
        if (survivorPlayer != null && !isMultiplayer) {
            player = survivorPlayer;
            player.addPotion();
            view.addLog("\n=== ROUND " + currentRound + " START! (Bonus: +2 Potion) ===");
        } else {
            // Law awl mara, b3ml hero gded
            player = createCharacter(pType, isMultiplayer ? "Player 1" : "Player", 1);
            view.addLog("\n=== BATTLE START ===");
        }

        // B3ml el enemy
        Character enemy = createCharacter(eType, isMultiplayer ? "Player 2" : "Enemy " + currentRound, currentRound);
        manager.startBattle(player, enemy);

        // B-update el swar w el health bars
        view.initBattleVisuals(pType, player.getMaxHp(), eType, enemy.getMaxHp());
        view.updateHP(player.getHp(), enemy.getHp());

        updateTurnUI(); // Zbat el zrayer 3la 7sb dor meen
    }

    // Factory method: bt3ml object (Mage/Archer/Warrior) 3la 7sb el esm
    private Character createCharacter(String type, String name, int level) {
        switch(type) {
            case "Mage": return new Mage(name);
            case "Archer": return new Archer(name);
            default: return new Warrior(name);
        }
    }

    // Di el function el mohma: bttnadeh lma ay zorar ytdas
    private void performAction(String actionType) {
        // Law el fight khls aw fih animation shaghal, mt3mlsh 7aga
        if (manager.isBattleOver() || view.isAnimating()) return;
        view.enableControls(false); // E2fl el zrayer 3shan m7dsh ydos mrten

        // Bshof meen el active character (ely 3aleh el dor)
        boolean isP1Turn = manager.isPlayerTurn();
        Character activeChar = isP1Turn ? manager.getPlayer() : manager.getEnemy();// Get the active character(player or enemy)

        // Check law m3ndosh charge kafy lel special
        if (actionType.equals("SPECIAL") && !activeChar.isSpecialReady()) {
            view.addLog("Not enough charge! (Need 3)");
            updateTurnUI();
            return; // Msh hynfez 7aga
        }

        // Shghl el animation 3la el shasha
        if (actionType.equals("ATTACK")) view.animateAttack(isP1Turn);
        else if (actionType.equals("SPECIAL")) view.animateSpecial(isP1Turn);
        else if (actionType.equals("DEFEND")) view.animateDefend(isP1Turn);
        else if (actionType.equals("HEAL")) view.animateHeal(isP1Turn);

        // Nfez el logic fel Model (7sab el damage w kda)
        String log = "";
        if (actionType.equals("HEAL")) log = manager.performHeal();
        else if (actionType.equals("ATTACK")) log = manager.performAttack();
        else if (actionType.equals("DEFEND")) log = manager.performDefend();
        else log = manager.performSpecial();

        view.addLog(log); // Ektb ely 7sl fel log
        afterTurn(); // Shoof eh ely hy7sl b3d el dor ma khls
    }

    // Btshoof law 7ad mat, w law la btdy el dor lel tany
    private void afterTurn() {
        updateHpView();
        if (checkGameOver()) return; // Law el game khls, okhrog

        // Law dor el AI (Single player w dor el enemy)
        if (!isMultiplayer && !manager.isPlayerTurn()) {
            // Estna sanya w nos (1500ms) b3den la3eb el AI
            Timer timer = new Timer(1500, e -> new Thread(this::runAiTurn).start()); // Shghl el AI fe thread 3ashan mydrbsh el UI
            timer.setRepeats(false);
            timer.start();
        } else {
            // Law multiplayer, estna sanya wfta7 el zrayer lel player eltany
            Timer uiLockTimer = new Timer(1000, e -> updateTurnUI());
            uiLockTimer.setRepeats(false);
            uiLockTimer.start();
        }
    }

    // Mokh el AI: Byfkr hyl3b eh
    private void runAiTurn() {
        double roll = Math.random();
        Character enemy = manager.getEnemy();
        Character player = manager.getPlayer();
        String log;
        String action;

        // Logic el so3oba (Easy/Medium/Hard)
        if (currentDifficulty == 0) { // EASY: Byl3b random
            if (roll < 0.10) action = "ATTACK"; else if (roll < 0.8) action = "DEFEND"; else action = "HEAL";
        } else if (currentDifficulty == 2) { // HARD: Zaky gdan (byheal lma y2rb ymot, byspecial lma yghz)
            if (enemy.getHp() < 40 && enemy.getPotions() > 0) action = "HEAL";
            else if (enemy.isSpecialReady()) action = "SPECIAL";
            else if (player.getCharge() == 3) action = "DEFEND";
            else action = "ATTACK";
        } else { // MEDIUM: Nos nos
            if (enemy.getHp() < 40 && enemy.getPotions() > 0 && roll < 0.4) action = "HEAL";
            else if (enemy.isSpecialReady()) action = "SPECIAL";
            else if (roll < 0.6) action = "ATTACK";
            else action = "DEFEND";
        }

        // T7wel el karar l tanfez
        if (action.equals("HEAL")) log = manager.performHeal();
        else if (action.equals("SPECIAL")) {
            if(enemy.isSpecialReady())
                log = manager.performSpecial();
            else { action="ATTACK";
                log = manager.performAttack(); } }
        else if (action.equals("DEFEND")) log = manager.performDefend();
        else log = manager.performAttack();

        String finalLog = log; String finalAction = action; // 3shan nst5dmhom gwa el terminal below
        // Lazem nklm el GUI mn gwa SwingUtilities 3shan mydrbsh
        SwingUtilities.invokeLater(() -> { //?????????????????? // Hena el AI khlas 7sb el logic, delwa2ty n3ml el animations w n-update el UI
            // Efta7 el animation el monaseb 3la el shasha
            if (finalAction.equals("HEAL"))
                view.animateHeal(false);
            else if (finalAction.equals("SPECIAL"))
                view.animateSpecial(false);
            else if (finalAction.equals("ATTACK"))
                view.animateAttack(false);
            else view.animateDefend(false);
            view.addLog(finalLog); updateHpView(); if (!checkGameOver()) updateTurnUI();
        });//????????????????????????????????????????????????????????????????????????????
    }

    // Btzbat shakl el zrayer (min active w min la)
    private void updateTurnUI() {
        if (manager.isBattleOver()) return;
        boolean isP1 = manager.isPlayerTurn();
        Character current = isP1 ? manager.getPlayer() : manager.getEnemy(); // El character elly 3aleh el dor
        view.addLog(">>> " + current.getName() + "'s Turn <<<"); // Ektb meen aleh el dor

        // Efta7 el zrayer law dor player 7a2i2i
        if (isMultiplayer || isP1) view.enableControls(true);

        // Update el alwan w zabat el Potion/Special
        view.updateButtons(current.getCharge(), Character.MAX_CHARGE, current.getPotions(), isP1); // Update el buttons (Special w Heal)
    }

    // Bt-check law fih 7ad mat w t3ln el fayez
    private boolean checkGameOver() {
        if (manager.isBattleOver()) {
            view.enableControls(false); // E2fl kol el zrayer
            boolean playerDied = manager.getPlayer().isDead();
            String winner = playerDied ? manager.getEnemy().getName() : manager.getPlayer().getName();
            view.addLog("VICTORY: " + winner + " wins!");

            // Law Survival mode (Single player), es2lo ykml wala la2
            if (!isMultiplayer && !playerDied) {
                int choice = JOptionPane.showConfirmDialog(view, "Victory! Proceed to Round " + (currentRound+1) + "?", "Survival", JOptionPane.YES_NO_OPTION);
                if (choice == JOptionPane.YES_OPTION) {
                    currentRound++; survivorPlayer = manager.getPlayer(); startRound(); return true; // E3ml start lel round el gaya
                }
            }

            // Law khsr aw msh 3ayz ykml
            if (view.askPlayAgain()) {
                returnToMenu();
            } else {
                System.exit(0);
            }
            return true;
        }
        return false;
    }

    // Bt-refresh el Health Bars
    private void updateHpView() { view.updateHP(manager.getPlayer().getHp(), manager.getEnemy().getHp()); }
}