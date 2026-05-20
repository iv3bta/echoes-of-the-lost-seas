package PaooGame.core.state;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;

import PaooGame.core.Game;

/**
 * @brief Descrie rolul clasei OverlayState in arhitectura jocului
 */
public abstract class OverlayState extends AbstractState {
    protected OverlayState(Game game) {
        super(game);
    }

    protected void drawBlurredGameplay(Graphics g, float alpha) {
        int width = game.wnd.GetWndWidth();
        int height = game.wnd.GetWndHeight();

        BufferedImage gameImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D gameGraphics = gameImage.createGraphics();
        game.getPlayingState().draw(gameGraphics);
        gameGraphics.dispose();

        g.drawImage(blurImage(gameImage), 0, 0, null);

        Graphics2D g2d = (Graphics2D) g;
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        g2d.setColor(Color.BLACK);
        g2d.fillRect(0, 0, width, height);
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
    }

    private BufferedImage blurImage(BufferedImage image) {
        float[] matrix = {
                1f / 9f, 1f / 9f, 1f / 9f,
                1f / 9f, 1f / 9f, 1f / 9f,
                1f / 9f, 1f / 9f, 1f / 9f
        };
        Kernel kernel = new Kernel(3, 3, matrix);
        ConvolveOp op = new ConvolveOp(kernel, ConvolveOp.EDGE_NO_OP, null);
        return op.filter(image, null);
    }
}
