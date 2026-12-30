import javax.microedition.lcdui.*;
import javax.microedition.lcdui.game.Sprite;

public class GfxHelper {
    public static final int TILE = 20;

    public static Image loadProp(String name, int maxW, int maxH) {
        String[] variants = { name, name.toUpperCase(), name.substring(0, 1).toUpperCase() + name.substring(1) };
        Image src = null;
        for (int i = 0; i < variants.length; i++) {
            try {
                src = Image.createImage("/" + variants[i]);
                if (src != null) break;
            } catch (Exception e) {}
        }
        if (src == null) return null;
        int sw = src.getWidth(), sh = src.getHeight();
        if (sw <= maxW && sh <= maxH) return src;
        int nw = maxW, nh = (sh * maxW) / sw;
        if (nh > maxH) { nh = maxH; nw = (sw * maxH) / sh; }
        if (nw < 1) nw = 1;
        if (nh < 1) nh = 1;
        return scaleExact(src, nw, nh);
    }

    public static Image scaleExact(Image src, int newW, int newH) {
        if (src == null) return null;
        try {
            int sw = src.getWidth(), sh = src.getHeight();
            if (sw == newW && sh == newH) return src;
            int[] srcRGB = new int[sw * sh];
            src.getRGB(srcRGB, 0, sw, 0, 0, sw, sh);
            int[] dstRGB = new int[newW * newH];
            for (int y = 0; y < newH; y++) {
                int sy = (y * sh) / newH;
                for (int x = 0; x < newW; x++) {
                    int sx = (x * sw) / newW;
                    dstRGB[y * newW + x] = srcRGB[sy * sw + sx];
                }
            }
            return Image.createRGBImage(dstRGB, newW, newH, true);
        } catch (Exception e) {
            return src;
        }
    }

    public static Image tintImage(Image src, int color) {
        if (src == null) return null;
        try {
            int w = src.getWidth(), h = src.getHeight();
            int[] rgb = new int[w * h];
            src.getRGB(rgb, 0, w, 0, 0, w, h);
            int tr = (color >> 16) & 0xFF, tg = (color >> 8) & 0xFF, tb = color & 0xFF;
            for (int i = 0; i < rgb.length; i++) {
                int a = (rgb[i] >> 24) & 0xFF;
                int r = (rgb[i] >> 16) & 0xFF, g = (rgb[i] >> 8) & 0xFF, b = rgb[i] & 0xFF;
                rgb[i] = (a << 24) | (((r * tr) / 255) << 16) | (((g * tg) / 255) << 8) | ((b * tb) / 255);
            }
            return Image.createRGBImage(rgb, w, h, true);
        } catch (Exception e) {
            return src;
        }
    }

    public static int blendColors(int c1, int c2, int step, int maxSteps) {
        int r1 = (c1 >> 16) & 0xFF, g1 = (c1 >> 8) & 0xFF, b1 = c1 & 0xFF;
        int r2 = (c2 >> 16) & 0xFF, g2 = (c2 >> 8) & 0xFF, b2 = c2 & 0xFF;
        int r = r1 + ((r2 - r1) * step) / maxSteps;
        int g = g1 + ((g2 - g1) * step) / maxSteps;
        int b = b1 + ((b2 - b1) * step) / maxSteps;
        return (r << 16) | (g << 8) | b;
    }

    public static void drawCubeSkin(Graphics g, int x, int y, int sz, int skin, int pCol, int sCol, Image imgCube) {
        if (sz == 16 && skin == 0 && imgCube != null && pCol == 0xFFEE00 && sCol == 0x00CCFF) {
            g.drawImage(imgCube, x, y, Graphics.LEFT | Graphics.TOP);
            return;
        }
        g.setColor(pCol); g.fillRect(x, y, sz, sz);
        g.setColor(0x000000); g.drawRect(x, y, sz - 1, sz - 1);
        g.setColor(sCol);
        int e = Math.max(2, sz / 4);
        if (skin == 0) {
            g.fillRect(x + e - 1, y + e, e, e);
            g.fillRect(x + sz - e * 2 + 1, y + e, e, e);
            g.fillRect(x + e - 1, y + sz - e - 2, sz - e * 2 + 2, Math.max(2, sz / 6));
        } else if (skin == 1) {
            g.drawRect(x + 2, y + 2, sz - 5, sz - 5);
            g.fillRect(x + e, y + e + 1, e - 1, e - 1);
            g.fillRect(x + sz - e * 2 + 1, y + e + 1, e - 1, e - 1);
        } else if (skin == 2) {
            g.fillRect(x + 2, y + e, e + 1, e - 1);
            g.fillRect(x + sz - e - 3, y + e, e + 1, e - 1);
            g.fillRect(x + e, y + sz - e - 2, sz - e * 2, 2);
        } else if (skin == 3) {
            g.fillRect(x + 3, y + 3, e - 1, e - 1);
            g.fillRect(x + sz - e - 2, y + 3, e - 1, e - 1);
            g.fillRect(x + sz / 2 - 2, y + sz / 2 - 1, 4, 4);
        } else {
            g.fillRect(x + 2, y + e + 1, sz - 4, Math.max(2, sz / 5));
            g.fillRect(x + e, y + sz - e - 1, sz - e * 2, 2);
        }
    }

    public static void drawShipSkin(Graphics g, int x, int y, int sz, int shipSkin, int pCol, int sCol, Image imgShip) {
        if (sz == 16 && shipSkin == 0 && imgShip != null && pCol == 0xFFEE00 && sCol == 0x00CCFF) {
            g.setColor(pCol); g.fillRect(x + 6, y - 2, 8, 8);
            g.drawImage(imgShip, x - 3, y + 3, Graphics.LEFT | Graphics.TOP);
            return;
        }
        int h = sz / 2;
        g.setColor(pCol); g.fillRect(x + sz / 3, y - 1, h, h);
        g.setColor(sCol); g.fillRect(x + sz / 3 + 2, y + 1, h / 2, 2);
        g.setColor(pCol); g.fillRoundRect(x - 2, y + h / 2, sz + 4, h + 2, 5, 5);
        g.fillTriangle(x - 4, y + 2, x - 4, y + sz - 2, x + 3, y + h);
        g.setColor(sCol); g.fillRect(x + 2, y + h, sz - 3, 2);
    }

    public static void drawBallSkin(Graphics g, int x, int y, int sz, int ballSkin, int pCol, int sCol) {
        g.setColor(pCol); g.fillArc(x, y, sz, sz, 0, 360);
        g.setColor(sCol); g.drawArc(x + 1, y + 1, sz - 3, sz - 3, 0, 360);
        int mid = sz / 2;
        if (ballSkin % 2 == 0) {
            g.drawLine(x + 2, y + mid, x + sz - 2, y + mid);
            g.drawLine(x + mid, y + 2, x + mid, y + sz - 2);
        } else {
            g.fillArc(x + mid - 2, y + mid - 2, 5, 5, 0, 360);
        }
    }

    public static void drawUfoSkin(Graphics g, int x, int y, int sz, int ufoSkin, int pCol, int sCol) {
        int h = sz / 2;
        g.setColor(sCol); g.fillArc(x + 2, y, sz - 4, h + 2, 0, 180);
        g.setColor(pCol); g.fillRoundRect(x - 2, y + h - 1, sz + 4, h, 5, 5);
        g.setColor(sCol);
        g.fillRect(x + 2, y + h + 1, 2, 2);
        g.fillRect(x + sz / 2 - 1, y + h + 1, 2, 2);
        g.fillRect(x + sz - 4, y + h + 1, 2, 2);
    }

    public static void drawWaveSkin(Graphics g, int x, int y, int sz, int waveSkin, int pCol, int sCol) {
        int mid = sz / 2;
        g.setColor(pCol); g.fillTriangle(x, y + 1, x, y + sz - 1, x + sz, y + mid);
        g.setColor(sCol); g.fillTriangle(x + 2, y + 4, x + 2, y + sz - 4, x + sz - 4, y + mid);
    }

    public static void drawRobotSkin(Graphics g, int x, int y, int sz, int robotSkin, int pCol, int sCol) {
        int bodyH = (sz * 11) / 16;
        g.setColor(pCol); g.fillRoundRect(x + 1, y, sz - 2, bodyH, 4, 4);
        g.setColor(0x000000); g.drawRoundRect(x + 1, y, sz - 3, bodyH - 1, 4, 4);
        g.setColor(sCol);
        g.fillRect(x + 3, y + 2, sz - 6, Math.max(2, sz / 6));
        g.setColor(pCol);
        g.fillRect(x + 3, y + bodyH, 3, sz - bodyH);
        g.fillRect(x + sz - 6, y + bodyH, 3, sz - bodyH);
    }

    public static void drawSpiderSkin(Graphics g, int x, int y, int sz, int spiderSkin, int pCol, int sCol) {
        int bodyH = (sz * 9) / 16;
        g.setColor(pCol); g.fillRoundRect(x + 1, y + 1, sz - 2, bodyH, 4, 4);
        g.setColor(0x000000); g.drawRoundRect(x + 1, y + 1, sz - 3, bodyH - 1, 4, 4);
        g.setColor(sCol); g.fillRect(x + 4, y + 3, sz - 7, Math.max(2, sz / 6));
        g.setColor(pCol);
        int legTop = y + bodyH + 1;
        g.drawLine(x + 2, legTop, x, y + sz - 1);
        g.drawLine(x + 5, legTop, x + 4, y + sz - 1);
        g.drawLine(x + sz - 6, legTop, x + sz - 5, y + sz - 1);
        g.drawLine(x + sz - 3, legTop, x + sz - 1, y + sz - 1);
    }

    public static void drawSwingSkin(Graphics g, int x, int y, int sz, int swingSkin, int pCol, int sCol) {
        g.setColor(pCol); g.fillArc(x + 1, y + 1, sz - 2, sz - 2, 0, 360);
        g.setColor(0x000000); g.drawArc(x + 1, y + 1, sz - 3, sz - 3, 0, 360);
        g.setColor(sCol);
        int c = sz / 3;
        g.fillRect(x + c, y + c, sz - c * 2, sz - c * 2);
        g.fillRect(x - 1, y + 2, 3, 3);
        g.fillRect(x - 1, y + sz - 5, 3, 3);
    }

    private static int getTransform(int rot) {
        if (rot == 1) return Sprite.TRANS_ROT90;
        if (rot == 2) return Sprite.TRANS_ROT180;
        if (rot == 3) return Sprite.TRANS_ROT270;
        return Sprite.TRANS_NONE;
    }

    private static void drawPortalDetailed(Graphics g, char ch, int sx, int sy) {
        int pCol = 0x00CC44;
        if (ch == 'S') pCol = 0xFF33AA;
        else if (ch == 'L') pCol = 0xFF4411;
        else if (ch == 'U') pCol = 0xFFAA00;
        else if (ch == 'W') pCol = 0x00DDFF;
        else if (ch == 'R') pCol = 0xEEEEEE;
        else if (ch == 'P') pCol = 0xAA22FF;
        else if (ch == 'V') pCol = 0xFFEE00;
        else if (ch == 'G') pCol = 0x2266FF;
        else if (ch == 'n') pCol = 0xFF44CC;
        else if (ch == 'h') pCol = 0x33FF66;

        g.setColor(0x111118); g.fillRoundRect(sx + 2, sy - 6, 16, 32, 8, 8);
        g.setColor(pCol); g.drawRoundRect(sx + 2, sy - 6, 15, 31, 8, 8);
        g.drawRoundRect(sx + 3, sy - 5, 13, 29, 6, 6);
        g.setColor(0xFFFFFF); g.drawRoundRect(sx + 4, sy - 4, 11, 27, 5, 5);

        g.setColor(pCol);
        if (ch == 'C') {
            g.fillRect(sx + 6, sy + 6, 8, 8);
            g.setColor(0xFFFFFF); g.fillRect(sx + 8, sy + 8, 2, 2); g.fillRect(sx + 11, sy + 8, 2, 2);
        } else if (ch == 'S') {
            g.fillRoundRect(sx + 5, sy + 8, 10, 5, 3, 3);
            g.fillRect(sx + 7, sy + 5, 5, 3);
        } else if (ch == 'L') {
            g.fillArc(sx + 6, sy + 6, 8, 8, 0, 360);
            g.setColor(0xFFFFFF); g.drawLine(sx + 6, sy + 10, sx + 14, sy + 10);
        } else if (ch == 'U') {
            g.setColor(0xFFFFFF); g.fillArc(sx + 7, sy + 5, 6, 5, 0, 180);
            g.setColor(pCol); g.fillRoundRect(sx + 5, sy + 9, 10, 4, 3, 3);
        } else if (ch == 'W') {
g.fillTriangle(sx + 6, sy + 5, sx + 6, sy + 15, sx + 15, sy + 10);
} else if (ch == 'R') {
g.fillRect(sx + 6, sy + 5, 8, 6);
g.fillRect(sx + 7, sy + 11, 2, 4); g.fillRect(sx + 11, sy + 11, 2, 4);
} else if (ch == 'P') {
g.fillRoundRect(sx + 6, sy + 6, 8, 5, 3, 3);
g.drawLine(sx + 6, sy + 11, sx + 5, sy + 15);
g.drawLine(sx + 10, sy + 11, sx + 10, sy + 15);
g.drawLine(sx + 14, sy + 11, sx + 15, sy + 15);
} else if (ch == 'V') {
g.fillArc(sx + 6, sy + 6, 8, 8, 0, 360);
g.setColor(0x111118); g.fillRect(sx + 8, sy + 8, 4, 4);
} else if (ch == 'n') {
g.fillRect(sx + 8, sy + 8, 4, 4);
} else if (ch == 'h') {
g.drawRect(sx + 5, sy + 5, 9, 9);
} else if (ch == 'G') {
g.setColor(0xFFFF00);
g.fillTriangle(sx + 10, sy + 2, sx + 6, sy + 8, sx + 14, sy + 8);
g.fillTriangle(sx + 10, sy + 18, sx + 6, sy + 12, sx + 14, sy + 12);
}
}
public static void drawTileObj(Graphics g, char ch, int sx, int sy, Image imgSpike, Image imgMiniSpike, int customCol, int rot) {
if (ch == '#' || ch == 'f') {
g.setColor(customCol); g.fillRect(sx, sy, TILE, TILE);
g.setColor(0xFFFFFF); g.drawRect(sx, sy, TILE - 1, TILE - 1);
g.setColor(0x000000); g.drawRect(sx + 2, sy + 2, TILE - 5, TILE - 5);
} else if (ch == '=' || ch == 'g') {
g.setColor(customCol == 0x001133 ? 0x003366 : customCol); g.fillRect(sx, sy, TILE, TILE);
g.setColor(0x00FFFF); g.drawRect(sx, sy, TILE - 1, TILE - 1);
g.drawLine(sx + 4, sy + 4, sx + TILE - 5, sy + TILE - 5);
g.drawLine(sx + TILE - 5, sy + 4, sx + 4, sy + TILE - 5);
} else if (ch == '[') {
g.setColor(customCol == 0x001133 ? 0x333344 : customCol); g.fillRect(sx, sy, TILE, TILE);
g.setColor(0xCCCCCC); g.drawRect(sx, sy, TILE - 1, TILE - 1);
g.drawLine(sx, sy + TILE / 2, sx + TILE - 1, sy + TILE / 2);
g.drawLine(sx + TILE / 2, sy, sx + TILE / 2, sy + TILE / 2);
} else if (ch == ']') {
g.setColor(customCol == 0x001133 ? 0x112233 : customCol); g.fillRect(sx, sy, TILE, TILE);
g.setColor(0x88FF00); g.drawRect(sx + 1, sy + 1, TILE - 3, TILE - 3);
} else if (ch == 'a') {
g.setColor(customCol == 0x001133 ? 0x0B192E : customCol); g.fillRect(sx, sy, TILE, TILE);
g.setColor(0x4488CC); g.drawRect(sx, sy, TILE - 1, TILE - 1);
g.drawLine(sx, sy, sx + 4, sy + 4);
g.drawLine(sx + TILE - 1, sy, sx + TILE - 5, sy + 4);
g.drawRect(sx + 4, sy + 4, TILE - 9, TILE - 9);
} else if (ch == 'F' || ch == 'Y' || ch == 'N' || ch == 'Z') {
int bCol = (ch == 'F') ? 0x004488 : (ch == 'Y' ? 0x115522 : (ch == 'N' ? 0x662211 : 0x554400));
if (customCol != 0x001133) bCol = customCol;
g.setColor(bCol); g.fillRect(sx, sy, TILE, TILE);
g.setColor(0xFFFFFF); g.drawRect(sx, sy, TILE - 1, TILE - 1);
String tag = (ch == 'F') ? "D" : (ch == 'Y' ? "H" : (ch == 'N' ? "J" : "S"));
g.drawString(tag, sx + 10, sy + 3, Graphics.HCENTER | Graphics.TOP);
} else if (ch == '^') {
if (imgSpike != null) g.drawRegion(imgSpike, 0, 0, imgSpike.getWidth(), imgSpike.getHeight(), getTransform(rot), sx, sy, Graphics.LEFT | Graphics.TOP);
else {
g.setColor(0x111111);
int x1 = sx + 2, y1 = sy + TILE - 2, x2 = sx + TILE - 2, y2 = sy + TILE - 2, x3 = sx + TILE / 2, y3 = sy + 2;
if (rot == 2) { y1 = sy + 2; y2 = sy + 2; y3 = sy + TILE - 2; }
else if (rot == 1) { y1 = sy + 2; x2 = sx + 2; x3 = sx + TILE - 2; y3 = sy + TILE / 2; }
else if (rot == 3) { x1 = sx + TILE - 2; y1 = sy + 2; x3 = sx + 2; y3 = sy + TILE / 2; }
g.fillTriangle(x1, y1, x2, y2, x3, y3);
g.setColor(0xFFFFFF); g.drawLine(x1, y1, x2, y2); g.drawLine(x2, y2, x3, y3); g.drawLine(x3, y3, x1, y1);
}
} else if (ch == 'v') {
if (imgMiniSpike != null) {
int mh = imgMiniSpike.getHeight(), dx = sx, dy = sy + TILE - mh;
if (rot == 2) dy = sy; else if (rot == 1) dy = sy; else if (rot == 3) dx = sx + TILE - mh;
g.drawRegion(imgMiniSpike, 0, 0, imgMiniSpike.getWidth(), mh, getTransform(rot), dx, dy, Graphics.LEFT | Graphics.TOP);
} else {
g.setColor(0x111111); int half = TILE / 2;
g.fillTriangle(sx + 2, sy + TILE, sx + TILE - 2, sy + TILE, sx + half, sy + half);
g.setColor(0xFFFFFF); g.drawLine(sx + 2, sy + TILE - 1, sx + half, sy + half);
}
} else if (ch == '*') {
g.setColor(0x222228); g.fillArc(sx + 1, sy + 1, TILE - 2, TILE - 2, 0, 360);
g.setColor(0xFFFFFF); g.drawArc(sx + 1, sy + 1, TILE - 3, TILE - 3, 0, 360);
g.drawLine(sx + 3, sy + TILE / 2, sx + TILE - 4, sy + TILE / 2);
g.drawLine(sx + TILE / 2, sy + 3, sx + TILE / 2, sy + TILE - 4);
} else if (ch == 'x') {
g.setColor(0x444444); g.fillArc(sx + 4, sy + 4, TILE - 8, TILE - 8, 0, 360);
g.setColor(0xFF4444); g.drawArc(sx + 4, sy + 4, TILE - 9, TILE - 9, 0, 360);
} else if (ch == 'J' || ch == 'j' || ch == 'u' || ch == 'r') {
int pCol = (ch == 'J') ? 0xFFEE00 : (ch == 'j' ? 0xFF55CC : (ch == 'u' ? 0x2299FF : 0xFF2222));
g.setColor(pCol);
if (rot == 2) { g.fillArc(sx + 3, sy - 3, TILE - 6, 10, 180, 180); g.setColor(0xFFFFFF); g.drawArc(sx + 3, sy - 3, TILE - 7, 9, 180, 180); }
else { g.fillArc(sx + 3, sy + TILE - 7, TILE - 6, 10, 0, 180); g.setColor(0xFFFFFF); g.drawArc(sx + 3, sy + TILE - 7, TILE - 7, 9, 0, 180); }
} else if (ch == 'O' || ch == 'o' || ch == 'k' || ch == 'e' || ch == 'm' || ch == 'q') {
int oCol = (ch == 'O') ? 0xFFEE00 : (ch == 'o' ? 0xFF55CC : (ch == 'k' ? 0x2299FF : (ch == 'e' ? 0x22EE44 : (ch == 'm' ? 0x151518 : 0xFF2222))));
g.setColor(oCol); g.fillArc(sx + 3, sy + 3, TILE - 6, TILE - 6, 0, 360);
g.setColor(0xFFFFFF); g.drawArc(sx + 1, sy + 1, TILE - 3, TILE - 3, 0, 360);
} else if (ch == 'D') {
g.setColor(0x22EE44); g.fillArc(sx + 2, sy + 2, TILE - 4, TILE - 4, 0, 360);
g.setColor(0xFFFFFF); g.drawArc(sx + 1, sy + 1, TILE - 3, TILE - 3, 0, 360);
g.fillTriangle(sx + 7, sy + 6, sx + 7, sy + 14, sx + 15, sy + 10);
} else if (ch == 'C' || ch == 'S' || ch == 'L' || ch == 'U' || ch == 'W' || ch == 'R' || ch == 'P' || ch == 'V' || ch == 'G' || ch == 'n' || ch == 'h') {
drawPortalDetailed(g, ch, sx, sy);
} else if (ch == '|') {
g.setColor(customCol == 0x001133 ? 0x99AABB : customCol);
g.drawRect(sx + 8, sy, 3, 6); g.drawRect(sx + 8, sy + 7, 3, 6); g.drawRect(sx + 8, sy + 14, 3, 5);
} else if (ch == 'I') {
g.setColor(customCol == 0x001133 ? 0x335588 : customCol);
g.fillRect(sx + 5, sy, 10, TILE);
g.setColor(0x88CCFF); g.drawLine(sx + 5, sy, sx + 5, sy + TILE); g.drawLine(sx + 15, sy, sx + 15, sy + TILE);
} else if (ch == '@') {
g.setColor(customCol == 0x001133 ? 0x00FFFF : customCol);
g.drawArc(sx + 2, sy + 2, 15, 15, 0, 360); g.drawArc(sx + 6, sy + 6, 7, 7, 0, 360);
} else if (ch == '>') {
g.setColor(customCol == 0x001133 ? 0xFFCC00 : customCol);
g.drawLine(sx + 3, sy + 4, sx + 12, sy + 10); g.drawLine(sx + 12, sy + 10, sx + 3, sy + 16);
g.drawLine(sx + 8, sy + 4, sx + 17, sy + 10); g.drawLine(sx + 17, sy + 10, sx + 8, sy + 16);
} else if (ch == 'A') {
g.setColor(customCol == 0x001133 ? 0x7799CC : customCol);
g.drawArc(sx + 1, sy + 2, 17, 26, 0, 180); g.drawArc(sx + 3, sy + 4, 13, 22, 0, 180);
} else if (ch == '+') {
g.setColor(customCol == 0x001133 ? 0xFFFF66 : customCol);
g.drawLine(sx + 10, sy + 2, sx + 10, sy + 18); g.drawLine(sx + 2, sy + 10, sx + 18, sy + 10);
g.drawLine(sx + 5, sy + 5, sx + 15, sy + 15); g.drawLine(sx + 15, sy + 5, sx + 5, sy + 15);
} else if (ch == '%' || ch == 'b') {
g.setColor(customCol == 0x001133 ? 0x112244 : customCol); g.fillRect(sx, sy, TILE, TILE);
g.setColor(0x335588); g.drawRect(sx, sy, TILE - 1, TILE - 1);
g.drawLine(sx, sy + 10, sx + 19, sy + 10); g.drawLine(sx + 10, sy, sx + 10, sy + 10);
} else if (ch == '&') {
g.setColor(customCol == 0x001133 ? 0x6688AA : customCol);
g.drawArc(sx + 3, sy + 3, 13, 13, 0, 360);
g.fillRect(sx + 9, sy + 1, 2, 3); g.fillRect(sx + 9, sy + 16, 2, 3);
g.fillRect(sx + 1, sy + 9, 3, 2); g.fillRect(sx + 16, sy + 9, 3, 2);
} else if (ch == '$') {
g.setColor(0xFFEE44); g.fillArc(sx + 6, sy + 6, 8, 8, 0, 360);
g.setColor(0xFFAA00); g.drawArc(sx + 3, sy + 3, 13, 13, 0, 360);
} else if (ch == '/') {
g.setColor(customCol == 0x001133 ? 0x224477 : customCol);
g.fillTriangle(sx, sy + TILE, sx + TILE, sy + TILE, sx + TILE, sy);
g.setColor(0xFFFFFF); g.drawLine(sx, sy + TILE - 1, sx + TILE - 1, sy);
} else if (ch == (char) 92) {
g.setColor(customCol == 0x001133 ? 0x224477 : customCol);
g.fillTriangle(sx, sy, sx, sy + TILE, sx + TILE, sy + TILE);
g.setColor(0xFFFFFF); g.drawLine(sx, sy, sx + TILE - 1, sy + TILE - 1);
} else if (ch == '~') {
g.setColor(customCol == 0x001133 ? 0x44CC66 : customCol);
g.drawLine(sx + 2, sy + 19, sx + 5, sy + 13); g.drawLine(sx + 9, sy + 19, sx + 10, sy + 12);
g.drawLine(sx + 16, sy + 19, sx + 14, sy + 14);
} else if (ch == '1' || ch == '2' || ch == '3' || ch == '4') {
int sCol = (ch == '1') ? 0xFFAA00 : (ch == '2' ? 0x00CCFF : (ch == '3' ? 0x44FF44 : 0xFF2288));
g.setColor(sCol);
g.fillTriangle(sx + 2, sy + 3, sx + 2, sy + 17, sx + 10, sy + 10);
if (ch != '1') g.fillTriangle(sx + 8, sy + 3, sx + 8, sy + 17, sx + 16, sy + 10);
if (ch == '3' || ch == '4') g.fillTriangle(sx + 13, sy + 3, sx + 13, sy + 17, sx + 19, sy + 10);
} else if (ch == 'B' || ch == 'T' || ch == 'K' || ch == 'M' || ch == 'H' || ch == 'X' || ch == 's' || ch == 'p' || ch == 't' || ch == 'E' || ch == 'Q') {
int c = (ch == 'M') ? 0xAA33FF : (ch == 'H' ? 0x00CCCC : (ch == 'X' ? 0xFF4466 : (ch == 's' ? 0x22CC44 : (ch == 'p' ? 0xFF55AA : (ch == 't' ? 0xCC2222 : (ch == 'E' ? 0xFF8800 : (ch == 'Q' ? 0xDDAA00 : ((customCol == 0x001133) ? 0x00AAFF : customCol))))))));
g.setColor(c);
g.fillRoundRect(sx + 2, sy + 2, 16, 16, 6, 6);
g.setColor(0xFFFFFF); g.drawRect(sx + 2, sy + 2, 15, 15);
String lbl = (ch == 'B') ? "B" : (ch == 'T' ? "G" : (ch == 'K' ? "C" : (ch == 'M' ? "M" : (ch == 'H' ? "A" : (ch == 'X' ? "T" : (ch == 's' ? "SP" : (ch == 'p' ? "PL" : (ch == 't' ? "ST" : (ch == 'E' ? "RV" : "SH")))))))));
g.drawString(lbl, sx + 10, sy + 3, Graphics.HCENTER | Graphics.TOP);
}
}
public static void drawDifficultyFace(Graphics g, int cx, int cy, int idx) {
g.setColor(BuiltInLevels.DIFF_COLORS[idx]); g.fillArc(cx - 16, cy - 16, 32, 32, 0, 360);
g.setColor(0x000000); g.drawArc(cx - 16, cy - 16, 31, 31, 0, 360);
g.setColor(0xFFFFFF); g.fillRect(cx - 9, cy - 6, 6, 5); g.fillRect(cx + 3, cy - 6, 6, 5);
g.setColor(0x000000); g.fillRect(cx - 7, cy - 5, 3, 3); g.fillRect(cx + 5, cy - 5, 3, 3);
if (idx == 6) {
g.setColor(0xFF1122);
g.fillTriangle(cx - 14, cy - 10, cx - 18, cy - 22, cx - 6, cy - 14);
g.fillTriangle(cx + 14, cy - 10, cx + 18, cy - 22, cx + 6, cy - 14);
}
g.setColor(0x000000);
if (idx <= 1) g.drawArc(cx - 7, cy, 14, 8, 180, 180);
else if (idx <= 3) g.drawLine(cx - 7, cy + 6, cx + 7, cy + 6);
else g.fillRect(cx - 7, cy + 4, 14, 4);
}
}