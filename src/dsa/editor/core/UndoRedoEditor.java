package dsa.editor.core;

import dsa.editor.ds.DoublyLinkedLineBuffer;
import dsa.editor.ds.LineNode;
import dsa.editor.history.ActionStack;
import dsa.editor.history.ActionType;
import dsa.editor.history.EditAction;

import java.io.IOException;

public class UndoRedoEditor {
    private final DoublyLinkedLineBuffer buffer;
    private final ActionStack undoStack;
    private final ActionStack redoStack;

    private String currentFilePath;

    private boolean groupingActive;
    private String currentGroupLabel;
    private EditAction[] pendingGroupActions;
    private int pendingGroupCount;

    private boolean autoGroupEnabled;
    private boolean canCoalesceNext;

    public UndoRedoEditor() {
        this.buffer = new DoublyLinkedLineBuffer();
        this.undoStack = new ActionStack();
        this.redoStack = new ActionStack();
        this.currentFilePath = null;
        this.groupingActive = false;
        this.currentGroupLabel = null;
        this.pendingGroupActions = new EditAction[8];
        this.pendingGroupCount = 0;
        this.autoGroupEnabled = false;
        this.canCoalesceNext = false;
    }

    public DoublyLinkedLineBuffer getBuffer() {
        return buffer;
    }

    public ActionStack getUndoStack() {
        return undoStack;
    }

    public ActionStack getRedoStack() {
        return redoStack;
    }

    public String getCurrentFilePath() {
        return currentFilePath;
    }

    public boolean isGroupingActive() {
        return groupingActive;
    }

    public int getPendingGroupCount() {
        return pendingGroupCount;
    }

    public boolean isAutoGroupEnabled() {
        return autoGroupEnabled;
    }

    public void setAutoGroupEnabled(boolean enabled) {
        this.autoGroupEnabled = enabled;
        this.canCoalesceNext = false;
    }

    public void setHistoryMemoryLimit(long maxBytes) {
        undoStack.setMaxMemoryBytes(maxBytes);
        redoStack.setMaxMemoryBytes(maxBytes);
        enforceCombinedMemoryLimit();
    }

    public long getHistoryMemoryLimit() {
        return undoStack.getMaxMemoryBytes();
    }

    public long getTotalHistoryMemoryBytes() {
        return undoStack.getCurrentMemoryBytes() + redoStack.getCurrentMemoryBytes();
    }

    public int getEvictedHistoryCount() {
        return undoStack.getEvictedCount() + redoStack.getEvictedCount();
    }

    private void enforceCombinedMemoryLimit() {
        long limit = undoStack.getMaxMemoryBytes();
        if (limit <= 0) {
            return;
        }

        while (undoStack.size() > 1 && getTotalHistoryMemoryBytes() > limit) {
            undoStack.evictOldest();
        }

        while (redoStack.size() > 0 && getTotalHistoryMemoryBytes() > limit) {
            redoStack.evictOldest();
        }
    }

    public boolean beginGroup(String label) {
        if (groupingActive) {
            return false;
        }
        this.groupingActive = true;
        this.currentGroupLabel = (label == null || label.trim().length() == 0) ? "GROUP" : label.trim();
        this.pendingGroupCount = 0;
        this.canCoalesceNext = false;
        return true;
    }

    public int commitGroup() {
        if (!groupingActive) {
            return -1;
        }
        int count = pendingGroupCount;
        String label = currentGroupLabel;
        groupingActive = false;
        currentGroupLabel = null;

        if (count == 1) {
            EditAction single = pendingGroupActions[0];
            clearPendingGroupArray();
            pushUndoAndClearRedo(single);
        } else if (count > 1) {
            EditAction batch = EditAction.forBatch(label, pendingGroupActions, count);
            clearPendingGroupArray();
            pushUndoAndClearRedo(batch);
        } else {
            clearPendingGroupArray();
        }
        canCoalesceNext = false;
        return count;
    }

    private void appendToPendingGroup(EditAction action) {
        if (pendingGroupCount == pendingGroupActions.length) {
            EditAction[] bigger = new EditAction[pendingGroupActions.length * 2];
            for (int i = 0; i < pendingGroupCount; i++) {
                bigger[i] = pendingGroupActions[i];
            }
            pendingGroupActions = bigger;
        }
        pendingGroupActions[pendingGroupCount++] = action;
    }

    private void clearPendingGroupArray() {
        for (int i = 0; i < pendingGroupCount; i++) {
            pendingGroupActions[i] = null;
        }
        pendingGroupCount = 0;
    }

    public void insertLineAfter(String text) {
        LineNode cursorBefore = buffer.getCursorNode();
        int lineBefore = buffer.getCursorLineNumber();

        LineNode left = cursorBefore;
        LineNode right = cursorBefore.next;
        LineNode newNode = new LineNode(text);
        int lineAfter = lineBefore + 1;

        buffer.spliceIn(left, right, newNode, newNode, 1);
        buffer.restoreCursor(newNode, lineAfter);

        EditAction action = EditAction.forLineStructure(
                ActionType.INSERT_LINE, true,
                left, right, newNode, newNode, 1,
                cursorBefore, lineBefore,
                newNode, lineAfter,
                newNode.text
        );
        recordNewAction(action);
    }

    public void insertLineBefore(String text) {
        if (buffer.isEmpty()) {
            insertLineAfter(text);
            return;
        }
        LineNode cursorBefore = buffer.getCursorNode();
        int lineBefore = buffer.getCursorLineNumber();

        LineNode left = cursorBefore.prev;
        LineNode right = cursorBefore;
        LineNode newNode = new LineNode(text);

        buffer.spliceIn(left, right, newNode, newNode, 1);
        buffer.restoreCursor(newNode, lineBefore);

        EditAction action = EditAction.forLineStructure(
                ActionType.INSERT_LINE, true,
                left, right, newNode, newNode, 1,
                cursorBefore, lineBefore,
                newNode, lineBefore,
                newNode.text
        );
        recordNewAction(action);
    }

    public boolean editCurrentLine(String newText) {
        if (buffer.isEmpty()) {
            return false;
        }
        String safeNew = (newText == null) ? "" : newText;
        LineNode target = buffer.getCursorNode();
        String oldText = target.text;
        if (oldText.equals(safeNew)) {
            return false;
        }
        int lineNum = buffer.getCursorLineNumber();
        target.text = safeNew;

        EditAction action = EditAction.forLineEdit(target, oldText, safeNew, lineNum);
        recordNewAction(action);
        return true;
    }

    public boolean deleteCurrentLine() {
        if (buffer.isEmpty()) {
            return false;
        }
        LineNode deleted = buffer.getCursorNode();
        int lineBefore = buffer.getCursorLineNumber();
        LineNode left = deleted.prev;
        LineNode right = deleted.next;

        buffer.spliceOut(left, right, 1);

        LineNode cursorAfter;
        int lineAfter;
        if (buffer.isEmpty()) {
            cursorAfter = buffer.getHeadSentinel();
            lineAfter = 0;
        } else if (right != buffer.getTailSentinel()) {
            cursorAfter = right;
            lineAfter = lineBefore;
        } else {
            cursorAfter = left;
            lineAfter = lineBefore - 1;
        }
        buffer.restoreCursor(cursorAfter, lineAfter);

        EditAction action = EditAction.forLineStructure(
                ActionType.DELETE_LINE, false,
                left, right, deleted, deleted, 1,
                deleted, lineBefore,
                cursorAfter, lineAfter,
                deleted.text
        );
        recordNewAction(action);
        return true;
    }

    public boolean clearAll() {
        if (buffer.isEmpty()) {
            return false;
        }
        LineNode head = buffer.getHeadSentinel();
        LineNode tail = buffer.getTailSentinel();
        LineNode first = head.next;
        LineNode last = tail.prev;
        int totalLines = buffer.getLineCount();

        LineNode cursorBefore = buffer.getCursorNode();
        int lineBefore = buffer.getCursorLineNumber();

        buffer.spliceOut(head, tail, totalLines);
        buffer.restoreCursor(head, 0);

        EditAction action = EditAction.forLineStructure(
                ActionType.CLEAR_ALL, false,
                head, tail, first, last, totalLines,
                cursorBefore, lineBefore,
                head, 0,
                totalLines + " dong"
        );
        recordNewAction(action);
        return true;
    }

    public boolean moveUp() {
        canCoalesceNext = false;
        return buffer.moveUp();
    }

    public boolean moveDown() {
        canCoalesceNext = false;
        return buffer.moveDown();
    }

    public boolean moveTop() {
        canCoalesceNext = false;
        return buffer.moveTop();
    }

    public boolean moveBottom() {
        canCoalesceNext = false;
        return buffer.moveBottom();
    }

    public void moveToLine(int targetLine) {
        canCoalesceNext = false;
        buffer.moveToLine(targetLine);
    }

    public SearchMatchList find(String keyword) {
        return FindReplaceEngine.findAll(buffer, keyword);
    }

    public int replaceInCurrentLine(String target, String replacement) {
        if (buffer.isEmpty() || target == null || target.length() == 0) {
            return 0;
        }
        LineNode current = buffer.getCursorNode();
        int occurrences = FindReplaceEngine.countNonOverlapping(current.text, target);
        if (occurrences == 0) {
            return 0;
        }
        String replaced = FindReplaceEngine.replaceAllInLine(current.text, target, replacement);
        if (replaced.equals(current.text)) {
            return 0;
        }
        editCurrentLine(replaced);
        return occurrences;
    }

    public int replaceAll(String target, String replacement) {
        if (buffer.isEmpty() || target == null || target.length() == 0) {
            return 0;
        }
        EditAction[] edits = new EditAction[8];
        int editCount = 0;
        int totalReplacements = 0;

        int lineNum = 1;
        for (LineNode p = buffer.getHeadSentinel().next; p != buffer.getTailSentinel(); p = p.next) {
            int countInLine = FindReplaceEngine.countNonOverlapping(p.text, target);
            if (countInLine > 0) {
                String oldText = p.text;
                String newText = FindReplaceEngine.replaceAllInLine(oldText, target, replacement);
                if (!oldText.equals(newText)) {
                    p.text = newText;
                    totalReplacements += countInLine;
                    if (editCount == edits.length) {
                        EditAction[] bigger = new EditAction[edits.length * 2];
                        for (int i = 0; i < editCount; i++) {
                            bigger[i] = edits[i];
                        }
                        edits = bigger;
                    }
                    edits[editCount++] = EditAction.forLineEdit(p, oldText, newText, lineNum);
                }
            }
            lineNum++;
        }

        if (editCount == 1) {
            recordNewAction(edits[0]);
        } else if (editCount > 1) {
            EditAction batch = EditAction.forBatch("REPLACE_ALL", edits, editCount);
            recordNewAction(batch);
        }
        canCoalesceNext = false;
        return totalReplacements;
    }

    public int openFile(String filePath) throws IOException {
        int linesLoaded = FileStorage.loadIntoBuffer(filePath, buffer);
        this.currentFilePath = filePath;
        this.undoStack.clear();
        this.redoStack.clear();
        this.groupingActive = false;
        this.currentGroupLabel = null;
        clearPendingGroupArray();
        this.canCoalesceNext = false;
        return linesLoaded;
    }

    public int saveFile(String filePath) throws IOException {
        String targetPath = (filePath == null || filePath.trim().length() == 0)
                ? currentFilePath
                : filePath.trim();
        if (targetPath == null || targetPath.length() == 0) {
            throw new IOException("Chua co duong dan file de luu! Hay dung: SAVE <duong_dan_file>");
        }
        int saved = FileStorage.saveFromBuffer(targetPath, buffer);
        this.currentFilePath = targetPath;
        return saved;
    }

    public boolean undo() {
        if (groupingActive) {
            commitGroup();
        }
        if (undoStack.isEmpty()) {
            return false;
        }
        EditAction action = undoStack.pop();
        applyUndo(action);
        redoStack.push(action);
        canCoalesceNext = false;
        return true;
    }

    public boolean redo() {
        if (groupingActive) {
            commitGroup();
        }
        if (redoStack.isEmpty()) {
            return false;
        }
        EditAction action = redoStack.pop();
        applyRedo(action);
        undoStack.push(action);
        canCoalesceNext = false;
        return true;
    }

    private void applyUndo(EditAction action) {
        if (action.type == ActionType.BATCH) {

            for (int i = action.subCount - 1; i >= 0; i--) {
                applyUndo(action.subActions[i]);
            }
            return;
        }
        if (action.type == ActionType.EDIT_LINE) {
            action.targetNode.text = action.oldText;
            buffer.restoreCursor(action.cursorBeforeNode, action.cursorBeforeLine);
            return;
        }
        if (action.isInsertion) {
            buffer.spliceOut(action.leftAnchor, action.rightAnchor, action.lineCountDelta);
        } else {
            buffer.spliceIn(action.leftAnchor, action.rightAnchor,
                    action.firstNode, action.lastNode, action.lineCountDelta);
        }
        buffer.restoreCursor(action.cursorBeforeNode, action.cursorBeforeLine);
    }

    private void applyRedo(EditAction action) {
        if (action.type == ActionType.BATCH) {

            for (int i = 0; i < action.subCount; i++) {
                applyRedo(action.subActions[i]);
            }
            return;
        }
        if (action.type == ActionType.EDIT_LINE) {
            action.targetNode.text = action.newText;
            buffer.restoreCursor(action.cursorAfterNode, action.cursorAfterLine);
            return;
        }
        if (action.isInsertion) {
            buffer.spliceIn(action.leftAnchor, action.rightAnchor,
                    action.firstNode, action.lastNode, action.lineCountDelta);
        } else {
            buffer.spliceOut(action.leftAnchor, action.rightAnchor, action.lineCountDelta);
        }
        buffer.restoreCursor(action.cursorAfterNode, action.cursorAfterLine);
    }

    public void resetAll() {
        if (!buffer.isEmpty()) {
            buffer.spliceOut(buffer.getHeadSentinel(), buffer.getTailSentinel(), buffer.getLineCount());
        }
        buffer.restoreCursor(buffer.getHeadSentinel(), 0);
        undoStack.clear();
        redoStack.clear();
        undoStack.resetEvictedCount();
        redoStack.resetEvictedCount();
        undoStack.setMaxMemoryBytes(0);
        redoStack.setMaxMemoryBytes(0);
        currentFilePath = null;
        groupingActive = false;
        currentGroupLabel = null;
        clearPendingGroupArray();
        autoGroupEnabled = false;
        canCoalesceNext = false;
    }

    private void recordNewAction(EditAction action) {

        if (groupingActive) {
            redoStack.clear();
            appendToPendingGroup(action);
            return;
        }

        if (autoGroupEnabled && canCoalesceNext && !undoStack.isEmpty()) {
            EditAction top = undoStack.peek();

            if (action.type == ActionType.EDIT_LINE
                    && top.type == ActionType.EDIT_LINE
                    && top.targetNode == action.targetNode) {
                EditAction merged = EditAction.forLineEdit(
                        top.targetNode, top.oldText, action.newText, top.cursorBeforeLine
                );
                undoStack.replaceTop(merged);
                redoStack.clear();
                canCoalesceNext = true;
                return;
            }

            if (action.type == ActionType.INSERT_LINE) {
                if (top.type == ActionType.INSERT_LINE) {
                    EditAction[] pair = new EditAction[]{top, action};
                    undoStack.replaceTop(EditAction.forBatch("AUTO_INSERT", pair, 2));
                    redoStack.clear();
                    canCoalesceNext = true;
                    return;
                }
                if (top.type == ActionType.BATCH && "AUTO_INSERT".equals(top.batchLabel)) {
                    EditAction[] expanded = new EditAction[top.subCount + 1];
                    for (int i = 0; i < top.subCount; i++) {
                        expanded[i] = top.subActions[i];
                    }
                    expanded[top.subCount] = action;
                    undoStack.replaceTop(EditAction.forBatch("AUTO_INSERT", expanded, top.subCount + 1));
                    redoStack.clear();
                    canCoalesceNext = true;
                    return;
                }
            }
        }

        pushUndoAndClearRedo(action);
        canCoalesceNext = (action.type == ActionType.EDIT_LINE || action.type == ActionType.INSERT_LINE);
    }

    private void pushUndoAndClearRedo(EditAction action) {
        undoStack.push(action);
        redoStack.clear();
        enforceCombinedMemoryLimit();
    }
}
