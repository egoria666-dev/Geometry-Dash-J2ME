import javax.microedition.rms.*;
import java.util.Vector;

public class LevelStorage {
    private static final String STORE = "GD_CustomLvls20";
    private static final String SET_STORE = "GD_Settings20";

    public static String[] splitStr(String s, char sep) {
        Vector v = new Vector();
        int start = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == sep) {
                v.addElement(s.substring(start, i));
                start = i + 1;
            }
        }
        v.addElement(s.substring(start));
        String[] res = new String[v.size()];
        for (int i = 0; i < v.size(); i++) res[i] = (String) v.elementAt(i);
        return res;
    }

    public static void saveSettings(int[] cfg) {
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < cfg.length; i++) {
            sb.append(cfg[i]);
            if (i < cfg.length - 1) sb.append('|');
        }
        try {
            RecordStore rs = RecordStore.openRecordStore(SET_STORE, true);
            byte[] b = sb.toString().getBytes("UTF-8");
            if (rs.getNumRecords() > 0) rs.setRecord(1, b, 0, b.length);
            else rs.addRecord(b, 0, b.length);
            rs.closeRecordStore();
        } catch (Exception e) {}
    }

    public static void loadSettings(int[] cfg) {
        try {
            RecordStore rs = RecordStore.openRecordStore(SET_STORE, true);
            if (rs.getNumRecords() > 0) {
                String[] p = splitStr(new String(rs.getRecord(1), "UTF-8"), '|');
                for (int i = 0; i < cfg.length && i < p.length; i++) cfg[i] = Integer.parseInt(p[i]);
            }
            rs.closeRecordStore();
        } catch (Exception e) {}
    }

    public static void loadAllFromRMS(Vector outList) {
        outList.removeAllElements();
        try {
            RecordStore rs = RecordStore.openRecordStore(STORE, true);
            RecordEnumeration re = rs.enumerateRecords(null, null, false);
            while (re.hasNextElement()) {
                int id = re.nextRecordId();
                byte[] data = rs.getRecord(id);
                outList.addElement(id + "|" + new String(data, "UTF-8"));
            }
            rs.closeRecordStore();
        } catch (Exception e) {}
    }

    private static boolean isSaveableTrigger(char ch) {
        return ch == 'B' || ch == 'T' || ch == 'K' || ch == 'M' || ch == 'H' || ch == 'X' ||
               ch == 'E' || ch == 'Q' || ch == 'p' || ch == 's' || ch == 't' ||
               (ch >= '1' && ch <= '4');
    }

    private static String encodeLayer(char[][] grid, int[][] col, int[][] rot, int[][] grp,
                                      int[][] trg, int[][] flg, int[][] mx, int[][] my, int[][] mt) {
        StringBuffer mb = new StringBuffer();
        StringBuffer cb = new StringBuffer();
        StringBuffer rb = new StringBuffer();
        StringBuffer gb = new StringBuffer();
        StringBuffer tb = new StringBuffer();
        for (int r = 0; r < 14; r++) {
            for (int c = 0; c < 140; c++) {
                mb.append(grid[r][c]);
                cb.append((char) ('0' + (col[r][c] % 10)));
                rb.append((char) ('0' + (rot[r][c] % 4)));
                gb.append((char) ('0' + (grp[r][c] % 10)));
                if (isSaveableTrigger(grid[r][c])) {
                    tb.append(r + "," + c + "," + mx[r][c] + "," + my[r][c] + "," + mt[r][c] + "," + trg[r][c] + "," + flg[r][c] + "~");
                }
            }
            if (r < 13) { mb.append(';'); cb.append(';'); rb.append(';'); gb.append(';'); }
        }
        return mb.toString() + "|" + cb.toString() + "|" + rb.toString() + "|" + gb.toString() + "|" + tb.toString();
    }

    public static int saveToRMS(int recId, String name, int bgIdx, int gndIdx, int mode, int spdIdx, int trkIdx,
                                char[][][] grid, int[][][] col, int[][][] rot, int[][][] grp,
                                int[][][] trg, int[][][] flg, int[][][] mx, int[][][] my, int[][][] mt) {
        String l0 = encodeLayer(grid[0], col[0], rot[0], grp[0], trg[0], flg[0], mx[0], my[0], mt[0]);
        String l1 = encodeLayer(grid[1], col[1], rot[1], grp[1], trg[1], flg[1], mx[1], my[1], mt[1]);
        String payload = name + "|" + bgIdx + "|" + gndIdx + "|" + mode + "|" + spdIdx + "|" + trkIdx + "|" + l0 + "|" + l1;
        return writeRawPayload(recId, payload);
    }

    public static int writeRawPayload(int recId, String payload) {
        try {
            RecordStore rs = RecordStore.openRecordStore(STORE, true);
            byte[] bytes = payload.getBytes("UTF-8");
            if (recId != -1) rs.setRecord(recId, bytes, 0, bytes.length);
            else recId = rs.addRecord(bytes, 0, bytes.length);
            rs.closeRecordStore();
        } catch (Exception e) {}
        return recId;
    }

    public static void deleteFromRMS(int recId) {
        try {
            RecordStore rs = RecordStore.openRecordStore(STORE, true);
            rs.deleteRecord(recId);
            rs.closeRecordStore();
        } catch (Exception e) {}
    }
}
