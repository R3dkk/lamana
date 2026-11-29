package lamana.view;

import lamana.contract.SpecialAbility;
import lamana.model.animal.Animal;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.geom.Path2D;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

final class GameArt {
    private static final Map<String, BufferedImage> IMAGE_CACHE = new HashMap<>();
    private static final Map<String, BufferedImage[]> FRAME_CACHE = new HashMap<>();
    private static final BufferedImage TURRET_IMAGE = trimTransparent(image("/assets/buildings/turret.png"));
    private GameArt() {}

    static String assetKey(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }

    static String abilityFor(Animal animal) {
        return animal instanceof SpecialAbility
                ? ((SpecialAbility) animal).getAbilityName()
                : "Serangan standar";
    }

    static void drawAnimal(Graphics2D source, Animal animal, int centerX, int groundY,
                           int height, boolean playerSide, String action, int animationFrame) {
        Graphics2D g = (Graphics2D) source.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        String key = assetKey(animal.getName());
        String folder = key.equals("kurakura") ? "kura-kura" : key;
        boolean idle = "idle".equals(action);
        String spriteAction = idle ? "jalan" : action;
        BufferedImage image = spriteFrame("/assets/units/" + folder + "/" + spriteAction + ".png",
                idle ? 0 : animationFrame, 4);
        int maxW = (int) (height * 1.65);
        double scale = Math.min((double) maxW / image.getWidth(), (double) height / image.getHeight());
        int drawW = Math.max(16, (int) Math.round(image.getWidth() * scale));
        int drawH = Math.max(16, (int) Math.round(image.getHeight() * scale));

        g.setColor(new Color(11, 25, 27, 95));
        g.fillOval(centerX - drawW / 3, groundY - 5, drawW * 2 / 3, 9);
        int x = centerX - drawW / 2;
        if (playerSide) g.drawImage(image, x, groundY - drawH, drawW, drawH, null);
        else g.drawImage(image, x + drawW, groundY - drawH, -drawW, drawH, null);
        g.dispose();
    }

    private static BufferedImage spriteFrame(String path, int frame, int frameCount) {
        BufferedImage[] frames = FRAME_CACHE.get(path);
        if (frames == null) {
            BufferedImage sheet = image(path);
            frames = new BufferedImage[frameCount];
            for (int i = 0; i < frameCount; i++) {
                int left = i * sheet.getWidth() / frameCount;
                int right = (i + 1) * sheet.getWidth() / frameCount;
                frames[i] = trimTransparent(
                        sheet.getSubimage(left, 0, right - left, sheet.getHeight()));
            }
            FRAME_CACHE.put(path, frames);
        }
        return frames[Math.floorMod(frame, frameCount)];
    }

    private static BufferedImage trimTransparent(BufferedImage source) {
        int minX = source.getWidth();
        int minY = source.getHeight();
        int maxX = -1;
        int maxY = -1;

        for (int y = 0; y < source.getHeight(); y++) {
            for (int x = 0; x < source.getWidth(); x++) {
                if (((source.getRGB(x, y) >>> 24) & 0xFF) > 10) {
                    minX = Math.min(minX, x);
                    minY = Math.min(minY, y);
                    maxX = Math.max(maxX, x);
                    maxY = Math.max(maxY, y);
                }
            }
        }

        if (maxX < minX || maxY < minY) {
            throw new IllegalStateException("Frame sprite kosong.");
        }
        return source.getSubimage(minX, minY, maxX - minX + 1, maxY - minY + 1);
    }

    static void drawCardSprite(Graphics2D source, Animal animal, int x, int y, int width, int height) {
        Graphics2D g = (Graphics2D) source.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        String key = assetKey(animal.getName());
        String folder = key.equals("kurakura") ? "kura-kura" : key;
        BufferedImage image = spriteFrame("/assets/units/" + folder + "/jalan.png", 0, 4);

        g.setColor(new Color(10, 22, 28, 75));
        g.fillOval(x + width / 4, y + height - 5, width / 2, 7);
        double scale = Math.min((double) width / image.getWidth(), (double) height / image.getHeight());
        int drawW = Math.max(12, (int) Math.round(image.getWidth() * scale));
        int drawH = Math.max(12, (int) Math.round(image.getHeight() * scale));
        int drawX = x + (width - drawW) / 2;
        int drawY = y + (height - drawH) / 2;
        g.drawImage(image, drawX, drawY, drawW, drawH, null);
        g.dispose();
    }

    static void drawBase(Graphics2D source, int centerX, int groundY, boolean playerSide,
                         int size, int level, boolean firing) {
        Graphics2D g = (Graphics2D) source.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int width = size;
        int height = (int) (size * 1.28);
        int x = centerX - width / 2;
        int y = groundY - height;
        String assetName = playerSide ? "player-base" : "enemy-base";
        BufferedImage image = image("/assets/buildings/" + assetName + "-" + level + ".png");
        g.drawImage(image, x, y, width, height, null);

        drawMountedTurret(g, centerX, y, width, playerSide, firing);
        g.dispose();
    }

    private static void drawMountedTurret(Graphics2D g, int centerX, int baseTopY, int size,
                                          boolean playerSide, boolean firing) {
        int dir = playerSide ? 1 : -1;
        BufferedImage image = TURRET_IMAGE;

        int drawWidth = Math.max(42, (int) Math.round(size * 0.64));
        int drawHeight = Math.max(32, (int) Math.round(
                drawWidth * (double) image.getHeight() / image.getWidth()));
        int drawX = centerX - drawWidth / 2;
        int mountY = baseTopY + Math.max(8, size / 5);
        int drawY = mountY - drawHeight;
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        if (playerSide) {
            g.drawImage(image, drawX, drawY, drawWidth, drawHeight, null);
        } else {
            g.drawImage(image, drawX + drawWidth, drawY, -drawWidth, drawHeight, null);
        }

        if (firing) {
            Point muzzle = turretMuzzlePoint(centerX, baseTopY, size, playerSide);
            Path2D flash = new Path2D.Double();
            flash.moveTo(muzzle.x, muzzle.y - 5);
            flash.lineTo(muzzle.x + dir * 14, muzzle.y);
            flash.lineTo(muzzle.x, muzzle.y + 5);
            flash.closePath();
            g.setColor(new Color(255, 183, 63, 230));
            g.fill(flash);
            g.setColor(new Color(255, 239, 164));
            g.fillOval(muzzle.x - 2, muzzle.y - 2, 4, 4);
        }
    }

    static Point turretMuzzlePoint(int centerX, int baseTopY, int size, boolean playerSide) {
        BufferedImage image = TURRET_IMAGE;

        int drawWidth = Math.max(42, (int) Math.round(size * 0.64));
        int drawHeight = Math.max(32, (int) Math.round(
                drawWidth * (double) image.getHeight() / image.getWidth()));
        int mountY = baseTopY + Math.max(8, size / 5);
        int drawX = centerX - drawWidth / 2;
        int drawY = mountY - drawHeight;
        int muzzleX = drawX + (int) Math.round(drawWidth * (playerSide ? 0.985 : 0.015));
        int muzzleY = drawY + (int) Math.round(drawHeight * 0.38);
        return new Point(muzzleX, muzzleY);
    }

    private static BufferedImage image(String resourcePath) {
        if (IMAGE_CACHE.containsKey(resourcePath)) return IMAGE_CACHE.get(resourcePath);
        InputStream resource = GameArt.class.getResourceAsStream(resourcePath);
        if (resource == null) {
            throw new IllegalStateException("Asset tidak ditemukan: " + resourcePath);
        }
        try (InputStream stream = resource) {
            BufferedImage loaded = ImageIO.read(stream);
            if (loaded == null) throw new IllegalStateException("Asset bukan gambar yang valid: " + resourcePath);
            IMAGE_CACHE.put(resourcePath, loaded);
            return loaded;
        } catch (IOException e) {
            throw new IllegalStateException("Gagal membaca asset: " + resourcePath, e);
        }
    }
}
