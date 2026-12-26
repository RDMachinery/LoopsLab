import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicSliderUI;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;
import java.util.function.*;
import java.util.stream.*;

/**
 * Loops Lab: machines that copy themselves, and what happens when the copies go wrong.
 *
 * Langton's loop (1984) and Sayama's Evoloop (1999), run from the published rule tables as collected for the
 * Golly program: C. G. Langton, "Self-reproduction in cellular automata", Physica D 10, 1984; H. Sayama, "Toward
 * the Realization of an Evolving Ecosystem on Cellular Automata", Proc. AROB 4th, 1999. Tables credited there to
 * "Self-Replicating Loops & Ant", programmed by Eli Bachmutsky, 1999.
 *
 * Run:   java LoopsLab.java          (Java 17 or later, no dependencies)
 * Check: java LoopsLab.java --test   (checks the rules against published results, no window)
 */
public class LoopsLab {

    // =====================================================================  THE RULES

    /** Each rule is six digits: a cell, its neighbours to the north, east, south and west, and what the cell becomes. */
    static final String LANGTON_RULES = """
        000000 000012 000020 000030 000050 000063 000071 000112 000122 000132 000212 000220 000230 000262 000272 000320 000525 000622 000722 001022 001120
        002020 002030 002050 002125 002220 002322 005222 012321 012421 012525 012621 012721 012751 014221 014321 014421 014721 016251 017221 017255 017521
        017621 017721 025271 100011 100061 100077 100111 100121 100211 100244 100277 100511 101011 101111 101244 101277 102026 102121 102211 102244 102263
        102277 102327 102424 102626 102644 102677 102710 102727 105427 111121 111221 111244 111251 111261 111277 111522 112121 112221 112244 112251 112277
        112321 112424 112621 112727 113221 122244 122277 122434 122547 123244 123277 124255 124267 125275 200012 200022 200042 200071 200122 200152 200212
        200222 200232 200242 200250 200262 200272 200326 200423 200517 200522 200575 200722 201022 201122 201222 201422 201722 202022 202032 202052 202073
        202122 202152 202212 202222 202272 202321 202422 202452 202520 202552 202622 202722 203122 203216 203226 203422 204222 205122 205212 205222 205521
        205725 206222 206722 207122 207222 207422 207722 211222 211261 212222 212242 212262 212272 214222 215222 216222 217222 222272 222442 222462 222762
        222772 300013 300022 300041 300076 300123 300421 300622 301021 301220 302511 401120 401220 401250 402120 402221 402326 402520 403221 500022 500215
        500225 500232 500272 500520 502022 502122 502152 502220 502244 502722 512122 512220 512422 512722 600011 600021 602120 612125 612131 612225 700077
        701120 701220 701250 702120 702221 702251 702321 702525 702720""";

    /** The same, with letters standing for sets of states. The first rule that fits is the one that counts. */
    static final String EVOLOOP_RULES = """
        a=025 b=01234567 c=01234567 d=1467 e=14 f=01 g=012345678 h=012345678 i=234567 j=0235 k=0234567 l=467 m=25 n=018 o=035 p=235 q=35 r=2467 s=01 t=01
        u=012347 v=56 w=167 x=035 y=035 z=135 A=0135 B=0135 C=135 D=135 E=012345 F=01245 G=124 H=013456 I=0123456 J=1246 K=0124567 L=0123457 M=12467 N=03
        O=01235 P=01234 Q=02356 R=0134567 S=13 T=1235 U=01345 V=01456 W=146 X=235 Y=05 Z=12 aa=015 ab=02 ac=2345 ad=23456 ae=03 af=03 ag=37 ah=28 ai=028 aj=08
        ak=028 al=68 am=014567 an=014567 ao=1467 ap=134567 aq=2358 ar=012345678 as=01467 at=156 au=47 av=13457 aw=0457 ax=14567 ay=0457 az=14567 aA=013567
        aB=123457 aC=0147 aD=24678 aE=356 aF=2356 aG=2356 aH=23 aI=01347 aJ=2567 aK=123467 aL=1347 aM=023 aN=1247 aO=36 aP=12347 aQ=347 aR=1234567 aS=34678
        aT=036 aU=3457 aV=236 aW=1234567 aX=08 aY=08 aZ=4567 ba=4678 bb=12467 bc=45 bd=478 be=01457 bf=457 bg=12457 bh=12457 bi=0123467 bj=256 bk=13467
        bl=0467 bm=678 bn=134567 bo=147 bp=2356 bq=2356 br=01234567 bs=01234567 0,a,0,0,1,2 0,0,0,0,4,3 0,b,c,1,d,1 0,0,0,2,e,2 f,g,h,i,8,8 0,j,k,l,1,1
        0,0,0,4,m,2 0,0,0,7,5,2 f,b,n,8,i,8 0,o,1,j,d,1 0,0,1,0,2,2 0,o,1,2,p,1 0,j,1,q,r,1 f,s,i,t,8,8 0,u,2,1,p,1 0,0,r,p,1,1 0,0,2,3,2,2 0,0,q,1,2,1
        0,o,q,2,1,1 0,1,2,v,2,6 w,o,x,y,k,8 z,A,B,C,D,8 1,E,F,G,4,4 1,H,I,J,6,6 1,K,L,M,7,7 1,N,A,j,p,8 1,O,P,4,G,4 1,Q,I,6,J,6 1,b,R,7,M,7 1,N,S,f,T,8
        1,O,e,o,4,4 1,U,J,o,6,6 1,V,M,I,7,7 1,I,W,7,3,7 1,o,2,N,4,4 S,j,p,O,5,8 C,j,p,2,X,8 1,0,2,3,2,4 1,f,2,5,2,7 1,f,2,5,4,3 1,f,2,7,3,5 1,Y,3,Z,4,4
        C,aa,q,ab,D,8 1,o,5,4,Z,4 1,f,6,2,4,4 1,o,7,3,M,7 C,f,2,X,q,8 1,e,ac,6,2,6 C,f,A,5,ab,8 1,1,4,3,3,4 1,X,2,5,4,4 1,ad,2,7,3,7 1,2,4,3,3,3 1,2,6,2,7,6
        X,0,0,0,0,8 2,N,ae,af,ag,1 ah,ai,aj,ak,al,0 X,am,an,d,ao,8 2,b,R,ap,3,1 aq,g,h,ar,8,0 2,as,ab,3,ap,1 2,0,0,3,2,4 2,0,0,4,2,3 X,am,an,v,at,8
        2,ab,0,5,au,5 2,0,0,8,av,0 X,aw,ax,ay,az,8 2,aA,ap,ab,3,1 2,0,aB,0,8,0 2,aC,2,0,6,5 2,0,2,0,7,3 2,am,2,ax,3,1 2,aC,2,3,2,3 2,0,2,5,2,5 aD,0,2,6,Y,0
        2,0,3,2,ax,1 2,ab,3,aE,2,1 2,2,aF,aG,3,1 2,2,3,4,5,1 3,0,0,0,aH,2 3,R,k,b,v,8 3,0,0,0,7,4 3,aI,R,aJ,aK,8 3,0,0,3,2,2 3,u,U,aL,ao,8 3,0,0,4,2,1
        3,aM,b,aN,aO,8 3,0,1,0,2,1 3,f,aP,s,aQ,8 q,R,ax,aR,aK,8 aS,0,1,2,5,0 3,0,2,aT,2,8 3,aC,2,5,2,1 3,0,3,3,2,1 aU,ap,aR,aV,aW,8 4,aj,aX,aY,ai,1
        aZ,o,x,y,ap,8 ba,0,am,M,bb,0 l,ar,g,h,8,1 4,o,x,2,q,8 bc,0,o,q,2,8 4,0,0,8,ap,1 ba,0,ao,o,M,0 4,0,ap,0,8,1 ba,0,M,bb,ap,0 bd,0,2,be,M,0 4,0,2,0,q,8
        ba,0,2,C,ao,0 4,0,2,aH,2,1 au,0,2,6,2,6 ba,0,3,ao,M,0 ba,0,3,2,ao,0 4,0,3,2,2,1 bf,bg,bh,aR,aW,8 5,b,bi,aF,bj,8 5,0,0,2,3,2 5,aI,bk,bl,bi,8
        5,0,1,2,1,8 5,0,2,0,m,2 5,0,2,1,5,2 5,0,2,au,5,8 5,0,3,1,2,0 6,0,2,aC,2,2 al,0,2,aF,2,0 bm,0,3,2,2,0 6,ap,bn,aR,aW,8 6,ap,2,bn,2,8 al,bo,2,2,2,0
        6,aF,aG,bp,bq,8 7,0,2,2,2,1 7,0,2,3,2,0 8,b,c,br,bs,0""";

    static final int TABLE = 9 * 9 * 9 * 9 * 9; static int clashes;
    static int index(int c, int n, int e, int s, int w) { return (((c * 9 + n) * 9 + e) * 9 + s) * 9 + w; }
    static final byte[] LANGTON = build(LANGTON_RULES, true), EVOLOOP = build(EVOLOOP_RULES, false);

    static byte[] build(String text, boolean digits) {
        byte[] t = new byte[TABLE]; Arrays.fill(t, (byte) -1); Map<String, int[]> sets = new HashMap<>();
        for (String r : text.trim().split("\\s+")) {
            if (r.contains("=")) { String[] k = r.split("="); sets.put(k[0], k[1].chars().map(q -> q - '0').toArray()); continue; }
            String[] f = digits ? r.split("") : r.split(","); int[][] o = new int[5][]; for (int i = 0; i < 5; i++) o[i] = sets.containsKey(f[i]) ? sets.get(f[i]) : new int[]{Integer.parseInt(f[i])}; byte z = Byte.parseByte(f[5]);
            for (int c : o[0]) for (int n : o[1]) for (int e : o[2]) for (int s : o[3]) for (int w : o[4]) { int[] v = {n, e, s, w}; for (int k = 0; k < 4; k++) { int i = index(c, v[k], v[(k + 1) % 4], v[(k + 2) % 4], v[(k + 3) % 4]); if (t[i] < 0) t[i] = z; else if (digits && t[i] != z) clashes++; } }
        }
        for (int i = 0; i < TABLE; i++) if (t[i] < 0) t[i] = (byte) (i / 6561);       // no rule: stay as you are
        return t;
    }

    // =====================================================================  THE DISH

    /** A loop, found by its inner wall: a hollow square of 2s. Its genes are read off the ring outside that. */
    static final class Loop {
        final int x, y, n; final String genes;
        Loop(int x, int y, int n, String genes) { this.x = x; this.y = y; this.n = n; this.genes = genes; }
        boolean alive() { return genes != null && genes.contains("G"); }
        /** Does it have a complete, grammatical genome? */
        boolean whole() { return genes != null && whyNot(genes) == null; }
    }

    static final class World {
        final int w, h; byte[] a, b; final byte[] rules; long time;
        World(int w, int h, byte[] rules) { this.w = w; this.h = h; a = new byte[w * h]; b = new byte[w * h]; this.rules = rules; }
        void step() {
            for (int y = 0; y < h; y++) { int r = y * w, u = (y == 0 ? h - 1 : y - 1) * w, d = (y == h - 1 ? 0 : y + 1) * w, l = a[r + w - 1], c = a[r];
                for (int x = 0; x < w; x++) { int e = a[r + (x == w - 1 ? 0 : x + 1)]; b[r + x] = (c | a[u + x] | e | a[d + x] | l) == 0 ? 0 : rules[(((c * 9 + a[u + x]) * 9 + e) * 9 + a[d + x]) * 9 + l]; l = c; c = e; } }
            byte[] q = a; a = b; b = q; time++;
        }
        int at(int x, int y) { return a[Math.floorMod(y, h) * w + Math.floorMod(x, w)]; }
        void set(int x, int y, int v) { a[Math.floorMod(y, h) * w + Math.floorMod(x, w)] = (byte) v; }
        List<Loop> loops() {
            List<Loop> out = new ArrayList<>();
            for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
                if (a[y * w + x] != 2 || at(x + 1, y) != 2 || at(x, y + 1) != 2 || at(x - 1, y) == 2 || at(x, y - 1) == 2 || at(x + 1, y + 1) != 0) continue;
                int n = 1; while (n < 40 && at(x + n, y) == 2) n++; if (n < 3) continue; boolean ok = true;
                for (int i = 0; i < n && ok; i++) ok = at(x, y + i) == 2 && at(x + i, y + n - 1) == 2 && at(x + n - 1, y + i) == 2;
                for (int i = 1; i < n - 1 && ok; i++) for (int j = 1; j < n - 1; j++) if (at(x + i, y + j) != 0) { ok = false; break; }
                if (ok) out.add(new Loop(x, y, n, read(x, y, n)));
            }
            return out;
        }
        /** The genes, in the order they travel. 0-7-1 means grow, 0-4-1 means turn, and a plain 1 does nothing. */
        private String read(int x, int y, int n) {
            int[][] p = ring(n + 2); int len = p.length; int[] c = new int[len]; for (int i = 0; i < len; i++) { c[i] = at(x - 1 + p[i][0], y - 1 + p[i][1]); if (c[i] != 0 && c[i] != 1 && c[i] != 4 && c[i] != 7) return null; }
            int s = -1; for (int i = 0; i < len && s < 0; i++) if (c[i] == 0 && (c[(i + 1) % len] == 4 || c[(i + 1) % len] == 7)) s = i; if (s < 0) return ""; StringBuilder o = new StringBuilder();
            for (int i = 0; i < len; ) { int v = c[(s + i) % len]; if (v == 1) { o.append('C'); i++; } else if (v == 0) { int k = c[(s + i + 1) % len]; if (k != 4 && k != 7 || c[(s + i + 2) % len] != 1) return null; o.append(k == 7 ? 'G' : 'T'); i += 3; } else return null; }
            return standard(o.toString());
        }
        /** Draws a loop: a ring of genes between two walls, with an arm of the given length to start it off. */
        void put(String genes, int x0, int y0, int turn, int arm) {
            int n = genes.length() / 2, m = n + 2, len = 4 * (m - 1); String c = genes.replace("G", "071").replace("T", "041").replace("C", "1"); if (c.length() != len) throw new IllegalArgumentException(genes); int[][] p = ring(m); Set<Integer> core = new HashSet<>();
            for (int i = 0; i < len; i++) { set(x0 + p[i][0], y0 + p[i][1], c.charAt((i + turn) % len) - '0'); core.add((y0 + p[i][1]) * w + x0 + p[i][0]); } for (int i = 0; i < arm; i++) { set(x0 + m + i, y0 + m - 1, 1); core.add((y0 + m - 1) * w + x0 + m + i); }
            for (int y = y0 - 1; y <= y0 + m; y++) for (int x = x0 - 1; x <= x0 + m + arm; x++) if (!core.contains(y * w + x) && (core.contains(y * w + x + 1) || core.contains(y * w + x - 1) || core.contains((y + 1) * w + x) || core.contains((y - 1) * w + x))) set(x, y, 2);
        }
    }
    /** The cells of a square ring, in the direction that the genes travel. */
    static int[][] ring(int m) { int[][] p = new int[4 * (m - 1)][]; int k = 0; for (int i = 0; i < m - 1; i++) p[k++] = new int[]{m - 1 - i, 0}; for (int i = 0; i < m - 1; i++) p[k++] = new int[]{0, i}; for (int i = 0; i < m - 1; i++) p[k++] = new int[]{i, m - 1}; for (int i = 0; i < m - 1; i++) p[k++] = new int[]{m - 1, m - 1 - i}; return p; }

    // =====================================================================  GENOMES

    /** Sayama's ancestor of size 8, as given by Salzberg, Antony and Sayama in 2004. */
    static final String SAYAMA = "GGCCGGCGCGTTGCGC";
    static String tidy(int n) { return "C".repeat(n - 2) + "TT" + "G".repeat(n); }
    static String shuffled(int n, Random r) { List<String> g = new ArrayList<>(); for (int i = 1; i < n; i++) g.add("G"); for (int i = 0; i < n - 2; i++) g.add("C"); Collections.shuffle(g, r); return "TTG" + String.join("", g); }
    /** The genes go round for ever, so start from the turn, to make genomes easy to compare. */
    static String standard(String g) { java.util.regex.Matcher m = TURN_PART.matcher(g + g); return m.find() && m.start() < g.length() ? (g + g).substring(m.start(), m.start() + g.length()) : g; }
    static final java.util.regex.Pattern TURN_PART = java.util.regex.Pattern.compile("TC*TG");
    /** The number of do-nothing genes in the locked stretch: those straight before the turn, and any inside it. */
    static int lock(String g) { String q = standard(g); int k = 0, i = q.length() - 1; while (i > 0 && q.charAt(i) == 'C') { k++; i--; } for (i = 1; i < q.length() && q.charAt(i) == 'C'; i++) k++; return k; }
    /** Eight grow, two turn, six do nothing, with k of the last kind locked and the rest at random. */
    static String locked(int k, Random r) { List<String> g = new ArrayList<>(); for (int i = 0; i < 6; i++) g.add("G"); for (int i = k; i < 6; i++) g.add("C"); Collections.shuffle(g, r); return "TTG" + String.join("", g) + "G" + "C".repeat(k); }
    /** Null if a genome obeys the grammar, or else what is wrong with it. */
    static String whyNot(String g) {
        long grow = g.chars().filter(c -> c == 'G').count(), turn = g.chars().filter(c -> c == 'T').count(), none = g.length() - grow - turn;
        if (grow < 4) return "It needs at least four Gs to be able to copy itself."; if (turn != 2 || !TURN_PART.matcher(g + g).find()) return "It needs exactly two Ts, with no G between them and a G straight after."; if (none != grow - 2) return "With " + grow + " Gs it needs " + (grow - 2) + " Cs, and this has " + none + "."; return grow > 16 ? "Size 16 is as big as this will go." : null;
    }

    static World langton(int size) {
        World w = new World(size, size, LANGTON); String[] p = {"022222222000000", "217014014200000", "202222220200000", "272000021200000", "212000021200000", "202000021200000", "272000021200000", "212222221222220", "207107107111112", "022222222222220"};
        for (int y = 0; y < 10; y++) for (int x = 0; x < 15; x++) w.set(size / 2 - 7 + x, size / 2 - 5 + y, p[y].charAt(x) - '0'); return w;
    }
    /** A genome has to be started at the right moment in its cycle. This tries each one, in a small dish, until one breeds true. */
    static World launch(String genes, int size) {
        String g = standard(genes); int n = g.length() / 2, len = 4 * (n + 1), small = 60 + n * 7;
        for (int arm : new int[]{8, 6, 5}) for (int turn = 0; turn < len; turn++) {
            World w = new World(small, small, EVOLOOP); w.put(g, small / 2 - n, small / 2 - n, turn, arm); while (w.time < 260 + n * 45) w.step(); List<Loop> l = w.loops();
            if (l.size() >= 3 && l.stream().allMatch(q -> q.n == n) && l.stream().filter(q -> g.equals(q.genes)).count() >= 2) { World v = new World(size, size, EVOLOOP); v.put(g, size / 2 - n, size / 2 - n, turn, arm); return v; }
        }
        return null;
    }

    // =====================================================================  LOOKS

    static final Color BG = new Color(0x14171A), PANEL = new Color(0x1C2126), EDGE = new Color(0x343C44), BUTTON = new Color(0x2A3138),
            TEXT = new Color(0xECEFEA), DIM = new Color(0x9AA6A6), LIME = new Color(0xB4DC5A), SKY = new Color(0x6CC5E8), RUST = new Color(0xF2764B),
            VIOLET = new Color(0xC39BFF), OFF = new Color(0x262D34);
    static final Font BODY = new Font(Font.SANS_SERIF, Font.PLAIN, 13), SMALL = BODY.deriveFont(12f), BOLD = BODY.deriveFont(Font.BOLD),
            HEAD = BODY.deriveFont(Font.BOLD, 17f), MONO = new Font(Font.MONOSPACED, Font.PLAIN, 13);

    static Graphics2D smooth(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g;
    }
    static final class Btn extends JButton {
        boolean on;
        Btn(String t, Runnable r) {
            super(t); setFont(BODY); setForeground(TEXT); setContentAreaFilled(false); setBorder(new EmptyBorder(7, 12, 7, 12));
            setFocusPainted(false); setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); addActionListener(e -> r.run());
        }
        void on(boolean b) { on = b; repaint(); }
        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = smooth(g0);
            Color c = on ? new Color(0x4B6B1F) : getModel().isRollover() ? EDGE : BUTTON;
            g.setColor(getModel().isPressed() ? c.darker() : c); g.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
            if (isFocusOwner()) { g.setColor(LIME); g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8); }
            g.dispose(); super.paintComponent(g0);
        }
    }
    static JSlider slider(int min, int max, int value, IntConsumer f) {
        JSlider s = new JSlider(min, max, value); s.setOpaque(false);
        s.setUI(new BasicSliderUI(s) {
            @Override public void paintTrack(Graphics g0) {
                Graphics2D g = smooth(g0); int y = trackRect.y + trackRect.height / 2, x = thumbRect.x + thumbRect.width / 2;
                g.setColor(EDGE); g.fillRoundRect(trackRect.x, y - 2, trackRect.width, 4, 4, 4);
                g.setColor(LIME); g.fillRoundRect(trackRect.x, y - 2, x - trackRect.x, 4, 4, 4); g.dispose();
            }
            @Override public void paintThumb(Graphics g0) { Graphics2D g = smooth(g0); g.setColor(TEXT); g.fillOval(thumbRect.x + thumbRect.width / 2 - 6, thumbRect.y + thumbRect.height / 2 - 6, 12, 12); g.dispose(); }
            @Override public void paintFocus(Graphics g) { }
        });
        s.addChangeListener(e -> f.accept(s.getValue()));
        return s;
    }
    static JLabel label(String t, Font f, Color c) { JLabel l = new JLabel(t); l.setFont(f); l.setForeground(c); return l; }
    static JTextField field(String t, int cols, Font f) {
        JTextField b = new JTextField(t, cols); b.setFont(f); b.setBackground(PANEL); b.setForeground(TEXT); b.setCaretColor(TEXT);
        b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(EDGE), new EmptyBorder(6, 8, 6, 8))); return b;
    }
    static JPanel row(Component... cs) { JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 3)); p.setOpaque(false); for (Component c : cs) p.add(c); return p; }
    static JPanel column() { JPanel p = new JPanel(); p.setOpaque(false); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS)); return p; }
    static void stack(JPanel p, JComponent c, int gap) { c.setAlignmentX(0); p.add(c); p.add(Box.createVerticalStrut(gap)); }

    // =====================================================================  THE WINDOW

    static final Color[] CELL = {new Color(0x0F1316), new Color(0x4A8F9E), new Color(0x2E4A58), new Color(0xF2D16B), new Color(0xF2A93B), new Color(0xD66BC4), new Color(0xF07A5B), new Color(0x8FE388), new Color(0xE5484D)};
    static final Color[] SIZE = {null, null, null, new Color(0x8A93A6), new Color(0xE5C14A), new Color(0xEE8A3C), new Color(0xE2574C), new Color(0xC9529B), new Color(0x7F6BE0), new Color(0x4C8BEA), new Color(0x36B3C9), new Color(0x3DBB86), new Color(0x8CC651), new Color(0xC6D86A), new Color(0xB8A27A), new Color(0xD9D3C4), new Color(0xFFFFFF)};
    static Color hue(int n) { return SIZE[Math.max(3, Math.min(16, n))]; }
    static final Color GO = new Color(0x8FE388), TURN = new Color(0xF2A93B), PLAIN = new Color(0x4E5B66);

    /** A genome drawn as beads: green for "grow", gold for "turn", grey for "nothing". */
    static double beads(Graphics2D g, String genes, double x, double y, double d) { for (char c : genes.toCharArray()) { g.setColor(c == 'G' ? GO : c == 'T' ? TURN : PLAIN); g.fill(new Ellipse2D.Double(x, y, d - 1.5, d - 1.5)); x += d; } return x; }

    static final class Lab extends JPanel {
        World world; String genes; boolean evo = true, running = true, bySize = true, starting; double speed = 60, owed; int dish = 240, age;
        final List<int[]> history = new ArrayList<>(); List<Loop> loops = List.of(); final Set<String> seen = new HashSet<>(); int biggest, every = 50; Loop picked; long epoch;
        final View view = new View(this); final Side side = new Side(this); final Past past = new Past(this); final Btn[] starts = new Btn[5]; Btn play; final JLabel note = label("", BODY, DIM); final JTextField own = new JTextField(18); final Random dice = new Random(7);

        Lab() {
            super(new BorderLayout(12, 10)); setBackground(BG); setBorder(new EmptyBorder(12, 16, 14, 16)); JPanel top = column(); String[] t = {"Langton, 1984", "Sayama's Evoloop", "Locked genes", "Shuffled genes", "Tiny"};
            JPanel r = row(); for (int i = 0; i < 5; i++) { int k = i; r.add(starts[i] = new Btn(t[i], () -> start(k))); } own.setFont(MONO); own.setBackground(PANEL); own.setForeground(TEXT); own.setCaretColor(TEXT); own.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(EDGE), new EmptyBorder(6, 8, 6, 8))); own.addActionListener(e -> mine()); r.add(label("  Your own genome", SMALL, DIM)); r.add(own); r.add(new Btn("Try it", this::mine));
            stack(top, r, 2); stack(top, row(note), 0); JLabel sl = label("Speed: 1,800 steps a second", SMALL, DIM); JSlider sp = slider(0, 100, 59, v -> { speed = Math.pow(10, v / 100.0 * 3); sl.setText(String.format("Speed: up to %,d steps a second", Math.round(speed * 30))); }); sp.setPreferredSize(new Dimension(180, 24)); speed = Math.pow(10, .59 * 3); sl.setText(String.format("Speed: up to %,d steps a second", Math.round(speed * 30)));
            stack(top, row(play = new Btn("Pause", () -> { running = !running; play.setText(running ? "Pause" : "Run"); }), new Btn("One step", () -> { running = false; play.setText("Run"); step(); look(); }), sp, sl, check("Colour loops by size", true, b -> { bySize = b; repaint(); })), 0); add(top, BorderLayout.NORTH);
            JPanel mid = new JPanel(new BorderLayout(12, 0)); mid.setOpaque(false); mid.add(view, BorderLayout.CENTER); mid.add(side, BorderLayout.EAST); add(mid, BorderLayout.CENTER); add(past, BorderLayout.SOUTH); start(1);
            new javax.swing.Timer(33, e -> { if (!isShowing() || !running || starting || world == null) return; owed += speed; long until = System.nanoTime() + 24_000_000L; while (owed >= 1 && System.nanoTime() < until) { step(); owed--; } if (owed > speed) owed = 0; if (++age % 3 == 0 || loops.isEmpty()) look(); view.repaint(); }).start();
        }
        static JCheckBox check(String t, boolean on, Consumer<Boolean> f) {
            JCheckBox b = new JCheckBox(t, on); b.setFont(SMALL); b.setForeground(DIM); b.setOpaque(false); b.setFocusPainted(false); b.setBorder(new EmptyBorder(0, 14, 0, 0));
            b.setIcon(new Icon() { public int getIconWidth() { return 18; } public int getIconHeight() { return 16; } public void paintIcon(Component c, Graphics g0, int x, int y) { Graphics2D g = smooth(g0); g.translate(x, y); boolean s = ((JCheckBox) c).isSelected(); g.setColor(s ? LIME : BUTTON); g.fillRoundRect(0, 0, 15, 15, 5, 5); if (s) { g.setColor(BG); g.setStroke(new BasicStroke(2f)); g.drawPolyline(new int[]{4, 7, 12}, new int[]{8, 11, 5}, 3); } g.dispose(); } });
            b.addActionListener(e -> f.accept(b.isSelected())); return b;
        }
        void start(int k) {
            for (int i = 0; i < 5; i++) starts[i].on(i == k); String shuffled = shuffled(8, dice);
            note.setText(switch (k) { case 0 -> "The first self-reproducing loop: 86 cells, a copy every 151 steps. When it is crowded in, it dies where it stands."; case 1 -> "Sayama's own ancestor, of size 8. Damaged loops dissolve, which makes room, and collisions change genes. Watch the sizes."; case 2 -> "The same genes as Sayama's, with all the do-nothing ones just before the turn. These loops hardly ever shrink. Leave them running."; case 3 -> "The same genes in random order. Press again for a different order."; default -> "Size 4 is the smallest loop that can copy itself, and the fastest."; });
            begin(k != 0, k == 0 ? null : k == 1 ? SAYAMA : k == 2 ? tidy(8) : k == 3 ? shuffled : tidy(4));
        }
        void mine() {
            String s = own.getText().toUpperCase().replaceAll("[^GTC]", ""); int n = (int) s.chars().filter(c -> c == 'G').count(); String why = whyNot(s); if (why != null) { note.setText(why); return; }
            for (Btn b : starts) b.on(false); note.setText("Your own genome, of size " + n + "."); begin(true, s);
        }
        /** Works out how to launch a genome, off the window's own thread, then starts a fresh dish. */
        void begin(boolean e, String g) {
            long now = ++epoch; starting = true; evo = e; picked = null; genes = g; new SwingWorker<World, Void>() {
                @Override protected World doInBackground() { return e ? launch(g, dish) : langton(400); }
                @Override protected void done() { if (now != epoch) return; try { World w = get(); if (w == null) { note.setText("That genome obeys the grammar, but I couldn't find a way to start it off."); starting = false; return; } world = w; } catch (Exception x) { throw new IllegalStateException(x); } history.clear(); seen.clear(); loops = List.of(); biggest = 0; every = 50; owed = 0; starting = false; look(); repaint(); }
            }.execute();
        }
        void step() { world.step(); if (world.time % every == 0) { int[] h = new int[17]; for (Loop l : world.loops()) { if (l.whole()) { seen.add(l.genes); biggest = Math.max(biggest, l.n); } if (evo || l.alive()) h[Math.min(16, l.n)]++; else h[0]++; } history.add(h); if (history.size() >= 1000) { for (int i = history.size() - 2; i >= 0; i -= 2) history.remove(i); every *= 2; } } }
        void look() { if (world != null) { loops = world.loops(); side.repaint(); past.repaint(); view.repaint(); } }
    }

    static final class View extends JComponent {
        final Lab lab; BufferedImage img;
        View(Lab l) { lab = l; setPreferredSize(new Dimension(620, 560)); setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR)); MouseAdapter m = new MouseAdapter() { @Override public void mousePressed(MouseEvent e) { if (lab.world == null) return; int[] p = at(e); lab.picked = null; for (Loop q : lab.world.loops()) { int dx = Math.floorMod(p[0] - q.x + 2, lab.world.w), dy = Math.floorMod(p[1] - q.y + 2, lab.world.h); if (dx < q.n + 4 && dy < q.n + 4) lab.picked = q; } lab.side.repaint(); repaint(); } @Override public void mouseDragged(MouseEvent e) { if (lab.world == null || !lab.evo) return; int[] p = at(e); for (int y = -1; y <= 1; y++) for (int x = -1; x <= 1; x++) lab.world.set(p[0] + x, p[1] + y, 8); repaint(); } }; addMouseListener(m); addMouseMotionListener(m); }
        double s() { return Math.min(getWidth() / (double) lab.world.w, getHeight() / (double) lab.world.h); }
        int[] at(MouseEvent e) { double s = s(); return new int[]{(int) Math.floor((e.getX() - (getWidth() - s * lab.world.w) / 2) / s), (int) Math.floor((e.getY() - (getHeight() - s * lab.world.h) / 2) / s)}; }
        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create(); World w = lab.world; g.setColor(BG); g.fillRect(0, 0, getWidth(), getHeight()); if (w == null) return; if (img == null || img.getWidth() != w.w) img = new BufferedImage(w.w, w.h, BufferedImage.TYPE_INT_RGB); int[] c = new int[9]; for (int i = 0; i < 9; i++) c[i] = CELL[i].getRGB();
            for (int i = 0; i < w.a.length; i++) img.setRGB(i % w.w, i / w.w, c[w.a[i]]);
            if (lab.bySize) for (Loop l : w.loops()) { Color f = !lab.evo && !l.alive() ? new Color(0x3A3F45) : hue(l.n); for (int y = 1; y < l.n - 1; y++) for (int x = 1; x < l.n - 1; x++) img.setRGB((l.x + x) % w.w, (l.y + y) % w.h, f.getRGB()); }
            double s = s(); g.translate((getWidth() - s * w.w) / 2, (getHeight() - s * w.h) / 2); g.drawImage(img, 0, 0, (int) (s * w.w), (int) (s * w.h), null);
            if (lab.picked != null) { Loop p = lab.picked; g.setColor(Color.WHITE); g.setStroke(new BasicStroke(1.5f)); g.draw(new Rectangle2D.Double((p.x - 2) * s, (p.y - 2) * s, (p.n + 4) * s, (p.n + 4) * s)); }
            if (lab.starting) { g.setColor(TEXT); g.setFont(BODY); g.drawString("Working out how to start this genome\u2026", 12, 22); }
        }
    }

    static final class Side extends JComponent {
        final Lab lab; Side(Lab l) { lab = l; setPreferredSize(new Dimension(380, 400)); }
        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = smooth(g0); int W = getWidth(), H = getHeight(); g.setColor(PANEL); g.fillRoundRect(0, 0, W, H, 12, 12); World w = lab.world; if (w == null) return; List<Loop> ls = lab.loops; long alive = ls.stream().filter(Loop::alive).count(); int y = 26; g.setFont(HEAD); g.setColor(TEXT);
            g.drawString(lab.evo ? String.format("%,d loops", ls.size()) : String.format("%,d living, %,d dead", alive, ls.size() - alive), 16, y); g.setFont(SMALL); g.setColor(DIM); g.drawString(String.format("Step %,d", w.time), W - 100, y); y += 24;
            if (lab.evo) { TreeMap<Integer, Integer> h = new TreeMap<>(); for (Loop l : ls) h.merge(l.n, 1, Integer::sum); int x = 16; for (var e : h.entrySet()) { String t = "size " + e.getKey() + ": " + e.getValue(); int tw = g.getFontMetrics().stringWidth(t) + 28; if (x + tw > W - 8) { x = 16; y += 20; } g.setColor(hue(e.getKey())); g.fillRoundRect(x, y - 10, 12, 12, 4, 4); g.setColor(TEXT); g.drawString(t, x + 17, y); x += tw; } y += 24; g.setColor(DIM); g.drawString(String.format("%,d different genomes seen. The biggest loop was size %d.", lab.seen.size(), lab.biggest), 16, y); y += 30; }
            Map<String, Integer> k = new HashMap<>(); for (Loop l : ls) if (l.whole()) k.merge(l.genes, 1, Integer::sum); List<Map.Entry<String, Integer>> top = new ArrayList<>(k.entrySet()); top.sort((a, b) -> b.getValue() - a.getValue()); g.setFont(BOLD); g.setColor(TEXT);
            if (lab.evo) { g.drawString("Commonest genomes", 16, y); y += 12; double d = Math.min(12, (W - 90) / 26.0); for (int i = 0; i < Math.min(8, top.size()) && y < H - 150; i++) { y += 22; g.setColor(hue(top.get(i).getKey().length() / 2)); g.fillRoundRect(16, y - 11, 12, 12, 4, 4); beads(g, top.get(i).getKey(), 38, y - 11, d); g.setFont(SMALL); g.setColor(DIM); String c = "" + top.get(i).getValue(); g.drawString(c, W - 14 - g.getFontMetrics().stringWidth(c), y); } y += 18; }
            y = H - 112; g.setFont(SMALL); g.setColor(DIM); Loop p = lab.picked; if (p != null) { g.setColor(TEXT); g.drawString("You picked a loop of size " + p.n + (p.whole() ? "." : lab.evo ? ", caught mid-change." : p.alive() ? "." : ", which is dead: its genes have gone."), 16, y); if (p.genes != null) beads(g, p.genes, 16, y + 8, Math.min(12, (W - 32) / 34.0)); } else g.drawString(lab.evo ? "Click a loop to read its genes. Drag to poison them." : "Click a loop to read its genes.", 16, y);
            y = H - 56; g.setColor(GO); g.fillOval(16, y - 9, 10, 10); g.setColor(DIM); g.drawString("grow", 31, y); g.setColor(TURN); g.fillOval(76, y - 9, 10, 10); g.setColor(DIM); g.drawString("turn", 91, y); g.setColor(PLAIN); g.fillOval(132, y - 9, 10, 10); g.setColor(DIM); g.drawString("do nothing", 147, y); g.drawString("A loop's genes run round and round its ring. Each time they", 16, y + 22); g.drawString("pass the arm, a copy is read out and it grows a little more.", 16, y + 38);
        }
    }

    static final class Past extends JComponent {
        final Lab lab; Past(Lab l) { lab = l; setPreferredSize(new Dimension(600, 130)); }
        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = smooth(g0); int W = getWidth(), H = getHeight(); g.setColor(PANEL); g.fillRoundRect(0, 0, W, H, 12, 12); g.setFont(SMALL); g.setColor(DIM); g.drawString(lab.evo ? "How many loops of each size, over time" : "Living loops, in colour, and dead ones, in grey", 14, 18); List<int[]> h = lab.history; if (h.isEmpty()) return; int max = 1; for (int[] v : h) max = Math.max(max, IntStream.of(v).sum()); strip(g, h, 14, 26, W - 28, H - 46, max, Math.max(200, h.size())); String t = String.format("%,d steps", h.size() * (long) lab.every); g.setColor(DIM); g.drawString(t, 14, H - 7);
        }
        static void strip(Graphics2D g, List<int[]> h, double x, double y, double w, double hh, double max, double span) { double dx = w / span; for (int i = 0; i < h.size(); i++) { double b = y + hh; int[] v = h.get(i); double m = max > 0 ? max : Math.max(1, IntStream.of(v).sum()); for (int n = 0; n < 17; n++) if (v[n] > 0) { double q = v[n] / m * hh; g.setColor(n == 0 ? new Color(0x4A5058) : hue(n)); g.fill(new Rectangle2D.Double(x + i * dx, b - q, dx + .5, q)); b -= q; } } }
    }

    // =====================================================================  THE EXPERIMENT

    static final class Lane { String genes, kind; int n; final List<int[]> h = new ArrayList<>(); int dish = 220, steps = LONG, smallest = 99, common, biggest; boolean done; }
    static final int LONG = 50_000, SAMPLES = 200;
    static List<Lane> lanes() {
        List<Lane> l = new ArrayList<>(); Random r = new Random(5); add(l, SAYAMA, 220, LONG); for (int k : new int[]{0, 1, 1, 2, 2, 3, 3, 4, 5, 6}) add(l, locked(k, r), 220, LONG); for (int d = 200; d <= 280; d += 20) add(l, tidy(8), d, 5 * LONG); return l;
    }
    private static void add(List<Lane> l, String g, int dish, int steps) { Lane a = new Lane(); a.genes = standard(g); a.n = g.length() / 2; a.kind = lock(g) + " locked"; a.dish = dish; a.steps = steps; l.add(a); }
    static void grow(Lane a, BooleanSupplier stop) {
        World w = launch(a.genes, a.dish); if (w == null) return;
        for (int k = 1; k <= a.steps; k++) {
            w.step(); if ((k & 255) == 0 && stop.getAsBoolean()) return; if (k % 125 != 0) continue; int[] v = new int[17];
            for (Loop q : w.loops()) { v[Math.min(16, q.n)]++; if (q.whole()) { a.biggest = Math.max(a.biggest, q.n); a.smallest = Math.min(a.smallest, q.n); } }
            if (k % (a.steps / SAMPLES) == 0) { synchronized (a.h) { a.h.add(v); } int best = 0; for (int i = 0; i < 17; i++) if (v[i] > v[best]) best = i; a.common = best; }
        }
        a.done = true;
    }
    static final class Trial extends JPanel {
        volatile List<Lane> lanes = lanes(); volatile boolean stop; boolean busy; final Btn go; final JLabel status = label("Sixteen dishes. It takes a few minutes, and the last five take longest.", SMALL, DIM);
        final JComponent chart = new JComponent() { @Override protected void paintComponent(Graphics g) { draw(smooth(g), getWidth(), getHeight()); } };
        Trial() { super(new BorderLayout(0, 10)); setBackground(BG); setBorder(new EmptyBorder(16, 20, 14, 20)); JPanel top = column(); stack(top, label("Does evolution build anything up here, or only strip things down?", HEAD, TEXT), 6); stack(top, label("<html><div style='width:800px'>Each row is one dish, started from a single loop of size 8. Every one has the same genes: 8 that grow, 2 that turn and 6 that do nothing. Only the order differs. The do-nothing genes just before the turn, outlined here, turn out to be locked in place. A loop should not shrink below the number locked, plus two. The last five rows are all the same loop, in dishes from 200 to 280 cells wide, and run five times longer.</div></html>", BODY, DIM), 6); stack(top, row(go = new Btn("Run the experiment", this::toggle), status), 0); add(top, BorderLayout.NORTH); add(chart, BorderLayout.CENTER); }
        void toggle() {
            if (busy) { stop = true; return; } busy = true; stop = false; lanes = lanes(); go.setText("Stop"); List<Lane> l = lanes; javax.swing.Timer t = new javax.swing.Timer(250, e -> { status.setText(l.stream().filter(a -> a.done).count() + " of " + l.size() + " dishes done"); chart.repaint(); }); t.start();
            new SwingWorker<Void, Void>() { @Override protected Void doInBackground() { l.parallelStream().forEach(a -> grow(a, () -> stop)); return null; } @Override protected void done() { t.stop(); busy = false; go.setText("Run the experiment"); status.setText(stop ? "Stopped." : "Done. Nothing here is random once a dish has started, so you will get the same result every time."); chart.repaint(); } }.execute();
        }
        void draw(Graphics2D g, int W, int H) {
            double rh = Math.min(38, (H - 46) / 16.0), x0 = 330, x1 = W - 300; g.setFont(SMALL); g.setColor(DIM); g.drawString("Genes of the first loop", 86, 12); g.drawString("50,000 steps, or 250,000 in the last five", (float) x0, 12); g.drawString("Expected limit", (float) x1 + 12, 12); g.drawString("Smallest", (float) x1 + 108, 12); g.drawString("Commonest", (float) x1 + 168, 12); g.drawString("Biggest", (float) x1 + 244, 12); double y = 20;
            for (Lane a : lanes) { double c = y + rh / 2 + 4; g.setFont(SMALL); g.setColor(TEXT); g.drawString(a.kind, 0, (float) c); int k = lock(a.genes), len = a.genes.length(); beads(g, a.genes.substring(len - k) + a.genes.substring(0, len - k), 86, y + rh / 2 - 5, 10.5); if (k > 0) { g.setColor(TEXT); g.draw(new RoundRectangle2D.Double(83.5, y + rh / 2 - 7.5, k * 10.5 + 3, 14, 8, 8)); } g.setColor(PANEL); g.fill(new Rectangle2D.Double(x0, y + 2, x1 - x0, rh - 5)); List<int[]> h; synchronized (a.h) { h = new ArrayList<>(a.h); } Past.strip(g, h, x0, y + 2, x1 - x0, rh - 5, -1, SAMPLES);
                if (!h.isEmpty()) { g.setColor(DIM); g.drawString("size " + Math.max(4, k + 2), (float) x1 + 12, (float) c); g.setColor(TEXT); g.drawString(a.smallest > 16 ? "" : "size " + a.smallest, (float) x1 + 108, (float) c); g.setColor(hue(a.common)); g.fill(new RoundRectangle2D.Double(x1 + 168, c - 10, 12, 12, 4, 4)); g.setColor(TEXT); g.drawString("size " + a.common, (float) x1 + 185, (float) c); g.drawString("" + a.biggest, (float) x1 + 256, (float) c); } y += rh; }
            double x = 86; g.setColor(DIM); g.drawString("Size:", 50, (float) y + 20); for (int n = 3; n <= 13; n++) { g.setColor(hue(n)); g.fill(new RoundRectangle2D.Double(x, y + 10, 12, 12, 4, 4)); g.setColor(DIM); g.drawString("" + n, (float) x + 16, (float) y + 20); x += 42; }
        }
    }

    static final String IDEA = """
        <html><body style='font-family:sans-serif;font-size:13pt;color:#ECEFEA;margin:14px'>
        <h2>Machines that make themselves</h2>
        <p>In the 1940s John von Neumann asked whether a machine could build a copy of itself. He showed on paper that it could, and
        found the trick that makes it possible. The instructions have to be used twice: once to be obeyed, and once to be copied. That
        was before anyone knew that DNA is used in the same way. But his machine was gigantic.</p>
        <h3 style='color:#B4DC5A'>Langton's loop, 1984</h3>
        <p>Chris Langton wondered how small a self-copying machine could be, if copying itself was all it had to do. His answer is a
        loop of 86 cells. Genes run round the ring like trains on a track. Each time they pass the junction, a copy runs down the arm,
        which grows, turns left, grows and turns again until it closes on itself. After 151 steps there are two.</p>
        <p>When a loop is hemmed in, it loses its genes and dies where it stands. The colony becomes like a coral reef, alive
        at the edges and dead in the middle.</p>
        <h3 style='color:#B4DC5A'>Sayama's loops, 1998 and 1999</h3>
        <p>Hiroki Sayama let loops dissolve when something went wrong, which makes room for new ones. Then, in Evoloop, he let colliding
        loops interfere with each other's genes. Nobody programmed in any mutation, or any test of fitness. But the loops
        evolve, and as Sayama found, the small ones usually win.</p>
        <h3 style='color:#B4DC5A'>The lock</h3>
        <p>A loop of size n needs n genes for growing, 2 for turning, and n - 2 that do nothing. Left to themselves the loops shrink,
        because a damaged copy that happens to be smaller, and still works, copies itself faster.</p>
        <p>But in 2004 Chris Salzberg, Antony Antony and Hiroki Sayama found that one stretch of the genes comes through unchanged: the
        turn, with whatever do-nothing genes lie just before it or inside it. If five of them are caught in there, every descendant
        must have at least five, and so it can't be smaller than size 7. They said that why this happens had still to be properly explained.</p>
        <p>The Experiment tab tries it with the same genes in different orders. The limit holds in every dish but one,
        where a few smaller loops slip through late on and come to nothing.</p>
        <h3 style='color:#B4DC5A'>Going up</h3>
        <p>If shrinking is ruled out, the only way left is up, and some dishes take it. In five long runs of a loop with all
        six locked, two went over to a larger size. The others stayed as they were, or went up and came back. Salzberg and his
        colleagues saw a drift towards larger loops as well, in a bigger one.</p>
        <p>So evolution here can add things. But only once something has stopped it from taking them away.</p>
        <h3 style='color:#B4DC5A'>How this was made</h3>
        <p>Langton's 219 rules and the full Evoloop table are the published ones, as collected for the Golly program. They are not
        reconstructions. The counting of loops and genes is this program's own, and it can miss a loop that is part-way
        through copying. The edges of the dish are joined, so there is no edge.</p>
        </body></html>""";

    static JPanel content(Lab lab, Trial trial) {
        JPanel root = new JPanel(new BorderLayout()); root.setBackground(BG); CardLayout cards = new CardLayout(); JPanel deck = new JPanel(cards); JEditorPane e = new JEditorPane("text/html", IDEA); e.setEditable(false); e.setBackground(BG); e.setPreferredSize(new Dimension(780, 1150)); e.setCaretPosition(0); JPanel hold = new JPanel(new BorderLayout()); hold.setBackground(BG); hold.add(e, BorderLayout.WEST); JScrollPane sc = new JScrollPane(hold); sc.setBorder(null); sc.getVerticalScrollBar().setUnitIncrement(16);
        deck.add(lab, "0"); deck.add(trial, "1"); deck.add(sc, "2"); String[] names = {"Dish", "Experiment", "The idea"}; Btn[] tabs = new Btn[3]; JPanel bar = row(); bar.setBorder(new EmptyBorder(8, 10, 0, 10)); for (int i = 0; i < 3; i++) { int k = i; bar.add(tabs[i] = new Btn(names[i], () -> { cards.show(deck, "" + k); for (int j = 0; j < 3; j++) tabs[j].on(j == k); })); } tabs[0].on(true); root.add(bar, BorderLayout.NORTH); root.add(deck, BorderLayout.CENTER); return root;
    }

    // =====================================================================  CHECKS

    static boolean all = true;
    static void check(String s, boolean ok) { all &= ok; System.out.printf("%-74s %s%n", s, ok ? "ok" : "WRONG"); }
    static void test() {
        check("Langton's 219 rules are all there, and none contradicts another", LANGTON_RULES.trim().split("\\s+").length == 219 && clashes == 0);
        World w = langton(100); byte[] first = w.a.clone(); String before = w.loops().get(0).genes; while (w.time < 151) w.step(); List<Loop> l = w.loops(); check("After 151 steps there are two of Langton's loops, with the same genes", l.size() == 2 && l.stream().allMatch(q -> q.genes != null && sorted(q.genes).equals(sorted(before))));
        int[] copies = new int[2]; for (int t = 0; t < 2; t++) { World v = langton(100); while (v.time < 150 + t) v.step(); for (int dy = 0; dy < 100; dy++) for (int dx = 0; dx < 100; dx++) { boolean same = true; for (int y = 45; y < 55 && same; y++) for (int x = 43; x < 58; x++) if (v.at(x + dx, y + dy) != first[y * 100 + x]) { same = false; break; } if (same) copies[t]++; } }
        check("The new one is an exact copy of the first, cell for cell, at step 151 and not at 150", copies[0] == 0 && copies[1] == 1);
        boolean ok = true; for (int n = 4; n <= 12; n++) { World v = launch(tidy(n), 180); int t = 300 + n * 60; while (v.time < t) v.step(); int m = n; ok &= v.loops().size() >= 3 && v.loops().stream().allMatch(q -> q.n == m); } check("Evoloops of every size from 4 to 12 breed true to begin with", ok);
        w = launch(SAYAMA, 220); while (w.time < LONG) w.step(); l = w.loops(); long four = l.stream().filter(q -> q.n == 4).count(); check("Sayama's ancestor of size 8 has given way to size 4 within 50,000 steps", four * 10 > l.size() * 8L);
        w = launch(tidy(8), 200); int low = 99; while (w.time < 30_000) { w.step(); if (w.time % 100 == 0) for (Loop q : w.loops()) if (q.whole()) low = Math.min(low, q.n); } check("With all six do-nothing genes locked, no working loop is smaller than 8", low == 8); World a = launch(SAYAMA, 150), b = launch(SAYAMA, 150); for (int i = 0; i < 3000; i++) { a.step(); b.step(); } check("The same start always gives the same history", Arrays.equals(a.a, b.a)); System.out.println(all ? "All checks passed." : "SOMETHING IS WRONG."); if (!all) System.exit(1);
    }
    private static String sorted(String s) { char[] c = s.toCharArray(); Arrays.sort(c); return new String(c); }

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--test")) { test(); return; }
        SwingUtilities.invokeLater(() -> { try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); } catch (Exception ignored) { } JFrame f = new JFrame("Loops Lab"); f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); f.setContentPane(content(new Lab(), new Trial())); Rectangle s = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds(); f.setSize(Math.min(1160, s.width), Math.min(920, s.height)); f.setLocationRelativeTo(null); f.setVisible(true); });
    }
}
