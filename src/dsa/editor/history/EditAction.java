package dsa.editor.history;

import dsa.editor.ds.LineNode;

public class EditAction {
    public final ActionType type;
    public final boolean isInsertion;

    public final LineNode leftAnchor;
    public final LineNode rightAnchor;
    public final LineNode firstNode;
    public final LineNode lastNode;
    public final int lineCountDelta;

    public final LineNode targetNode;
    public final String oldText;
    public final String newText;

    public final String batchLabel;
    public final EditAction[] subActions;
    public final int subCount;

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
        long bytes = 96L;
        if (type == ActionType.EDIT_LINE) {
            bytes += 40L + 2L * (oldText != null ? oldText.length() : 0);
            bytes += 40L + 2L * (newText != null ? newText.length() : 0);
        } else if (type == ActionType.BATCH) {
            bytes += 24L + 8L * subCount;
            for (int i = 0; i < subCount; i++) {
                bytes += subActions[i].estimateMemoryBytes();
            }
        } else {

            if (lineCountDelta == 1 && firstNode != null) {
                bytes += firstNode.estimateMemoryBytes();
            } else if (firstNode != null && lastNode != null) {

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
