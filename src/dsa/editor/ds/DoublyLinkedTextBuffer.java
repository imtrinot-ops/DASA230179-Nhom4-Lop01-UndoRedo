package dsa.editor.ds;

/**
 * Bo dem van ban cai dat bang Danh sach lien ket kep co 2 nut canh (Sentinel Nodes).
 * TUYET DOI KHONG SU DUNG java.util.*
 *
 * BAT BIEN CON TRO SOAN THAO (CURSOR INVARIANT):
 * 1. Con tro van ban '|' LUON nam ngay TRUOC nut 'cursor'.
 * 2. Khi van ban rong: headSentinel.next == tailSentinel, tailSentinel.prev == headSentinel,
 *    cursor == tailSentinel, size == 0, cursorIndex == 0.
 * 3. Moi nut ky tu that p luon thoa: p.prev != null va p.next != null.
 */
public class DoublyLinkedTextBuffer {
    private final CharNode headSentinel; // Nut canh dau (dau)
    private final CharNode tailSentinel; // Nut canh cuoi (cuoi)
    private CharNode cursor;             // Con tro '|' nam ngay TRUOC nut cursor
    private int size;                    // Tong so ky tu that hien co
    private int cursorIndex;             // Chi so con tro (0 <= cursorIndex <= size)

    public DoublyLinkedTextBuffer() {
        this.headSentinel = new CharNode('\0');
        this.tailSentinel = new CharNode('\0');
        this.headSentinel.next = this.tailSentinel;
        this.tailSentinel.prev = this.headSentinel;
        this.cursor = this.tailSentinel;
        this.size = 0;
        this.cursorIndex = 0;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int getCursorIndex() {
        return cursorIndex;
    }

    public CharNode getHeadSentinel() {
        return headSentinel;
    }

    public CharNode getTailSentinel() {
        return tailSentinel;
    }

    public CharNode getCursorNode() {
        return cursor;
    }
    /**
     * Phep toan nguyen thuy 1: Noi doan nut [firstNode .. lastNode] (gom count nut)
     * vao ngay giua leftAnchor va rightAnchor.
     * Do phuc tap: O(1) tuyet doi (chi dung 4 phep gan tham chieu!).
     */
    public void spliceIn(CharNode leftAnchor, CharNode rightAnchor,
                         CharNode firstNode, CharNode lastNode, int count) {
        firstNode.prev = leftAnchor;
        lastNode.next = rightAnchor;
        leftAnchor.next = firstNode;
        rightAnchor.prev = lastNode;
        size += count;
    }

    /**
     * Phep toan nguyen thuy 2: Tach doan nut nam giua leftAnchor va rightAnchor ra khoi danh sach.
     * Cac nut bi tach VAN GIU NGUYEN lien ket noi bo de co the khoi phuc O(1) khi Undo/Redo!
     * Do phuc tap: O(1) tuyet doi (chi dung 2 phep gan tham chieu!).
     */
    public void spliceOut(CharNode leftAnchor, CharNode rightAnchor, int count) {
        leftAnchor.next = rightAnchor;
        rightAnchor.prev = leftAnchor;
        size -= count;
    }

    /**
     * Khoi phuc vi tri con tro trong O(1) nho tham chieu nut neo da luu.
     */
    public void restoreCursor(CharNode cursorNode, int knownIndex) {
        this.cursor = cursorNode;
        this.cursorIndex = knownIndex;
    }
    /**
     * Di chuyen con tro sang trai 1 ky tu: O(1).
     */
    public boolean moveLeft() {
        if (cursor.prev == headSentinel) {
            return false;
        }
        cursor = cursor.prev;
        cursorIndex--;
        return true;
    }

    /**
     * Di chuyen con tro sang phai 1 ky tu: O(1).
     */
    public boolean moveRight() {
        if (cursor == tailSentinel) {
            return false;
        }
        cursor = cursor.next;
        cursorIndex++;
        return true;
    }

    /**
     * Dua con tro ve dau van ban (Home): O(1).
     */
    public void moveHome() {
        cursor = headSentinel.next;
        cursorIndex = 0;
    }

    /**
     * Dua con tro ve cuoi van ban (End): O(1).
     */
    public void moveEnd() {
        cursor = tailSentinel;
        cursorIndex = size;
    }

    /**
     * Nhay con tro toi chi so bat ky (0 <= targetIndex <= size).
     * Toi uu duyet tu dau gan hon (headSentinel hoac tailSentinel): O(min(k, size - k)).
     */
    public void moveCursorToIndex(int targetIndex) {
        if (targetIndex < 0 || targetIndex > size) {
            throw new IndexOutOfBoundsException("Chi so con tro khong hop le: " + targetIndex);
        }
        if (targetIndex <= size / 2) {
            CharNode p = headSentinel.next;
            for (int i = 0; i < targetIndex; i++) {
                p = p.next;
            }
            cursor = p;
        } else {
            CharNode p = tailSentinel;
            for (int i = size; i > targetIndex; i--) {
                p = p.prev;
            }
            cursor = p;
        }
        cursorIndex = targetIndex;
    }

    /**
     * Xuat chuoi van ban thuan: O(N).
     */
    public String toPlainText() {
        StringBuilder sb = new StringBuilder(size);
        for (CharNode p = headSentinel.next; p != tailSentinel; p = p.next) {
            sb.append(p.ch);
        }
        return sb.toString();
    }

    /**
     * Xuat chuoi van ban kem con tro '|' de quan sat truc quan: O(N).
     */
    public String toTextWithCursor() {
        StringBuilder sb = new StringBuilder(size + 1);
        for (CharNode p = headSentinel.next; p != tailSentinel; p = p.next) {
            if (p == cursor) {
                sb.append('|');
            }
            sb.append(p.ch);
        }
        if (cursor == tailSentinel) {
            sb.append('|');
        }
        return sb.toString();
    }

    /**
     * Bieu dien chuoi lien ket 2 chieu [DAU] <-> 'A' <-> |'B' <-> [CUOI] phuc vu minh hoa CTDL.
     * Neu van ban dai hon maxNodes thi rut gon phan sau de man hinh console gon dep.
     */
    public String toDebugChain(int maxNodes) {
        StringBuilder sb = new StringBuilder();
        sb.append("[DAU]");
        int shown = 0;
        for (CharNode p = headSentinel.next; p != tailSentinel; p = p.next) {
            if (shown >= maxNodes) {
                sb.append(" <-> ... (con ").append(size - shown).append(" nut)");
                break;
            }
            sb.append(" <-> ");
            if (p == cursor) {
                sb.append("|");
            }
            String display = (p.ch == '\n') ? "\\n" : String.valueOf(p.ch);
            sb.append("'").append(display).append("'");
            shown++;
        }
        sb.append(" <-> ");
        if (cursor == tailSentinel) {
            sb.append("|");
        }
        sb.append("[CUOI]");
        return sb.toString();
    }
}