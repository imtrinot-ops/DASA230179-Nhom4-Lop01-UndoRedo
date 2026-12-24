package dsa.editor.ds;

/**
 * Bo dem van ban theo tung dong cai dat bang Danh sach lien ket kep co 2 nut canh (Sentinel Nodes).
 * TUYET DOI KHONG SU DUNG java.util.*
 *
 * BAT BIEN CON TRO DONG (LINE CURSOR INVARIANT):
 * 1. Khi van ban RONG (lineCount == 0):
 *    headSentinel.next == tailSentinel, tailSentinel.prev == headSentinel,
 *    cursor == headSentinel, cursorLineNumber == 0.
 * 2. Khi van ban KHONG RONG (lineCount >= 1):
 *    cursor LUON tro truc tiep vao mot LineNode that (khac headSentinel va tailSentinel),
 *    va 1 <= cursorLineNumber <= lineCount (danh so dong bat dau tu 1 giong trinh soan thao that).
 * 3. Moi nut dong that p luon thoa: p.prev != null va p.next != null -> loai bo 100% truong hop bien null!
 */
public class DoublyLinkedLineBuffer {
    private final LineNode headSentinel; // Nut canh dau [DAU]
    private final LineNode tailSentinel; // Nut canh cuoi [CUOI]
    private LineNode cursor;             // Con tro dong hien tai (headSentinel neu rong)
    private int lineCount;               // Tong so dong that hien co
    private int cursorLineNumber;        // Chi so dong 1-based (0 neu van ban rong)

    public DoublyLinkedLineBuffer() {
        this.headSentinel = new LineNode("");
        this.tailSentinel = new LineNode("");
        this.headSentinel.next = this.tailSentinel;
        this.tailSentinel.prev = this.headSentinel;
        this.cursor = this.headSentinel;
        this.lineCount = 0;
        this.cursorLineNumber = 0;
    }

    public int getLineCount() {
        return lineCount;
    }

    public boolean isEmpty() {
        return lineCount == 0;
    }

    public int getCursorLineNumber() {
        return cursorLineNumber;
    }

    public LineNode getHeadSentinel() {
        return headSentinel;
    }

    public LineNode getTailSentinel() {
        return tailSentinel;
    }

    public LineNode getCursorNode() {
        return cursor;
    }

    /**
     * Lay noi dung dong hien tai (tra ve null neu van ban dang rong).
     */
    public String getCurrentLineText() {
        if (lineCount == 0) {
            return null;
        }
        return cursor.text;
    }

    /**
     * Phep toan nguyen thuy 1: Noi doan nut dong [firstNode .. lastNode] (gom count dong)
     * vao ngay giua leftAnchor va rightAnchor.
     * Do phuc tap: O(1) tuyet doi (chi 4 phep gan tham chieu!).
     */
    public void spliceIn(LineNode leftAnchor, LineNode rightAnchor,
                         LineNode firstNode, LineNode lastNode, int count) {
        firstNode.prev = leftAnchor;
        lastNode.next = rightAnchor;
        leftAnchor.next = firstNode;
        rightAnchor.prev = lastNode;
        lineCount += count;
    }

    /**
     * Phep toan nguyen thuy 2: Tach doan nut dong nam giua leftAnchor va rightAnchor ra khoi danh sach.
     * Cac nut bi tach VAN GIU NGUYEN lien ket noi bo de Undo/Redo khoi phuc trong O(1)!
     * Do phuc tap: O(1) tuyet doi (chi 2 phep gan tham chieu!).
     */
    public void spliceOut(LineNode leftAnchor, LineNode rightAnchor, int count) {
        leftAnchor.next = rightAnchor;
        rightAnchor.prev = leftAnchor;
        lineCount -= count;
    }

    /**
     * Khoi phuc con tro dong va so thu tu dong trong O(1).
     */
    public void restoreCursor(LineNode cursorNode, int knownLineNumber) {
        this.cursor = cursorNode;
        this.cursorLineNumber = knownLineNumber;
    }

    /**
     * Di chuyen con tro dong len 1 dong (Arrow Up): O(1).
     */
    public boolean moveUp() {
        if (lineCount == 0 || cursor.prev == headSentinel) {
            return false;
        }
        cursor = cursor.prev;
        cursorLineNumber--;
        return true;
    }

    /**
     * Di chuyen con tro dong xuong 1 dong (Arrow Down): O(1).
     */
    public boolean moveDown() {
        if (lineCount == 0 || cursor.next == tailSentinel) {
            return false;
        }
        cursor = cursor.next;
        cursorLineNumber++;
        return true;
    }

    /**
     * Dua con tro ve dong dau tien (dong 1): O(1).
     */
    public boolean moveTop() {
        if (lineCount == 0) {
            return false;
        }
        cursor = headSentinel.next;
        cursorLineNumber = 1;
        return true;
    }

    /**
     * Dua con tro ve dong cuoi cung (dong lineCount): O(1).
     */
    public boolean moveBottom() {
        if (lineCount == 0) {
            return false;
        }
        cursor = tailSentinel.prev;
        cursorLineNumber = lineCount;
        return true;
    }

    /**
     * Lay nut dong tai so thu tu 1-based (1 <= targetLine <= lineCount).
     * Toi uu duyet tu dau gan hon (headSentinel hoac tailSentinel): O(min(k, L - k + 1)).
     */
    public LineNode getLineNodeAt(int targetLine) {
        if (targetLine < 1 || targetLine > lineCount) {
            throw new IndexOutOfBoundsException("So dong khong hop le: " + targetLine);
        }
        if (targetLine <= lineCount / 2) {
            LineNode p = headSentinel.next;
            for (int i = 1; i < targetLine; i++) {
                p = p.next;
            }
            return p;
        } else {
            LineNode p = tailSentinel.prev;
            for (int i = lineCount; i > targetLine; i--) {
                p = p.prev;
            }
            return p;
        }
    }

    /**
     * Nhay con tro dong toi dong targetLine (1-based): O(min(k, L - k + 1)).
     */
    public void moveToLine(int targetLine) {
        cursor = getLineNodeAt(targetLine);
        cursorLineNumber = targetLine;
    }

    /**
     * Xuat toan bo van ban thuan (cac dong ngan cach boi '\n'): O(tong so ky tu).
     */
    public String toPlainText() {
        StringBuilder sb = new StringBuilder();
        for (LineNode p = headSentinel.next; p != tailSentinel; p = p.next) {
            if (p != headSentinel.next) {
                sb.append('\n');
            }
            sb.append(p.text);
        }
        return sb.toString();
    }

    /**
     * Hien thi van ban co danh so dong va mui ten '>' tai dong con tro dang dung.
     */
    public String toNumberedView(int maxLines) {
        if (lineCount == 0) {
            return "    (Van ban dang rong - dung lenh INS <noi_dung> de them dong dau tien)";
        }
        StringBuilder sb = new StringBuilder();
        int lineNum = 1;
        int shown = 0;
        for (LineNode p = headSentinel.next; p != tailSentinel; p = p.next) {
            if (shown >= maxLines) {
                sb.append("    ... (con ").append(lineCount - shown).append(" dong nua)\n");
                break;
            }
            String marker = (p == cursor) ? "  > " : "    ";
            sb.append(marker).append(lineNum).append(" | ").append(p.text);
            if (p.next != tailSentinel && shown + 1 < maxLines) {
                sb.append('\n');
            }
            lineNum++;
            shown++;
        }
        return sb.toString();
    }

    /**
     * Bieu dien so do chuoi lien ket 2 chieu [DAU] <-> [L1] <-> >[L2] <-> [CUOI] phuc vu minh hoa.
     */
    public String toDebugChain(int maxNodes) {
        StringBuilder sb = new StringBuilder();
        sb.append("[DAU]");
        int lineNum = 1;
        int shown = 0;
        for (LineNode p = headSentinel.next; p != tailSentinel; p = p.next) {
            if (shown >= maxNodes) {
                sb.append(" <-> ... (con ").append(lineCount - shown).append(" dong)");
                break;
            }
            sb.append(" <-> ");
            if (p == cursor) {
                sb.append(">");
            }
            String preview = p.text;
            if (preview.length() > 12) {
                preview = preview.substring(0, 12) + "...";
            }
            sb.append("[L").append(lineNum).append(":\"").append(preview).append("\"]");
            lineNum++;
            shown++;
        }
        sb.append(" <-> [CUOI]");
        return sb.toString();
    }
}
