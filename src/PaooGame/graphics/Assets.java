package PaooGame.graphics;

import java.awt.image.BufferedImage;

import PaooGame.tile.Tile;

/**
 * @brief Incarca si expune imaginile folosite de joc
 */
public class Assets {
    public static BufferedImage[] groundTiles;

    public static BufferedImage[] decorationTiles;

    public static BufferedImage[] lavaTiles;

    public static BufferedImage[] fireUrnTiles;

    public static BufferedImage[] chestTiles;

    public static BufferedImage spike;
    public static BufferedImage wood;
    public static BufferedImage rope;

    public static BufferedImage[] flagTiles;

    public static BufferedImage[] playerIdle;

    public static BufferedImage[] playerRunLeft;
    public static BufferedImage[] playerRunRight;

    public static BufferedImage[] playerJumpLeft;
    public static BufferedImage[] playerJumpRight;

    public static BufferedImage[] playerSlashLeft;
    public static BufferedImage[] playerSlashRight;

    public static BufferedImage[] playerDie;

    public static BufferedImage[] carpenterIdle;
    public static BufferedImage[] cookIdle;
    public static BufferedImage[] doctorIdle;

    public static BufferedImage[] fireMonsterRunLeft;
    public static BufferedImage[] fireMonsterRunRight;
    public static BufferedImage[] fireMonsterShootLeft;
    public static BufferedImage[] fireMonsterShootRight;
    public static BufferedImage[] fireMonsterDieLeft;
    public static BufferedImage[] fireMonsterDieRight;
    public static BufferedImage[] fireballLeft;
    public static BufferedImage[] fireballRight;

    public static BufferedImage[] frozenMonsterRunLeft;
    public static BufferedImage[] frozenMonsterRunRight;

    public static BufferedImage[] yetiRunLeft;
    public static BufferedImage[] yetiRunRight;
    public static BufferedImage[] yetiChargeLeft;
    public static BufferedImage[] yetiChargeRight;
    public static BufferedImage[] yetiHurt;

    public static BufferedImage[] finalBossAppear;
    public static BufferedImage[] finalBossIdle;
    public static BufferedImage[] finalBossWalkLeft;
    public static BufferedImage[] finalBossWalkRight;
    public static BufferedImage[] finalBossHit;
    public static BufferedImage[] finalBossDie;
    public static BufferedImage[] finalBossProjectile;

    public static BufferedImage[] playerJump;
    public static BufferedImage[] playerHurt;
    public static BufferedImage[] playerSlash;

    public static BufferedImage background1;
    public static BufferedImage background2;

    public static final int TILE_WIDTH = 24;
    public static final int TILE_HEIGHT = 24;

    public static final int PLAYER_FRAME_WIDTH = 64;
    public static final int PLAYER_FRAME_HEIGHT = 64;

    public static BufferedImage menuBackground;
    public static BufferedImage menuFrame;

    public static BufferedImage playButtonNormal;
    public static BufferedImage playButtonPressed;

    public static BufferedImage continueButtonNormal;
    public static BufferedImage continueButtonPressed;

    public static BufferedImage optionsButtonNormal;
    public static BufferedImage optionsButtonPressed;

    public static BufferedImage optionsFrame;

    public static BufferedImage musicLabel;
    public static BufferedImage soundLabel;

    public static BufferedImage controlsButtonNormal;
    public static BufferedImage controlsButtonPressed;

    public static BufferedImage optionsBackButtonNormal;
    public static BufferedImage optionsBackButtonPressed;

    public static BufferedImage toggleOn;
    public static BufferedImage toggleOff;

    public static BufferedImage quitButtonNormal;
    public static BufferedImage quitButtonPressed;

    public static BufferedImage levelSelectBackground;
    public static BufferedImage levelSelectFrame;

    public static BufferedImage level1ButtonNormal;
    public static BufferedImage level1ButtonPressed;

    public static BufferedImage level2ButtonNormal;
    public static BufferedImage level2ButtonPressed;

    public static BufferedImage level3ButtonNormal;
    public static BufferedImage level3ButtonPressed;

    public static BufferedImage level4ButtonNormal;
    public static BufferedImage level4ButtonPressed;

    public static BufferedImage backButtonNormal;
    public static BufferedImage backButtonPressed;

    public static BufferedImage pauseFrame;

    public static BufferedImage resumeButtonNormal;
    public static BufferedImage resumeButtonPressed;

    public static BufferedImage replayButtonNormal;
    public static BufferedImage replayButtonPressed;

    public static BufferedImage saveButtonNormal;
    public static BufferedImage saveButtonPressed;

    public static BufferedImage homeButtonNormal;
    public static BufferedImage homeButtonPressed;

    public static BufferedImage levelCompleteFrame;

    public static BufferedImage levelCompleteNextButtonNormal;
    public static BufferedImage levelCompleteNextButtonPressed;

    public static BufferedImage levelCompleteHomeButtonNormal;
    public static BufferedImage levelCompleteHomeButtonPressed;
    public static BufferedImage levelCompleteStar;

    public static BufferedImage gameOverFrame;

    public static BufferedImage gameOverReplayButtonNormal;
    public static BufferedImage gameOverReplayButtonPressed;

    public static BufferedImage gameOverHomeButtonNormal;
    public static BufferedImage gameOverHomeButtonPressed;

    public static BufferedImage heart;
    public static BufferedImage hudWood;
    public static BufferedImage hudRope;
    public static BufferedImage hudKey;

    public static BufferedImage storyLevel1;
    public static BufferedImage storyLevel2;
    public static BufferedImage storyLevel3;
    public static BufferedImage storyLevel4;
    public static BufferedImage storyEnding;

    /**
     * @brief Gestioneaza o portiune importanta a logicii clasei, unde mai multe stari trebuie pastrate sincronizate
     */
    public static void Init() {
        loadMenuAssets();
        loadLevelSelectAssets();
        loadPauseAssets();
        loadOptionsAssets();

        loadStoryAssets();

        loadPlayerAssets();
        loadCrewAssets();

        loadEnemyAssets();
        loadFinalBossAssets();
        loadLevelCompleteAssets();
        loadGameOverAssets();
        loadExtraUiAssets();

        loadLevelAssets(1);
    }

    private static void loadExtraUiAssets() {
        heart = ImageLoader.LoadImage("res/UI/HUD/Heart.png");
        hudWood = ImageLoader.LoadImage("res/UI/HUD/Wood.png");
        hudRope = ImageLoader.LoadImage("res/UI/HUD/Rope.png");
        hudKey = ImageLoader.LoadImage("res/UI/HUD/Key.png");
    }

    private static void loadMenuAssets() {
        menuBackground = ImageLoader.LoadImage("res/UI/menu/BackgroundMenu.png");
        menuFrame = ImageLoader.LoadImage("res/UI/menu/MenuFrame.png");

        playButtonNormal = ImageLoader.LoadImage("res/UI/menu/PlayButtonNormal.png");
        playButtonPressed = ImageLoader.LoadImage("res/UI/menu/PlayButtonPressed.png");

        continueButtonNormal = ImageLoader.LoadImage("res/UI/menu/ContinueButtonNormal.png");
        continueButtonPressed = ImageLoader.LoadImage("res/UI/menu/ContinueButtonPressed.png");

        optionsButtonNormal = ImageLoader.LoadImage("res/UI/menu/OptionsButtonNormal.png");
        optionsButtonPressed = ImageLoader.LoadImage("res/UI/menu/OptionsButtonPressed.png");

        quitButtonNormal = ImageLoader.LoadImage("res/UI/menu/QuitButtonNormal.png");
        quitButtonPressed = ImageLoader.LoadImage("res/UI/menu/QuitButtonPressed.png");
    }

    private static void loadOptionsAssets() {
        optionsFrame = ImageLoader.LoadImage("res/UI/options/OptionsFrame.png");

        musicLabel = ImageLoader.LoadImage("res/UI/options/Music.png");
        soundLabel = ImageLoader.LoadImage("res/UI/options/Sound.png");

        controlsButtonNormal = ImageLoader.LoadImage("res/UI/options/ControlsButtonNormal.png");
        controlsButtonPressed = ImageLoader.LoadImage("res/UI/options/ControlsButtonPressed.png");

        optionsBackButtonNormal = ImageLoader.LoadImage("res/UI/options/BackButtonNormal.png");
        optionsBackButtonPressed = ImageLoader.LoadImage("res/UI/options/BackButtonPressed.png");

        toggleOn = ImageLoader.LoadImage("res/UI/options/ToggleOn.png");
        toggleOff = ImageLoader.LoadImage("res/UI/options/ToggleOff.png");
    }

    private static void loadLevelSelectAssets() {
        levelSelectBackground = ImageLoader.LoadImage("res/UI/levelSelect/LevelSelectBackground.png");
        levelSelectFrame = ImageLoader.LoadImage("res/UI/levelSelect/LevelSelectFrame.png");

        level1ButtonNormal = ImageLoader.LoadImage("res/UI/levelSelect/Level1ButtonNormal.png");
        level1ButtonPressed = ImageLoader.LoadImage("res/UI/levelSelect/Level1ButtonPressed.png");

        level2ButtonNormal = ImageLoader.LoadImage("res/UI/levelSelect/Level2ButtonNormal.png");
        level2ButtonPressed = ImageLoader.LoadImage("res/UI/levelSelect/Level2ButtonPressed.png");

        level3ButtonNormal = ImageLoader.LoadImage("res/UI/levelSelect/Level3ButtonNormal.png");
        level3ButtonPressed = ImageLoader.LoadImage("res/UI/levelSelect/Level3ButtonPressed.png");

        level4ButtonNormal = ImageLoader.LoadImage("res/UI/levelSelect/Level4ButtonNormal.png");
        level4ButtonPressed = ImageLoader.LoadImage("res/UI/levelSelect/Level4ButtonPressed.png");

        backButtonNormal = ImageLoader.LoadImage("res/UI/levelSelect/BackButtonNormal.png");
        backButtonPressed = ImageLoader.LoadImage("res/UI/levelSelect/BackButtonPressed.png");
    }

    private static void loadPlayerAssets() {
        BufferedImage idleSheet = ImageLoader.LoadImage("res/characters/player/standard/idle.png");
        BufferedImage runSheet = ImageLoader.LoadImage("res/characters/player/standard/run.png");
        BufferedImage jumpSheet = ImageLoader.LoadImage("res/characters/player/standard/jump.png");
        BufferedImage dieSheet = ImageLoader.LoadImage("res/characters/player/standard/hurt.png");
        BufferedImage slashSheet = ImageLoader.LoadImage("res/characters/player/standard/1h_slash.png");

        playerIdle = loadAnimationFrames(idleSheet, PLAYER_FRAME_WIDTH, PLAYER_FRAME_HEIGHT, 0, 2, 2);

        playerJumpLeft = loadAnimationFrames(jumpSheet, PLAYER_FRAME_WIDTH, PLAYER_FRAME_HEIGHT, 0, 1, 5);
        playerJumpRight = loadAnimationFrames(jumpSheet, PLAYER_FRAME_WIDTH, PLAYER_FRAME_HEIGHT, 0, 3, 5);

        playerRunLeft = loadAnimationFrames(runSheet, PLAYER_FRAME_WIDTH, PLAYER_FRAME_HEIGHT, 0, 1, 8);
        playerRunRight = loadAnimationFrames(runSheet, PLAYER_FRAME_WIDTH, PLAYER_FRAME_HEIGHT, 0, 3, 8);

        playerDie = loadAnimationFrames(dieSheet, PLAYER_FRAME_WIDTH, PLAYER_FRAME_HEIGHT, 0, 0, 6);

        playerSlashLeft = loadAnimationFrames(slashSheet, PLAYER_FRAME_WIDTH, PLAYER_FRAME_HEIGHT, 0, 1, 6);
        playerSlashRight = loadAnimationFrames(slashSheet, PLAYER_FRAME_WIDTH, PLAYER_FRAME_HEIGHT, 0, 3, 6);

        playerJump = playerJumpRight;
        playerHurt = playerDie;
        playerSlash = playerSlashRight;
    }

    private static void loadCrewAssets() {
        BufferedImage carpenterSheet = ImageLoader.LoadImage("res/characters/crew/carpenter/standard/idle.png");
        BufferedImage cookSheet = ImageLoader.LoadImage("res/characters/crew/cook/standard/idle.png");
        BufferedImage doctorSheet = ImageLoader.LoadImage("res/characters/crew/doctor/standard/idle.png");

        carpenterIdle = loadAnimationFrames(carpenterSheet, PLAYER_FRAME_WIDTH, PLAYER_FRAME_HEIGHT, 0, 2, 2);
        cookIdle = loadAnimationFrames(cookSheet, PLAYER_FRAME_WIDTH, PLAYER_FRAME_HEIGHT, 0, 2, 2);
        doctorIdle = loadAnimationFrames(doctorSheet, PLAYER_FRAME_WIDTH, PLAYER_FRAME_HEIGHT, 0, 2, 2);
    }

    private static void loadPauseAssets() {
        pauseFrame = ImageLoader.LoadImage("res/UI/pause/MenuFramePause.png");

        resumeButtonNormal = ImageLoader.LoadImage("res/UI/pause/ResumeButtonNormal.png");
        resumeButtonPressed = ImageLoader.LoadImage("res/UI/pause/ResumeButtonPressed.png");

        replayButtonNormal = ImageLoader.LoadImage("res/UI/pause/ReplayButtonNormal.png");
        replayButtonPressed = ImageLoader.LoadImage("res/UI/pause/ReplayButtonPressed.png");

        saveButtonNormal = ImageLoader.LoadImage("res/UI/pause/SaveButtonNormal.png");
        saveButtonPressed = ImageLoader.LoadImage("res/UI/pause/SaveButtonPressed.png");

        homeButtonNormal = ImageLoader.LoadImage("res/UI/pause/HomeButtonNormal.png");
        homeButtonPressed = ImageLoader.LoadImage("res/UI/pause/HomeButtonPressed.png");
    }

    private static void loadStoryAssets() {
        storyLevel1 = ImageLoader.LoadImage("res/story/level1_intro.png");
        storyLevel2 = ImageLoader.LoadImage("res/story/level2_intro.png");
        storyLevel3 = ImageLoader.LoadImage("res/story/level3_intro.png");
        storyLevel4 = ImageLoader.LoadImage("res/story/level4_intro.png");
        storyEnding = ImageLoader.LoadImage("res/story/final_ending.png");
    }

    private static void loadEnemyAssets() {
        BufferedImage fireRunSheet = ImageLoader.LoadImage("res/characters/enemies/fire_monster/standard/run.png");
        BufferedImage fireShootSheet = ImageLoader.LoadImage("res/characters/enemies/fire_monster/standard/shoot.png");
        BufferedImage fireHurtSheet = ImageLoader.LoadImage("res/characters/enemies/fire_monster/standard/hurt.png");
        BufferedImage fireballSheet = ImageLoader.LoadImage("res/characters/enemies/fire_monster/fireball.png");

        BufferedImage frozenRunSheet = ImageLoader.LoadImage("res/characters/enemies/frozen_guardian/standard/run.png");
        BufferedImage yetiSheet = ImageLoader.LoadImage("res/characters/enemies/yeti.png");

        fireMonsterRunLeft = loadAnimationFrames(fireRunSheet, PLAYER_FRAME_WIDTH, PLAYER_FRAME_HEIGHT, 0, 1, 8);
        fireMonsterRunRight = loadAnimationFrames(fireRunSheet, PLAYER_FRAME_WIDTH, PLAYER_FRAME_HEIGHT, 0, 3, 8);

        fireMonsterShootLeft = loadAnimationFrames(fireShootSheet, PLAYER_FRAME_WIDTH, PLAYER_FRAME_HEIGHT, 0, 1, 13);
        fireMonsterShootRight = flipAnimationHorizontally(fireMonsterShootLeft);

        fireMonsterDieLeft = loadAnimationFrames(fireHurtSheet, PLAYER_FRAME_WIDTH, PLAYER_FRAME_HEIGHT, 0, 0, 6);
        fireMonsterDieRight = flipAnimationHorizontally(fireMonsterDieLeft);

        fireballLeft = loadAnimationFrames(fireballSheet, 16, 16, 0, 4, 6);
        fireballRight = flipAnimationHorizontally(fireballLeft);

        frozenMonsterRunLeft = loadAnimationFrames(frozenRunSheet, PLAYER_FRAME_WIDTH, PLAYER_FRAME_HEIGHT, 0, 1, 8);
        frozenMonsterRunRight = loadAnimationFrames(frozenRunSheet, PLAYER_FRAME_WIDTH, PLAYER_FRAME_HEIGHT, 0, 3, 8);

        yetiRunRight = loadAnimationFrames(yetiSheet, PLAYER_FRAME_WIDTH, PLAYER_FRAME_HEIGHT, 0, 1, 8);
        yetiRunLeft = flipAnimationHorizontally(yetiRunRight);

        yetiChargeRight = loadAnimationFrames(yetiSheet, PLAYER_FRAME_WIDTH, PLAYER_FRAME_HEIGHT, 0, 2, 8);
        yetiChargeLeft = flipAnimationHorizontally(yetiChargeRight);

        yetiHurt = loadAnimationFrames(yetiSheet, PLAYER_FRAME_WIDTH, PLAYER_FRAME_HEIGHT, 0, 4, 8);
    }

    private static void loadFinalBossAssets() {
        finalBossAppear = loadSeparateAnimationFrames(
                "res/characters/enemies/final_boss/appear/",
                "appear_",
                1,
                15
        );

        finalBossIdle = loadSeparateAnimationFrames(
                "res/characters/enemies/final_boss/idle-walk/",
                "idle_",
                1,
                6
        );

        finalBossWalkRight = loadSeparateAnimationFrames(
                "res/characters/enemies/final_boss/idle-walk/",
                "idle_",
                1,
                6
        );

        finalBossWalkLeft = flipAnimationHorizontally(finalBossWalkRight);

        finalBossHit = loadSeparateAnimationFrames(
                "res/characters/enemies/final_boss/attack/",
                "hit_",
                1,
                6
        );

        finalBossDie = loadSeparateAnimationFrames(
                "res/characters/enemies/final_boss/die/",
                "die_",
                1,
                7
        );

        finalBossProjectile = loadSeparateAnimationFrames(
                "res/characters/enemies/final_boss/projectile/",
                "",
                1,
                5
        );
    }

    private static void loadLevelCompleteAssets() {
        levelCompleteFrame = ImageLoader.LoadImage("res/UI/levelcomplete/LevelCompleteFrame.png");

        levelCompleteNextButtonNormal = ImageLoader.LoadImage("res/UI/levelcomplete/NextButtonNormal.png");
        levelCompleteNextButtonPressed = ImageLoader.LoadImage("res/UI/levelcomplete/NextButtonPressed.png");

        levelCompleteHomeButtonNormal = ImageLoader.LoadImage("res/UI/levelcomplete/HomeButtonNormal.png");
        levelCompleteHomeButtonPressed = ImageLoader.LoadImage("res/UI/levelcomplete/HomeButtonPressed.png");
    }

    private static void loadGameOverAssets() {
        gameOverFrame = ImageLoader.LoadImage("res/UI/gameover/GameOverFrame.png");

        gameOverReplayButtonNormal = ImageLoader.LoadImage("res/UI/gameover/ReplayButtonNormal.png");
        gameOverReplayButtonPressed = ImageLoader.LoadImage("res/UI/gameover/ReplayButtonPressed.png");

        gameOverHomeButtonNormal = ImageLoader.LoadImage("res/UI/gameover/HomeButtonNormal.png");
        gameOverHomeButtonPressed = ImageLoader.LoadImage("res/UI/gameover/HomeButtonPressed.png");

        levelCompleteStar = ImageLoader.LoadImage("res/UI/levelcomplete/Star.png");
    }
    
    private static void loadChestTiles() {
        BufferedImage chestSheet = ImageLoader.LoadImage("res/level/4/objects/Chest4.png");

        if (chestSheet == null) {
            chestTiles = null;
            System.out.println("Nu s-a incarcat Chest.png");
            return;
        }

        int cols = chestSheet.getWidth() / Tile.TILE_WIDTH;
        int rows = chestSheet.getHeight() / Tile.TILE_HEIGHT;

        chestTiles = new BufferedImage[cols * rows];

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                int id = row * cols + col;

                chestTiles[id] = chestSheet.getSubimage(
                        col * Tile.TILE_WIDTH,
                        row * Tile.TILE_HEIGHT,
                        Tile.TILE_WIDTH,
                        Tile.TILE_HEIGHT
                );
            }
        }
    }

    public static void loadLevelAssets(int level) {
        BufferedImage groundSheetImage = null;
        BufferedImage flagSheetImage = null;
        BufferedImage decorationSheetImage = null;
        decorationTiles = null;
        lavaTiles = null;

        switch (level) {
            case 1:
                background1 = ImageLoader.LoadImage("res/level/1/background/1.png");
                background2 = ImageLoader.LoadImage("res/level/1/background/2.png");

                groundSheetImage = ImageLoader.LoadImage("res/level/1/tileSet/Ground.png");
                decorationSheetImage = ImageLoader.LoadImage("res/level/1/decorations/ForestDec.png");

                spike = ImageLoader.LoadImage("res/level/1/objects/Spike.png");
                wood = ImageLoader.LoadImage("res/level/1/objects/Wood.png");
                rope = ImageLoader.LoadImage("res/level/1/objects/Rope.png");

                flagSheetImage = ImageLoader.LoadImage("res/level/1/objects/Flag.png");
                break;

            case 2:
                background1 = ImageLoader.LoadImage("res/level/2/background/background2.png");
                background2 = null;

                groundSheetImage = ImageLoader.LoadImage("res/level/2/tileSet/Main2.png");
                decorationSheetImage = ImageLoader.LoadImage("res/level/2/decorations/IceDec.png");

                spike = ImageLoader.LoadImage("res/level/2/objects/IceSpike.png");
                wood = null;
                rope = null;

                flagSheetImage = ImageLoader.LoadImage("res/level/2/objects/IceFlag.png");
                break;

            case 3:
                background1 = ImageLoader.LoadImage("res/level/3/background/background3.png");
                background2 = null;

                groundSheetImage = ImageLoader.LoadImage("res/level/3/tileSet/Main3.png");
                decorationSheetImage = ImageLoader.LoadImage("res/level/3/decorations/FireDec.png");

                BufferedImage lavaSheetImage = ImageLoader.LoadImage("res/level/3/objects/Lava.png");
                lavaTiles = loadTiles(lavaSheetImage, TILE_WIDTH, TILE_HEIGHT);

                BufferedImage fireUrnSheetImage = ImageLoader.LoadImage("res/level/3/objects/FireUrn.png");
                fireUrnTiles = loadTiles(fireUrnSheetImage, TILE_WIDTH, TILE_HEIGHT);

                spike = null;
                wood = null;
                rope = null;

                flagSheetImage = ImageLoader.LoadImage("res/level/3/objects/FireFlag.png");
                break;

            case 4:
                background1 = ImageLoader.LoadImage("res/level/4/background/background4.png");
                background2 = null;

                groundSheetImage = ImageLoader.LoadImage("res/level/4/tileSet/Main4.png");
                decorationSheetImage = ImageLoader.LoadImage("res/level/4/decorations/CastleDec.png");

                spike = ImageLoader.LoadImage("res/level/4/objects/Spike.png");
                wood = null;
                rope = null;

                flagSheetImage = null;

                if (level == 4) {
                    loadChestTiles();
                }

                break;

            default:
                throw new IllegalArgumentException("Nivel invalid pentru assets: " + level);
        }

        groundTiles = loadTiles(groundSheetImage, TILE_WIDTH, TILE_HEIGHT);

        if (decorationTiles == null) {
            decorationTiles = loadTiles(decorationSheetImage, TILE_WIDTH, TILE_HEIGHT);
        }

        flagTiles = loadTiles(flagSheetImage, TILE_WIDTH, TILE_HEIGHT);
    }

    private static BufferedImage[] loadTiles(BufferedImage sheet, int tileWidth, int tileHeight) {
        if (sheet == null) {
            return new BufferedImage[0];
        }

        if (tileWidth <= 0 || tileHeight <= 0) {
            return new BufferedImage[0];
        }

        int columns = sheet.getWidth() / tileWidth;
        int rows = sheet.getHeight() / tileHeight;
        int totalTiles = columns * rows;

        if (columns <= 0 || rows <= 0 || totalTiles <= 0) {
            return new BufferedImage[0];
        }

        BufferedImage[] tiles = new BufferedImage[totalTiles];
        SpriteSheet spriteSheet = new SpriteSheet(sheet, tileWidth, tileHeight);

        for (int i = 0; i < totalTiles; i++) {
            tiles[i] = spriteSheet.cropByIndex(i, columns);
        }

        return tiles;
    }

    private static BufferedImage[] loadAnimationFrames(BufferedImage sheet,
                                                       int frameWidth,
                                                       int frameHeight,
                                                       int startColumn,
                                                       int row,
                                                       int frameCount) {
        if (sheet == null) {
            return new BufferedImage[0];
        }

        if (frameWidth <= 0 || frameHeight <= 0 || startColumn < 0 || row < 0 || frameCount <= 0) {
            return new BufferedImage[0];
        }

        int columns = sheet.getWidth() / frameWidth;
        int rows = sheet.getHeight() / frameHeight;

        if (columns <= 0 || rows <= 0 || row >= rows || startColumn >= columns) {
            return new BufferedImage[0];
        }

        int availableFrames = columns - startColumn;
        int safeFrameCount = Math.min(frameCount, availableFrames);

        BufferedImage[] animation = new BufferedImage[safeFrameCount];
        SpriteSheet spriteSheet = new SpriteSheet(sheet, frameWidth, frameHeight);

        for (int i = 0; i < safeFrameCount; i++) {
            animation[i] = spriteSheet.crop(startColumn + i, row);
        }

        return animation;
    }

    private static BufferedImage[] loadSeparateAnimationFrames(String folderPath,
                                                               String filePrefix,
                                                               int startIndex,
                                                               int frameCount) {
        if (folderPath == null || filePrefix == null || frameCount <= 0) {
            return new BufferedImage[0];
        }

        BufferedImage[] animation = new BufferedImage[frameCount];

        for (int i = 0; i < frameCount; i++) {
            int frameIndex = startIndex + i;
            String path = folderPath + filePrefix + frameIndex + ".png";
            animation[i] = ImageLoader.LoadImage(path);
        }

        return animation;
    }

    private static BufferedImage[] flipAnimationHorizontally(BufferedImage[] animation) {
        if (animation == null || animation.length == 0) {
            return new BufferedImage[0];
        }

        BufferedImage[] flippedAnimation = new BufferedImage[animation.length];

        for (int i = 0; i < animation.length; i++) {
            BufferedImage original = animation[i];

            if (original == null) {
                flippedAnimation[i] = null;
                continue;
            }

            int width = original.getWidth();
            int height = original.getHeight();

            BufferedImage flipped = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    flipped.setRGB(width - 1 - x, y, original.getRGB(x, y));
                }
            }

            flippedAnimation[i] = flipped;
        }

        return flippedAnimation;
    }

    public static BufferedImage getGroundTile(int id) {
        if (groundTiles == null || id < 0 || id >= groundTiles.length) {
            return null;
        }

        return groundTiles[id];
    }

    public static BufferedImage getDecorationTile(int id) {
        if (decorationTiles == null || id < 0 || id >= decorationTiles.length) {
            return null;
        }

        return decorationTiles[id];
    }

    public static BufferedImage getFlagTile(int id) {
        if (flagTiles == null || id < 0 || id >= flagTiles.length) {
            return null;
        }

        return flagTiles[id];
    }

    public static BufferedImage getLavaTile(int id) {
        if (lavaTiles == null || id < 0 || id >= lavaTiles.length) {
            return null;
        }

        return lavaTiles[id];
    }

    public static BufferedImage getFireUrnTile(int id) {
        if (fireUrnTiles == null || id < 0 || id >= fireUrnTiles.length) {
            return null;
        }

        return fireUrnTiles[id];
    }

    public static BufferedImage getChestTile(int id) {
        if (chestTiles == null || id < 0 || id >= chestTiles.length) {
            return null;
        }

        return chestTiles[id];
    }
}