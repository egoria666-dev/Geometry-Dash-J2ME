import javax.microedition.lcdui.*;
import javax.microedition.media.*;
import java.io.*;
import java.util.Vector;
import java.util.Random;

public class GDCanvas extends Canvas implements Runnable {
    private GameMIDlet midlet;
    private boolean running = true;
    private boolean musicOn = true;
    private boolean sfxOn = true;
    private Player player;
    private Player sfxPlayer;
    private String currentTrack = "";

    private int state = 0;
    private int selectedLevel = 1;
    private int garageTab = 0;
    private int cubeSkin = 0, shipSkin = 0, ballSkin = 0, ufoSkin = 0, waveSkin = 0, robotSkin = 0, spiderSkin = 0, swingSkin = 0;
    private int primColIdx = 2;
    private int secColIdx = 4;
    private int touchStartX = 0;
    private boolean playingCustom = false;
    private boolean testFromEditor = false;
    private int deathTimer = 0;

    private Random rng = new Random();
    private int menuBgIdx = 0, menuBgStep = 0, menuGroundScroll = 0;
    private int botX = -30, botY = 0, botVy = 0, botSkin = 0, botMode = 0, botTick = 0;

    private Image imgLogo, imgPlay, imgCube, imgShip, imgSpike, imgMiniSpike, imgPause, imgEdit, imgGarage, imgSettings;
    private Image imgBgRaw, imgGroundRaw, imgBgTinted, imgGroundTinted;
    private int lastTintedBg = -1, lastTintedGnd = -1;

    private Vector customLevels = new Vector();
    private int selCustomIdx = 0;

    private char[][][] edGrid = new char[2][14][140];
    private int[][][] edTrigCol = new int[2][14][140];
    private int[][][] edObjRot = new int[2][14][140];
    private int[][][] edObjGrp = new int[2][14][140];
    private int[][][] edTrigTarget = new int[2][14][140];
    private int[][][] edTrigFlags = new int[2][14][140]; // bit 0-1: 0=Pass, 1=Touch, 2=Spawn; bit 2 (4): Multi-Use
    private int[][][] edMoveX = new int[2][14][140];
    private int[][][] edMoveY = new int[2][14][140];
    private int[][][] edMoveT = new int[2][14][140];

    private int undoL = -1, undoR = -1, undoC = -1;
    private char undoCh = '.';
    private int undoCol = 0, undoRot = 0, undoGrp = 0;

    private int edLayer = 0;
    private int edCamCol = 0, edCamRow = 7, edTab = 0, edCat = 0;
    private char edTool = '#';
    private boolean edSwipe = false;
    private int selR1 = -1, selC1 = -1, selR2 = -1, selC2 = -1;
    private int dragStartR = -1, dragStartC = -1, edDragLastX = 0, edDragLastY = 0;
    private char clipChar = '#';
    private int clipCol = 0, clipRot = 0, clipGrp = 0, clipTrg = 1, clipFlg = 0, clipMx = 0, clipMy = 0, clipMt = 10;

    private String edName = "Custom 1";
    private int edBgIdx = 0, edGndIdx = 0, edStartMode = 0, edSpeedIdx = 1, edTrackIdx = 0, edRecordId = -1;

    private int px = 55, py = 1000, vy = 0, camX = 0, camY = 7 * GfxHelper.TILE;
    private int speed = 5, mode = 0, gravDir = 1, moveDir = 1, robotHold = 0;
    private boolean miniMode = false, dashing = false, blockJumpLock = false;
    private int shakeTimer = 0;
    private int baseBgColor = 0x0055FF, currentBgColor = 0x0055FF, currentGndColor = 0x0055FF;
    private int bgPulseColor = -1, bgPulseTimer = 0;

    private int[] groupColors = new int[10];
    private int[] grpPulseCol = new int[10], grpPulseTimer = new int[10];
    private boolean[] groupHidden = new boolean[10];
    private boolean[] groupAlpha = new boolean[10];
    private int[] grpOffX = new int[10], grpOffY = new int[10];
    private int[] grpRemX = new int[10], grpRemY = new int[10], grpRemT = new int[10];

    private boolean[][][] trigUsed = new boolean[2][14][225];
    private int[] spwL = new int[32], spwR = new int[32], spwC = new int[32], spwTimer = new int[32];
    private int spwCount = 0;

    private boolean practiceMode = false, hasCheckpoint = false;
    private int cpCamX = 0, cpCamY = 0, cpPy = 0, cpVy = 0, cpMode = 0, cpGrav = 1, cpDir = 1, cpSpeed = 5;
    private boolean cpMini = false;

    private int lastTriggerCol = -10, lastOrbCol = -10;
    private boolean holding = false, justPressed = false, onGround = true;
    private int attempts = 1;
    private final int TILE = GfxHelper.TILE;
    private String[][] playGrid = new String[2][14];
    private String[][] playCol = new String[2][14];
    private String[][] playRot = new String[2][14];
    private String[][] playGrp = new String[2][14];
    private int[][][] playTrg = new int[2][14][225];
    private int[][][] playFlg = new int[2][14][225];
    private int[][][] playMx = new int[2][14][225];
    private int[][][] playMy = new int[2][14][225];
    private int[][][] playMt = new int[2][14][225];

    public GDCanvas(GameMIDlet m) {
        this.midlet = m;
        setFullScreenMode(true);
        imgLogo = GfxHelper.loadProp("logo.png", 250, 48);
        imgPlay = GfxHelper.loadProp("play.png", 68, 68);
        imgEdit = GfxHelper.loadProp("edit.png", 48, 48);
        imgGarage = GfxHelper.loadProp("garage.png", 48, 48);
        imgSettings = GfxHelper.loadProp("settings.png", 36, 36);
        imgCube = GfxHelper.scaleExact(GfxHelper.loadProp("cube1.png", 16, 16), 16, 16);
        imgShip = GfxHelper.scaleExact(GfxHelper.loadProp("ship.png", 24, 14), 24, 14);
        imgSpike = GfxHelper.scaleExact(GfxHelper.loadProp("spike.png", TILE, TILE), TILE, TILE);
        imgMiniSpike = GfxHelper.scaleExact(GfxHelper.loadProp("minispike.png", TILE, TILE / 2), TILE, TILE / 2);
        imgPause = GfxHelper.loadProp("pause.png", 24, 24);
        imgBgRaw = GfxHelper.loadProp("bg.png", 160, 240);
        imgGroundRaw = GfxHelper.scaleExact(GfxHelper.loadProp("ground.png", TILE, TILE), TILE, TILE);
        loadUserPrefs();
        LevelStorage.loadAllFromRMS(customLevels);
        spawnMenuBot();
        playMusic("menu.mid", false);
        new Thread(this).start();
    }

    private void saveUserPrefs() {
        int[] cfg = { cubeSkin, shipSkin, ballSkin, ufoSkin, waveSkin, robotSkin, spiderSkin, swingSkin, primColIdx, secColIdx, musicOn ? 1 : 0, sfxOn ? 1 : 0 };
        LevelStorage.saveSettings(cfg);
    }

    private void loadUserPrefs() {
        int[] cfg = { 0, 0, 0, 0, 0, 0, 0, 0, 2, 4, 1, 1 };
        LevelStorage.loadSettings(cfg);
        cubeSkin = cfg[0]; shipSkin = cfg[1]; ballSkin = cfg[2]; ufoSkin = cfg[3];
        waveSkin = cfg[4]; robotSkin = cfg[5]; spiderSkin = cfg[6]; swingSkin = cfg[7];
        primColIdx = cfg[8]; secColIdx = cfg[9];
        musicOn = (cfg[10] == 1); sfxOn = (cfg[11] == 1);
    }

    public void createNewCustomLevel(String name) {
        edName = name; edRecordId = -1; edBgIdx = 0; edGndIdx = 0;
        edStartMode = 0; edSpeedIdx = 1; edTrackIdx = 0;
        edCamCol = 0; edCamRow = 7; edTab = 0; edCat = 0; edLayer = 0; edSwipe = false; undoL = -1;
        clearSelection();
        for (int l = 0; l < 2; l++) {
            for (int r = 0; r < 14; r++) {
                for (int c = 0; c < 140; c++) {
                    edGrid[l][r][c] = '.'; edTrigCol[l][r][c] = 0; edObjRot[l][r][c] = 0;
                    edObjGrp[l][r][c] = 0; edTrigTarget[l][r][c] = 1; edTrigFlags[l][r][c] = 0;
                    edMoveX[l][r][c] = 0; edMoveY[l][r][c] = 0; edMoveT[l][r][c] = 10;
                }
            }
        }
        edRecordId = LevelStorage.saveToRMS(edRecordId, edName, edBgIdx, edGndIdx, edStartMode, edSpeedIdx, edTrackIdx, edGrid, edTrigCol, edObjRot, edObjGrp, edTrigTarget, edTrigFlags, edMoveX, edMoveY, edMoveT);
        LevelStorage.loadAllFromRMS(customLevels);
        stopMusic(); state = 7;
    }

    public void renameSelectedCustomLevel(String newName) {
        if (selCustomIdx < 0 || selCustomIdx >= customLevels.size()) return;
        String raw = (String) customLevels.elementAt(selCustomIdx);
        int p1 = raw.indexOf('|');
        int id = Integer.parseInt(raw.substring(0, p1));
        String rest = raw.substring(p1 + 1);
        LevelStorage.writeRawPayload(id, newName + rest.substring(rest.indexOf('|')));
        LevelStorage.loadAllFromRMS(customLevels);
    }

    private void copySelectedCustomLevel() {
        if (selCustomIdx < 0 || selCustomIdx >= customLevels.size()) return;
        String raw = (String) customLevels.elementAt(selCustomIdx);
        String rest = raw.substring(raw.indexOf('|') + 1);
        int p2 = rest.indexOf('|');
        String copyName = rest.substring(0, p2) + " Copy";
        if (copyName.length() > 18) copyName = copyName.substring(0, 18);
        LevelStorage.writeRawPayload(-1, copyName + rest.substring(p2));
        LevelStorage.loadAllFromRMS(customLevels);
    }

    private void deleteSelectedCustomLevel() {
        if (selCustomIdx < 0 || selCustomIdx >= customLevels.size()) return;
        String raw = (String) customLevels.elementAt(selCustomIdx);
        LevelStorage.deleteFromRMS(Integer.parseInt(raw.substring(0, raw.indexOf('|'))));
        LevelStorage.loadAllFromRMS(customLevels);
        if (selCustomIdx >= customLevels.size()) selCustomIdx = Math.max(0, customLevels.size() - 1);
        state = 5;
    }
    public void applyTriggerInput(int inputMode, int val) {
        if (!hasSelection()) return;
        int rMin = Math.min(selR1, selR2), rMax = Math.max(selR1, selR2);
        int cMin = Math.min(selC1, selC2), cMax = Math.max(selC1, selC2);
        for (int r = rMin; r <= rMax; r++) {
            for (int c = cMin; c <= cMax; c++) {
                if (inputMode == 2) edMoveX[edLayer][r][c] = val;
                else if (inputMode == 3) edMoveY[edLayer][r][c] = val;
                else if (inputMode == 4) edMoveT[edLayer][r][c] = Math.max(1, val);
            }
        }
    }

    private String[] padRows14(String[] src, char fillChar) {
        String[] res = new String[14];
        int len = (src != null) ? src.length : 0;
        int shift = (len > 0 && len <= 7) ? 7 : 0;
        StringBuffer empty = new StringBuffer();
        for (int c = 0; c < 225; c++) empty.append(fillChar);
        String emptyStr = empty.toString();
        for (int r = 0; r < 14; r++) {
            int sr = r - shift;
            if (src != null && sr >= 0 && sr < len && src[sr] != null) res[r] = src[sr];
            else res[r] = emptyStr;
        }
        return res;
    }

    private void loadBuiltInMeta(int idx) {
        char[][] cArr = new char[14][225];
        char[][] gArr = new char[14][225];
        for (int r = 0; r < 14; r++) {
            for (int c = 0; c < 225; c++) {
                cArr[r][c] = '0'; gArr[r][c] = '0';
                playTrg[0][r][c] = 1; playFlg[0][r][c] = 0;
                playMx[0][r][c] = 0; playMy[0][r][c] = 0; playMt[0][r][c] = 10;
            }
        }
        String raw = BuiltInLevels.BUILTIN_META[idx];
        String[] entries = LevelStorage.splitStr(raw, '~');
        for (int i = 0; i < entries.length; i++) {
            if (entries[i].length() == 0) continue;
            String[] v = LevelStorage.splitStr(entries[i], ',');
            if (v.length >= 7) {
                try {
                    int r = Integer.parseInt(v[0]) + 7, c = Integer.parseInt(v[1]);
                    if (r >= 0 && r < 14 && c >= 0 && c < 225) {
                        int grp = Integer.parseInt(v[2]);
                        gArr[r][c] = (char) ('0' + grp);
                        playTrg[0][r][c] = grp;
                        cArr[r][c] = (char) ('0' + Integer.parseInt(v[3]));
                        playMx[0][r][c] = Integer.parseInt(v[4]);
                        playMy[0][r][c] = Integer.parseInt(v[5]);
                        playMt[0][r][c] = Integer.parseInt(v[6]);
                    }
                } catch (Exception e) {}
            }
        }
        playCol[0] = new String[14];
        playGrp[0] = new String[14];
        for (int r = 0; r < 14; r++) {
            playCol[0][r] = new String(cArr[r]);
            playGrp[0][r] = new String(gArr[r]);
        }
    }

    private void parseTriggerData(String raw, char[][] grid, int[][] grp, int[][] trg, int[][] flg, int[][] mx, int[][] my, int[][] mt, int rowShift) {
        for (int r = 0; r < 14; r++) {
            for (int c = 0; c < 140; c++) {
                mx[r][c] = 0; my[r][c] = 0; mt[r][c] = 10;
                trg[r][c] = (grp != null) ? grp[r][c] : 1;
                flg[r][c] = 0;
            }
        }
        if (raw == null || raw.length() == 0) return;
        String[] entries = LevelStorage.splitStr(raw, '~');
        for (int i = 0; i < entries.length; i++) {
            if (entries[i].length() == 0) continue;
            String[] v = LevelStorage.splitStr(entries[i], ',');
            if (v.length >= 5) {
                try {
                    int r = Integer.parseInt(v[0]) + rowShift, c = Integer.parseInt(v[1]);
                    if (r >= 0 && r < 14 && c >= 0 && c < 140) {
                        mx[r][c] = Integer.parseInt(v[2]);
                        my[r][c] = Integer.parseInt(v[3]);
                        mt[r][c] = Integer.parseInt(v[4]);
                        if (v.length >= 7) {
                            trg[r][c] = Integer.parseInt(v[5]);
                            flg[r][c] = Integer.parseInt(v[6]);
                        }
                    }
                } catch (Exception e) {}
            }
        }
    }

    private void parseLayerToEditor(int l, String[] parts, int baseIdx) {
        String[] rows = (parts.length > baseIdx) ? LevelStorage.splitStr(parts[baseIdx], ';') : new String[0];
        String[] cols = (parts.length > baseIdx + 1) ? LevelStorage.splitStr(parts[baseIdx + 1], ';') : new String[0];
        String[] rots = (parts.length > baseIdx + 2) ? LevelStorage.splitStr(parts[baseIdx + 2], ';') : new String[0];
        String[] grps = (parts.length > baseIdx + 3) ? LevelStorage.splitStr(parts[baseIdx + 3], ';') : new String[0];
        int shift = (rows.length > 0 && rows.length <= 7) ? 7 : 0;
        for (int r = 0; r < 14; r++) {
            int sr = r - shift;
            for (int c = 0; c < 140; c++) {
                edGrid[l][r][c] = (sr >= 0 && sr < rows.length && c < rows[sr].length()) ? rows[sr].charAt(c) : '.';
                edTrigCol[l][r][c] = (sr >= 0 && sr < cols.length && c < cols[sr].length()) ? (cols[sr].charAt(c) - '0') : 0;
                edObjRot[l][r][c] = (sr >= 0 && sr < rots.length && c < rots[sr].length()) ? (rots[sr].charAt(c) - '0') : 0;
                edObjGrp[l][r][c] = (sr >= 0 && sr < grps.length && c < grps[sr].length()) ? (grps[sr].charAt(c) - '0') : 0;
            }
        }
        parseTriggerData((parts.length > baseIdx + 4) ? parts[baseIdx + 4] : "", edGrid[l], edObjGrp[l], edTrigTarget[l], edTrigFlags[l], edMoveX[l], edMoveY[l], edMoveT[l], shift);
    }

    private void openCustomInEditor(int listIdx) {
        String raw = (String) customLevels.elementAt(listIdx);
        int p1 = raw.indexOf('|');
        edRecordId = Integer.parseInt(raw.substring(0, p1));
        String[] parts = LevelStorage.splitStr(raw.substring(p1 + 1), '|');
        edName = parts[0]; edBgIdx = Integer.parseInt(parts[1]); edGndIdx = Integer.parseInt(parts[2]);
        edStartMode = Integer.parseInt(parts[3]); edSpeedIdx = Integer.parseInt(parts[4]); edTrackIdx = Integer.parseInt(parts[5]);
        parseLayerToEditor(0, parts, 6);
        parseLayerToEditor(1, parts, 11);
        edCamCol = 0; edCamRow = 7; edTab = 0; edCat = 0; edLayer = 0; edSwipe = false; undoL = -1;
        clearSelection(); stopMusic(); state = 7;
    }

    private void startCustomPlay(int listIdx, boolean fromEd) {
        testFromEditor = fromEd; playingCustom = true; practiceMode = false; hasCheckpoint = false;
        String raw = (String) customLevels.elementAt(listIdx);
        String[] parts = LevelStorage.splitStr(raw.substring(raw.indexOf('|') + 1), '|');
        edName = parts[0]; edBgIdx = Integer.parseInt(parts[1]); edGndIdx = Integer.parseInt(parts[2]);
        edStartMode = Integer.parseInt(parts[3]); edSpeedIdx = Integer.parseInt(parts[4]); edTrackIdx = Integer.parseInt(parts[5]);

        String[] r0 = LevelStorage.splitStr(parts[6], ';');
        int sh0 = (r0.length > 0 && r0.length <= 7) ? 7 : 0;
        playGrid[0] = padRows14(r0, '.');
        playCol[0] = (parts.length > 7) ? padRows14(LevelStorage.splitStr(parts[7], ';'), '0') : null;
        playRot[0] = (parts.length > 8) ? padRows14(LevelStorage.splitStr(parts[8], ';'), '0') : null;
        playGrp[0] = (parts.length > 9) ? padRows14(LevelStorage.splitStr(parts[9], ';'), '0') : null;
        int[][] g0 = new int[14][140];
        for (int r = 0; r < 14; r++) for (int c = 0; c < 140; c++) g0[r][c] = (playGrp[0] != null && c < playGrp[0][r].length()) ? (playGrp[0][r].charAt(c) - '0') : 0;
        parseTriggerData((parts.length > 10) ? parts[10] : "", null, g0, playTrg[0], playFlg[0], playMx[0], playMy[0], playMt[0], sh0);

        String[] r1 = (parts.length > 11) ? LevelStorage.splitStr(parts[11], ';') : null;
        int sh1 = (r1 != null && r1.length > 0 && r1.length <= 7) ? 7 : 0;
        playGrid[1] = (r1 != null) ? padRows14(r1, '.') : null;
        playCol[1] = (parts.length > 12) ? padRows14(LevelStorage.splitStr(parts[12], ';'), '0') : null;
        playRot[1] = (parts.length > 13) ? padRows14(LevelStorage.splitStr(parts[13], ';'), '0') : null;
        playGrp[1] = (parts.length > 14) ? padRows14(LevelStorage.splitStr(parts[14], ';'), '0') : null;
        int[][] g1 = new int[14][140];
        for (int r = 0; r < 14; r++) for (int c = 0; c < 140; c++) g1[r][c] = (playGrp[1] != null && c < playGrp[1][r].length()) ? (playGrp[1][r].charAt(c) - '0') : 0;
        parseTriggerData((parts.length > 15) ? parts[15] : "", null, g1, playTrg[1], playFlg[1], playMx[1], playMy[1], playMt[1], sh1);

        attempts = 1; resetLevel(); state = 1;
        playMusic(BuiltInLevels.TRACKS[edTrackIdx % BuiltInLevels.TRACKS.length], true);
    }

    private void playMusic(String trackName, boolean forceRestart) {
        if (!musicOn) { currentTrack = trackName; return; }
        try {
            if (!forceRestart && trackName.equals(currentTrack) && player != null) {
                if (player.getState() != Player.STARTED) player.start();
                return;
            }
            stopMusic(); currentTrack = trackName;
            InputStream is = getClass().getResourceAsStream("/" + trackName);
            if (is != null) {
                player = Manager.createPlayer(is, "audio/midi");
                player.realize(); player.prefetch(); player.setLoopCount(-1); player.start();
            }
        } catch (Exception e) {}
    }

    private void stopMusic() {
        try { if (player != null) { player.stop(); player.close(); player = null; } currentTrack = ""; } catch (Exception e) {}
    }

    private void playDeathSound() {
        stopMusic();
        if (!sfxOn) return;
        try {
            if (sfxPlayer != null) { sfxPlayer.stop(); sfxPlayer.close(); sfxPlayer = null; }
            InputStream is = getClass().getResourceAsStream("/death.amr");
            if (is != null) {
sfxPlayer = Manager.createPlayer(is, "audio/amr");
sfxPlayer.realize(); sfxPlayer.prefetch(); sfxPlayer.start();
}
} catch (Exception e) {}
}
public void stopAll() {
running = false; stopMusic();
try { if (sfxPlayer != null) { sfxPlayer.stop(); sfxPlayer.close(); } } catch (Exception e) {}
}
private int getFinishCol() {
int lastObj = 15;
for (int l = 0; l < 2; l++) {
if (playGrid[l] == null) continue;
for (int r = 0; r < 14; r++) {
if (playGrid[l][r] == null) continue;
for (int c = 0; c < playGrid[l][r].length(); c++) {
if (playGrid[l][r].charAt(c) != '.' && c > lastObj) lastObj = c;
}
}
}
return lastObj + 10;
}
private int getEditorFinishCol() {
int lastObj = 15;
for (int l = 0; l < 2; l++) {
for (int r = 0; r < 14; r++) {
for (int c = 0; c < 140; c++) {
if (edGrid[l][r][c] != '.' && c > lastObj) lastObj = c;
}
}
}
return Math.min(139, lastObj + 10);
}
private String getEditorLengthText() {
int endCol = getEditorFinishCol();
int curSpd = speedFromIdx(edSpeedIdx);
int wx = px, ticks = 0, endWx = endCol * TILE;
while (wx < endWx && ticks < 20000) {
int col = wx / TILE;
if (col >= 0 && col < 140) {
for (int l = 0; l < 2; l++) {
for (int r = 0; r < 14; r++) {
char ch = edGrid[l][r][col];
if (ch >= '1' && ch <= '4') curSpd = speedFromIdx(ch - '1');
}
}
}
wx += curSpd;
ticks++;
}
int totalSec = (ticks * 30) / 1000;
int mins = totalSec / 60, secs = totalSec % 60;
return mins + ":" + (secs < 10 ? "0" : "") + secs;
}
private int speedFromIdx(int idx) {
int[] spds = { 3, 5, 7, 9 };
return spds[idx % 4];
}
    private void spawnMenuBot() {
        botX = -25; botSkin = Math.abs(rng.nextInt()) % 5; botMode = Math.abs(rng.nextInt()) % 8;
        botTick = 0; botVy = 0;
        int floorY = getHeight() - 36 - 16;
        botY = (botMode == 0 || botMode == 2 || botMode == 5 || botMode == 6) ? floorY : (40 + (Math.abs(rng.nextInt()) % 90));
    }

    private void updateMenuAnimation() {
        menuGroundScroll = (menuGroundScroll + 4) % TILE;
        menuBgStep++;
        if (menuBgStep >= 80) { menuBgStep = 0; menuBgIdx = (menuBgIdx + 1) % BuiltInLevels.BG_PALETTE.length; }
        int w = getWidth(), floorY = getHeight() - 36 - 16;
        botTick++; botX += 4;
        if (botMode == 0 || botMode == 2 || botMode == 5 || botMode == 6) {
            if (botY >= floorY) { botY = floorY; botVy = 0; if (botTick % 24 == 0) botVy = -11; }
            else { botVy += 1; botY += botVy; if (botY > floorY) { botY = floorY; botVy = 0; } }
        } else {
            botY += ((botTick / 10) % 2 == 0) ? -3 : 3;
            if (botY < 25) botY = 25; if (botY > floorY - 6) botY = floorY - 6;
        }
        if (botX > w + 30) spawnMenuBot();
    }

    private void saveCheckpoint() {
        hasCheckpoint = true;
        cpCamX = camX; cpCamY = camY; cpPy = py; cpVy = vy;
        cpMode = mode; cpGrav = gravDir; cpDir = moveDir; cpSpeed = speed; cpMini = miniMode;
    }

    private void triggerPlayerDeath() {
        if (deathTimer > 0) return;
        deathTimer = 14; holding = false; robotHold = 0; dashing = false;
        playDeathSound();
    }

    private void resetLevel() {
        for (int i = 0; i < 10; i++) {
            groupColors[i] = -1; grpPulseTimer[i] = 0; groupHidden[i] = false; groupAlpha[i] = false;
            grpOffX[i] = 0; grpOffY[i] = 0; grpRemX[i] = 0; grpRemY[i] = 0; grpRemT[i] = 0;
        }
        for (int l = 0; l < 2; l++) {
            for (int r = 0; r < 14; r++) {
                for (int c = 0; c < 225; c++) trigUsed[l][r][c] = false;
            }
        }
        spwCount = 0; shakeTimer = 0; bgPulseTimer = 0;
        lastTriggerCol = -10; lastOrbCol = -10; onGround = true; dashing = false; blockJumpLock = false; robotHold = 0;

        if (practiceMode && hasCheckpoint) {
            camX = cpCamX; camY = cpCamY; py = cpPy; vy = cpVy;
            mode = cpMode; gravDir = cpGrav; moveDir = cpDir; speed = cpSpeed; miniMode = cpMini;
            return;
        }

        camX = 0; camY = 7 * TILE; py = (14 * TILE - 16) * 10; vy = 0; gravDir = 1; moveDir = 1; miniMode = false;
        if (playingCustom) {
            mode = edStartMode; speed = speedFromIdx(edSpeedIdx);
            baseBgColor = BuiltInLevels.BG_PALETTE[edBgIdx % BuiltInLevels.BG_PALETTE.length];
            currentGndColor = BuiltInLevels.BG_PALETTE[edGndIdx % BuiltInLevels.BG_PALETTE.length];
        } else {
            mode = 0; speed = 5;
            baseBgColor = BuiltInLevels.BG_PALETTE[(selectedLevel - 1) % BuiltInLevels.BG_PALETTE.length];
            currentGndColor = 0x0055FF;
        }
        currentBgColor = baseBgColor;
    }

    public void run() {
        while (running) {
            if (state == 0 || state == 11 || state == 12) updateMenuAnimation();
            else if (state == 1) {
                if (deathTimer > 0) {
                    deathTimer--;
                    if (deathTimer == 0) {
                        attempts++; resetLevel();
                        String trk = playingCustom ? BuiltInLevels.TRACKS[edTrackIdx % BuiltInLevels.TRACKS.length] : "game.mid";
                        playMusic(trk, true);
                    }
                } else updateGame();
            }
            repaint();
            try { Thread.sleep(30); } catch (Exception e) {}
        }
    }

    private boolean isDecoration(char ch) {
        return ch == '|' || ch == 'I' || ch == '@' || ch == '>' || ch == 'A' || ch == '+' || ch == '&' || ch == '$' || ch == '~' ||
               ch == 'f' || ch == 'b' || ch == 'g' || ch == 'a';
    }

    private boolean isTrigger(char ch) {
        return ch == 'B' || ch == 'T' || ch == 'K' || ch == 'M' || ch == 'H' || ch == 'X' ||
               ch == 'E' || ch == 'Q' || ch == 'p' || ch == 's' || ch == 't';
    }

    private boolean isSolidBlock(char ch) {
        return ch == '#' || ch == '=' || ch == '[' || ch == ']' || ch == '%' || ch == '/' || ch == (char) 92 ||
               ch == 'F' || ch == 'Y' || ch == 'N' || ch == 'Z';
    }

    private void scheduleSpawnGroup(int targetGrp, int delayTicks) {
        if (targetGrp <= 0 || targetGrp >= 10) return;
        for (int l = 0; l < 2; l++) {
            if (playGrid[l] == null) continue;
            for (int r = 0; r < 14; r++) {
                if (playGrid[l][r] == null) continue;
                int maxC = Math.min(225, playGrid[l][r].length());
                for (int c = 0; c < maxC; c++) {
                    char ch = playGrid[l][r].charAt(c);
                    if (!isTrigger(ch)) continue;
                    int ownG = (playGrp[l] != null && r < playGrp[l].length && c < playGrp[l][r].length()) ? (playGrp[l][r].charAt(c) - '0') : 0;
                    int flg = playFlg[l][r][c];
                    if (ownG == targetGrp && (flg & 3) == 2 && spwCount < 32) {
                        spwL[spwCount] = l; spwR[spwCount] = r; spwC[spwCount] = c;
                        spwTimer[spwCount] = Math.max(1, delayTicks);
                        spwCount++;
                    }
                }
            }
        }
    }

    private void executeTrigger(int l, int r, int c) {
        if (playGrid[l] == null || playGrid[l][r] == null || c < 0 || c >= playGrid[l][r].length()) return;
        char ch = playGrid[l][r].charAt(c);
        int flg = playFlg[l][r][c];
        boolean multi = (flg & 4) != 0;
        if (!multi && trigUsed[l][r][c]) return;
        trigUsed[l][r][c] = true;

        int ci = (playCol[l] != null && r < playCol[l].length && c < playCol[l][r].length()) ? (playCol[l][r].charAt(c) - '0') : 0;
        int tg = playTrg[l][r][c];
        int colVal = BuiltInLevels.PALETTE_9[ci % 9];

        if (ch == 'B') { baseBgColor = colVal; currentBgColor = colVal; }
        else if (ch == 'T') currentGndColor = colVal;
        else if (ch == 'K' && tg > 0 && tg < 10) groupColors[tg] = colVal;
        else if (ch == 'H' && tg > 0 && tg < 10) groupAlpha[tg] = !groupAlpha[tg];
        else if (ch == 'X' && tg > 0 && tg < 10) groupHidden[tg] = !groupHidden[tg];
        else if (ch == 'E') moveDir = -moveDir;
        else if (ch == 'Q') shakeTimer = 15;
        else if (ch == 'p') {
            int dur = Math.max(2, playMt[l][r][c]);
            if (tg == 0) { bgPulseColor = colVal; bgPulseTimer = dur; }
            else if (tg > 0 && tg < 10) { grpPulseCol[tg] = colVal; grpPulseTimer[tg] = dur; }
        } else if (ch == 's') {
            scheduleSpawnGroup(tg, playMt[l][r][c]);
        } else if (ch == 't') {
            if (tg > 0 && tg < 10) {
                grpRemT[tg] = 0; grpRemX[tg] = 0; grpRemY[tg] = 0;
                for (int i = 0; i < spwCount; i++) {
                    int sl = spwL[i], sr = spwR[i], sc = spwC[i];
                    int og = (playGrp[sl] != null && sr < playGrp[sl].length && sc < playGrp[sl][sr].length()) ? (playGrp[sl][sr].charAt(sc) - '0') : 0;
                    if (og == tg) { spwTimer[i] = 0; }
                }
            }
        } else if (ch == 'M' && tg > 0 && tg < 10) {
            grpRemX[tg] += playMx[l][r][c] * TILE;
            grpRemY[tg] -= playMy[l][r][c] * TILE;
            grpRemT[tg] = Math.max(1, playMt[l][r][c]);
        }
    }

    private void spiderTeleport(int worldX, int curY, int size) {
        int dir = -gravDir;
        int bestY = (dir == -1) ? 0 : (14 * TILE - size);
        int c0 = (worldX + 2) / TILE, c1 = (worldX + size - 3) / TILE;
        for (int l = 0; l < 2; l++) {
            if (playGrid[l] == null) continue;
            for (int r = 0; r < 14; r++) {
                if (playGrid[l][r] == null) continue;
                for (int c = Math.max(0, c0 - 4); c <= c1 + 4; c++) {
                    if (c < 0 || c >= playGrid[l][r].length()) continue;
                    char ch = playGrid[l][r].charAt(c);
                    if (!isSolidBlock(ch)) continue;
                    int gi = (playGrp[l] != null && r < playGrp[l].length && c < playGrp[l][r].length()) ? (playGrp[l][r].charAt(c) - '0') : 0;
                    if (gi > 0 && gi < 10 && groupHidden[gi]) continue;
                    int bx = c * TILE + ((gi > 0 && gi < 10) ? grpOffX[gi] : 0);
                    int by = r * TILE + ((gi > 0 && gi < 10) ? grpOffY[gi] : 0);
                    if (worldX + size - 2 <= bx || worldX + 2 >= bx + TILE) continue;
                    if (dir == -1 && by + TILE <= curY && by + TILE > bestY) bestY = by + TILE;
                    if (dir == 1 && by >= curY + size && by - size < bestY) bestY = by - size;
                }
            }
        }
        gravDir = dir;
        py = bestY * 10;
        vy = 0;
        onGround = true;
    }

    private void updateGame() {
        if (shakeTimer > 0) shakeTimer--;
        if (bgPulseTimer > 0) {
            bgPulseTimer--;
            currentBgColor = (bgPulseTimer > 0) ? bgPulseColor : baseBgColor;
        }
        for (int g = 1; g < 10; g++) {
            if (grpPulseTimer[g] > 0) grpPulseTimer[g]--;
            if (grpRemT[g] > 0) {
                int sx = grpRemX[g] / grpRemT[g];
                int sy = grpRemY[g] / grpRemT[g];
                grpOffX[g] += sx; grpOffY[g] += sy;
                grpRemX[g] -= sx; grpRemY[g] -= sy;
                grpRemT[g]--;
            }
        }

        int i = 0;
        while (i < spwCount) {
            if (spwTimer[i] <= 0) {
                spwCount--;
                spwL[i] = spwL[spwCount]; spwR[i] = spwR[spwCount]; spwC[i] = spwC[spwCount]; spwTimer[i] = spwTimer[spwCount];
            } else {
                spwTimer[i]--;
if (spwTimer[i] == 0) {
int sl = spwL[i], sr = spwR[i], sc = spwC[i];
spwCount--;
spwL[i] = spwL[spwCount]; spwR[i] = spwR[spwCount]; spwC[i] = spwC[spwCount]; spwTimer[i] = spwTimer[spwCount];
executeTrigger(sl, sr, sc);
} else i++;
}
}
camX += speed * moveDir;
if (camX < 0) camX = 0;
int worldX = camX + px;
if (moveDir == 1 && worldX >= getFinishCol() * TILE) {
state = testFromEditor ? 7 : 3;
if (testFromEditor) stopMusic(); else playMusic("menu.mid", false);
return;
}
int size = miniMode ? 10 : 16;
if (!holding) dashing = false;
if (dashing) {
vy = 0;
} else if (mode == 0) {
if (holding && onGround && !blockJumpLock) { vy = (miniMode ? -88 : -105) * gravDir; onGround = false; }
vy += 11 * gravDir;
} else if (mode == 1) {
if (holding) vy -= 9 * gravDir; else vy += 8 * gravDir;
if (vy < -70) vy = -70; if (vy > 70) vy = 70;
} else if (mode == 2) {
if (justPressed && onGround && !blockJumpLock) { gravDir = -gravDir; onGround = false; vy = 25 * gravDir; }
vy += 12 * gravDir;
} else if (mode == 3) {
if (justPressed && !blockJumpLock) { vy = -85 * gravDir; onGround = false; }
vy += 10 * gravDir;
if (vy > 75) vy = 75;
} else if (mode == 4) {
vy = (holding ? -speed : speed) * (miniMode ? 13 : 10) * gravDir;
} else if (mode == 5) {
if (holding && !blockJumpLock) {
if (onGround) { vy = -65 * gravDir; onGround = false; robotHold = 1; }
else if (robotHold > 0 && robotHold < 8) { vy -= 10 * gravDir; robotHold++; }
} else robotHold = 0;
vy += 11 * gravDir;
} else if (mode == 6) {
if (justPressed && onGround && !blockJumpLock) {
spiderTeleport(worldX, py / 10, size);
justPressed = false;
return;
}
vy += 12 * gravDir;
} else {
if (justPressed) { gravDir = -gravDir; vy = 20 * gravDir; }
vy += 9 * gravDir;
if (vy < -65) vy = -65; if (vy > 65) vy = 65;
}
py += vy;
int curY = py / 10;
onGround = false;
blockJumpLock = false;
int floorPixelY = 14 * TILE;
if (gravDir == 1 && curY + size >= floorPixelY) {
curY = floorPixelY - size; py = curY * 10; vy = 0; onGround = true;
} else if (curY < 0) {
if (mode == 1 || mode == 2 || mode == 3 || mode == 4 || mode == 6 || mode == 7) {
curY = 0; py = 0; vy = 0;
if (gravDir == -1) onGround = true;
} else { triggerPlayerDeath(); return; }
}
int targetCamY = curY - 3 * TILE;
if (targetCamY < 0) targetCamY = 0;
if (targetCamY > 7 * TILE) targetCamY = 7 * TILE;
camY += (targetCamY - camY) / 3;
int c0 = worldX / TILE, c1 = (worldX + size) / TILE;
for (int l = 0; l < 2; l++) {
if (playGrid[l] == null) continue;
for (int c = c0; c <= c1; c++) {
for (int r = 0; r < 14; r++) {
if (playGrid[l][r] == null || c < 0 || c >= playGrid[l][r].length()) continue;
char ch = playGrid[l][r].charAt(c);
if (!isTrigger(ch)) continue;
int actMode = playFlg[l][r][c] & 3;
if (actMode == 0) {
executeTrigger(l, r, c);
} else if (actMode == 1) {
int bx = c * TILE, by = r * TILE;
if (worldX + size > bx && worldX < bx + TILE && curY + size > by && curY < by + TILE) {
executeTrigger(l, r, c);
}
}
}
}
}
int scanC0 = Math.max(0, c0 - 6), scanC1 = c1 + 6;
for (int l = 0; l < 2; l++) {
if (playGrid[l] == null) continue;
for (int r = 0; r < 14; r++) {
if (playGrid[l][r] == null) continue;
for (int c = scanC0; c <= scanC1; c++) {
if (c < 0 || c >= playGrid[l][r].length()) continue;
char ch = playGrid[l][r].charAt(c);
if (ch == '.' || isDecoration(ch) || isTrigger(ch)) continue;
int gi = (playGrp[l] != null && r < playGrp[l].length && c < playGrp[l][r].length()) ? (playGrp[l][r].charAt(c) - '0') : 0;
if (gi > 0 && gi < 10 && groupHidden[gi]) continue;
int bx = c * TILE + ((gi > 0 && gi < 10) ? grpOffX[gi] : 0);
int by = r * TILE + ((gi > 0 && gi < 10) ? grpOffY[gi] : 0);
if (isSolidBlock(ch)) {
if (worldX + size <= bx || worldX >= bx + TILE || curY + size <= by || curY >= by + TILE) continue;
if (ch == 'N') blockJumpLock = true;
if (ch == 'Z') dashing = false;
if (mode == 4 && ch != 'F') { triggerPlayerDeath(); return; }
if (vy >= 0 && (curY + size - vy / 10) <= by + 8) {
curY = by - size; py = curY * 10; vy = 0;
if (gravDir == 1) onGround = true;
} else if (vy <= 0 && (curY - vy / 10) >= by + TILE - 8 && (mode == 1 || mode == 2 || mode == 3 || mode == 4 || mode == 6 || mode == 7 || gravDir == -1 || ch == 'Y')) {
curY = by + TILE; py = curY * 10; vy = 0;
if (gravDir == -1) onGround = true;
} else { triggerPlayerDeath(); return; }
} else if (ch == '^' || ch == '*') {
if (worldX + size - 4 > bx + 4 && worldX + 4 < bx + TILE - 4 && curY + size - 4 > by + 4 && curY + 4 < by + TILE - 2) {
triggerPlayerDeath(); return;
}
} else if (ch == 'v' || ch == 'x') {
if (worldX + size - 4 > bx + 4 && worldX + 4 < bx + TILE - 4 && curY + size > by + TILE / 2 && curY < by + TILE) {
triggerPlayerDeath(); return;
}
} else if (ch == 'J' || ch == 'j' || ch == 'u' || ch == 'r') {
if (worldX + size > bx + 2 && worldX < bx + TILE - 2 && curY + size >= by && curY <= by + TILE) {
if (ch == 'u') { gravDir = -gravDir; vy = 35 * gravDir; }
else vy = (ch == 'J' ? -140 : (ch == 'j' ? -70 : -180)) * gravDir;
onGround = false; dashing = false;
}
} else if (ch == 'O' || ch == 'o' || ch == 'k' || ch == 'e' || ch == 'm' || ch == 'q' || ch == 'D') {
if (justPressed && c != lastOrbCol && worldX + size >= bx - 4 && worldX <= bx + TILE + 4 && curY + size >= by - 4 && curY <= by + TILE + 4) {
lastOrbCol = c; onGround = false;
if (ch == 'D') { dashing = true; vy = 0; }
else if (ch == 'k') { gravDir = -gravDir; vy = 35 * gravDir; }
else if (ch == 'e') { gravDir = -gravDir; vy = -95 * gravDir; }
else if (ch == 'm') { vy = 150 * gravDir; }
else { vy = (ch == 'O' ? -108 : (ch == 'o' ? -54 : -145)) * gravDir; }
}
} else if (ch >= '1' && ch <= '4') {
if (worldX + size >= bx && worldX <= bx + TILE && curY + size >= by - TILE && curY <= by + TILE * 2) {
speed = speedFromIdx(ch - '1');
}
} else if (ch == 'C' || ch == 'S' || ch == 'L' || ch == 'U' || ch == 'W' || ch == 'R' || ch == 'P' || ch == 'V' || ch == 'G' || ch == 'n' || ch == 'h') {
if (worldX + size >= bx && worldX <= bx + TILE && curY + size >= by - TILE && curY <= by + TILE * 2) {
if (ch == 'C') mode = 0; else if (ch == 'S') mode = 1; else if (ch == 'L') mode = 2;
else if (ch == 'U') mode = 3; else if (ch == 'W') mode = 4; else if (ch == 'R') mode = 5;
else if (ch == 'P') mode = 6; else if (ch == 'V') mode = 7;
else if (ch == 'n') miniMode = true; else if (ch == 'h') miniMode = false;
else if (ch == 'G' && c != lastTriggerCol) { lastTriggerCol = c; gravDir = -gravDir; onGround = false; vy = gravDir * 25; }
}
}
}
}
}
justPressed = false;
}
    private void clearSelection() {
        selR1 = -1; selC1 = -1; selR2 = -1; selC2 = -1;
    }

    private boolean hasSelection() {
        return selR1 != -1 && selC1 != -1;
    }

    private void drawPlayerModel(Graphics g, int x, int y, int sz, int m, int cSk, int sSk, int bSk, int uSk, int wSk, int rSk, int pSk, int vSk) {
        int pCol = BuiltInLevels.PALETTE_9[primColIdx % 9];
        int sCol = BuiltInLevels.PALETTE_9[secColIdx % 9];
        if (m == 1) GfxHelper.drawShipSkin(g, x, y, sz, sSk, pCol, sCol, imgShip);
        else if (m == 2) GfxHelper.drawBallSkin(g, x, y, sz, bSk, pCol, sCol);
        else if (m == 3) GfxHelper.drawUfoSkin(g, x, y, sz, uSk, pCol, sCol);
        else if (m == 4) GfxHelper.drawWaveSkin(g, x, y, sz, wSk, pCol, sCol);
        else if (m == 5) GfxHelper.drawRobotSkin(g, x, y, sz, rSk, pCol, sCol);
        else if (m == 6) GfxHelper.drawSpiderSkin(g, x, y, sz, pSk, pCol, sCol);
        else if (m == 7) GfxHelper.drawSwingSkin(g, x, y, sz, vSk, pCol, sCol);
        else GfxHelper.drawCubeSkin(g, x, y, sz, cSk, pCol, sCol, imgCube);
    }

    private void drawAnimatedMenuBg(Graphics g, int w, int h) {
        int c1 = BuiltInLevels.BG_PALETTE[menuBgIdx];
        int c2 = BuiltInLevels.BG_PALETTE[(menuBgIdx + 1) % BuiltInLevels.BG_PALETTE.length];
        int curCol = GfxHelper.blendColors(c1, c2, menuBgStep, 80);

        if (curCol != lastTintedBg) { lastTintedBg = curCol; imgBgTinted = GfxHelper.tintImage(imgBgRaw, curCol); }
        if (curCol != lastTintedGnd) { lastTintedGnd = curCol; imgGroundTinted = GfxHelper.tintImage(imgGroundRaw, curCol); }

        g.setColor(curCol); g.fillRect(0, 0, w, h);
        if (imgBgTinted != null) {
            int bw = imgBgTinted.getWidth();
            int off = (menuGroundScroll / 2) % bw;
            for (int bx = -off; bx < w; bx += bw) g.drawImage(imgBgTinted, bx, 0, Graphics.LEFT | Graphics.TOP);
        }

        int groundY = h - 36;
        for (int gx = -menuGroundScroll; gx < w; gx += TILE) {
            for (int gy = groundY; gy < h; gy += TILE) {
                if (imgGroundTinted != null) g.drawImage(imgGroundTinted, gx, gy, Graphics.LEFT | Graphics.TOP);
                else { g.setColor(curCol); g.fillRect(gx, gy, TILE, TILE); }
            }
        }
        g.setColor(0xFFFFFF); g.drawLine(0, groundY, w, groundY);
        drawPlayerModel(g, botX, botY, 16, botMode, botSkin, botSkin, botSkin, botSkin, botSkin, botSkin, botSkin, botSkin);
    }

    protected void paint(Graphics g) {
        int w = getWidth(), h = getHeight();

        if (state == 0) {
            drawAnimatedMenuBg(g, w, h);
            if (imgLogo != null) g.drawImage(imgLogo, w / 2, 32, Graphics.HCENTER | Graphics.VCENTER);
            else { g.setColor(0x88FF00); g.drawString("GEOMETRY DASH 2.2", w / 2, 22, Graphics.HCENTER | Graphics.TOP); }

            if (imgGarage != null) g.drawImage(imgGarage, w / 2 - 90, 112, Graphics.HCENTER | Graphics.VCENTER);
            else { g.setColor(0x2288CC); g.fillRoundRect(w / 2 - 114, 88, 48, 48, 10, 10); }

            if (imgPlay != null) g.drawImage(imgPlay, w / 2, 112, Graphics.HCENTER | Graphics.VCENTER);
            else { g.setColor(0x22CC44); g.fillRoundRect(w / 2 - 34, 78, 68, 68, 14, 14); }

            if (imgEdit != null) g.drawImage(imgEdit, w / 2 + 90, 112, Graphics.HCENTER | Graphics.VCENTER);
            else { g.setColor(0xDD8800); g.fillRoundRect(w / 2 + 66, 88, 48, 48, 10, 10); }

            if (imgSettings != null) g.drawImage(imgSettings, w - 26, h - 22, Graphics.HCENTER | Graphics.VCENTER);
            else { g.setColor(0x228833); g.fillArc(w - 42, h - 38, 32, 32, 0, 360); }

        } else if (state == 11) {
            drawAnimatedMenuBg(g, w, h);
            g.setColor(0x22AA33); g.fillRoundRect(8, 8, 56, 26, 8, 8);
            g.setColor(0xFFFFFF); g.drawString("< Back", 36, 14, Graphics.HCENTER | Graphics.TOP);

            g.setColor(0x001A44); g.fillRoundRect(w / 2 - 172, 38, 344, 168, 14, 14);
            g.setColor(0x00CCFF); g.drawRoundRect(w / 2 - 172, 38, 343, 167, 14, 14);

            String[] gTabs = {"Cube", "Ship", "Ball", "UFO", "Wave", "Bot", "Spd", "Swg"};
            for (int t = 0; t < 8; t++) {
                int tx = w / 2 - 166 + t * 42;
                g.setColor(garageTab == t ? 0x00AACC : 0x113366);
                g.fillRoundRect(tx, 45, 40, 22, 6, 6);
                g.setColor(0xFFFFFF); g.drawString(gTabs[t], tx + 20, 49, Graphics.HCENTER | Graphics.TOP);
            }

            int curSel = (garageTab == 0) ? cubeSkin : (garageTab == 1 ? shipSkin : (garageTab == 2 ? ballSkin : (garageTab == 3 ? ufoSkin : (garageTab == 4 ? waveSkin : (garageTab == 5 ? robotSkin : (garageTab == 6 ? spiderSkin : swingSkin))))));
            for (int i = 0; i < 5; i++) {
                int bx = w / 2 - 140 + i * 58;
                int by = 74;
                g.setColor(curSel == i ? 0x22AA33 : 0x113366);
                g.fillRoundRect(bx, by, 44, 44, 8, 8);
                g.setColor(curSel == i ? 0xFFFF00 : 0x00AAFF);
                g.drawRoundRect(bx, by, 43, 43, 8, 8);
                drawPlayerModel(g, bx + 14, by + 14, 16, garageTab, i, i, i, i, i, i, i, i);
            }

            g.setColor(0xFFFFFF); g.drawString("P1:", w / 2 - 155, 130, Graphics.LEFT | Graphics.TOP);
            g.drawString("P2:", w / 2 - 155, 162, Graphics.LEFT | Graphics.TOP);
            for (int c = 0; c < 9; c++) {
                int cx = w / 2 - 125 + c * 31;
                g.setColor(BuiltInLevels.PALETTE_9[c]); g.fillRect(cx, 126, 26, 24);
                g.setColor(primColIdx == c ? 0xFFFF00 : 0x000000); g.drawRect(cx, 126, 25, 23);

                g.setColor(BuiltInLevels.PALETTE_9[c]); g.fillRect(cx, 158, 26, 24);
                g.setColor(secColIdx == c ? 0xFFFF00 : 0x000000); g.drawRect(cx, 158, 25, 23);
            }

        } else if (state == 12) {
            drawAnimatedMenuBg(g, w, h);
            g.setColor(0x22AA33); g.fillRoundRect(8, 8, 56, 26, 8, 8);
            g.setColor(0xFFFFFF); g.drawString("< Back", 36, 14, Graphics.HCENTER | Graphics.TOP);

            g.setColor(0x001A44); g.fillRoundRect(w / 2 - 130, 50, 260, 130, 14, 14);
            g.setColor(0x00CCFF); g.drawRoundRect(w / 2 - 130, 50, 259, 129, 14, 14);
            g.setColor(0xFFFF00); g.drawString("GAME SETTINGS", w / 2, 62, Graphics.HCENTER | Graphics.TOP);

            g.setColor(musicOn ? 0x228833 : 0x882222); g.fillRoundRect(w / 2 - 90, 92, 180, 30, 8, 8);
            g.setColor(0xFFFFFF); g.drawString("Music: " + (musicOn ? "ON" : "OFF"), w / 2, 100, Graphics.HCENTER | Graphics.TOP);

            g.setColor(sfxOn ? 0x228833 : 0x882222); g.fillRoundRect(w / 2 - 90, 132, 180, 30, 8, 8);
            g.setColor(0xFFFFFF); g.drawString("SFX (Death): " + (sfxOn ? "ON" : "OFF"), w / 2, 140, Graphics.HCENTER | Graphics.TOP);

        } else if (state == 4) {
            int idx = selectedLevel - 1;
            g.setColor(BuiltInLevels.BG_PALETTE[idx]); g.fillRect(0, 0, w, h);
            g.setColor(0x001133); g.fillRect(0, h - 34, w, 34);
            g.setColor(0x00AAFF); g.drawLine(0, h - 34, w, h - 34);

            g.setColor(0x22AA33); g.fillRoundRect(8, 8, 56, 26, 8, 8);
            g.setColor(0xFFFFFF); g.drawString("< Back", 36, 14, Graphics.HCENTER | Graphics.TOP);

            int cardW = 260, cardH = 126, cx = (w - cardW) / 2, cy = 44;
            g.setColor(0x001A44); g.fillRoundRect(cx, cy, cardW, cardH, 16, 16);
            g.setColor(0x00CCFF); g.drawRoundRect(cx, cy, cardW - 1, cardH - 1, 16, 16);

            GfxHelper.drawDifficultyFace(g, cx + 44, cy + 46, idx);
            g.setColor(0xFFFFFF); g.drawString(BuiltInLevels.NAMES[idx], cx + 82, cy + 24, Graphics.LEFT | Graphics.TOP);
            g.setColor(BuiltInLevels.DIFF_COLORS[idx]); g.drawString(BuiltInLevels.DIFFS[idx], cx + 82, cy + 48, Graphics.LEFT | Graphics.TOP);
            g.setColor(0xFFFFFF); g.drawString("TAP CARD TO PLAY", cx + cardW / 2, cy + 96, Graphics.HCENTER | Graphics.TOP);

            g.setColor(0xFFCC00);
            g.fillTriangle(16, h / 2, 42, h / 2 - 20, 42, h / 2 + 20);
            g.fillTriangle(w - 16, h / 2, w - 42, h / 2 - 20, w - 42, h / 2 + 20);

            int dotsStart = w / 2 - (7 * 14) / 2;
            for (int i = 1; i <= 7; i++) {
                g.setColor(i == selectedLevel ? 0xFFFFFF : 0x5577AA);
                g.fillArc(dotsStart + (i - 1) * 14, h - 22, 8, 8, 0, 360);
            }

        } else if (state == 5) {
            g.setColor(0x112244); g.fillRect(0, 0, w, h);
            g.setColor(0x22AA33); g.fillRoundRect(8, 8, 56, 26, 8, 8);
            g.setColor(0xFFFFFF); g.drawString("< Back", 36, 14, Graphics.HCENTER | Graphics.TOP);
            g.drawString("MY LEVELS (" + customLevels.size() + ")", w / 2, 14, Graphics.HCENTER | Graphics.TOP);

            g.setColor(0x0088CC); g.fillRoundRect(w - 102, 8, 94, 26, 8, 8);
            g.setColor(0xFFFFFF); g.drawString("+ New Level", w - 55, 14, Graphics.HCENTER | Graphics.TOP);

            if (customLevels.size() == 0) {
                g.setColor(0xAAAAAA); g.drawString("No levels yet. Tap '+ New Level'!", w / 2, h / 2, Graphics.HCENTER | Graphics.TOP);
            } else {
                int maxShow = Math.min(4, customLevels.size());
                for (int i = 0; i < maxShow; i++) {
                    String raw = (String) customLevels.elementAt(i);
                    String[] p = LevelStorage.splitStr(raw.substring(raw.indexOf('|') + 1), '|');
                    int by = 44 + i * 46;
                    g.setColor(0x1B3B70); g.fillRoundRect(20, by, w - 40, 38, 10, 10);
                    g.setColor(0x00CCFF); g.drawRoundRect(20, by, w - 41, 37, 10, 10);
                    g.setColor(0xFFFFFF); g.drawString(p[0], 34, by + 11, Graphics.LEFT | Graphics.TOP);
                    g.setColor(0x22AA33); g.fillRoundRect(w - 92, by + 6, 62, 26, 8, 8);
g.setColor(0xFFFFFF); g.drawString("View", w - 61, by + 12, Graphics.HCENTER | Graphics.TOP);
}
}
} else if (state == 6) {
String raw = (String) customLevels.elementAt(selCustomIdx);
String[] p = LevelStorage.splitStr(raw.substring(raw.indexOf('|') + 1), '|');
int bgI = Integer.parseInt(p[1]) % BuiltInLevels.BG_PALETTE.length;
g.setColor(BuiltInLevels.BG_PALETTE[bgI]); g.fillRect(0, 0, w, h);
g.setColor(0x22AA33); g.fillRoundRect(8, 8, 56, 26, 8, 8);
g.setColor(0xFFFFFF); g.drawString("< Back", 36, 14, Graphics.HCENTER | Graphics.TOP);
g.setColor(0x001A44); g.fillRoundRect(w / 2 - 150, 42, 300, 172, 14, 14);
g.setColor(0x00CCFF); g.drawRoundRect(w / 2 - 150, 42, 299, 171, 14, 14);
g.setColor(0xFFFFFF); g.drawString(p[0], w / 2, 54, Graphics.HCENTER | Graphics.TOP);
if (imgPlay != null) g.drawImage(imgPlay, w / 2 - 55, 112, Graphics.HCENTER | Graphics.VCENTER);
else { g.setColor(0x22CC44); g.fillRoundRect(w / 2 - 90, 86, 70, 50, 10, 10); }
if (imgEdit != null) g.drawImage(imgEdit, w / 2 + 55, 112, Graphics.HCENTER | Graphics.VCENTER);
else { g.setColor(0xDD8800); g.fillRoundRect(w / 2 + 20, 86, 70, 50, 10, 10); }
g.setColor(0x0088CC); g.fillRoundRect(w / 2 - 135, 162, 82, 34, 8, 8);
g.setColor(0xFFFFFF); g.drawString("Rename", w / 2 - 94, 172, Graphics.HCENTER | Graphics.TOP);
g.setColor(0x22AA55); g.fillRoundRect(w / 2 - 41, 162, 82, 34, 8, 8);
g.setColor(0xFFFFFF); g.drawString("Copy", w / 2, 172, Graphics.HCENTER | Graphics.TOP);
g.setColor(0xCC2222); g.fillRoundRect(w / 2 + 53, 162, 82, 34, 8, 8);
g.setColor(0xFFFFFF); g.drawString("Delete", w / 2 + 94, 172, Graphics.HCENTER | Graphics.TOP);
} else {
paintEditorAndGame(g, w, h);
}
}
private char[] getCatTools(int cat) {
if (cat == 0) return new char[] {'#', '=', '[', ']', '%', '/', (char) 92, 'F', 'Y', 'N', 'Z'};
if (cat == 1) return new char[] {'^', 'v', '*', 'x'};
if (cat == 2) return new char[] {'J', 'j', 'u', 'r', 'O', 'o', 'k', 'e', 'm', 'q', 'D'};
if (cat == 3) return new char[] {'C', 'S', 'L', 'U', 'W', 'R', 'P', 'V', 'G', 'n', 'h'};
if (cat == 4) return new char[] {'|', 'I', '@', '>', 'A', '+', '&', '$', '~', 'f', 'b', 'g', 'a'};
return new char[] {'1', '2', '3', '4', 'B', 'T', 'K', 'M', 'H', 'X', 's', 'p', 't', 'E', 'Q'};
}
    private void paintEditorAndGame(Graphics g, int w, int h) {
        if (state >= 7 && state <= 10) {
            g.setColor(BuiltInLevels.BG_PALETTE[edBgIdx % BuiltInLevels.BG_PALETTE.length]); g.fillRect(0, 0, w, h);
            int topH = 26, visCols = w / TILE + 1;

            for (int l = 0; l < 2; l++) {
                for (int r = edCamRow; r < edCamRow + 7 && r < 14; r++) {
                    for (int c = edCamCol; c < edCamCol + visCols && c < 140; c++) {
                        int sx = (c - edCamCol) * TILE, sy = topH + (r - edCamRow) * TILE;
                        if (l == 0) { g.setColor(0x114488); g.drawRect(sx, sy, TILE, TILE); }
                        char ch = edGrid[l][r][c];
                        if (ch == '.') continue;
                        int tCol = BuiltInLevels.PALETTE_9[edTrigCol[l][r][c] % 9];
                        if ((isSolidBlock(ch) || ch == 'f' || ch == 'g' || ch == 'b' || ch == 'a') && edTrigCol[l][r][c] == 0) tCol = 0x001133;
                        GfxHelper.drawTileObj(g, ch, sx, sy, imgSpike, imgMiniSpike, tCol, edObjRot[l][r][c]);
                    }
                }
            }

            if (edCamRow + 7 == 14) {
                g.setColor(0xFFFFFF);
                g.drawLine(0, topH + 7 * TILE - 1, w, topH + 7 * TILE - 1);
            }

            g.setColor(0x222233); g.fillRect(2, topH + 4, 6, 7 * TILE - 8);
            g.setColor(0x44FF44); g.fillRect(2, topH + 4 + (edCamRow * (7 * TILE - 28)) / 7, 6, 20);

            int finishX = (getEditorFinishCol() - edCamCol) * TILE;
            if (finishX >= 0 && finishX <= w) { g.setColor(0xFFFF00); g.fillRect(finishX, topH, 4, 7 * TILE); }

            if (hasSelection()) {
                int rMin = Math.min(selR1, selR2), rMax = Math.max(selR1, selR2);
                int cMin = Math.min(selC1, selC2), cMax = Math.max(selC1, selC2);
                g.setColor(0x00FF44);
                g.drawRect((cMin - edCamCol) * TILE, topH + (rMin - edCamRow) * TILE, (cMax - cMin + 1) * TILE, (rMax - rMin + 1) * TILE);
            }

            g.setColor(0x181818); g.fillRect(0, 0, w, topH);
            g.setColor(undoL != -1 ? 0x22CC44 : 0x445544); g.fillArc(6, 2, 22, 22, 0, 360);
            g.setColor(0xFFFFFF); g.drawString("<", 17, 5, Graphics.HCENTER | Graphics.TOP);

            g.setColor(0x555566); g.fillArc(34, 2, 22, 22, 0, 360);
            g.setColor(0xFFFFFF); g.drawString("X", 45, 5, Graphics.HCENTER | Graphics.TOP);

            g.setColor(0x333333); g.fillRoundRect(68, 9, 210, 8, 4, 4);
            g.setColor(0x44FF44); g.fillArc(68 + (edCamCol * 192) / 120, 4, 18, 18, 0, 360);

            if (imgSettings != null) g.drawImage(imgSettings, w - 47, 13, Graphics.HCENTER | Graphics.VCENTER);
            else { g.setColor(0x0088EE); g.fillArc(w - 58, 2, 22, 22, 0, 360); }
            if (imgPause != null) g.drawImage(imgPause, w - 30, 1, Graphics.LEFT | Graphics.TOP);
            else { g.setColor(0x22CC44); g.fillArc(w - 30, 2, 22, 22, 0, 360); }

            String[] topRightBtns = {"COPY", "PASTE", "ED GRP", "ED OBJ", "DESEL", "CLR"};
            int[] topRightCols = {0x9933CC, 0x00AACC, 0x0099BB, 0xEE44AA, 0x3399FF, 0xCC3344};
            int panelX = w - 98;
            for (int i = 0; i < topRightBtns.length; i++) {
                int bx = panelX + (i % 2) * 48;
                int by = topH + 4 + (i / 2) * 26;
                g.setColor(topRightCols[i]);
                g.fillRoundRect(bx, by, 45, 23, 6, 6);
                g.setColor(0xFFFFFF);
                g.drawRoundRect(bx, by, 44, 22, 6, 6);
                g.drawString(topRightBtns[i], bx + 22, by + 5, Graphics.HCENTER | Graphics.TOP);
            }

            int botY = topH + 7 * TILE, botH = h - botY;
            g.setColor(0x1E1E24); g.fillRect(0, botY, w, botH);
            g.setColor(0x00AAFF); g.drawLine(0, botY, w, botY);

            String[] tabs = {"BUILD", "EDIT", "DELETE"};
            int th = (botH - 6) / 3;
            for (int i = 0; i < 3; i++) {
                int ty = botY + 2 + i * (th + 1);
                int tabCol = (i == 0) ? (edTab == 0 ? 0x00DDDD : 0x008899) : (edTab == i ? 0x44EE44 : 0x229933);
                g.setColor(tabCol);
                g.fillRoundRect(4, ty, 52, th, 6, 6);
                g.setColor(0xFFFFFF); g.drawString(tabs[i], 30, ty + 3, Graphics.HCENTER | Graphics.TOP);
            }

            int rightColX = w - 62;
            g.setColor(edSwipe ? 0x44EE44 : 0x229933);
            g.fillRoundRect(rightColX, botY + 3, 58, (botH - 8) / 2, 7, 7);
            g.setColor(0xFFFFFF); g.drawRoundRect(rightColX, botY + 3, 57, (botH - 8) / 2 - 1, 7, 7);
            g.drawString(edSwipe ? "SWP:ON" : "SWIPE", rightColX + 29, botY + 10, Graphics.HCENTER | Graphics.TOP);

            int layerBtnY = botY + 5 + (botH - 8) / 2;
            g.setColor(edLayer == 0 ? 0x22AA44 : 0x00AA88);
            g.fillRoundRect(rightColX, layerBtnY, 58, (botH - 8) / 2, 7, 7);
            g.setColor(0xFFFFFF); g.drawRoundRect(rightColX, layerBtnY, 57, (botH - 8) / 2 - 1, 7, 7);
            g.drawString("LAYER " + (edLayer + 1), rightColX + 29, layerBtnY + 10, Graphics.HCENTER | Graphics.TOP);

            int centerW = rightColX - 62;
            if (edTab == 0) {
                String[] cats = {"BLK", "SPK", "ORB", "PRT", "DEC", "TRG"};
                int catW = (centerW - 14) / 6;
                for (int c = 0; c < 6; c++) {
                    int cx = 60 + c * (catW + 2);
                    g.setColor(edCat == c ? 0xFF8800 : 0x333344);
                    g.fillRoundRect(cx, botY + 3, catW, 16, 4, 4);
                    g.setColor(0xFFFFFF); g.drawString(cats[c], cx + catW / 2, botY + 4, Graphics.HCENTER | Graphics.TOP);
                }
                char[] tools = getCatTools(edCat);
                int colsPerRow = 8;
                int cellW = (centerW - 18) / colsPerRow;
                for (int i = 0; i < tools.length; i++) {
                    int bx = 60 + (i % colsPerRow) * (cellW + 2), by = botY + 21 + (i / colsPerRow) * 26;
                    g.setColor(edTool == tools[i] ? 0x00AAFF : 0x2B2B36);
                    g.fillRoundRect(bx, by, cellW, 24, 5, 5);
                    int pCol = (tools[i] == 'B' || tools[i] == 'T' || tools[i] == 'K' || tools[i] == 'p') ? 0x00AAFF : 0x001133;
                    GfxHelper.drawTileObj(g, tools[i], bx + (cellW - TILE) / 2, by + 2, imgSpike, imgMiniSpike, pCol, 0);
                }
            } else if (edTab == 1) {
                String[] eBtns = {"<", ">", "^", "v", "RotL", "RotR", "FlipH", "FlipV"};
                int btnW = (centerW - 10) / 4;
                for (int i = 0; i < eBtns.length; i++) {
                    int bx = 60 + (i % 4) * (btnW + 2), by = botY + 6 + (i / 4) * 32;
                    g.setColor(0x334466); g.fillRoundRect(bx, by, btnW, 28, 6, 6);
                    g.setColor(0xFFFFFF); g.drawString(eBtns[i], bx + btnW / 2, by + 7, Graphics.HCENTER | Graphics.TOP);
                }
            } else {
                g.setColor(0xAA2222); g.fillRoundRect(75, botY + 18, centerW - 30, 34, 8, 8);
                g.setColor(0xFFFFFF); g.drawString("Delete Selected", 60 + centerW / 2, botY + 28, Graphics.HCENTER | Graphics.TOP);
            }

            if (state == 8) {
                g.setColor(0x000000); g.fillRoundRect(w / 2 - 95, h / 2 - 72, 190, 144, 12, 12);
                g.setColor(0xFFFFFF); g.drawRoundRect(w / 2 - 95, h / 2 - 72, 189, 143, 12, 12);
                g.drawString("EDITOR PAUSE", w / 2, h / 2 - 64, Graphics.HCENTER | Graphics.TOP);
                g.setColor(0x44FF44);
                g.drawString("Length: " + getEditorLengthText(), w / 2, h / 2 - 42, Graphics.HCENTER | Graphics.TOP);
                g.setColor(0xFFFFFF);
                g.drawString("[ Resume ]", w / 2, h / 2 - 16, Graphics.HCENTER | Graphics.TOP);
                g.drawString("[ Save and Play ]", w / 2, h / 2 + 12, Graphics.HCENTER | Graphics.TOP);
                g.drawString("[ Save and Back ]", w / 2, h / 2 + 40, Graphics.HCENTER | Graphics.TOP);
            } else if (state == 9) {
                String[] mNames = {"Cube", "Ship", "Ball", "UFO", "Wave", "Robot", "Spider", "Swing"};
                String[] sNames = {"0.5x", "1x", "2x", "3x"};
                g.setColor(0x001A33); g.fillRoundRect(w / 2 - 120, h / 2 - 85, 240, 170, 12, 12);
                g.setColor(0x00CCFF); g.drawRoundRect(w / 2 - 120, h / 2 - 85, 239, 169, 12, 12);
                g.setColor(0xFFFF00); g.drawString("LEVEL SETTINGS", w / 2, h / 2 - 78, Graphics.HCENTER | Graphics.TOP);
                g.setColor(0xFFFFFF);
                g.drawString("BG Color: " + BuiltInLevels.COLOR_NAMES[edBgIdx % 7], w / 2, h / 2 - 56, Graphics.HCENTER | Graphics.TOP);
                g.drawString("Ground: " + BuiltInLevels.COLOR_NAMES[edGndIdx % 7], w / 2, h / 2 - 34, Graphics.HCENTER | Graphics.TOP);
                g.drawString("Mode: " + mNames[edStartMode % 8], w / 2, h / 2 - 12, Graphics.HCENTER | Graphics.TOP);
                g.drawString("Speed: " + sNames[edSpeedIdx % 4], w / 2, h / 2 + 10, Graphics.HCENTER | Graphics.TOP);
                g.drawString("Music: " + BuiltInLevels.TRACKS[edTrackIdx], w / 2, h / 2 + 32, Graphics.HCENTER | Graphics.TOP);
                g.setColor(0x22AA33); g.drawString("[ Done ]", w / 2, h / 2 + 56, Graphics.HCENTER | Graphics.TOP);
            } else if (state == 10 && hasSelection()) {
                char selCh = edGrid[edLayer][selR1][selC1];
                int ci = edTrigCol[edLayer][selR1][selC1] % 9;
                int og = edObjGrp[edLayer][selR1][selC1] % 10;
                int tg = edTrigTarget[edLayer][selR1][selC1] % 10;
                int flg = edTrigFlags[edLayer][selR1][selC1];
                String[] actNames = {"Pass", "Touch", "Spawn"};
                String actStr = actNames[flg & 3] + ((flg & 4) != 0 ? " + Multi" : "");

                if (isTrigger(selCh)) {
g.setColor(0x001A33); g.fillRoundRect(w / 2 - 130, h / 2 - 96, 260, 194, 12, 12);
g.setColor(0x00CCFF); g.drawRoundRect(w / 2 - 130, h / 2 - 96, 259, 193, 12, 12);
g.setColor(0xFFFF00); g.drawString("TRIGGER 2.2 OPTIONS", w / 2, h / 2 - 90, Graphics.HCENTER | Graphics.TOP);
g.setColor(0x224477); g.fillRect(w / 2 - 115, h / 2 - 70, 112, 22);
g.setColor(0xFFFFFF); g.drawString("Own Grp: " + og, w / 2 - 59, h / 2 - 66, Graphics.HCENTER | Graphics.TOP);
g.setColor(0x224477); g.fillRect(w / 2 + 3, h / 2 - 70, 112, 22);
g.drawString("Target Grp: " + tg, w / 2 + 59, h / 2 - 66, Graphics.HCENTER | Graphics.TOP);
g.setColor(0x336644); g.fillRect(w / 2 - 115, h / 2 - 44, 145, 22);
g.drawString("Mode: " + actNames[flg & 3], w / 2 - 42, h / 2 - 40, Graphics.HCENTER | Graphics.TOP);
g.setColor((flg & 4) != 0 ? 0x22AA44 : 0x553344); g.fillRect(w / 2 + 34, h / 2 - 44, 81, 22);
g.drawString((flg & 4) != 0 ? "Multi:ON" : "Multi:OFF", w / 2 + 74, h / 2 - 40, Graphics.HCENTER | Graphics.TOP);
if (selCh == 'M') {
g.setColor(0x224477); g.fillRect(w / 2 - 115, h / 2 - 18, 112, 22);
g.drawString("Move X: " + edMoveX[edLayer][selR1][selC1], w / 2 - 59, h / 2 - 14, Graphics.HCENTER | Graphics.TOP);
g.setColor(0x224477); g.fillRect(w / 2 + 3, h / 2 - 18, 112, 22);
g.drawString("Move Y: " + edMoveY[edLayer][selR1][selC1], w / 2 + 59, h / 2 - 14, Graphics.HCENTER | Graphics.TOP);
g.setColor(0x224477); g.fillRect(w / 2 - 115, h / 2 + 8, 230, 22);
g.drawString("Move Time (ticks): " + edMoveT[edLayer][selR1][selC1], w / 2, h / 2 + 12, Graphics.HCENTER | Graphics.TOP);
} else if (selCh == 'B' || selCh == 'T' || selCh == 'K' || selCh == 'p') {
g.setColor(BuiltInLevels.PALETTE_9[ci]); g.fillRect(w / 2 - 115, h / 2 - 18, 230, 22);
g.setColor(ci == 8 ? 0x000000 : 0xFFFFFF); g.drawString("Color: " + BuiltInLevels.COLOR_NAMES[ci], w / 2, h / 2 - 14, Graphics.HCENTER | Graphics.TOP);
if (selCh == 'p') {
g.setColor(0x224477); g.fillRect(w / 2 - 115, h / 2 + 8, 230, 22);
g.setColor(0xFFFFFF); g.drawString("Pulse Time (ticks): " + edMoveT[edLayer][selR1][selC1], w / 2, h / 2 + 12, Graphics.HCENTER | Graphics.TOP);
}
} else if (selCh == 's') {
g.setColor(0x224477); g.fillRect(w / 2 - 115, h / 2 - 18, 230, 24);
g.setColor(0x44FF44); g.drawString("Spawn Delay (30=1s): " + edMoveT[edLayer][selR1][selC1], w / 2, h / 2 - 13, Graphics.HCENTER | Graphics.TOP);
g.setColor(0xCCCCCC); g.drawString("Tip: Spawn+Multi = Loop!", w / 2, h / 2 + 12, Graphics.HCENTER | Graphics.TOP);
}
g.setColor(0x22AA33); g.drawString("[ Done ]", w / 2, h / 2 + 68, Graphics.HCENTER | Graphics.TOP);
} else {
g.setColor(0x001A33); g.fillRoundRect(w / 2 - 115, h / 2 - 50, 230, 100, 12, 12);
g.setColor(0x00CCFF); g.drawRoundRect(w / 2 - 115, h / 2 - 50, 229, 99, 12, 12);
g.setColor(0xFFFF00); g.drawString("OBJECT GROUP", w / 2, h / 2 - 42, Graphics.HCENTER | Graphics.TOP);
g.setColor(0x224477); g.fillRect(w / 2 - 85, h / 2 - 16, 170, 26);
g.setColor(0xFFFFFF); g.drawString("Group ID: " + og, w / 2, h / 2 - 9, Graphics.HCENTER | Graphics.TOP);
g.setColor(0x22AA33); g.drawString("[ Done ]", w / 2, h / 2 + 22, Graphics.HCENTER | Graphics.TOP);
}
}
} else paintGameplay(g, w, h);
}
private void paintGameplay(Graphics g, int w, int h) {
if (currentBgColor != lastTintedBg) { lastTintedBg = currentBgColor; imgBgTinted = GfxHelper.tintImage(imgBgRaw, currentBgColor); }
if (currentGndColor != lastTintedGnd) { lastTintedGnd = currentGndColor; imgGroundTinted = GfxHelper.tintImage(imgGroundRaw, currentGndColor); }
int shX = (shakeTimer > 0) ? ((rng.nextInt() % 5)) : 0;
int shY = (shakeTimer > 0) ? ((rng.nextInt() % 5)) : 0;
g.setColor(currentBgColor); g.fillRect(0, 0, w, h);
if (imgBgTinted != null) {
int bw = imgBgTinted.getWidth(), bgOff = (camX / 3) % bw;
for (int bx = -bgOff; bx < w; bx += bw) g.drawImage(imgBgTinted, bx + shX, shY, Graphics.LEFT | Graphics.TOP);
}
int baseOffsetY = h - 7 * TILE - 34;
int worldOffsetY = baseOffsetY - camY + shY;
int startCol = Math.max(0, (camX / TILE) - 6), endCol = (camX + w) / TILE + 6;
for (int l = 0; l < 2; l++) {
if (playGrid[l] == null) continue;
for (int r = 0; r < 14; r++) {
if (playGrid[l][r] == null) continue;
for (int c = startCol; c <= endCol; c++) {
if (c < 0 || c >= playGrid[l][r].length()) continue;
char ch = playGrid[l][r].charAt(c);
if (ch == '.' || isTrigger(ch)) continue;
int gi = (playGrp[l] != null && r < playGrp[l].length && c < playGrp[l][r].length()) ? (playGrp[l][r].charAt(c) - '0') : 0;
if (gi > 0 && gi < 10 && groupHidden[gi]) continue;
int tCol = 0x001133;
if (playCol[l] != null && r < playCol[l].length && c < playCol[l][r].length()) {
int ci = playCol[l][r].charAt(c) - '0';
if (ci > 0 && ci < 9) tCol = BuiltInLevels.PALETTE_9[ci];
}
if (gi > 0 && gi < 10 && groupColors[gi] != -1) tCol = groupColors[gi];
if (gi > 0 && gi < 10 && grpPulseTimer[gi] > 0) tCol = grpPulseCol[gi];
if (gi > 0 && gi < 10 && groupAlpha[gi]) tCol = GfxHelper.blendColors(tCol, currentBgColor, 1, 2);
int rot = (playRot[l] != null && r < playRot[l].length && c < playRot[l][r].length()) ? (playRot[l][r].charAt(c) - '0') : 0;
int ox = (gi > 0 && gi < 10) ? grpOffX[gi] : 0;
int oy = (gi > 0 && gi < 10) ? grpOffY[gi] : 0;
GfxHelper.drawTileObj(g, ch, c * TILE - camX + ox + shX, worldOffsetY + r * TILE + oy, imgSpike, imgMiniSpike, tCol, rot);
}
}
}
int finishX = getFinishCol() * TILE;
int finishScreenX = finishX - camX + shX;
if (finishScreenX >= 0 && finishScreenX <= w) { g.setColor(0xFFFF00); g.fillRect(finishScreenX, 0, 8, worldOffsetY + 14 * TILE); }
int groundY = worldOffsetY + 14 * TILE, gScroll = camX % TILE;
if (groundY < h) {
for (int gx = -gScroll; gx < w; gx += TILE) {
for (int gy = groundY; gy < h; gy += TILE) {
if (imgGroundTinted != null) g.drawImage(imgGroundTinted, gx + shX, gy, Graphics.LEFT | Graphics.TOP);
else { g.setColor(currentGndColor); g.fillRect(gx + shX, gy, TILE, TILE); }
}
}
g.setColor(0xFFFFFF); g.drawLine(0, groundY, w, groundY);
}
int pSize = miniMode ? 10 : 16;
if (deathTimer == 0) drawPlayerModel(g, px + shX, worldOffsetY + (py / 10), pSize, mode, cubeSkin, shipSkin, ballSkin, ufoSkin, waveSkin, robotSkin, spiderSkin, swingSkin);
else { g.setColor(0xFFFF00); g.drawArc(px - (14 - deathTimer) * 2, worldOffsetY + (py / 10) - (14 - deathTimer) * 2, (14 - deathTimer) * 4, (14 - deathTimer) * 4, 0, 360); }
int pct = Math.max(0, Math.min(100, ((camX + px) * 100) / Math.max(1, finishX)));
int barW = 110, barX = w / 2 - barW / 2;
g.setColor(0x111122); g.fillRoundRect(barX, 8, barW, 8, 4, 4);
g.setColor(practiceMode ? 0x00FFFF : 0x44FF44); g.fillRoundRect(barX, 8, (barW * pct) / 100, 8, 4, 4);
g.setColor(0xFFFFFF); g.drawRoundRect(barX, 8, barW - 1, 7, 4, 4);
g.drawString(pct + "%", barX + barW + 6, 4, Graphics.LEFT | Graphics.TOP);
if (imgPause != null) g.drawImage(imgPause, w - 34, 6, Graphics.LEFT | Graphics.TOP);
else { g.setColor(0xFFFFFF); g.drawString("||", w - 24, 8, Graphics.LEFT | Graphics.TOP); }
g.setColor(0xFFFFFF);
g.drawString("Att " + attempts + (practiceMode ? " [PRAC]" : ""), 8, 6, Graphics.LEFT | Graphics.TOP);
if (state == 2) {
g.setColor(0x000000); g.fillRoundRect(w / 2 - 90, h / 2 - 58, 180, 116, 12, 12);
g.setColor(0xFFFFFF); g.drawRoundRect(w / 2 - 90, h / 2 - 58, 179, 115, 12, 12);
g.drawString("PAUSED", w / 2, h / 2 - 50, Graphics.HCENTER | Graphics.TOP);
g.drawString("[ Resume ]", w / 2, h / 2 - 28, Graphics.HCENTER | Graphics.TOP);
g.setColor(0x00FFFF);
g.drawString(practiceMode ? "[ Set Checkpoint ]" : "[ Practice Mode ]", w / 2, h / 2 - 4, Graphics.HCENTER | Graphics.TOP);
g.setColor(0xFFFFFF);
g.drawString(testFromEditor ? "[ Back to Editor ]" : "[ Main Menu ]", w / 2, h / 2 + 22, Graphics.HCENTER | Graphics.TOP);
} else if (state == 3) {
g.setColor(0x005500); g.fillRoundRect(w / 2 - 85, h / 2 - 32, 170, 64, 12, 12);
g.setColor(0xFFFF00); g.drawString("LEVEL COMPLETE!", w / 2, h / 2 - 18, Graphics.HCENTER | Graphics.TOP);
g.drawString("Tap to continue", w / 2, h / 2 + 6, Graphics.HCENTER | Graphics.TOP);
}
}
    private void applyEditTransform(int act) {
        if (!hasSelection()) return;
        int rMin = Math.min(selR1, selR2), rMax = Math.max(selR1, selR2);
        int cMin = Math.min(selC1, selC2), cMax = Math.max(selC1, selC2);
        int h = rMax - rMin + 1, w = cMax - cMin + 1;
        char[][] tmpG = new char[h][w]; int[][] tmpC = new int[h][w];
        int[][] tmpR = new int[h][w]; int[][] tmpGr = new int[h][w];
        int[][] tmpTr = new int[h][w]; int[][] tmpFl = new int[h][w];
        int[][] tmpMx = new int[h][w]; int[][] tmpMy = new int[h][w]; int[][] tmpMt = new int[h][w];
        for (int r = 0; r < h; r++) {
            for (int c = 0; c < w; c++) {
                tmpG[r][c] = edGrid[edLayer][rMin + r][cMin + c];
                tmpC[r][c] = edTrigCol[edLayer][rMin + r][cMin + c];
                tmpR[r][c] = edObjRot[edLayer][rMin + r][cMin + c];
                tmpGr[r][c] = edObjGrp[edLayer][rMin + r][cMin + c];
                tmpTr[r][c] = edTrigTarget[edLayer][rMin + r][cMin + c];
                tmpFl[r][c] = edTrigFlags[edLayer][rMin + r][cMin + c];
                tmpMx[r][c] = edMoveX[edLayer][rMin + r][cMin + c];
                tmpMy[r][c] = edMoveY[edLayer][rMin + r][cMin + c];
                tmpMt[r][c] = edMoveT[edLayer][rMin + r][cMin + c];
                edGrid[edLayer][rMin + r][cMin + c] = '.';
                edTrigCol[edLayer][rMin + r][cMin + c] = 0;
                edObjRot[edLayer][rMin + r][cMin + c] = 0;
                edObjGrp[edLayer][rMin + r][cMin + c] = 0;
                edTrigTarget[edLayer][rMin + r][cMin + c] = 1;
                edTrigFlags[edLayer][rMin + r][cMin + c] = 0;
                edMoveX[edLayer][rMin + r][cMin + c] = 0;
                edMoveY[edLayer][rMin + r][cMin + c] = 0;
                edMoveT[edLayer][rMin + r][cMin + c] = 10;
            }
        }
        int dr = (act == 2) ? -1 : (act == 3 ? 1 : 0);
        int dc = (act == 0) ? -1 : (act == 1 ? 1 : 0);
        for (int r = 0; r < h; r++) {
            for (int c = 0; c < w; c++) {
                int nr = (act == 7) ? (h - 1 - r) : r;
                int nc = (act == 6) ? (w - 1 - c) : c;
                int rot = tmpR[r][c]; char gch = tmpG[r][c];
                if (act == 4) rot = (rot + 3) % 4;
                else if (act == 5) rot = (rot + 1) % 4;
                else if (act == 6 && (gch == '^' || gch == 'v')) { if (rot == 1) rot = 3; else if (rot == 3) rot = 1; }
                else if (act == 7 && (gch == '^' || gch == 'v' || gch == 'J' || gch == 'j' || gch == 'u' || gch == 'r')) { if (rot == 0) rot = 2; else if (rot == 2) rot = 0; }
                int tr = rMin + nr + dr, tc = cMin + nc + dc;
                if (tr >= 0 && tr < 14 && tc >= 0 && tc < 140) {
                    edGrid[edLayer][tr][tc] = gch; edTrigCol[edLayer][tr][tc] = tmpC[r][c];
                    edObjRot[edLayer][tr][tc] = rot; edObjGrp[edLayer][tr][tc] = tmpGr[r][c];
                    edTrigTarget[edLayer][tr][tc] = tmpTr[r][c]; edTrigFlags[edLayer][tr][tc] = tmpFl[r][c];
                    edMoveX[edLayer][tr][tc] = tmpMx[r][c]; edMoveY[edLayer][tr][tc] = tmpMy[r][c]; edMoveT[edLayer][tr][tc] = tmpMt[r][c];
                }
            }
        }
        selR1 = Math.max(0, Math.min(13, rMin + dr)); selR2 = Math.max(0, Math.min(13, rMax + dr));
        selC1 = Math.max(0, Math.min(139, cMin + dc)); selC2 = Math.max(0, Math.min(139, cMax + dc));
    }

    private void deleteSelected() {
        if (!hasSelection()) return;
        int rMin = Math.min(selR1, selR2), rMax = Math.max(selR1, selR2);
        int cMin = Math.min(selC1, selC2), cMax = Math.max(selC1, selC2);
        for (int r = rMin; r <= rMax; r++) {
            for (int c = cMin; c <= cMax; c++) {
                edGrid[edLayer][r][c] = '.'; edTrigCol[edLayer][r][c] = 0;
                edObjRot[edLayer][r][c] = 0; edObjGrp[edLayer][r][c] = 0;
                edTrigTarget[edLayer][r][c] = 1; edTrigFlags[edLayer][r][c] = 0;
                edMoveX[edLayer][r][c] = 0; edMoveY[edLayer][r][c] = 0; edMoveT[edLayer][r][c] = 10;
            }
        }
        clearSelection();
    }

    private void setSelectionProp(int propType, int val) {
        int rMin = Math.min(selR1, selR2), rMax = Math.max(selR1, selR2);
        int cMin = Math.min(selC1, selC2), cMax = Math.max(selC1, selC2);
        for (int r = rMin; r <= rMax; r++) {
            for (int c = cMin; c <= cMax; c++) {
                if (edGrid[edLayer][r][c] == '.') continue;
                if (propType == 0) edObjGrp[edLayer][r][c] = val;
                else if (propType == 1) edTrigTarget[edLayer][r][c] = val;
                else if (propType == 2) edTrigFlags[edLayer][r][c] = val;
                else if (propType == 3) edTrigCol[edLayer][r][c] = val;
            }
        }
    }

    private void placeEditorTile(int r, int c, char toolChar) {
        if (edGrid[edLayer][r][c] != toolChar) {
            undoL = edLayer; undoR = r; undoC = c;
            undoCh = edGrid[edLayer][r][c];
            undoCol = edTrigCol[edLayer][r][c];
            undoRot = edObjRot[edLayer][r][c];
            undoGrp = edObjGrp[edLayer][r][c];
        }
        edGrid[edLayer][r][c] = toolChar;
        edTrigCol[edLayer][r][c] = (toolChar == 'B' || toolChar == 'T' || toolChar == 'K' || toolChar == 'p') ? 1 : 0;
        edObjRot[edLayer][r][c] = 0; edObjGrp[edLayer][r][c] = 0;
        edTrigTarget[edLayer][r][c] = 1; edTrigFlags[edLayer][r][c] = 0;
        edMoveX[edLayer][r][c] = 0; edMoveY[edLayer][r][c] = 0; edMoveT[edLayer][r][c] = 10;
    }

    private void performUndo() {
        if (undoL != -1 && undoR >= 0 && undoR < 14 && undoC >= 0 && undoC < 140) {
            edGrid[undoL][undoR][undoC] = undoCh;
            edTrigCol[undoL][undoR][undoC] = undoCol;
            edObjRot[undoL][undoR][undoC] = undoRot;
            edObjGrp[undoL][undoR][undoC] = undoGrp;
            undoL = -1;
        }
    }

    protected void pointerPressed(int x, int y) {
        int w = getWidth(), h = getHeight();
        touchStartX = x;
        if (state == 0) {
            if (y >= 70 && y <= 155) {
                if (x < w / 2 - 50) state = 11;
                else if (x > w / 2 + 50) { LevelStorage.loadAllFromRMS(customLevels); state = 5; }
                else state = 4;
            } else if (x >= w - 52 && y >= h - 46) state = 12;
        } else if (state == 11) {
            if (x <= 70 && y <= 40) { saveUserPrefs(); state = 0; }
            else if (y >= 42 && y <= 70) {
                for (int t = 0; t < 8; t++) { int tx = w / 2 - 166 + t * 42; if (x >= tx && x <= tx + 40) garageTab = t; }
            } else if (y >= 72 && y <= 120) {
                for (int i = 0; i < 5; i++) {
                    int bx = w / 2 - 140 + i * 58;
                    if (x >= bx && x <= bx + 44) {
                        if (garageTab == 0) cubeSkin = i; else if (garageTab == 1) shipSkin = i;
                        else if (garageTab == 2) ballSkin = i; else if (garageTab == 3) ufoSkin = i;
                        else if (garageTab == 4) waveSkin = i; else if (garageTab == 5) robotSkin = i;
                        else if (garageTab == 6) spiderSkin = i; else swingSkin = i;
                    }
                }
            } else if (y >= 124 && y <= 152) {
                for (int c = 0; c < 9; c++) { int cx = w / 2 - 125 + c * 31; if (x >= cx && x <= cx + 26) primColIdx = c; }
            } else if (y >= 156 && y <= 186) {
                for (int c = 0; c < 9; c++) { int cx = w / 2 - 125 + c * 31; if (x >= cx && x <= cx + 26) secColIdx = c; }
            }
        } else if (state == 12) {
            if (x <= 70 && y <= 40) { saveUserPrefs(); state = 0; }
            else if (y >= 90 && y <= 124) { musicOn = !musicOn; if (musicOn) playMusic("menu.mid", false); else stopMusic(); }
            else if (y >= 130 && y <= 164) sfxOn = !sfxOn;
        } else if (state == 4) {
            if (x <= 70 && y <= 40) state = 0;
            else if (x < 55) selectedLevel = (selectedLevel == 1) ? 7 : selectedLevel - 1;
            else if (x > w - 55) selectedLevel = (selectedLevel == 7) ? 1 : selectedLevel + 1;
            else if (y >= 44 && y <= 170) {
                playingCustom = false; testFromEditor = false; practiceMode = false; hasCheckpoint = false;
                playGrid[0] = padRows14(BuiltInLevels.MAPS[selectedLevel - 1], '.'); playGrid[1] = null;
                playCol[1] = null; playRot[0] = null; playRot[1] = null; playGrp[1] = null;
                loadBuiltInMeta(selectedLevel - 1);
                attempts = 1; resetLevel(); state = 1; playMusic("game.mid", true);
            }
        } else if (state == 5) {
            if (x <= 70 && y <= 40) state = 0;
            else if (x >= w - 105 && y <= 40) midlet.askLevelName("Level " + (customLevels.size() + 1), false);
            else {
                int maxShow = Math.min(4, customLevels.size());
                for (int i = 0; i < maxShow; i++) { int by = 44 + i * 46; if (y >= by && y <= by + 38) { selCustomIdx = i; state = 6; return; } }
            }
        } else if (state == 6) {
            if (x <= 70 && y <= 40) state = 5;
            else if (y >= 82 && y <= 145) {
                if (x < w / 2) startCustomPlay(selCustomIdx, false);
                else openCustomInEditor(selCustomIdx);
            } else if (y >= 158 && y <= 202) {
                if (x < w / 2 - 45) {
                    String raw = (String) customLevels.elementAt(selCustomIdx);
                    String rest = raw.substring(raw.indexOf('|') + 1);
                    midlet.askLevelName(rest.substring(0, rest.indexOf('|')), true);
                } else if (x <= w / 2 + 45) copySelectedCustomLevel();
                else deleteSelectedCustomLevel();
            }
        } else if (state == 7) handleEditorPress(x, y, w, h);
        else if (state == 8) {
            if (y < h / 2 + 6) state = 7;
            else if (y < h / 2 + 34) {
edRecordId = LevelStorage.saveToRMS(edRecordId, edName, edBgIdx, edGndIdx, edStartMode, edSpeedIdx, edTrackIdx, edGrid, edTrigCol, edObjRot, edObjGrp, edTrigTarget, edTrigFlags, edMoveX, edMoveY, edMoveT);
LevelStorage.loadAllFromRMS(customLevels);
for (int i = 0; i < customLevels.size(); i++) { if (((String) customLevels.elementAt(i)).startsWith(edRecordId + "|")) { selCustomIdx = i; break; } }
startCustomPlay(selCustomIdx, true);
} else {
edRecordId = LevelStorage.saveToRMS(edRecordId, edName, edBgIdx, edGndIdx, edStartMode, edSpeedIdx, edTrackIdx, edGrid, edTrigCol, edObjRot, edObjGrp, edTrigTarget, edTrigFlags, edMoveX, edMoveY, edMoveT);
LevelStorage.loadAllFromRMS(customLevels); state = 5; playMusic("menu.mid", false);
}
} else if (state == 9) {
if (y < h / 2 - 42) edBgIdx = (edBgIdx + 1) % 7;
else if (y < h / 2 - 20) edGndIdx = (edGndIdx + 1) % 7;
else if (y < h / 2 + 2) edStartMode = (edStartMode + 1) % 8;
else if (y < h / 2 + 24) edSpeedIdx = (edSpeedIdx + 1) % 4;
else if (y < h / 2 + 48) edTrackIdx = (edTrackIdx + 1) % BuiltInLevels.TRACKS.length;
else state = 7;
} else if (state == 10 && hasSelection()) {
char selCh = edGrid[edLayer][selR1][selC1];
int nextOg = (edObjGrp[edLayer][selR1][selC1] + 1) % 10;
int nextTg = (edTrigTarget[edLayer][selR1][selC1] + 1) % 10;
int flg = edTrigFlags[edLayer][selR1][selC1];
if (isTrigger(selCh)) {
if (y >= h / 2 - 72 && y <= h / 2 - 46) {
if (x < w / 2) setSelectionProp(0, nextOg);
else setSelectionProp(1, nextTg);
} else if (y >= h / 2 - 45 && y <= h / 2 - 20) {
if (x < w / 2 + 30) {
int m = ((flg & 3) + 1) % 3;
setSelectionProp(2, (flg & 4) | m);
} else {
setSelectionProp(2, flg ^ 4);
}
} else if (y >= h / 2 - 19 && y <= h / 2 + 5) {
if (selCh == 'M') {
if (x < w / 2) midlet.askTriggerNumber("Move X (-left / +right)", String.valueOf(edMoveX[edLayer][selR1][selC1]), 2);
else midlet.askTriggerNumber("Move Y (-down / +up)", String.valueOf(edMoveY[edLayer][selR1][selC1]), 3);
} else if (selCh == 'B' || selCh == 'T' || selCh == 'K' || selCh == 'p') {
setSelectionProp(3, (edTrigCol[edLayer][selR1][selC1] + 1) % 9);
} else if (selCh == 's') {
midlet.askTriggerNumber("Spawn Delay (ticks, 30=1s)", String.valueOf(edMoveT[edLayer][selR1][selC1]), 4);
}
} else if (y >= h / 2 + 6 && y <= h / 2 + 32) {
if (selCh == 'M' || selCh == 'p') {
midlet.askTriggerNumber("Duration (ticks, 30=1s)", String.valueOf(edMoveT[edLayer][selR1][selC1]), 4);
}
} else if (y >= h / 2 + 56) {
state = 7;
}
} else {
if (y < h / 2 + 14) setSelectionProp(0, nextOg);
else state = 7;
}
} else if (state == 1) {
if (x >= w - 45 && y <= 45) { state = 2; holding = false; }
else { holding = true; justPressed = true; }
} else if (state == 2) {
if (y < h / 2 - 8) state = 1;
else if (y < h / 2 + 18) {
if (!practiceMode) { practiceMode = true; saveCheckpoint(); }
else saveCheckpoint();
state = 1;
} else {
practiceMode = false; hasCheckpoint = false;
state = testFromEditor ? 7 : 0;
if (testFromEditor) stopMusic(); else playMusic("menu.mid", false);
}
} else if (state == 3) state = playingCustom ? 5 : 4;
}
private void handleEditorPress(int x, int y, int w, int h) {
int topH = 26, botY = topH + 7 * TILE;
int panelX = w - 98;
int rightColX = w - 62;
if (y <= topH) {
if (x <= 30) performUndo();
else if (x <= 60) deleteSelected();
else if (x >= 64 && x <= 284) edCamCol = Math.max(0, Math.min(120, ((x - 68) * 120) / 192));
else if (x >= w - 62 && x < w - 32) state = 9;
else if (x >= w - 32) state = 8;
} else if (y > topH && y < topH + 84 && x >= panelX) {
int colIdx = (x - panelX) / 48;
int rowIdx = (y - (topH + 4)) / 26;
int btnIdx = rowIdx * 2 + colIdx;
if (btnIdx == 0 && hasSelection()) {
clipChar = edGrid[edLayer][selR1][selC1]; clipCol = edTrigCol[edLayer][selR1][selC1];
clipRot = edObjRot[edLayer][selR1][selC1]; clipGrp = edObjGrp[edLayer][selR1][selC1];
clipTrg = edTrigTarget[edLayer][selR1][selC1]; clipFlg = edTrigFlags[edLayer][selR1][selC1];
clipMx = edMoveX[edLayer][selR1][selC1]; clipMy = edMoveY[edLayer][selR1][selC1]; clipMt = edMoveT[edLayer][selR1][selC1];
} else if (btnIdx == 1 && hasSelection()) {
edGrid[edLayer][selR1][selC1] = clipChar; edTrigCol[edLayer][selR1][selC1] = clipCol;
edObjRot[edLayer][selR1][selC1] = clipRot; edObjGrp[edLayer][selR1][selC1] = clipGrp;
edTrigTarget[edLayer][selR1][selC1] = clipTrg; edTrigFlags[edLayer][selR1][selC1] = clipFlg;
edMoveX[edLayer][selR1][selC1] = clipMx; edMoveY[edLayer][selR1][selC1] = clipMy; edMoveT[edLayer][selR1][selC1] = clipMt;
} else if ((btnIdx == 2 || btnIdx == 3) && hasSelection() && edGrid[edLayer][selR1][selC1] != '.') {
state = 10;
} else if (btnIdx == 4) {
clearSelection();
} else if (btnIdx == 5) {
deleteSelected();
}
} else if (y >= botY) {
int botH = h - botY, th = (botH - 6) / 3;
int centerW = rightColX - 62;
if (x <= 58) {
edTab = Math.min(2, (y - botY - 2) / (th + 1));
} else if (x >= rightColX) {
if (y < botY + botH / 2) edSwipe = !edSwipe;
else edLayer = (edLayer + 1) % 2;
} else {
if (edTab == 0) {
if (y <= botY + 20) {
int catW = (centerW - 14) / 6;
int c = (x - 60) / (catW + 2);
if (c >= 0 && c < 6) edCat = c;
} else {
int colsPerRow = 8;
int cellW = (centerW - 18) / colsPerRow;
int idx = ((y - botY - 21) / 26) * colsPerRow + ((x - 60) / (cellW + 2));
char[] tools = getCatTools(edCat);
if (idx >= 0 && idx < tools.length) edTool = tools[idx];
}
} else if (edTab == 1) {
int btnW = (centerW - 10) / 4;
int idx = ((y - botY - 6) / 32) * 4 + ((x - 60) / (btnW + 2));
if (idx >= 0 && idx < 8) applyEditTransform(idx);
} else {
deleteSelected();
}
}
} else {
int r = edCamRow + (y - topH) / TILE, c = edCamCol + (x / TILE);
edDragLastX = x; edDragLastY = y; dragStartR = r; dragStartC = c;
if (r >= 0 && r < 14 && c >= 0 && c < 140) {
if (edTab == 0) placeEditorTile(r, c, edTool);
else if (edTab == 1) { selR1 = r; selC1 = c; selR2 = r; selC2 = c; }
else placeEditorTile(r, c, '.');
}
}
}
protected void pointerDragged(int x, int y) {
if (state == 7) {
int topH = 26, botY = topH + 7 * TILE;
if (y <= topH && x >= 64 && x <= 284) edCamCol = Math.max(0, Math.min(120, ((x - 68) * 120) / 192));
else if (y > topH && y < botY) {
int r = edCamRow + (y - topH) / TILE, c = edCamCol + (x / TILE);
if (!edSwipe) {
int dx = x - edDragLastX;
int dy = y - edDragLastY;
if (Math.abs(dx) >= TILE) {
edCamCol = Math.max(0, Math.min(120, edCamCol - (dx / TILE)));
edDragLastX = x;
}
if (Math.abs(dy) >= TILE) {
edCamRow = Math.max(0, Math.min(7, edCamRow - (dy / TILE)));
edDragLastY = y;
}
} else if (r >= 0 && r < 14 && c >= 0 && c < 140) {
if (edTab == 0) placeEditorTile(r, c, edTool);
else if (edTab == 1 && dragStartR != -1) { selR1 = dragStartR; selC1 = dragStartC; selR2 = r; selC2 = c; }
else if (edTab == 2) placeEditorTile(r, c, '.');
}
}
}
}
protected void pointerReleased(int x, int y) {
holding = false;
if (state == 4) {
int dx = x - touchStartX;
if (dx > 35) selectedLevel = (selectedLevel == 1) ? 7 : selectedLevel - 1;
else if (dx < -35) selectedLevel = (selectedLevel == 7) ? 1 : selectedLevel + 1;
}
}
protected void keyPressed(int k) {
int act = getGameAction(k);
if (state == 4) {
if (act == LEFT) selectedLevel = (selectedLevel == 1) ? 7 : selectedLevel - 1;
else if (act == RIGHT) selectedLevel = (selectedLevel == 7) ? 1 : selectedLevel + 1;
else if (act == FIRE) {
playingCustom = false; testFromEditor = false; practiceMode = false; hasCheckpoint = false;
playGrid[0] = padRows14(BuiltInLevels.MAPS[selectedLevel - 1], '.'); playGrid[1] = null;
playCol[1] = null; playRot[0] = null; playRot[1] = null; playGrp[1] = null;
loadBuiltInMeta(selectedLevel - 1);
attempts = 1; resetLevel(); state = 1; playMusic("game.mid", true);
}
} else if (state == 7) {
if (act == LEFT) edCamCol = Math.max(0, edCamCol - 3);
else if (act == RIGHT) edCamCol = Math.min(120, edCamCol + 3);
else if (act == UP) edCamRow = Math.max(0, edCamRow - 1);
else if (act == DOWN) edCamRow = Math.min(7, edCamRow + 1);
} else if (state == 1) { holding = true; justPressed = true; }
}
protected void keyReleased(int k) { holding = false; }
}