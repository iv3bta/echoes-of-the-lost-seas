package PaooGame.core.state;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.Iterator;

import PaooGame.core.Game;
import PaooGame.core.GameState;
import PaooGame.entity.enemy.Enemy;
import PaooGame.entity.enemy.spirit_boss.SpiritBoss;
import PaooGame.entity.enemy.spirit_boss.SpiritBossFightController;

/**
 * @brief Starea in care se desfasoara efectiv jocul, cu actualizare de harta, jucator, inamici si interfata
 */
public class PlayingState extends AbstractState {
    public PlayingState(Game game) { super(game); }

    /**
     * @brief Actualizeaza o stare interna care influenteaza gameplay-ul in cadrele urmatoare
     */
    @Override
    public void update() {
        boolean escapeNow = game.keyManager != null && game.keyManager.escape;

        if (escapeNow && !game.previousEscapePressed) {
            game.setGameState(GameState.PAUSED);
            game.previousEscapePressed = escapeNow;
            return;
        }

        updateAttackInteractions();

        game.previousEscapePressed = escapeNow;

        if (game.levelManager == null || game.levelManager.getCurrentLevel() != 4) {
            game.updateLevelTimer();
        }

        if (game.player != null) {
            game.player.tick();
        }

        updateSpiritBossFight();
        updateEnemies();

        if (game.npcManager != null) {
            game.npcManager.tick();
        }

        updateCamera();
    }

    /**
     * @brief Coordoneaza o secventa de lupta unde ordinea actualizarilor este importanta
     */
    private void updateAttackInteractions() {
        boolean attackNow = game.keyManager != null && game.keyManager.attack;

        if (attackNow && !game.previousAttackPressed && game.map != null && game.player != null && game.levelManager != null) {
            if (game.levelManager.getCurrentLevel() == 3) {
                boolean brokeUrn = game.map.breakUrnNearPlayer(
                        (int) game.player.getX(),
                        (int) game.player.getY(),
                        game.player.getWidth(),
                        game.player.getHeight()
                );

                if (brokeUrn) {
                    game.level3BrokenUrns++;

                    if (game.level3BrokenUrns >= Game.LEVEL3_TOTAL_URNS) {
                        game.level3KeyCollected = true;
                        System.out.println("Ai gasit cheia!");
                    } else {
                        System.out.println("Urna sparta!");
                    }
                }
            }

            if (game.levelManager.getCurrentLevel() == 4) {
                if (!game.isLevel4BossDefeated()) {
                    System.out.println("Trebuie sa bati bossul inainte sa deschizi cufarul!");
                } else {
                    boolean openedChest = game.map.openChestNearPlayer(
                            (int) game.player.getX(),
                            (int) game.player.getY(),
                            game.player.getWidth(),
                            game.player.getHeight()
                    );

                    if (openedChest) {
                        System.out.println("Cufarul a fost deschis!");
                        game.setGameState(GameState.STORY_ENDING);
                    }
                }
            }
        }

        game.previousAttackPressed = attackNow;
    }

    private void updateEnemies() {
        if (game.enemies == null) {
            return;
        }

        Iterator<Enemy> iterator = game.enemies.iterator();
        while (iterator.hasNext()) {
            Enemy enemy = iterator.next();
            enemy.tick();
            if (!enemy.isAlive()) {
                iterator.remove();
            }
        }
    }

    /**
     * @brief Actualizeaza o stare interna care influenteaza gameplay-ul in cadrele urmatoare
     */
    private void updateCamera() {
        if (game.camera == null || game.player == null || game.map == null || game.wnd == null) {
            return;
        }
        game.camera.follow(game.player, game.map, game.wnd.GetWndWidth());
        game.camera.updateShake();
    }

    private void updateSpiritBossFight() {
        if (game.levelManager == null || game.player == null || game.enemies == null) {
            return;
        }
        if (game.levelManager.getCurrentLevel() != 4) {
            return;
        }
        if (game.spiritBossFightController == null) {
            game.spiritBossFightController = new SpiritBossFightController(game);
        }
        game.spiritBossFightController.update(game.player, game.enemies);
    }

    /**
     * @brief Deseneaza o parte importanta a scenei sau a interfetei
     * @param g contextul grafic pe care se deseneaza elementul
     */
    @Override
    public void draw(Graphics g) {
        if (game.camera == null) {
            return;
        }

        int cameraX = game.camera.getX();
        int shakeY = game.camera.getShakeOffsetY();
        Graphics2D g2d = (Graphics2D) g;
        g2d.translate(0, shakeY);

        if (game.background1 != null) {
            g.drawImage(game.background1, 0, 0, game.wnd.GetWndWidth(), game.wnd.GetWndHeight(), null);
        }
        if (game.background2 != null) {
            g.drawImage(game.background2, 0, 0, game.wnd.GetWndWidth(), game.wnd.GetWndHeight(), null);
        }
        if (game.map != null) {
            game.map.Draw(g, cameraX, game.wnd.GetWndWidth());
        }
        if (game.npcManager != null) {
            game.npcManager.render(g, cameraX);
        }
        if (game.enemies != null) {
            for (Enemy enemy : game.enemies) {
                enemy.render(g, cameraX);
            }
        }
        if (game.player != null) {
            game.player.render(g, cameraX);
        }

        g2d.translate(0, -shakeY);

        game.hud.draw(g, game.player, game.getCurrentLevel(), game.remainingLevelSeconds, game.level3KeyCollected);
        drawSpiritBossBar(g);
    }

    private void drawSpiritBossBar(Graphics g) {
        if (game.hud == null || game.spiritBossFightController == null || game.wnd == null) {
            return;
        }
        SpiritBoss spiritBoss = game.spiritBossFightController.getActiveBoss();
        if (spiritBoss != null) {
            game.hud.drawBossBar(g, spiritBoss, game.wnd.GetWndWidth());
        }
    }
}
