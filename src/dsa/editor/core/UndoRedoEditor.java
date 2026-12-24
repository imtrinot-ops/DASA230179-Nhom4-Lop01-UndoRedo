package dsa.editor.core;

import dsa.editor.ds.DoublyLinkedLineBuffer;
import dsa.editor.ds.LineNode;
import dsa.editor.history.ActionStack;
import dsa.editor.history.ActionType;
import dsa.editor.history.EditAction;

import java.io.IOException;

/**
 * Bo dieu phoi trung tam cua Trinh soan thao van ban theo dong co Undo/Redo.
 *
 * Dap ung 100% Chuc nang bat buoc:
 *   1. Luu van ban bang DSLK kep (DoublyLinkedLineBuffer), moi nut la 1 dong.
 *   2. Chen dong (truoc/sau), xoa dong, sua dong; di chuyen con tro dong (len/xuong/dau/cuoi/goto).
 *   3. Undo va Redo khong gioi han so buoc bang 2 ngan xep tu cai dat (undoStack & redoStack).
 *   4. Tim va thay the (dong hien tai / toan van ban); Mo va luu file .txt.
 *
 * Dap ung 100% 2 Yeu cau nang cao:
 *   5. Gop nhieu thao tac lien tiep thanh 1 buoc Undo:
 *      - Che do gom nhom chu dong: beginGroup(label) ... commitGroup()
 *      - Che do tu dong gop (Auto-Group): setAutoGroup(true) gop sua lien tiep cung 1 dong hoac chen lien tiep!
 *   6. Gioi han bo nho danh cho lich su thao tac: setHistoryMemoryLimit(maxBytes) (0 = khong gioi han).
 */
public class UndoRedoEditor {
    private final DoublyLinkedLineBuffer buffer;
    private final ActionStack undoStack;
    private final ActionStack redoStack;

    // Trang thai file hien tai
    private String currentFilePath;

    // Nang cao 1A: Gom nhom chu dong (BEGIN ... COMMIT) bang mang dong tu cai dat
    private boolean groupingActive;
    private String currentGroupLabel;
    private EditAction[] pendingGroupActions;
    private int pendingGroupCount;

    // Nang cao 1B: Che do tu dong gop cac thao tac lien tiep (Auto-Group / Coalescing)
    private boolean autoGroupEnabled;
    private boolean canCoalesceNext; // Bi ngat khi di chuyen con tro, Undo/Redo, hoac doi loai lenh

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

    // ==================== NANG CAO 2: GIOI HAN BO NHO LICH SU ====================

    /**
     * Dat gioi han bo nho (byte) cho lich su thao tac (0 = khong gioi han so buoc).
     */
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
        // Uu tien day lenh cu nhat o day undoStack trong O(1)
        while (undoStack.size() > 1 && getTotalHistoryMemoryBytes() > limit) {
            undoStack.evictOldest();
        }
        // Neu van vuot han muc do redoStack qua lon, day bot tu day redoStack
        while (redoStack.size() > 0 && getTotalHistoryMemoryBytes() > limit) {
            redoStack.evictOldest();
        }
    }

    // ==================== NANG CAO 1A: GOP THAO TAC CHU DONG (BEGIN..COMMIT) ====================

    /**
     * Bat dau mot phien gop nhieu thao tac lien tiep thanh 1 buoc Undo duy nhat.
     */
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

    /**
     * Ket thuc phien gop va day toan bo cac thao tac vua lam thanh 1 buoc Undo duy nhat!
     * Tra ve so thao tac da duoc gop.
     */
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

    // ==================== CHUC NANG BAT BUOC: CHEN, XOA, SUA DONG ====================

    /**
     * Chen 1 dong moi ngay SAU dong con tro hien tai (neu van ban rong -> thanh dong 1): O(1).
     */
    public void insertLineAfter(String text) {
        LineNode cursorBefore = buffer.getCursorNode();
        int lineBefore = buffer.getCursorLineNumber();

        LineNode left = cursorBefore;
        LineNode right = cursorBefore.next; // Khi rong: headSentinel.next == tailSentinel!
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

    /**
     * Chen 1 dong moi ngay TRUOC dong con tro hien tai (neu van ban rong -> thanh dong 1): O(1).
     */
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
        buffer.restoreCursor(newNode, lineBefore); // Dong moi chiem dung so thu tu lineBefore

        EditAction action = EditAction.forLineStructure(
                ActionType.INSERT_LINE, true,
                left, right, newNode, newNode, 1,
                cursorBefore, lineBefore,
                newNode, lineBefore,
                newNode.text
        );
        recordNewAction(action);
    }

    /**
     * Sua noi dung cua dong con tro hien tai: O(1).
     * Tra ve false neu van ban rong hoac noi dung moi trung khop noi dung cu.
     */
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

    /**
     * Xoa dong con tro hien tai: O(1).
     * Con tro sau khi xoa: uu tien chuyen xuong dong ke tiep; neu xoa dong cuoi thi lui len dong tren;
     * neu xoa dong duy nhat thi ve headSentinel (dong 0).
     */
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

    /**
     * Xoa toan bo cac dong trong van ban trong O(1) (van ho tro Undo khoi phuc O(1)).
     */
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

    // ==================== CHUC NANG BAT BUOC: DI CHUYEN CON TRO DONG ====================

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

    // ==================== CHUC NANG BAT BUOC: TIM VA THAY THE ====================

    public SearchMatchList find(String keyword) {
        return FindReplaceEngine.findAll(buffer, keyword);
    }

    /**
     * Thay the tat ca chuoi con 'target' bang 'replacement' tren DONG HIEN TAI (co Undo/Redo).
     * Tra ve so lan da thay the.
     */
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

    /**
     * Thay the tat ca chuoi con 'target' bang 'replacement' tren TOAN BO VAN BAN.
     * Gop tat ca cac dong bi thay doi thanh 1 buoc Undo (BATCH) duy nhat!
     * Tra ve tong so lan da thay the.
     */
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

    // ==================== CHUC NANG BAT BUOC: MO VA LUU FILE ====================

    /**
     * Mo file .txt, nap tung dong vao DSLK kep va khoi tao lai lich su Undo/Redo cho tai lieu moi.
     */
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

    /**
     * Luu toan bo cac dong hien tai ra file .txt (neu filePath rong thi luu vao currentFilePath).
     */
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

    // ==================== CHUC NANG BAT BUOC: UNDO & REDO ====================

    /**
     * Hoan tac thao tac gan nhat (Ctrl + Z): O(1) cho thao tac don, O(m) cho nhom m thao tac gop.
     */
    public boolean undo() {
        if (groupingActive) {
            commitGroup(); // Tu dong chot nhom dang do truoc khi Undo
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

    /**
     * Lam lai thao tac vua hoan tac (Ctrl + Y): O(1) cho thao tac don, O(m) cho nhom m thao tac gop.
     */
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
            // Dao nguoc theo thu tu NGUOC lai tu cuoi ve dau (LIFO)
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
            // Tai thuc thi theo thu tu XUOI tu dau den cuoi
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

    /**
     * Dua toan bo bo dem, 2 ngan xep va cai dat ve trang thai khoi tao (phuc vu DEMO).
     */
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

    // ==================== DIEU PHOI GHI LICH SU & TU DONG GOP ====================

    private void recordNewAction(EditAction action) {
        // Neu dang trong phien BEGIN ... COMMIT -> thu gom vao mang tam va xoa nhanh Redo cu
        if (groupingActive) {
            redoStack.clear();
            appendToPendingGroup(action);
            return;
        }

        // Neu dang bat che do tu dong gop (Auto-Group) -> thu gop vao dinh undoStack
        if (autoGroupEnabled && canCoalesceNext && !undoStack.isEmpty()) {
            EditAction top = undoStack.peek();

            // Truong hop 1: Sua lien tiep cung 1 dong -> gop truc tiep oldText goc voi newText moi!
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

            // Truong hop 2: Chen lien tiep nhieu dong -> gop thanh 1 BATCH("AUTO_INSERT")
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
        redoStack.clear(); // QUY TAC VANG: moi thao tac moi phai xoa sach nhanh Redo cu!
        enforceCombinedMemoryLimit();
    }
}
