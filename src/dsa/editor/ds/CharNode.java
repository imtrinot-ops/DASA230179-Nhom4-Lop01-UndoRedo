package dsa.editor.ds;

/**
 * Nut (Node) cua Danh sach lien ket kep luu tru tung ky tu trong van ban.
 * Tu cai dat 100% bang Java thuan, khong su dung java.util.LinkedList.
 */
public class CharNode {
    public char ch;
    public CharNode prev;
    public CharNode next;

    public CharNode(char ch) {
        this.ch = ch;
    }
}