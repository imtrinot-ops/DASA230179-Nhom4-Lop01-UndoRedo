package dsa.editor.history;

import dsa.editor.ds.LineNode;

/**
 * Doi tuong luu tru thong tin cua 1 thao tac chinh sua (Command / Delta Pattern) cho van ban theo dong.
 *
 * Ho tro 3 nhom thao tac:
 *   1. Bien doi cau truc dong (INSERT_LINE, DELETE_LINE, CLEAR_ALL): luu cap nut neo (leftAnchor, rightAnchor)
 *      va doan nut [firstNode .. lastNode] -> Undo/Redo dat O(1) tuyet doi!
 *   2. Sua noi dung dong (EDIT_LINE): luu tham chieu targetNode + oldText + newText -> Undo/Redo dat O(1)!
 *   3. Gop nhieu thao tac lien tiep (BATCH): luu mang con subActions[] -> Undo duyet nguoc, Redo duyet xuoi!
 *
 * Dong thoi tinh uoc luong bo nho (estimateMemoryBytes) phuc vu tinh nang nang cao:
 * "Gioi han bo nho danh cho lich su thao tac".
 */
public class EditAction {
    public final ActionType type;
    public final boolean isInsertion; // true: INSERT_LINE; false: DELETE_LINE / CLEAR_ALL

    // Nhom 1: Bien doi cau truc dong (INSERT_LINE, DELETE_LINE, CLEAR_ALL)
    public final LineNode leftAnchor;
    public final LineNode rightAnchor;
    public final LineNode firstNode;
    public final LineNode lastNode;
    public final int lineCountDelta;

    // Nhom 2: Sua noi dung 1 dong (EDIT_LINE)
    public final LineNode targetNode;
    public final String oldText;
    public final String newText;

    // Nhom 3: Gop nhieu thao tac lien tiep thanh 1 buoc Undo (BATCH)
    public final String batchLabel;
    public final EditAction[] subActions;
    public final int subCount;

    // Trang thai con tro dong ngay TRUOC va ngay SAU thao tac de khoi phuc O(1)
    public final LineNode cursorBeforeNode;
    public final int cursorBeforeLine;
    public final LineNode cursorAfterNode;
    public final int cursorAfterLine;

    private final String previewText;
    private final long estimatedBytes;

    private EditAction(ActionType type,
                       boolean isInsertion,
                       LineNode leftAnchor,
                       LineNode rightAnchor,
                       LineNode firstNode,
                       LineNode lastNode,
                       int lineCountDelta,
                       LineNode targetNode,
                       String oldText,
                       String newText,
                       String batchLabel,
                       EditAction[] subActions,
                       int subCount,
                       LineNode cursorBeforeNode,
                       int cursorBeforeLine,
                       LineNode cursorAfterNode,
                       int cursorAfterLine,
                       String previewText) {
        this.type = type;
        this.isInsertion = isInsertion;
        this.leftAnchor = leftAnchor;
        this.rightAnchor = rightAnchor;
        this.firstNode = firstNode;
        this.lastNode = lastNode;
        this.lineCountDelta = lineCountDelta;
        this.targetNode = targetNode;
        this.oldText = oldText;
        this.newText = newText;
        this.batchLabel = batchLabel;
        this.subActions = subActions;
        this.subCount = subCount;
        this.cursorBeforeNode = cursorBeforeNode;
        this.cursorBeforeLine = cursorBeforeLine;
        this.cursorAfterNode = cursorAfterNode;
        this.cursorAfterLine = cursorAfterLine;
        this.previewText = (previewText == null) ? "" : previewText;
        this.estimatedBytes = computeEstimatedBytes();
    }

    /**
     * Tao EditAction cho cac thao tac them / xoa dong (INSERT_LINE, DELETE_LINE, CLEAR_ALL).
     */
    public static EditAction forLineStructure(ActionType type,
                                              boolean isInsertion,
                                              LineNode leftAnchor,
                                              LineNode rightAnchor,
                                              LineNode firstNode,
                                              LineNode lastNode,
                                              int lineCountDelta,
                                              LineNode cursorBeforeNode,
                                              int cursorBeforeLine,
                                              LineNode cursorAfterNode,
                                              int cursorAfterLine,
                                              String previewText) {
        return new EditAction(
                type, isInsertion,
                leftAnchor, rightAnchor, firstNode, lastNode, lineCountDelta,
                null, null, null,
                null, null, 0,
                cursorBeforeNode, cursorBeforeLine, cursorAfterNode, cursorAfterLine,
                previewText
        );
    }

    /**
     * Tao EditAction cho thao tac sua noi dung 1 dong (EDIT_LINE).
     */
    public static EditAction forLineEdit(LineNode targetNode,
                                         String oldText,
                                         String newText,
                                         int lineNumber) {
        return new EditAction(
                ActionType.EDIT_LINE, false,
                null, null, null, null, 0,
                targetNode, oldText, newText,
                null, null, 0,
                targetNode, lineNumber, targetNode, lineNumber,
                newText
        );
    }

    /**
     * Tao EditAction cho nhom nhieu thao tac lien tiep duoc gop thanh 1 buoc Undo (BATCH).
     */
    public static EditAction forBatch(String label, EditAction[] actions, int count) {
        EditAction[] copy = new EditAction[count];
        for (int i = 0; i < count; i++) {
            copy[i] = actions[i];
        }
        LineNode cBefore = (count > 0) ? copy[0].cursorBeforeNode : null;
        int lBefore = (count > 0) ? copy[0].cursorBeforeLine : 0;
        LineNode cAfter = (count > 0) ? copy[count - 1].cursorAfterNode : null;
        int lAfter = (count > 0) ? copy[count - 1].cursorAfterLine : 0;
        return new EditAction(
                ActionType.BATCH, false,
                null, null, null, null, 0,
                null, null, null,
                (label == null ? "GROUP" : label), copy, count,
                cBefore, lBefore, cAfter, lAfter,
                label
        );
    }

    private long computeEstimatedBytes() {
        long bytes = 96L; // Header + cac truong tham chieu co ban cua EditAction tren JVM 64-bit
        if (type == ActionType.EDIT_LINE) {
            bytes += 40L + 2L * (oldText != null ? oldText.length() : 0);
            bytes += 40L + 2L * (newText != null ? newText.length() : 0);
        } else if (type == ActionType.BATCH) {
            bytes += 24L + 8L * subCount;
            for (int i = 0; i < subCount; i++) {
                bytes += subActions[i].estimateMemoryBytes();
            }
        } else {
            // INSERT_LINE, DELETE_LINE, CLEAR_ALL: cong uoc luong chuoi cua cac dong bi tac dong
            if (lineCountDelta == 1 && firstNode != null) {
                bytes += firstNode.estimateMemoryBytes();
            } else if (firstNode != null && lastNode != null) {
                // Duyet doan dong trong CLEAR_ALL (chay 1 lan luc tao action)
                LineNode p = firstNode;
                int visited = 0;
                while (p != null && visited < lineCountDelta) {
                    bytes += p.estimateMemoryBytes();
                    if (p == lastNode) {
                        break;
                    }
                    p = p.next;
                    visited++;
                }
            }
        }
        return bytes;
    }

    public long estimateMemoryBytes() {
        return estimatedBytes;
    }

    public String describe() {
        if (type == ActionType.BATCH) {
            return "BATCH[" + batchLabel + " x" + subCount + "]";
        }
        if (type == ActionType.EDIT_LINE) {
            return "EDIT(L" + cursorBeforeLine + ":\"" + shorten(oldText) + "\"->\"" + shorten(newText) + "\")";
        }
        if (type == ActionType.CLEAR_ALL) {
            return "CLEAR_ALL(" + lineCountDelta + " dong)";
        }
        return type.name() + "(L" + (isInsertion ? cursorAfterLine : cursorBeforeLine)
                + ":\"" + shorten(previewText) + "\")";
    }

    private static String shorten(String s) {
        if (s == null) return "";
        if (s.length() <= 10) return s;
        return s.substring(0, 10) + "...";
    }
}
