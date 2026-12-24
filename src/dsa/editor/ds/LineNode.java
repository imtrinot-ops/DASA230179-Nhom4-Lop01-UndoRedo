package dsa.editor.ds;

public class LineNode {
    public String text;
    public LineNode prev;
    public LineNode next;

    public LineNode(String text) {
        this.text = (text == null) ? "" : text;
    }

    public long estimateMemoryBytes() {
        return 72L + 2L * text.length();
    }
}
