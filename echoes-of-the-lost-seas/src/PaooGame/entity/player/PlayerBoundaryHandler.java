package PaooGame.entity.player;

import PaooGame.core.Game;
import PaooGame.map.GameMap;
import PaooGame.tile.Tile;

/**
 * @brief Separa verificarile de limita ale jucatorului fata de harta si zone speciale
 */
public class PlayerBoundaryHandler {
    private static final float RAMP_SNAP_DISTANCE = 24f;
    private static final float RAMP_MAX_DROP_DISTANCE = Tile.TILE_HEIGHT * 2f;
    private static final int RAMP_ENTRY_CHECK_DISTANCE = Tile.TILE_WIDTH;

    private final Game game;

    public PlayerBoundaryHandler(Game game) {
        this.game = game;
    }

    public boolean collisionWithSolidTile(int worldX, int worldY) {
        GameMap map = game.getMap();

        if (map == null) {
            return false;
        }

        int tileX = worldX / Tile.TILE_WIDTH;
        int tileY = worldY / Tile.TILE_HEIGHT;

        return map.isSolidTile(tileX, tileY);
    }

    public boolean collisionWithRampTile(int worldX, int worldY) {
        GameMap map = game.getMap();

        if (map == null) {
            return false;
        }

        int tileX = worldX / Tile.TILE_WIDTH;
        int tileY = worldY / Tile.TILE_HEIGHT;

        return map.isRampTile(tileX, tileY);
    }

    public boolean canEnterRampFromRight(float x, float y, int width, int height, int futureRightX) {
        int feetY = (int) (y + height);

        return isRampNearWorldPoint(futureRightX, feetY)
                || isRampNearWorldPoint(futureRightX, feetY + Tile.TILE_HEIGHT / 2)
                || isRampNearWorldPoint(futureRightX + RAMP_ENTRY_CHECK_DISTANCE, feetY)
                || isRampNearWorldPoint(futureRightX + RAMP_ENTRY_CHECK_DISTANCE, feetY + Tile.TILE_HEIGHT / 2);
    }

    public boolean canEnterRampFromLeft(float x, float y, int width, int height, int futureLeftX) {
        int feetY = (int) (y + height);

        return isRampNearWorldPoint(futureLeftX, feetY)
                || isRampNearWorldPoint(futureLeftX, feetY + Tile.TILE_HEIGHT / 2)
                || isRampNearWorldPoint(futureLeftX - RAMP_ENTRY_CHECK_DISTANCE, feetY)
                || isRampNearWorldPoint(futureLeftX - RAMP_ENTRY_CHECK_DISTANCE, feetY + Tile.TILE_HEIGHT / 2);
    }

    public BoundaryResult tryStepOntoSolidRampExit(
            float x,
            float y,
            int width,
            int height,
            float velocityY,
            float xMove,
            boolean facingRight,
            int collisionX,
            boolean movingRight
    ) {
        GameMap map = game.getMap();

        if (map == null || velocityY < 0) {
            return BoundaryResult.noChange(x, y, velocityY);
        }

        int feetY = (int) (y + height - 1);
        int tileX = collisionX / Tile.TILE_WIDTH;
        int tileY = feetY / Tile.TILE_HEIGHT;

        if (!map.isSolidTile(tileX, tileY)) {
            return BoundaryResult.noChange(x, y, velocityY);
        }

        int solidTopY = tileY * Tile.TILE_HEIGHT;
        float playerBottomY = y + height;

        boolean closeEnoughToStep = playerBottomY >= solidTopY - RAMP_SNAP_DISTANCE
                && playerBottomY <= solidTopY + RAMP_SNAP_DISTANCE;

        if (!closeEnoughToStep) {
            return BoundaryResult.noChange(x, y, velocityY);
        }

        int rampCheckX;

        if (movingRight) {
            rampCheckX = (int) x;
        } else {
            rampCheckX = (int) (x + width - 1);
        }

        int rampCheckY = (int) (y + height);

        boolean comingFromRamp = isRampNearWorldPoint(rampCheckX, rampCheckY)
                || isRampNearWorldPoint(rampCheckX, rampCheckY + Tile.TILE_HEIGHT / 2)
                || findBestRampUnderPlayer(x, y, width, height, xMove, facingRight) != null;

        if (!comingFromRamp) {
            return BoundaryResult.noChange(x, y, velocityY);
        }

        return new BoundaryResult(
                x,
                solidTopY - height,
                0,
                true,
                true
        );
    }

    public BoundaryResult snapToRamp(
            float x,
            float y,
            int width,
            int height,
            float velocityY,
            float xMove,
            boolean facingRight
    ) {
        GameMap map = game.getMap();

        if (map == null || velocityY < 0) {
            return BoundaryResult.noChange(x, y, velocityY);
        }

        RampCheck rampCheck = findBestRampUnderPlayer(
                x,
                y,
                width,
                height,
                xMove,
                facingRight
        );

        if (rampCheck == null) {
            return BoundaryResult.noChange(x, y, velocityY);
        }

        int rampSurfaceY = map.getRampY(
                rampCheck.tileX,
                rampCheck.tileY,
                rampCheck.worldX
        );

        float playerBottomY = y + height;

        if (playerBottomY >= rampSurfaceY - RAMP_SNAP_DISTANCE
                && playerBottomY <= rampSurfaceY + RAMP_MAX_DROP_DISTANCE) {
            return new BoundaryResult(
                    x,
                    rampSurfaceY - height,
                    0,
                    true,
                    true
            );
        }

        return BoundaryResult.noChange(x, y, velocityY);
    }

    public boolean isStandingOnGround(
            float x,
            float y,
            int width,
            int height,
            float xMove,
            boolean facingRight
    ) {
        GameMap map = game.getMap();

        if (map == null) {
            return false;
        }

        int feetY = (int) (y + height + 1);

        int leftX = (int) x;
        int rightX = (int) (x + width - 1);
        int centerX = (int) (x + width / 2);

        boolean leftFoot = collisionWithSolidTile(leftX, feetY);
        boolean rightFoot = collisionWithSolidTile(rightX, feetY);

        RampCheck frontRamp = findBestRampUnderPlayer(
                x,
                y,
                width,
                height,
                xMove,
                facingRight
        );

        RampCheck centerRamp = findRampAtX(
                map,
                x,
                y,
                height,
                centerX,
                feetY
        );

        return leftFoot || rightFoot || frontRamp != null || centerRamp != null;
    }

    public BoundaryResult clampToMapBounds(
            float x,
            float y,
            int width,
            int height,
            float velocityY
    ) {
        GameMap map = game.getMap();

        if (map == null) {
            return BoundaryResult.noChange(x, y, velocityY);
        }

        int maxX = map.getWidth() * Tile.TILE_WIDTH - width;
        int maxY = map.getHeight() * Tile.TILE_HEIGHT - height;

        boolean onGround = false;
        boolean changed = false;

        if (x < 0) {
            x = 0;
            changed = true;
        }

        if (x > maxX) {
            x = maxX;
            changed = true;
        }

        if (y < 0) {
            y = 0;
            velocityY = 0;
            changed = true;
        }

        if (y > maxY) {
            y = maxY;
            velocityY = 0;
            onGround = true;
            changed = true;
        }

        return new BoundaryResult(x, y, velocityY, onGround, changed);
    }

    private RampCheck findBestRampUnderPlayer(
            float x,
            float y,
            int width,
            int height,
            float xMove,
            boolean facingRight
    ) {
        GameMap map = game.getMap();

        if (map == null) {
            return null;
        }

        int feetY = (int) (y + height);

        int frontX;
        int centerX = (int) (x + width / 2);
        int backX;

        if (xMove > 0 || facingRight) {
            frontX = (int) (x + width - 1);
            backX = (int) x;
        } else {
            frontX = (int) x;
            backX = (int) (x + width - 1);
        }

        RampCheck frontRamp = findRampAtX(map, x, y, height, frontX, feetY);

        if (frontRamp != null) {
            return frontRamp;
        }

        RampCheck centerRamp = findRampAtX(map, x, y, height, centerX, feetY);

        if (centerRamp != null) {
            return centerRamp;
        }

        return findRampAtX(map, x, y, height, backX, feetY);
    }

    private RampCheck findRampAtX(
            GameMap map,
            float x,
            float y,
            int height,
            int checkX,
            int feetY
    ) {
        int tileX = checkX / Tile.TILE_WIDTH;
        int baseTileY = feetY / Tile.TILE_HEIGHT;

        RampCheck bestRamp = null;
        float bestDistance = Float.MAX_VALUE;
        float playerBottomY = y + height;

        for (int offset = -2; offset <= 2; offset++) {
            int tileY = baseTileY + offset;

            if (!map.isRampTile(tileX, tileY)) {
                continue;
            }

            int rampSurfaceY = map.getRampY(tileX, tileY, checkX);
            float distanceFromSurface = playerBottomY - rampSurfaceY;

            boolean closeEnoughToSnap = distanceFromSurface >= -RAMP_SNAP_DISTANCE
                    && distanceFromSurface <= RAMP_MAX_DROP_DISTANCE;

            if (!closeEnoughToSnap) {
                continue;
            }

            float absDistance = Math.abs(distanceFromSurface);

            if (absDistance < bestDistance) {
                bestDistance = absDistance;
                bestRamp = new RampCheck(tileX, tileY, checkX);
            }
        }

        return bestRamp;
    }

    private boolean isRampNearWorldPoint(int worldX, int worldY) {
        GameMap map = game.getMap();

        if (map == null) {
            return false;
        }

        int tileX = worldX / Tile.TILE_WIDTH;
        int tileY = worldY / Tile.TILE_HEIGHT;

        if (map.isRampTile(tileX, tileY)) {
            return true;
        }

        if (map.isRampTile(tileX, tileY + 1)) {
            return true;
        }

        return map.isRampTile(tileX, tileY - 1);
    }

    /**
     * @brief Descrie rolul clasei BoundaryResult in arhitectura jocului
     */
    public static class BoundaryResult {
        public final float x;
        public final float y;
        public final float velocityY;
        public final boolean onGround;
        public final boolean changed;

        public BoundaryResult(
                float x,
                float y,
                float velocityY,
                boolean onGround,
                boolean changed
        ) {
            this.x = x;
            this.y = y;
            this.velocityY = velocityY;
            this.onGround = onGround;
            this.changed = changed;
        }

        public static BoundaryResult noChange(float x, float y, float velocityY) {
            return new BoundaryResult(x, y, velocityY, false, false);
        }
    }

    /**
     * @brief Descrie rolul clasei RampCheck in arhitectura jocului
     */
    private static class RampCheck {
        private final int tileX;
        private final int tileY;
        private final int worldX;

        private RampCheck(int tileX, int tileY, int worldX) {
            this.tileX = tileX;
            this.tileY = tileY;
            this.worldX = worldX;
        }
    }
}