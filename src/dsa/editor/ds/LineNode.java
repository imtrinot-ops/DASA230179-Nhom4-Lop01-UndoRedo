package dsa.editor.ds;

/**
 * Nut (Node) cua Danh sach lien ket kep, moi nut luu tru MOT DONG van ban.
 * Tu cai dat 100% bang Java thuan, tuyet doi khong dung java.util.LinkedList.
 */
public class LineNode {
    public String text;
    public LineNode prev;
    public LineNode next;

    public LineNode(String text) {
        this.text = (text == null) ? "" : text;
    }

    /**
     * Uoc luong dung luong bo nho (byte) cua nut dong nay tren JVM 64-bit:
     * Object header + 3 tham chieu (~32B) + doi tuong String (~40B + 2 * length).
     */
    public long estimateMemoryBytes() {
        return 72L + 2L * text.length();
    }
}
