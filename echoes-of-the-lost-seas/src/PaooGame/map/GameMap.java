package PaooGame.map;

import PaooGame.graphics.Assets;
import PaooGame.level.RampConfig;
import PaooGame.tile.Tile;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

/**
 * @brief Retine structura hartii incarcate si ofera acces la dale, obiecte si zone speciale
 */
public class GameMap {

    private int[][] mainLayer;
    private int[][] decorationLayer;
    private int[][] woodLayer;
    private int[][] ropeLayer;
    private int[][] spikeLayer;
    private int[][] flagLayer;
    private int[][] breakableLayer;
    private int[][] chestLayer;

    private static final int BOSS_ENTRANCE_LOCK_COLUMN = 90;
    private static final int BOSS_ENTRANCE_LOCK_START_ROW = 19;
    private static final int BOSS_ENTRANCE_LOCK_END_ROW = 24;
    private static final int BOSS_ENTRANCE_LOCK_TILE_ID = 9;

    private boolean bossEntranceBlocked;
    private int[] bossEntranceOriginalTiles;

    private final RampConfig rampConfig;

    private int lavaFrame = 0;
    private int lavaAnimationCounter = 0;
    private static final int LAVA_ANIMATION_SPEED = 4;

    public GameMap(String mainPath,
                   String decorationPath,
                   String woodPath,
                   String ropePath,
                   String spikePath,
                   String flagPath,
                   String breakablePath,
                   String chestPath,
                   RampConfig rampConfig) {
        mainLayer = loadRequiredLayer(mainPath, "main");
        decorationLayer = loadOptionalLayer(decorationPath);
        woodLayer = loadOptionalLayer(woodPath);
        ropeLayer = loadOptionalLayer(ropePath);
        spikeLayer = loadOptionalLayer(spikePath);
        flagLayer = loadOptionalLayer(flagPath);
        breakableLayer = loadOptionalLayer(breakablePath);
        chestLayer = loadOptionalLayer(chestPath);

        bossEntranceBlocked = false;
        bossEntranceOriginalTiles = null;

        if (rampConfig == null) {
            this.rampConfig = RampConfig.empty();
        } else {
            this.rampConfig = rampConfig;
        }
    }

    private int[][] loadRequiredLayer(String path, String layerName) {
        if (path == null || path.isEmpty()) {
            throw new IllegalArgumentException("Layer-ul obligatoriu lipseste: " + layerName);
        }

        return MapLoader.loadMap(path);
    }

    private int[][] loadOptionalLayer(String path) {
        if (path == null || path.isEmpty()) {
            return null;
        }

        return MapLoader.loadMap(path);
    }

    private int getStartCol(int cameraX) {
        return Math.max(0, cameraX / Tile.TILE_WIDTH);
    }

    private int getEndCol(int cameraX, int screenWidth, int layerWidth) {
        return Math.min(layerWidth, (cameraX + screenWidth) / Tile.TILE_WIDTH + 2);
    }

    /**
     * @brief Deseneaza o parte importanta a scenei sau a interfetei
     * @param g contextul grafic pe care se deseneaza elementul
     * @param cameraX valoarea folosita de metoda in logica descrisa
     * @param screenWidth valoarea folosita de metoda in logica descrisa
     */
    public void Draw(Graphics g, int cameraX, int screenWidth) {
        updateLavaAnimation();

        drawTileLayer(g, mainLayer, cameraX, screenWidth);
        drawDecorationLayer(g, cameraX, screenWidth);
        drawObjectLayer(g, woodLayer, Assets.wood, cameraX, screenWidth, Tile.TILE_WIDTH, Tile.TILE_HEIGHT);
        drawObjectLayer(g, ropeLayer, Assets.rope, cameraX, screenWidth, Tile.TILE_WIDTH, Tile.TILE_HEIGHT);

        if (Assets.lavaTiles != null && Assets.lavaTiles.length > 0) {
            drawLavaLayer(g, cameraX, screenWidth);
        } else {
            drawObjectLayer(g, spikeLayer, Assets.spike, cameraX, screenWidth, Tile.TILE_WIDTH, Tile.TILE_HEIGHT);
        }

        drawFlagLayer(g, cameraX, screenWidth);

        drawBreakableLayer(g, cameraX, screenWidth);

        drawChestLayer(g, cameraX, screenWidth);
    }

    private void updateLavaAnimation() {
        if (Assets.lavaTiles == null || Assets.lavaTiles.length == 0) {
            return;
        }

        lavaAnimationCounter++;

        if (lavaAnimationCounter >= LAVA_ANIMATION_SPEED) {
            lavaAnimationCounter = 0;
            lavaFrame++;

            if (lavaFrame >= Tile.TILE_WIDTH) {
                lavaFrame = 0;
            }
        }
    }


    private void drawLavaLayer(Graphics g, int cameraX, int screenWidth) {
        if (spikeLayer == null || Assets.lavaTiles == null || Assets.lavaTiles.length == 0) {
            return;
        }

        int startCol = getStartCol(cameraX);
        int endCol = getEndCol(cameraX, screenWidth, spikeLayer[0].length);

        for (int row = 0; row < spikeLayer.length; row++) {
            for (int col = startCol; col < endCol; col++) {
                int tileId = spikeLayer[row][col];

                if (tileId < 0) {
                    continue;
                }

                BufferedImage lavaTile = Assets.getLavaTile(tileId);

                if (lavaTile == null) {
                    continue;
                }

                int drawX = col * Tile.TILE_WIDTH - cameraX;
                int drawY = row * Tile.TILE_HEIGHT;

                Graphics lavaGraphics = g.create(drawX, drawY, Tile.TILE_WIDTH, Tile.TILE_HEIGHT);

                lavaGraphics.drawImage(
                        lavaTile,
                        -lavaFrame,
                        0,
                        Tile.TILE_WIDTH,
                        Tile.TILE_HEIGHT,
                        null
                );

                lavaGraphics.drawImage(
                        lavaTile,
                        Tile.TILE_WIDTH - lavaFrame,
                        0,
                        Tile.TILE_WIDTH,
                        Tile.TILE_HEIGHT,
                        null
                );

                lavaGraphics.dispose();
            }
        }
    }

    private void drawTileLayer(Graphics g, int[][] layer, int cameraX, int screenWidth) {
        if (layer == null) {
            return;
        }

        int startCol = getStartCol(cameraX);
        int endCol = getEndCol(cameraX, screenWidth, layer[0].length);

        for (int row = 0; row < layer.length; row++) {
            for (int col = startCol; col < endCol; col++) {
                int tileId = layer[row][col];

                if (tileId < 0 || tileId >= Tile.tiles.length) {
                    continue;
                }

                Tile tile = Tile.tiles[tileId];

                if (tile != null) {
                    tile.Draw(g, col * Tile.TILE_WIDTH - cameraX, row * Tile.TILE_HEIGHT);
                }
            }
        }
    }

    private void drawDecorationLayer(Graphics g, int cameraX, int screenWidth) {
        if (decorationLayer == null) {
            return;
        }

        int startCol = getStartCol(cameraX);
        int endCol = getEndCol(cameraX, screenWidth, decorationLayer[0].length);

        for (int row = 0; row < decorationLayer.length; row++) {
            for (int col = startCol; col < endCol; col++) {
                int tileId = decorationLayer[row][col];

                if (tileId < 0) {
                    continue;
                }

                BufferedImage decorationTile = Assets.getDecorationTile(tileId);

                if (decorationTile == null) {
                    continue;
                }

                g.drawImage(
                        decorationTile,
                        col * Tile.TILE_WIDTH - cameraX,
                        row * Tile.TILE_HEIGHT,
                        Tile.TILE_WIDTH,
                        Tile.TILE_HEIGHT,
                        null
                );
            }
        }
    }

    private void drawObjectLayer(Graphics g,
                                 int[][] layer,
                                 BufferedImage image,
                                 int cameraX,
                                 int screenWidth,
                                 int width,
                                 int height) {
        if (layer == null || image == null) {
            return;
        }

        int startCol = getStartCol(cameraX);
        int endCol = getEndCol(cameraX, screenWidth, layer[0].length);

        for (int row = 0; row < layer.length; row++) {
            for (int col = startCol; col < endCol; col++) {
                int tileId = layer[row][col];

                if (tileId < 0) {
                    continue;
                }

                g.drawImage(
                        image,
                        col * Tile.TILE_WIDTH - cameraX,
                        row * Tile.TILE_HEIGHT,
                        width,
                        height,
                        null
                );
            }
        }
    }

    private void drawFlagLayer(Graphics g, int cameraX, int screenWidth) {
        if (flagLayer == null) {
            return;
        }

        int startCol = getStartCol(cameraX);
        int endCol = getEndCol(cameraX, screenWidth, flagLayer[0].length);

        for (int row = 0; row < flagLayer.length; row++) {
            for (int col = startCol; col < endCol; col++) {
                int tileId = flagLayer[row][col];

                if (tileId < 0) {
                    continue;
                }

                BufferedImage flagTile = Assets.getFlagTile(tileId);

                if (flagTile == null) {
                    continue;
                }

                g.drawImage(
                        flagTile,
                        col * Tile.TILE_WIDTH - cameraX,
                        row * Tile.TILE_HEIGHT,
                        Tile.TILE_WIDTH,
                        Tile.TILE_HEIGHT,
                        null
                );
            }
        }
    }
    private void drawBreakableLayer(Graphics g, int cameraX, int screenWidth) {
        if (breakableLayer == null) {
            return;
        }

        int startCol = getStartCol(cameraX);
        int endCol = getEndCol(cameraX, screenWidth, breakableLayer[0].length);

        for (int row = 0; row < breakableLayer.length; row++) {
            for (int col = startCol; col < endCol; col++) {
                int tileId = breakableLayer[row][col];

                if (tileId < 0) {
                    continue;
                }

                BufferedImage urnTile = Assets.getFireUrnTile(tileId);

                if (urnTile == null) {
                    continue;
                }

                g.drawImage(
                        urnTile,
                        col * Tile.TILE_WIDTH - cameraX,
                        row * Tile.TILE_HEIGHT,
                        Tile.TILE_WIDTH,
                        Tile.TILE_HEIGHT,
                        null
                );
            }
        }
    }

    public Tile getMainTile(int x, int y) {
        return getTileFromLayer(mainLayer, x, y);
    }

    public Tile getWoodTile(int x, int y) {
        return getTileFromLayer(woodLayer, x, y);
    }

    public Tile getRopeTile(int x, int y) {
        return getTileFromLayer(ropeLayer, x, y);
    }

    public Tile getSpikeTile(int x, int y) {
        return getTileFromLayer(spikeLayer, x, y);
    }

    private Tile getTileFromLayer(int[][] layer, int x, int y) {
        if (layer == null || y < 0 || y >= layer.length || x < 0 || x >= layer[0].length) {
            return null;
        }

        int tileId = layer[y][x];

        if (tileId < 0 || tileId >= Tile.tiles.length) {
            return null;
        }

        return Tile.tiles[tileId];
    }

    private int getMainTileId(int x, int y) {
        if (mainLayer == null || y < 0 || y >= mainLayer.length || x < 0 || x >= mainLayer[0].length) {
            return -1;
        }

        return mainLayer[y][x];
    }

    public boolean isSolidTile(int x, int y) {
        Tile tile = getMainTile(x, y);

        if (tile == null) {
            return false;
        }

        int tileId = getMainTileId(x, y);

        if (rampConfig.isRamp(tileId)) {
            return false;
        }

        return tile.IsSolid();
    }

    public boolean isRampTile(int x, int y) {
        int tileId = getMainTileId(x, y);
        return rampConfig.isRamp(tileId);
    }

    public boolean isRampLeftTile(int x, int y) {
        int tileId = getMainTileId(x, y);
        return rampConfig.isRampLeft(tileId);
    }

    public boolean isRampRightTile(int x, int y) {
        int tileId = getMainTileId(x, y);
        return rampConfig.isRampRight(tileId);
    }

    public int getRampY(int tileX, int tileY, int worldX) {
        int tileId = getMainTileId(tileX, tileY);

        if (!rampConfig.isRamp(tileId)) {
            return tileY * Tile.TILE_HEIGHT;
        }

        int localX = worldX - tileX * Tile.TILE_WIDTH;

        if (localX < 0) {
            localX = 0;
        }

        if (localX >= Tile.TILE_WIDTH) {
            localX = Tile.TILE_WIDTH - 1;
        }

        int tileTopY = tileY * Tile.TILE_HEIGHT;

        if (rampConfig.isRampRight(tileId)) {
            return getShortRampRightY(tileTopY, localX);
        }

        if (rampConfig.isRampLeft(tileId)) {
            return getShortRampLeftY(tileTopY, localX);
        }

        if (rampConfig.isLongRampRightLower(tileId)) {
            return getLongRampRightLowerY(tileTopY, localX);
        }

        if (rampConfig.isLongRampRightUpper(tileId)) {
            return getLongRampRightUpperY(tileTopY, localX);
        }

        if (rampConfig.isLongRampLeftUpper(tileId)) {
            return getLongRampLeftUpperY(tileTopY, localX);
        }

        if (rampConfig.isLongRampLeftLower(tileId)) {
            return getLongRampLeftLowerY(tileTopY, localX);
        }

        return tileTopY;
    }

    private int getShortRampRightY(int tileTopY, int localX) {
        return tileTopY + Tile.TILE_HEIGHT - 1 - localX;
    }

    private int getShortRampLeftY(int tileTopY, int localX) {
        return tileTopY + localX;
    }

    private int getLongRampRightLowerY(int tileTopY, int localX) {
        return tileTopY + Tile.TILE_HEIGHT - 1 - localX / 2;
    }

    private int getLongRampRightUpperY(int tileTopY, int localX) {
        return tileTopY + Tile.TILE_HEIGHT / 2 - 1 - localX / 2;
    }

    private int getLongRampLeftUpperY(int tileTopY, int localX) {
        return tileTopY + localX / 2;
    }

    private int getLongRampLeftLowerY(int tileTopY, int localX) {
        return tileTopY + Tile.TILE_HEIGHT / 2 + localX / 2;
    }

    public boolean hasWoodAt(int x, int y) {
        return hasTileAt(woodLayer, x, y);
    }

    public boolean hasRopeAt(int x, int y) {
        return hasTileAt(ropeLayer, x, y);
    }

    public boolean hasSpikeAt(int x, int y) {
        return hasTileAt(spikeLayer, x, y);
    }

    public boolean hasFlagAt(int x, int y) {
        return hasTileAt(flagLayer, x, y);
    }

    public boolean breakUrnNearPlayer(int playerX, int playerY, int playerWidth, int playerHeight) {
        if (breakableLayer == null) {
            return false;
        }

        int centerX = playerX + playerWidth / 2;
        int centerY = playerY + playerHeight / 2;

        int tileX = centerX / Tile.TILE_WIDTH;
        int tileY = centerY / Tile.TILE_HEIGHT;

        for (int row = tileY - 1; row <= tileY + 1; row++) {
            for (int col = tileX - 2; col <= tileX + 2; col++) {

                if (row < 0 || row >= breakableLayer.length ||
                    col < 0 || col >= breakableLayer[0].length) {
                    continue;
                }

                int tileId = breakableLayer[row][col];

                if (tileId != 0 && tileId != 1 && tileId != 10 && tileId != 11) {
                    continue;
                }

                int leftCol = col;
                int topRow = row;

                if (tileId == 1 || tileId == 11) {
                    leftCol = col - 1;
                }

                if (tileId == 10 || tileId == 11) {
                    topRow = row - 1;
                }

                if (topRow < 0 || topRow + 1 >= breakableLayer.length ||
                    leftCol < 0 || leftCol + 1 >= breakableLayer[0].length) {
                    return false;
                }

                breakableLayer[topRow][leftCol] = 8;
                breakableLayer[topRow][leftCol + 1] = 9;
                breakableLayer[topRow + 1][leftCol] = 18;
                breakableLayer[topRow + 1][leftCol + 1] = 19;

                return true;
            }
        }

        return false;
    }

    public boolean openChestNearPlayer(int playerX, int playerY, int playerWidth, int playerHeight) {
        if (chestLayer == null) {
            return false;
        }

        int centerX = playerX + playerWidth / 2;
        int centerY = playerY + playerHeight / 2;

        int tileX = centerX / Tile.TILE_WIDTH;
        int tileY = centerY / Tile.TILE_HEIGHT;

        for (int row = tileY - 1; row <= tileY + 1; row++) {
            for (int col = tileX - 2; col <= tileX + 2; col++) {

                if (row < 0 || row >= chestLayer.length ||
                    col < 0 || col >= chestLayer[0].length) {
                    continue;
                }

                int tileId = chestLayer[row][col];

                if (tileId != 0 && tileId != 1 && tileId != 5 && tileId != 6) {
                    continue;
                }

                int leftCol = col;
                int topRow = row;

                if (tileId == 1 || tileId == 6) {
                    leftCol = col - 1;
                }

                if (tileId == 5 || tileId == 6) {
                    topRow = row - 1;
                }

                if (topRow < 0 || topRow + 1 >= chestLayer.length ||
                    leftCol < 0 || leftCol + 1 >= chestLayer[0].length) {
                    return false;
                }

                chestLayer[topRow][leftCol] = 3;
                chestLayer[topRow][leftCol + 1] = 4;
                chestLayer[topRow + 1][leftCol] = 8;
                chestLayer[topRow + 1][leftCol + 1] = 9;

                return true;
            }
        }

        return false;
    }

    private boolean hasTileAt(int[][] layer, int x, int y) {
        if (layer == null || y < 0 || y >= layer.length || x < 0 || x >= layer[0].length) {
            return false;
        }

        return layer[y][x] >= 0;
    }

    public void collectWood(int x, int y) {
        removeTileFromLayer(woodLayer, x, y);
    }

    public void collectRope(int x, int y) {
        removeTileFromLayer(ropeLayer, x, y);
    }

    private void removeTileFromLayer(int[][] layer, int x, int y) {
        if (layer == null || y < 0 || y >= layer.length || x < 0 || x >= layer[0].length) {
            return;
        }

        layer[y][x] = -1;
    }

    private void drawChestLayer(Graphics g, int cameraX, int screenWidth) {
        if (chestLayer == null) {
            return;
        }

        int startCol = getStartCol(cameraX);
        int endCol = getEndCol(cameraX, screenWidth, chestLayer[0].length);

        for (int row = 0; row < chestLayer.length; row++) {
            for (int col = startCol; col < endCol; col++) {
                int tileId = chestLayer[row][col];

                if (tileId < 0) {
                    continue;
                }

                BufferedImage chestTile = Assets.getChestTile(tileId);

                if (chestTile == null) {
                    continue;
                }

                g.drawImage(
                        chestTile,
                        col * Tile.TILE_WIDTH - cameraX,
                        row * Tile.TILE_HEIGHT,
                        Tile.TILE_WIDTH,
                        Tile.TILE_HEIGHT,
                        null
                );
            }
        }
    }


    public void setBossEntranceBlocked(boolean blocked) {
        if (mainLayer == null || mainLayer.length == 0) {
            return;
        }

        if (BOSS_ENTRANCE_LOCK_COLUMN < 0 || BOSS_ENTRANCE_LOCK_COLUMN >= mainLayer[0].length) {
            return;
        }

        int startRow = Math.max(0, BOSS_ENTRANCE_LOCK_START_ROW);
        int endRow = Math.min(mainLayer.length - 1, BOSS_ENTRANCE_LOCK_END_ROW);

        if (startRow > endRow) {
            return;
        }

        if (bossEntranceOriginalTiles == null) {
            bossEntranceOriginalTiles = new int[endRow - startRow + 1];

            for (int row = startRow; row <= endRow; row++) {
                bossEntranceOriginalTiles[row - startRow] = mainLayer[row][BOSS_ENTRANCE_LOCK_COLUMN];
            }
        }

        if (bossEntranceBlocked == blocked) {
            return;
        }

        bossEntranceBlocked = blocked;

        for (int row = startRow; row <= endRow; row++) {
            if (blocked) {
                mainLayer[row][BOSS_ENTRANCE_LOCK_COLUMN] = BOSS_ENTRANCE_LOCK_TILE_ID;
            } else {
                mainLayer[row][BOSS_ENTRANCE_LOCK_COLUMN] = bossEntranceOriginalTiles[row - startRow];
            }
        }
    }

    public boolean isBossEntranceBlocked() {
        return bossEntranceBlocked;
    }

    public int getWidth() {
        if (mainLayer == null || mainLayer.length == 0) {
            return 0;
        }

        return mainLayer[0].length;
    }

    public int getHeight() {
        if (mainLayer == null) {
            return 0;
        }

        return mainLayer.length;
    }

    public int[][] getMainLayer() {
        return mainLayer;
    }

    public int[][] getDecorationLayer() {
        return decorationLayer;
    }

    public int[][] getWoodLayer() {
        return woodLayer;
    }

    public int[][] getRopeLayer() {
        return ropeLayer;
    }

    public int[][] getSpikeLayer() {
        return spikeLayer;
    }

    public int[][] getFlagLayer() {
        return flagLayer;
    }
}