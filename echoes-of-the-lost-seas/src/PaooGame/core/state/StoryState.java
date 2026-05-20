package PaooGame.core.state;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Image;

import PaooGame.core.Game;

/**
 * @brief Descrie rolul clasei StoryState in arhitectura jocului
 */
public class StoryState extends AbstractState {
    private static final int STORY_CHAR_DELAY = 45;

    private final Image background;
    private final String title;
    private final String[] lines;
    private final Runnable onFinished;
    private final int titleX;
    private final int titleY;
    private final int textX;
    private final int textY;
    private final int textWidth;
    private final int lineHeight;
    private final int continueX;
    private final int continueY;
    private final boolean ending;

    private int storyLineIndex;
    private int storyCharIndex;
    private long lastStoryCharTime;
    private boolean storyLineFinished;
    private boolean previousEnterPressed;

    public StoryState(Game game, Image background, String title, String[] lines, Runnable onFinished,
                      int titleX, int titleY, int textX, int textY, int textWidth,
                      int lineHeight, int continueX, int continueY, boolean ending) {
        super(game);
        this.background = background;
        this.title = title;
        this.lines = lines;
        this.onFinished = onFinished;
        this.titleX = titleX;
        this.titleY = titleY;
        this.textX = textX;
        this.textY = textY;
        this.textWidth = textWidth;
        this.lineHeight = lineHeight;
        this.continueX = continueX;
        this.continueY = continueY;
        this.ending = ending;
    }

    @Override
    public void onEnter() {
        storyLineIndex = 0;
        storyCharIndex = 0;
        storyLineFinished = false;
        lastStoryCharTime = System.currentTimeMillis();
        previousEnterPressed = false;
    }

    /**
     * @brief Actualizeaza o stare interna care influenteaza gameplay-ul in cadrele urmatoare
     */
    @Override
    public void update() {
        long now = System.currentTimeMillis();
        String currentLine = lines[storyLineIndex];

        if (!storyLineFinished && now - lastStoryCharTime >= STORY_CHAR_DELAY) {
            storyCharIndex++;
            lastStoryCharTime = now;

            if (storyCharIndex >= currentLine.length()) {
                storyCharIndex = currentLine.length();
                storyLineFinished = true;
            }
        }

        boolean enterNow = game.keyManager != null && game.keyManager.enter;

        if (enterNow && !previousEnterPressed) {
            if (!storyLineFinished) {
                storyCharIndex = currentLine.length();
                storyLineFinished = true;
            } else {
                storyLineIndex++;

                if (storyLineIndex >= lines.length) {
                    onFinished.run();
                    previousEnterPressed = enterNow;
                    return;
                }

                storyCharIndex = 0;
                storyLineFinished = false;
                lastStoryCharTime = now;
            }
        }

        previousEnterPressed = enterNow;
    }

    /**
     * @brief Deseneaza o parte importanta a scenei sau a interfetei
     * @param g contextul grafic pe care se deseneaza elementul
     */
    @Override
    public void draw(Graphics g) {
        int width = game.wnd.GetWndWidth();
        int height = game.wnd.GetWndHeight();

        if (background != null) {
            g.drawImage(background, 0, 0, width, height, null);
        } else {
            g.setColor(Color.BLACK);
            g.fillRect(0, 0, width, height);
        }

        g.setColor(new Color(245, 235, 210));
        g.setFont(new Font("Serif", Font.BOLD, 24));
        g.drawString(title, titleX, titleY);

        int fontSize = lineHeight >= 28 ? 22 : 21;
        g.setFont(new Font("Serif", Font.PLAIN, fontSize));

        String currentLine = lines[storyLineIndex];
        String visibleText = currentLine.substring(0, Math.min(storyCharIndex, currentLine.length()));
        drawWrappedText(g, visibleText, textX, textY, textWidth, lineHeight);

        if (storyLineFinished) {
            g.setFont(new Font("Serif", Font.BOLD, 18));
            g.setColor(new Color(230, 210, 160));

            if (ending && storyLineIndex == lines.length - 1) {
                g.drawString("Press ENTER to return to menu", continueX, continueY);
            } else {
                g.drawString("Press ENTER to continue", continueX, continueY);
            }
        }
    }

    private void drawWrappedText(Graphics g, String text, int x, int y, int maxWidth, int lineHeight) {
        FontMetrics fm = g.getFontMetrics();
        String[] words = text.split(" ");
        String line = "";

        for (String word : words) {
            String testLine = line.isEmpty() ? word : line + " " + word;

            if (fm.stringWidth(testLine) > maxWidth) {
                g.drawString(line, x, y);
                y += lineHeight;
                line = word;
            } else {
                line = testLine;
            }
        }

        if (!line.isEmpty()) {
            g.drawString(line, x, y);
        }
    }
}
