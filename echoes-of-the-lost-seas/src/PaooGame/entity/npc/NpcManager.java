package PaooGame.entity.npc;

import PaooGame.graphics.Assets;
import PaooGame.tile.Tile;

import java.awt.Graphics;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Administreaza NPC-urile active si interactiunile lor cu jucatorul
 */
public class NpcManager {
    private final List<Npc> npcs;

    public NpcManager() {
        this.npcs = new ArrayList<>();
    }

    public void clear() {
        npcs.clear();
    }

    public void createNpcsForLevel(int currentLevel) {
        clear();

        if (currentLevel == 1) {
            addLevelOneNpcs();
        } else if (currentLevel == 2) {
            addLevelTwoNpcs();
        }
    }

    /**
     * @brief Actualizeaza starea obiectului pentru cadrul curent si aplica efectele dependente de timp
     */
    public void tick() {
        for (Npc npc : npcs) {
            npc.tick();
        }
    }

    /**
     * @brief Deseneaza obiectul pe contextul grafic primit, folosind pozitiile si resursele curente
     * @param g contextul grafic pe care se deseneaza elementul
     * @param cameraX valoarea folosita de metoda in logica descrisa
     */
    public void render(Graphics g, int cameraX) {
        for (Npc npc : npcs) {
            npc.render(g, cameraX);
        }
    }

    private void addLevelOneNpcs() {
        float x = 146 * Tile.TILE_WIDTH;
        float y = 20 * Tile.TILE_HEIGHT - Assets.PLAYER_FRAME_HEIGHT;

        npcs.add(new Npc(x, y, Assets.carpenterIdle));
    }

    private void addLevelTwoNpcs() {
        float leftX = 141 * Tile.TILE_WIDTH;
        float rightX = 147 * Tile.TILE_WIDTH;
        float y = 18 * Tile.TILE_HEIGHT - Assets.PLAYER_FRAME_HEIGHT;

        npcs.add(new Npc(leftX, y, Assets.cookIdle));
        npcs.add(new Npc(rightX, y, Assets.doctorIdle));
    }
}