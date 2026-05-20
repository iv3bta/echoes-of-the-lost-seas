package PaooGame.ui;

import PaooGame.graphics.Assets;
import PaooGame.input.MouseManager;
import PaooGame.window.GameWindow;

import java.awt.Color;
import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.Graphics;

/**
 * @brief Descrie rolul clasei LevelSelectMenu in arhitectura jocului
 */
public class LevelSelectMenu {
    private final MenuButton level1Button;
    private final MenuButton level2Button;
    private final MenuButton level3Button;
    private final MenuButton level4Button;

    private final MenuButton backButton;

    private boolean level2Unlocked = false;
    private boolean level3Unlocked = false;
    private boolean level4Unlocked = false;

    /**
     * @brief Construieste obiectul si initializeaza starile interne necesare functionarii lui
     */
    public LevelSelectMenu() {
        level1Button = new MenuButton(
                365, 375, 110, 78,
                Assets.level1ButtonNormal,
                Assets.level1ButtonPressed
        );

        level2Button = new MenuButton(
                510, 375, 110, 78,
                Assets.level2ButtonNormal,
                Assets.level2ButtonPressed
        );

        level3Button = new MenuButton(
                655, 375, 110, 78,
                Assets.level3ButtonNormal,
                Assets.level3ButtonPressed
        );

        level4Button = new MenuButton(
                800, 375, 110, 78,
                Assets.level4ButtonNormal,
                Assets.level4ButtonPressed
        );

        backButton = new MenuButton(
                20, 20, 90, 90,
                Assets.backButtonNormal,
                Assets.backButtonPressed
        );
    }

   /**
    * @brief Actualizeaza o stare interna care influenteaza gameplay-ul in cadrele urmatoare
    * @param mouseManager valoarea folosita de metoda in logica descrisa
    * @param singleClick valoarea folosita de metoda in logica descrisa
    */
   public void update(MouseManager mouseManager, boolean singleClick) {

        level1Button.update(mouseManager, singleClick);

        if(level2Unlocked) {
            level2Button.update(mouseManager, singleClick);
        }

        if(level3Unlocked) {
            level3Button.update(mouseManager, singleClick);
        }

        if(level4Unlocked) {
            level4Button.update(mouseManager, singleClick);
        }

        backButton.update(mouseManager, singleClick);
    }

    /**
     * @brief Deseneaza o parte importanta a scenei sau a interfetei
     * @param g contextul grafic pe care se deseneaza elementul
     * @param wnd valoarea folosita de metoda in logica descrisa
     */
    public void draw(Graphics g, GameWindow wnd) {
        if (g == null || wnd == null) {
            return;
        }

        if (Assets.levelSelectBackground != null) {
            g.drawImage(
                    Assets.levelSelectBackground,
                    0,
                    0,
                    wnd.GetWndWidth(),
                    wnd.GetWndHeight(),
                    null
            );
        }

        if (Assets.levelSelectFrame != null) {
            g.drawImage(Assets.levelSelectFrame, 220, 140, 840, 420, null);
        }

        level1Button.draw(g);
        level2Button.draw(g);
        level3Button.draw(g);
        level4Button.draw(g);
        backButton.draw(g);

        if(!level2Unlocked) {
            drawLocked(g, 510, 375, 110, 78);
        }

        if(!level3Unlocked) {
            drawLocked(g, 655, 375, 110, 78);
        }

        if(!level4Unlocked) {
            drawLocked(g, 800, 375, 110, 78);
        }
    }

    private void drawLocked(Graphics g, int x, int y, int width, int height) {

        Graphics2D g2d = (Graphics2D) g;

        g2d.setColor(new Color(0, 0, 0, 200));
        g2d.fillRoundRect(x, y, width, height, 20, 20);

        g2d.setColor(new Color(40, 40, 40));
        g2d.setStroke(new BasicStroke(8));

        g2d.drawLine(
                x + 15,
                y + 15,
                x + width - 15,
                y + height - 15
        );

        g2d.drawLine(
                x + width - 15,
                y + 15,
                x + 15,
                y + height - 15
        );
    }

    public boolean isLevel1Clicked() {
        return level1Button.isClicked();
    }

    public boolean isLevel2Clicked() {
        return level2Button.isClicked();
    }

    public boolean isLevel3Clicked() {
        return level3Button.isClicked();
    }

    public boolean isLevel4Clicked() {
        return level4Button.isClicked();
    }

    public void unlockLevel2() {
    level2Unlocked = true;
    }

    public void unlockLevel3() {
        level3Unlocked = true;
    }

    public void unlockLevel4() {
        level4Unlocked = true;
    }

    public void setUnlockedLevels(int currentUnlockedLevel) {
        if(currentUnlockedLevel >= 2) {
            level2Unlocked = true;
        }

        if(currentUnlockedLevel >= 3) {
            level3Unlocked = true;
        }

        if(currentUnlockedLevel >= 4) {
            level4Unlocked = true;
        }
    }

    public boolean isBackClicked() {
        return backButton.isClicked();
    }
}