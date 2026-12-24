package dsa.editor.ds;

public class DoublyLinkedLineBuffer {
    private final LineNode headSentinel;
    private final LineNode tailSentinel;
    private LineNode cursor;
    private int lineCount;
    private int cursorLineNumber;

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

    public String getCurrentLineText() {
        if (lineCount == 0) {
            return null;
        }
        return cursor.text;
    }

    public void spliceIn(LineNode leftAnchor, LineNode rightAnchor,
                         LineNode firstNode, LineNode lastNode, int count) {
        firstNode.prev = leftAnchor;
        lastNode.next = rightAnchor;
        leftAnchor.next = firstNode;
        rightAnchor.prev = lastNode;
        lineCount += count;
    }

    public void spliceOut(LineNode leftAnchor, LineNode rightAnchor, int count) {
        leftAnchor.next = rightAnchor;
        rightAnchor.prev = leftAnchor;
        lineCount -= count;
    }

    public void restoreCursor(LineNode cursorNode, int knownLineNumber) {
        this.cursor = cursorNode;
        this.cursorLineNumber = knownLineNumber;
    }

    public boolean moveUp() {
        if (lineCount == 0 || cursor.prev == headSentinel) {
            return false;
        }
        cursor = cursor.prev;
        cursorLineNumber--;
        return true;
    }

    public boolean moveDown() {
        if (lineCount == 0 || cursor.next == tailSentinel) {
            return false;
        }
        cursor = cursor.next;
        cursorLineNumber++;
        return true;
    }

    public boolean moveTop() {
        if (lineCount == 0) {
            return false;
        }
        cursor = headSentinel.next;
        cursorLineNumber = 1;
        return true;
    }

    public boolean moveBottom() {
        if (lineCount == 0) {
            return false;
        }
        cursor = tailSentinel.prev;
        cursorLineNumber = lineCount;
        return true;
    }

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

    public void moveToLine(int targetLine) {
        cursor = getLineNodeAt(targetLine);
        cursorLineNumber = targetLine;
    }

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
