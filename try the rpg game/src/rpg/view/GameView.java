package rpg.view;

import rpg.SoundManager; // We will use it from line 58 to 470 (t3riban) 3shan nshghl el aswat
import rpg.model.Archer; // Used in createHeroCard around line 360
import rpg.model.Mage;   // Used in createHeroCard around line 360
import rpg.model.Warrior;// Used in createHeroCard around line 360
import rpg.model.Character; // Used generally for data types

import javax.swing.*; // We will use it everywhere (Line 20 to 500) 3shan el GUI components (JButton, JPanel, etc)
import javax.swing.border.LineBorder; // Used for button borders around line 85 and 180
import java.awt.*; // We will use it everywhere (Line 20 to 500) 3shan el Colors, Fonts, Layouts
import java.awt.event.ActionEvent; // Used in ActionListeners from line 140 to 450
import java.awt.event.ActionListener; // Used for buttons from line 140 to 450
import java.awt.event.MouseAdapter; // Used for hover effects around line 90 and 160
import java.awt.event.MouseEvent; // Used inside MouseAdapter around line 90
import java.awt.image.BufferedImage; // Used for loading images around line 270 and 400
import java.io.File; // Used to find image files around line 270
import javax.imageio.ImageIO; // Used to read image files around line 270
import java.util.ArrayList; // Used in BattlePanel for popups around line 410
import java.util.Iterator; // Used to loop over popups around line 430

public class GameView extends JFrame {

    private CardLayout cardLayout = new CardLayout();
    private JPanel mainPanel = new JPanel(cardLayout);

    // --- PANELS ---
    private IntroPanel introPanel;
    private MainMenuPanel menuPanel;
    private JPanel gameContainer;

    // --- COMPONENTS ---
    private JPanel topContainer;
    private JButton p1SelectBtn, p2SelectBtn;
    private JButton startBattleButton;
    private JButton attackBtn, defendBtn, specialBtn, healBtn;
    private JButton btnGameBack; // Back inside Game
    private JButton btnMenuBack; // Back inside Menu

    private JTextArea logArea;
    private BattlePanel battlePanel;

    private String p1Type = "Warrior";
    private String p2Type = "Warrior";
    private int aiLevel = 1; // 1 = Medium (Orange)
    private boolean isMultiplayerMode = false;

    private final Color BG_DARK = new Color(30, 30, 60);
    private final Color DISABLED_COLOR = new Color(60, 60, 60);

    // Hena el Constructor: Awl ma el Class dh ytnadeh, el code dh byshtghl 3shan ybny el shasha el ra2iseya
    public GameView() {
        setTitle("RPG Battle: Epic Edition");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        SoundManager.loadAllSounds(); // Bn7ml el aswat kolaha fel memory

        introPanel = new IntroPanel(this);
        menuPanel = new MainMenuPanel();

        gameContainer = new JPanel(new BorderLayout());
        setupGameUI(); // Bnrattib shakl el le3ba mn gwa

        // Bn-add el screens dy 3la el CardLayout 3shan n2dr n-switch benhom
        mainPanel.add(introPanel, "INTRO");
        mainPanel.add(menuPanel, "MENU");
        mainPanel.add(gameContainer, "GAME");

        add(mainPanel);
    }

    // Function bt3ml create l zorar b shakl w color mo3ayan w bt-handle el Hover effect
    public JButton createFrameButton(String text, Color borderColor) {
        JButton b = new JButton(text);
        b.setFont(new Font("Arial", Font.BOLD, 20));
        b.setForeground(borderColor);
        b.setBackground(new Color(0,0,0,0));
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setBorder(new LineBorder(borderColor, 2));

        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setMaximumSize(new Dimension(350, 60));
        b.setPreferredSize(new Dimension(350, 60));

        // Hena bn2olo lma el mouse y2arrb, ghayar el lon l CYAN, w lma yb3d rga3o l aslo
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if(b.isEnabled()) {
                    b.setBorder(new LineBorder(Color.CYAN, 3));
                    b.setForeground(Color.CYAN);
                }
            }
            public void mouseExited(MouseEvent e) {
                if(b.isEnabled()) {
                    b.setBorder(new LineBorder(borderColor, 2));
                    b.setForeground(borderColor);
                }
            }
        });
        return b;
    }

    // Dol Functions 3shan n-switch ben el shashat (Intro, Menu, Game)
    public void showIntro() { cardLayout.show(mainPanel, "INTRO"); }
    public void showMenu() { cardLayout.show(mainPanel, "MENU"); }
    public void showGame() { cardLayout.show(mainPanel, "GAME"); }

    public void setMenuVisible(boolean visible) {
        if (topContainer != null) topContainer.setVisible(visible);
    }

    // Dy bttnadeh lma nkhlas ekhtyar fel Intro screen 3shan nru7 lel Menu
    public void introFinished(boolean isMultiplayer, int difficulty) {
        this.isMultiplayerMode = isMultiplayer;
        this.aiLevel = difficulty;
        setGameMode(isMultiplayer); // Bnzbat esm el zorar (Enemy wala Player 2)
        showMenu();
    }

    public boolean isMultiplayerMode() {
        return isMultiplayerMode; }

    // Function mosa3da 3shan trsm el background sora aw lon eswd law mfeesh sora
    private void paintBackgroundAndTitle(Graphics g, BufferedImage bgImg, int w, int h) {
        if (bgImg != null) g.drawImage(bgImg, 0, 0, w, h, null);
        else { g.setColor(Color.BLACK); g.fillRect(0,0,w,h); }
    }

    // --- INTRO PANEL Inner Class ---
    // De el shasha el2ola ely feha Vs AI aw With Friend
    private class IntroPanel extends JPanel {
        private BufferedImage bgImg;
        private JButton btnVsAI, btnMultiplayer, btnAiLevel, btnGoToMenu;
        private JButton btnBackToMode; // Zorar el Back el gded
        private int currentAiLevel = 1;
        private boolean selectedMultiplayer = false;
        private GameView owner;

        public IntroPanel(GameView owner) {
            this.owner = owner;
            setLayout(new GridBagLayout());
            bgImg = loadImg("intro_bg.jpg");

            JPanel ui = new JPanel();
            ui.setLayout(new BoxLayout(ui, BoxLayout.Y_AXIS));
            ui.setOpaque(false);
            ui.add(Box.createVerticalStrut(300)); // Msafa kbira 3shan el zrayer tnzl t7t shwaya

            btnVsAI = createFrameButton("Vs AI", Color.WHITE);
            btnMultiplayer = createFrameButton("With Friend", Color.WHITE);

            // Bn3ml zorar el Back bs bnkhleh makhfy (Visible false) fel awl
            btnBackToMode = createFrameButton("<< CHANGE MODE", Color.LIGHT_GRAY);
            btnBackToMode.setVisible(false);

            // Zorar el AI Level bn3mlo Custom initialization 3shan nfix moshkelt el alwan
            btnAiLevel = new JButton("AI: MEDIUM");
            btnAiLevel.setFont(new Font("Arial", Font.BOLD, 20));
            btnAiLevel.setContentAreaFilled(false);
            btnAiLevel.setFocusPainted(false);
            btnAiLevel.setAlignmentX(Component.CENTER_ALIGNMENT);
            btnAiLevel.setMaximumSize(new Dimension(350, 60));
            btnAiLevel.setPreferredSize(new Dimension(350, 60));
            btnAiLevel.setVisible(false);
            updateAiButtonLook(); // Bn7ot el lon el mbd2y

            // Hena el MouseListener el khas b zorar el AI 3shan y7afz 3la el lon (Red/Green/Orange)
            btnAiLevel.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    btnAiLevel.setBorder(new LineBorder(Color.CYAN, 3));
                    btnAiLevel.setForeground(Color.CYAN);
                }
                public void mouseExited(MouseEvent e) {
                    updateAiButtonLook(); // Rga3 el lon el s7 bdl ma yrga3 abyad aw orange sabt
                }
            });

            btnGoToMenu = createFrameButton("CONTINUE >>", Color.GREEN);
            btnGoToMenu.setVisible(false);

            // Actions lma ndos 3la el zrayer
            btnVsAI.addActionListener(e -> selectMode(false));
            btnMultiplayer.addActionListener(e -> selectMode(true));

            // Lma ndos Back, bnshghl function resetModeSelection
            btnBackToMode.addActionListener(e -> resetModeSelection());

            // Lma ndos 3la AI Level byghyar el level w el lon
            btnAiLevel.addActionListener(e -> {
                currentAiLevel = (currentAiLevel + 1) % 3;
                updateAiButtonLook();
            });

            btnGoToMenu.addActionListener(e -> owner.introFinished(selectedMultiplayer, currentAiLevel));

            addComp(ui, btnVsAI);
            addComp(ui, Box.createVerticalStrut(15));
            addComp(ui, btnMultiplayer);

            addComp(ui, btnBackToMode); // Bn-add zorar el Back fel UI

            addComp(ui, Box.createVerticalStrut(25));
            addComp(ui, btnAiLevel);
            addComp(ui, Box.createVerticalStrut(25));
            addComp(ui, btnGoToMenu);
            add(ui);
        }

        // Hena lama nkhtar mode, bnkhfy zrayer el ekhtyar w nzhr el Back button
        private void selectMode(boolean multi) {
            selectedMultiplayer = multi;
            btnVsAI.setVisible(false);
            btnMultiplayer.setVisible(false);
            btnBackToMode.setVisible(true); // Azhr el Back button

            if (multi) btnAiLevel.setVisible(false);
            else {
                btnAiLevel.setVisible(true);
                updateAiButtonLook();
            }
            btnGoToMenu.setVisible(true);
            revalidate(); repaint(); // 3shan el UI y-refresh
        }

        // Function trg3na l ekhtyar el mode tany (Lma ndos Back)
        private void resetModeSelection() {
            btnVsAI.setVisible(true);
            btnMultiplayer.setVisible(true);
            btnBackToMode.setVisible(false); // Ekhfy el Back button
            btnAiLevel.setVisible(false);
            btnGoToMenu.setVisible(false);
            revalidate(); repaint();
        }

        // Btzbat shakl w lon zorar el AI 7sb el level
        private void updateAiButtonLook() {
            Color c; String t;
            if (currentAiLevel == 0) { c = Color.GREEN; t = "AI: EASY"; }
            else if (currentAiLevel == 1) { c = Color.ORANGE; t = "AI: MEDIUM"; }
            else { c = Color.RED; t = "AI: HARD"; }

            btnAiLevel.setText(t);
            btnAiLevel.setBorder(new LineBorder(c, 3));
            btnAiLevel.setForeground(c);
        }

        private void addComp(JPanel p, Component c) { ((JComponent)c).setAlignmentX(Component.CENTER_ALIGNMENT); p.add(c); }
        @Override protected void paintComponent(Graphics g) { super.paintComponent(g); paintBackgroundAndTitle(g, bgImg, getWidth(), getHeight()); }
    }

    // --- MAIN MENU PANEL Inner Class ---
    // De shashat ekhtyar el Hero
    private class MainMenuPanel extends JPanel {
        BufferedImage bgImg;

        public MainMenuPanel() {
            setLayout(new GridBagLayout());
            setBackground(BG_DARK);
            bgImg = loadImg("intro_bg.jpg");

            JPanel uiLayer = new JPanel();
            uiLayer.setLayout(new BoxLayout(uiLayer, BoxLayout.Y_AXIS));
            uiLayer.setOpaque(false);
            uiLayer.add(Box.createVerticalStrut(250));

            p1SelectBtn = createFrameButton("P1: WARRIOR", Color.WHITE);
            p1SelectBtn.addActionListener(e -> showSelectionWindow(true));

            p2SelectBtn = createFrameButton("ENEMY: WARRIOR", Color.WHITE);
            p2SelectBtn.addActionListener(e -> showSelectionWindow(false));

            startBattleButton = createFrameButton("START BATTLE", Color.GREEN);

            btnMenuBack = createFrameButton("<< BACK", Color.LIGHT_GRAY);
            btnMenuBack.addActionListener(e -> showIntro());

            addComp(uiLayer, p1SelectBtn); addComp(uiLayer, Box.createVerticalStrut(20));
            addComp(uiLayer, p2SelectBtn); addComp(uiLayer, Box.createVerticalStrut(40));
            addComp(uiLayer, startBattleButton); addComp(uiLayer, Box.createVerticalStrut(20));
            addComp(uiLayer, btnMenuBack);

            add(uiLayer);
        }
        private void addComp(JPanel p, Component c) { ((JComponent)c).setAlignmentX(Component.CENTER_ALIGNMENT); p.add(c); }
        @Override protected void paintComponent(Graphics g) { super.paintComponent(g); paintBackgroundAndTitle(g, bgImg, getWidth(), getHeight()); }
    }

    // Function bt7awl tload el sora mn kaza mkan momkn
    private BufferedImage loadImg(String name) {
        try {
            File f = new File("src/image/" + name);
            if (!f.exists()) f = new File("try the rpg game/src/image/" + name);
            return f.exists() ? ImageIO.read(f) : null;
        } catch (Exception e) { return null; }
    }

    public int getAiDifficulty() { return aiLevel; }

    // Btzbat esm el zorar eltany (Enemy wala Player 2)
    public void setGameMode(boolean isMultiplayer) {
        this.isMultiplayerMode = isMultiplayer;
        if (isMultiplayer) p2SelectBtn.setText("P2: " + p2Type.toUpperCase());
        else p2SelectBtn.setText("ENEMY: " + p2Type.toUpperCase());
    }

    // --- SETUP GAME UI ---
    // Hena bnbny shakl el le3ba nfsha (Health bars, zrayer, w el log)
    private void setupGameUI() {
        gameContainer.setBackground(BG_DARK); // Bn7ot lon el background 3shan el Gray mayzhrsh

        JPanel headerPanel = new JPanel(new BorderLayout());
        // Bnkhly lon el Header nfs lon el background el 3olwy (30, 30, 60)
        headerPanel.setBackground(new Color(30, 30, 60));

        btnGameBack = createFrameButton("<< QUIT", Color.LIGHT_GRAY);
        btnGameBack.setPreferredSize(new Dimension(120, 40));
        btnGameBack.setFont(new Font("Arial", Font.BOLD, 14));

        JPanel backContainer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        backContainer.setOpaque(false);
        backContainer.add(btnGameBack);
        headerPanel.add(backContainer, BorderLayout.WEST);

        gameContainer.add(headerPanel, BorderLayout.NORTH);

        battlePanel = new BattlePanel();
        logArea = new JTextArea(6, 50); logArea.setEditable(false);
        logArea.setFont(new Font("Consolas", Font.BOLD, 14));
        logArea.setBackground(new Color(10, 10, 20)); logArea.setForeground(Color.GREEN);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, battlePanel, new JScrollPane(logArea));
        splitPane.setResizeWeight(0.85);
        gameContainer.add(splitPane, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        // Bnkhly lon el Footer nfs lon el background el sofli (10, 10, 20)
        bottom.setBackground(new Color(10, 10, 20));

        attackBtn = createBtn("ATTACK"); defendBtn = createBtn("DEFEND");
        specialBtn = createBtn("SPECIAL (0/3)"); healBtn = createBtn("POTION");
        enableControls(false);
        bottom.add(attackBtn); bottom.add(defendBtn); bottom.add(specialBtn); bottom.add(healBtn);
        gameContainer.add(bottom, BorderLayout.SOUTH);
    }

    public JButton getStartBattleButton() { return startBattleButton; }
    public JButton getAttackBtn() { return attackBtn; }
    public JButton getDefendBtn() { return defendBtn; }
    public JButton getSpecialBtn() { return specialBtn; }
    public JButton getHealBtn() { return healBtn; }
    public JButton getGameBackButton() { return btnGameBack; }
    public String getP1Selection() { return p1Type; }
    public String getP2Selection() { return p2Type; }

    // Helper function l create zrayer el action b sor3a
    private JButton createBtn(String t) {
        JButton b = new JButton(t); b.setBackground(DISABLED_COLOR); b.setForeground(Color.WHITE);
        b.setFont(new Font("Arial", Font.BOLD, 12)); b.setFocusPainted(false); return b;
    }

    // Bt2fl aw tft7 kol el zrayer
    public void enableControls(boolean b) {
        attackBtn.setEnabled(b); defendBtn.setEnabled(b); specialBtn.setEnabled(b); healBtn.setEnabled(b);
        if(!b) {
            attackBtn.setBackground(DISABLED_COLOR);
            defendBtn.setBackground(DISABLED_COLOR);
            specialBtn.setBackground(DISABLED_COLOR);
            healBtn.setBackground(DISABLED_COLOR);
        }
    }

    // --- BUTTON STATE UPDATE ---
    // Hena bn-update 7alet el zrayer (active/disabled) w el alwan w el Potion Lock
    public void updateButtons(int charge, int maxCharge, int potions, boolean isPlayer1) {
        healBtn.setText("POTION (" + potions + ")");
        setTurnColors(isPlayer1);

        // Hena el Logic el mohem: Law el potions 0 aw a2l, eqfel el zorar w ghayar lono
        if (potions <= 0) {
            healBtn.setEnabled(false);
            healBtn.setBackground(DISABLED_COLOR);
            healBtn.setText("NO POTIONS");
        } else {
            // Law lsa fe potions, khaleh shaghal bs law aslan dory (attackBtn enabled)
            if (attackBtn.isEnabled()) {
                healBtn.setEnabled(true);
            }
        }

        // Logic el Special attack
        if (charge >= maxCharge) {
            specialBtn.setText("★ SPECIAL READY! ★");
            specialBtn.setBackground(new Color(255, 140, 0));
            if (attackBtn.isEnabled()) specialBtn.setEnabled(true);
        } else {
            specialBtn.setText("SPECIAL (" + charge + "/" + maxCharge + ")");
            specialBtn.setBackground(DISABLED_COLOR);
            specialBtn.setEnabled(false);
        }
    }

    // Btzbat alwan el zrayer 7sb dor meen (Azra2 P1, A7mar Enemy/P2)
    public void setTurnColors(boolean isPlayer1) {
        Color activeColor = isPlayer1 ? new Color(0, 150, 255) : new Color(255, 50, 50);
        attackBtn.setBackground(activeColor); defendBtn.setBackground(activeColor);

        // Law el Heal zorar shaghal, lono yb2a nfs lon el player, gher kda yb2a r mady
        if(healBtn.isEnabled()) healBtn.setBackground(activeColor);
    }

    public void initBattleVisuals(String p, int pm, String e, int em) { battlePanel.startBattle(p, pm, e, em); SoundManager.play("start.wav.wav"); }
    public void updateHP(int p, int e) { battlePanel.updateStats(p, e); }
    public boolean isAnimating() { return battlePanel.isActing || battlePanel.projActive; }

    // Bt-add klam fel log w btshghl aswat aw effects 7sb el klam
    public void addLog(String text) {
        logArea.append(text + "\n"); logArea.setCaretPosition(logArea.getDocument().getLength());
        if (text.contains("damage")) {
            boolean isCrit = text.contains("CRIT"), isBlocked = text.contains("BLOCKED"), isPlayerHit = !text.startsWith("Player") && !text.startsWith("P1");
            try { String[] parts = text.split(" "); for (int i=0; i<parts.length; i++) if (parts[i].equals("for")) { battlePanel.addDamageText(parts[i+1], isPlayerHit, isCrit, isBlocked, false); break; } } catch (Exception e) {}
            if (isBlocked) SoundManager.play("shield.wav"); else if (isCrit) battlePanel.startShake(20); else battlePanel.startShake(5);
        } else if (text.contains("Potion")) battlePanel.addDamageText("+50", text.startsWith("Player") || text.startsWith("P1"), false, false, true);
        if (text.contains("VICTORY")) { battlePanel.triggerVictory(text.contains("Player")); SoundManager.play("start.wav.wav"); }
    }

    public boolean askPlayAgain() { return JOptionPane.showConfirmDialog(this, "Play again?", "Over", JOptionPane.YES_NO_OPTION) == 0; }

    // Functions btshghl el animation fel BattlePanel
    public void animateAttack(boolean p) { battlePanel.triggerAnimation(p, "ATTACK"); }
    public void animateSpecial(boolean p) { battlePanel.triggerAnimation(p, "SPECIAL"); }
    public void animateDefend(boolean p) { SoundManager.play("shield.wav"); battlePanel.triggerAnimation(p, "DEFEND"); }
    public void animateHeal(boolean p) { }

    // Btzhr popup ekhtyar el characters
    private void showSelectionWindow(boolean isPlayer1) {
        JDialog dialog = new JDialog(this, "Select Hero", true);
        dialog.setSize(900, 500); dialog.setLayout(new GridLayout(1, 3, 10, 10));
        dialog.getContentPane().setBackground(new Color(40, 40, 50));
        dialog.setLocationRelativeTo(this);
        dialog.add(createHeroCard("Warrior", new Warrior("Temp"), isPlayer1, dialog));
        dialog.add(createHeroCard("Mage", new Mage("Temp"), isPlayer1, dialog));
        dialog.add(createHeroCard("Archer", new Archer("Temp"), isPlayer1, dialog));
        dialog.setVisible(true);
    }

    // Bt3ml card soghyr le kol hero feh sorto w el stats bta3to
    private JPanel createHeroCard(String type, Character charData, boolean isPlayer1, JDialog dialog) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(30, 30, 40));
        panel.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
        JLabel imgLabel = new JLabel(); imgLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        try {
            String filename = type.equals("Mage") ? "Mage.png" : type.toLowerCase() + ".png";
            File f = new File("src/image/" + filename);
            if (!f.exists()) f = new File("try the rpg game/src/image/" + filename);
            if(f.exists()){
                BufferedImage img = ImageIO.read(f);
                Image scaled = img.getScaledInstance(150, 150, Image.SCALE_SMOOTH);
                imgLabel.setIcon(new ImageIcon(scaled));
            } else imgLabel.setText("[No Image]");
        } catch (Exception e) {}
        panel.add(Box.createVerticalStrut(20)); panel.add(imgLabel);
        JTextArea stats = new JTextArea();
        stats.setText(type.toUpperCase() + "\n\nHP: " + charData.getMaxHp() + "\n" + charData.getDescription());
        stats.setFont(new Font("SansSerif", Font.PLAIN, 14)); stats.setForeground(Color.YELLOW);
        stats.setBackground(new Color(30, 30, 40)); stats.setEditable(false);
        stats.setLineWrap(true); stats.setWrapStyleWord(true); panel.add(stats);
        JButton selectBtn = new JButton("SELECT");
        selectBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        selectBtn.setBackground(new Color(0, 120, 200)); selectBtn.setForeground(Color.WHITE);
        selectBtn.addActionListener(e -> {
            if (isPlayer1) { p1Type = type; p1SelectBtn.setText("P1: " + type.toUpperCase()); }
            else { p2Type = type; p2SelectBtn.setText((isMultiplayerMode?"P2: ":"ENEMY: ") + type.toUpperCase()); }
            dialog.dispose();
        });
        panel.add(selectBtn); return panel;
    }

    // --- BATTLE PANEL Inner Class ---
    // De el Panel ely bytrsm feha el characters w el animations
    private class BattlePanel extends JPanel implements ActionListener {
        private BufferedImage wImg, mImg, aImg; public String pType="Warrior", eType="Warrior";
        private int pMax=100, eMax=100, pHp=100, eHp=100; private boolean battleActive=false, gameOver=false, pWon=false;
        private Timer timer; private int pX=100, eX=650, pT=100, eT=650, floorY=200; private long tick=0;
        public boolean isActing=false, actorP=true; private String actType="IDLE"; private int animFrame=0;
        public boolean projActive=false; private int projX, projY; private String projType="NONE";
        private int shake=0; private ArrayList<DamagePopup> popups = new ArrayList<>(); private boolean hasPlayedHitSound = false;

        // Constructor: Bnload el swar w nshghl el Timer (60 FPS t3riban)
        public BattlePanel() { wImg=readImg("warrior.png");
            mImg=readImg("Mage.png"); aImg=readImg("archer.png");
            timer = new Timer(16, this); timer.start(); }

        // Helper function l load el swar
        BufferedImage readImg(String n) { try { File f = new File("src/image/"+n); if(!f.exists()) f=new File("try the rpg game/src/image/"+n); return f.exists() ? ImageIO.read(f) : null; } catch(Exception e) { return null; } }

        // Btbda2 el fight w t-reset kol 7aga
        public void startBattle(String p, int pm, String e, int em) { pType=p; eType=e; pMax=pm; eMax=em; pHp=pm; eHp=em; battleActive=true; gameOver=false; popups.clear(); stopAction(); repaint(); }

        public void updateStats(int p, int e) { pHp=p; eHp=e; }
        public void startShake(int i) { shake=i; } // Bthz el shasha lma y7sl darba 2wya

        // Bt-add raqm el damage ytl3 fo2 ras el player
        public void addDamageText(String t, boolean onP, boolean c, boolean b, boolean h) { popups.add(new DamagePopup(t, onP?pX+50:eX+50, floorY, c, b, h)); }

        public void triggerVictory(boolean pw) { gameOver=true; pWon=pw; }

        // Btshghl el animation (Attack movement, projectiles, etc)
        public void triggerAnimation(boolean isP, String act) { actorP=isP; actType=act; isActing=true; animFrame=0; projActive=false; hasPlayedHitSound=false; if(act.equals("DEFEND")) return; String cls = isP?pType:eType; if(cls.equals("Warrior")) { if(isP) pT=450; else eT=300; } else { String p = "MAGIC"; if(cls.equals("Archer")) p="ARROW"; if(act.equals("SPECIAL")) { if(cls.equals("Archer")) p="FIRE_ARROW"; else if(cls.equals("Mage")) p="FIREBALL"; } projActive=true; projType=p; if(isP){ projX=pX+100; projY=floorY+80; } else { projX=eX+50; projY=floorY+80; } } }

        // Loop el le3ba: Bthrk el characters w t-update el projectiles kol frame
        public void actionPerformed(ActionEvent ev) { tick++; if(shake>0) shake--; Iterator<DamagePopup> it = popups.iterator(); while(it.hasNext()){ DamagePopup p=it.next(); p.update(); if(p.isDead())it.remove(); }
            int spd=25; if(pX < pT) pX+=spd; if(pX > pT) pX-=spd; if(eX > eT) eX-=spd; if(eX < eT) eX+=spd;
            if(projActive) { int ps=40; if(actorP) { projX+=ps; if(projX>eX+20) hitTarget(); } else { projX-=ps; if(projX<pX+100) hitTarget(); } }
            if(isActing && (actType.equals("ATTACK")||actType.equals("SPECIAL"))) { String c = actorP?pType:eType; if(c.equals("Warrior")) { boolean hit = false; if(actorP && pX>=400) hit=true; if(!actorP && eX<=350) hit=true; if(hit && !hasPlayedHitSound) { SoundManager.play("warrior.wav"); hasPlayedHitSound = true; } if((actorP && pX<=100) || (!actorP && eX>=650)) stopAction(); } }
            if(isActing && (!projActive && !actType.equals("IDLE"))) { animFrame++; if(animFrame>40) stopAction(); } repaint();
        }

        // Lma el projectile ykhbt, bnshghl soot el darb
        void hitTarget() { if(!hasPlayedHitSound) { if(projType.equals("MAGIC") || projType.equals("FIREBALL")) SoundManager.play("mage.wav"); else if(projType.equals("FIRE_ARROW")) SoundManager.play("archcerspecial.wav"); else if(projType.equals("ARROW")) SoundManager.play("archer.wav"); hasPlayedHitSound = true; } projActive=false; }

        void stopAction(){ isActing=false; projActive=false; actType="IDLE"; pT=100; eT=650; }

        // Hena bn-rsm kol 7aga 3la el shasha (Background, characters, animations)
        protected void paintComponent(Graphics g) { super.paintComponent(g); Graphics2D g2=(Graphics2D)g; g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); if(shake>0) g2.translate((Math.random()*shake)-(shake/2), (Math.random()*shake)-(shake/2)); GradientPaint gp = new GradientPaint(0,0,new Color(30,30,60),0,getHeight(),new Color(10,10,20)); g2.setPaint(gp); g2.fillRect(0,0,getWidth(),getHeight()); g2.setColor(new Color(50,50,50)); g2.fillRect(0,floorY+130,getWidth(),getHeight());
            if(!battleActive) return; int pBob=(int)(Math.sin(tick*0.1)*5); int eBob=(int)(Math.sin(tick*0.1+2)*5); if(gameOver && pWon) pBob = (int)(Math.abs(Math.sin(tick*0.3))*-30); drawChar(g2, pX, floorY+pBob, pType, true); drawChar(g2, eX, floorY+eBob, eType, false);
            if(isActing && actType.equals("SPECIAL") && (actorP?pType:eType).equals("Warrior")) { int x = actorP?pX+100:eX-50; if((actorP && pX>300) || (!actorP && eX<450)) { g2.setColor(new Color(255,100,0,200)); g2.fillArc(x, floorY, 120, 120, actorP?-45:135, 90); g2.setColor(Color.WHITE); g2.fillArc(x+10, floorY+10, 100, 100, actorP?-45:135, 90); } }
            if(projActive) drawProj(g2); if(isActing && actType.equals("DEFEND")) { int sx=actorP?pX+120:eX-20; g2.setColor(new Color(0,255,255,100)); g2.setStroke(new BasicStroke(5)); g2.drawOval(sx,floorY+50,60,100); } for(DamagePopup p:popups) p.draw(g2); drawHP(g, pX, floorY - 40, "P1: "+pType, pHp, pMax); drawHP(g, eX, floorY - 40, "P2: "+eType, eHp, eMax);
        }

        // Function trsm el character (aw moraba3 law mfeesh sora)
        void drawChar(Graphics2D g, int x, int y, String t, boolean p) { BufferedImage img=null; if(t.equals("Warrior")) img=wImg; else if(t.equals("Mage")) img=mImg; else img=aImg; if(img!=null) { if(p) g.drawImage(img,x,y,180,180,null); else g.drawImage(img,x+180,y,-180,180,null); } else { g.setColor(p?Color.BLUE:Color.RED); g.fillRect(x,y+50,80,120); } }

        // Function trsm el kora/sahm
        void drawProj(Graphics2D g) { if(projType.equals("FIREBALL")) { int s=50+(int)(Math.sin(tick*0.5)*10); g.setColor(Color.ORANGE); g.fillOval(projX,projY-10,s,s); g.setColor(Color.YELLOW); g.fillOval(projX+10,projY,s/2,s/2); } else if(projType.equals("FIRE_ARROW")) { g.setColor(Color.RED); g.fillOval(projX-10,projY-5,60,20); g.setColor(Color.YELLOW); g.fillRect(projX,projY,40,4); } else if(projType.equals("ARROW")) { g.setColor(new Color(139,69,19)); g.fillRect(projX,projY,40,4); } else { g.setColor(Color.CYAN); g.fillOval(projX,projY,30,30); } }

        // Function trsm el Health Bar
        void drawHP(Graphics g, int x, int y, String n, int h, int m) { g.setColor(Color.BLACK); g.fillRoundRect(x-2,y-2,204,24,10,10); g.setColor(Color.GRAY); g.fillRect(x,y,200,20); if(h>0) { g.setColor(h<m*0.3?Color.RED:Color.GREEN); g.fillRect(x,y,(int)((double)h/m*200),20); } g.setColor(Color.WHITE); g.drawString(n+" "+h+"/"+m,x+5,y+15); }
    }

    // Class soghyr bymsl el arkam ely bttrsm fo2 el character lma ytdrb
    class DamagePopup { String t; double x,y; int l=60; boolean c,b,h; public DamagePopup(String t,int x,int y,boolean c,boolean b,boolean h){this.t=t;this.x=x;this.y=y;this.c=c;this.b=b;this.h=h;} public void update(){y-=1.5;l--;} public boolean isDead(){return l<=0;} public void draw(Graphics2D g){ g.setFont(new Font("Arial",Font.BOLD,c?35:22)); Color col = c?Color.YELLOW : (b?Color.CYAN : (h?Color.GREEN:Color.WHITE)); g.setColor(Color.BLACK); g.drawString(t,(int)x+2,(int)y+2); g.setColor(col); g.drawString(t,(int)x,(int)y); } }
}