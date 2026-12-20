package dsa.editor.core;

import dsa.editor.ds.CharNode;
import dsa.editor.ds.DoublyLinkedTextBuffer;
import dsa.editor.history.ActionStack;
import dsa.editor.history.ActionType;
import dsa.editor.history.EditAction;

/**
 * Bo dieu phoi trung tam cua Trinh soan thao co Undo/Redo.
 * Ket noi:
 * 1. DoublyLinkedTextBuffer (Danh sach lien ket kep 2 nut canh + Con tro soan thao)
 * 2. undoStack (Ngan xep luu cac thao tac da thuc hien)
 * 3. redoStack (Ngan xep luu cac thao tac vua Undo de co the lam lai)
 *
 * QUY TAC VANG CUA UNDO / REDO:
 * - Moi thao tac bien doi van ban moi (go chu, xoa, clear) -> push vao undoStack VA clear() sach redoStack!
 * - Thao tac di chuyen con tro (Left/Right/Home/End) KHONG lam thay doi noi dung van ban -> KHONG dua vao Stack.
 * - Undo: pop tu undoStack -> dao nguoc phep noi con tro trong O(1) -> push sang redoStack.
 * - Redo: pop tu redoStack -> tai thuc thi phep noi con tro trong O(1) -> push nguoc ve undoStack.
 */
public class UndoRedoEditor {
    private final DoublyLinkedTextBuffer buffer;
    private final ActionStack undoStack;
    private final ActionStack redoStack;

    public UndoRedoEditor() {
        this.buffer = new DoublyLinkedTextBuffer();
        this.undoStack = new ActionStack();
        this.redoStack = new ActionStack();
    }

    public DoublyLinkedTextBuffer getBuffer() {
        return buffer;
    }

    public ActionStack getUndoStack() {
        return undoStack;
    }

    public ActionStack getRedoStack() {
        return redoStack;
    }

    /**
     * Go 1 ky tu tai vi tri con tro hien tai: O(1).
     */
    public void insertChar(char ch) {
        CharNode right = buffer.getCursorNode();
        CharNode left = right.prev;
        int idxBefore = buffer.getCursorIndex();

        CharNode node = new CharNode(ch);
        buffer.spliceIn(left, right, node, node, 1);
        int idxAfter = idxBefore + 1;
        buffer.restoreCursor(right, idxAfter);

        EditAction action = new EditAction(
                ActionType.INSERT_CHAR,
                true,
                left, right,
                node, node, 1,
                right, idxBefore,
                right, idxAfter,
                String.valueOf(ch)
        );
        recordNewAction(action);
    }

    /**
     * Chen mot chuoi van ban (vi du go 1 cum tu hoac Paste) tai con tro:
     * Tao chuoi lien ket kep con O(k), noi vao danh sach chinh trong O(1).
     * Dac biet: Khi Undo hoac Redo thao tac nay, chi mat O(1) (4 phep gan con tro)!
     */
    public void insertText(String text) {
        if (text == null || text.length() == 0) {
            return;
        }
        if (text.length() == 1) {
            insertChar(text.charAt(0));
            return;
        }

        int k = text.length();
        CharNode first = new CharNode(text.charAt(0));
        CharNode prev = first;
        for (int i = 1; i < k; i++) {
            CharNode curr = new CharNode(text.charAt(i));
            prev.next = curr;
            curr.prev = prev;
            prev = curr;
        }
        CharNode last = prev;

        CharNode right = buffer.getCursorNode();
        CharNode left = right.prev;
        int idxBefore = buffer.getCursorIndex();
        int idxAfter = idxBefore + k;

        buffer.spliceIn(left, right, first, last, k);
        buffer.restoreCursor(right, idxAfter);

        EditAction action = new EditAction(
                ActionType.INSERT_TEXT,
                true,
                left, right,
                first, last, k,
                right, idxBefore,
                right, idxAfter,
                text
        );
        recordNewAction(action);
    }

    /**
     * Nhan phim Backspace (xoa 1 ky tu ngay ben trai con tro): O(1).
     */
    public boolean backspace() {
        CharNode right = buffer.getCursorNode();
        if (right.prev == buffer.getHeadSentinel()) {
            return false; // Con tro dang o dau van ban
        }

        CharNode deleted = right.prev;
        CharNode left = deleted.prev;
        int idxBefore = buffer.getCursorIndex();
        int idxAfter = idxBefore - 1;

        buffer.spliceOut(left, right, 1);
        buffer.restoreCursor(right, idxAfter);

        EditAction action = new EditAction(
                ActionType.DELETE_LEFT,
                false,
                left, right,
                deleted, deleted, 1,
                right, idxBefore,
                right, idxAfter,
                String.valueOf(deleted.ch)
        );
        recordNewAction(action);
        return true;
    }

    /**
     * Nhan phim Delete (xoa 1 ky tu ngay ben phai con tro): O(1).
     */
    public boolean deleteRight() {
        CharNode deleted = buffer.getCursorNode();
        if (deleted == buffer.getTailSentinel()) {
            return false; // Con tro dang o cuoi van ban
        }

        CharNode left = deleted.prev;
        CharNode right = deleted.next;
        int idx = buffer.getCursorIndex();

        buffer.spliceOut(left, right, 1);
        buffer.restoreCursor(right, idx); // Con tro chuyen sang nut ke tiep, chi so giu nguyen

        EditAction action = new EditAction(
                ActionType.DELETE_RIGHT,
                false,
                left, right,
                deleted, deleted, 1,
                deleted, idx, // Truoc khi xoa, cursor dang dung ngay tai nut deleted!
                right, idx,   // Sau khi xoa, cursor dung tai nut right!
                String.valueOf(deleted.ch)
        );
        recordNewAction(action);
        return true;
    }

    /**
     * Xoa toan bo van ban hien tai trong O(1) va van ho tro Undo khoi phuc toan bo trong O(1)!
     */
    public boolean clearAll() {
        if (buffer.isEmpty()) {
            return false;
        }
        CharNode head = buffer.getHeadSentinel();
        CharNode tail = buffer.getTailSentinel();
        CharNode first = head.next;
        CharNode last = tail.prev;
        int totalCount = buffer.size();

        CharNode cursorBefore = buffer.getCursorNode();
        int idxBefore = buffer.getCursorIndex();
        String preview = buffer.toPlainText();

        buffer.spliceOut(head, tail, totalCount);
        buffer.restoreCursor(tail, 0);

        EditAction action = new EditAction(
                ActionType.CLEAR_ALL,
                false,
                head, tail,
                first, last, totalCount,
                cursorBefore, idxBefore,
                tail, 0,
                preview
        );
        recordNewAction(action);
        return true;
    }

    /**
     * Hoan tac thao tac gan nhat (Ctrl + Z): O(1) TUYET DOI!
     */
    public boolean undo() {
        if (undoStack.isEmpty()) {
            return false;
        }
        EditAction action = undoStack.pop();
        if (action.isInsertion) {
            // Dao nguoc cua THEM la TACH RA
            buffer.spliceOut(action.leftAnchor, action.rightAnchor, action.count);
        } else {
            // Dao nguoc cua XOA la NOI LAI vao giua 2 nut neo cu
            buffer.spliceIn(action.leftAnchor, action.rightAnchor,
                    action.firstNode, action.lastNode, action.count);
        }
        buffer.restoreCursor(action.cursorBeforeNode, action.cursorIndexBefore);
        redoStack.push(action);
        return true;
    }

    /**
     * Lam lai thao tac vua hoan tac (Ctrl + Y): O(1) TUYET DOI!
     */
    public boolean redo() {
        if (redoStack.isEmpty()) {
            return false;
        }
        EditAction action = redoStack.pop();
        if (action.isInsertion) {
            // Tai thuc thi THEM
            buffer.spliceIn(action.leftAnchor, action.rightAnchor,
                    action.firstNode, action.lastNode, action.count);
        } else {
            // Tai thuc thi XOA
            buffer.spliceOut(action.leftAnchor, action.rightAnchor, action.count);
        }
        buffer.restoreCursor(action.cursorAfterNode, action.cursorIndexAfter);
        undoStack.push(action);
        return true;
    }

    // --- Cac thao tac di chuyen con tro & tim kiem ---
    public boolean moveLeft() { return buffer.moveLeft(); }
    public boolean moveRight() { return buffer.moveRight(); }
    public void moveHome() { buffer.moveHome(); }
    public void moveEnd() { buffer.moveEnd(); }
    public void moveToIndex(int index) { buffer.moveCursorToIndex(index); }
    public IntArray search(String keyword) { return TextSearchEngine.findAllOccurrences(buffer, keyword); }

    /**
     * Dua toan bo bo dem va 2 ngan xep ve trang thai khoi tao ban dau (phuc vu che do DEMO).
     */
    public void resetAll() {
        if (!buffer.isEmpty()) {
            buffer.spliceOut(buffer.getHeadSentinel(), buffer.getTailSentinel(), buffer.size());
            buffer.restoreCursor(buffer.getTailSentinel(), 0);
        }
        undoStack.clear();
        redoStack.clear();
    }

    private void recordNewAction(EditAction action) {
        undoStack.push(action);
        redoStack.clear(); // QUAN TRONG: Moi khi co thao tac chinh sua moi, nhanh Redo cu bi xoa bo!
    }
}
