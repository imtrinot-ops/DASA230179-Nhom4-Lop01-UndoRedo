package dsa.editor.history;

/**
 * Cac loai thao tac bien doi van ban (theo tung dong) co the Undo / Redo.
 */
public enum ActionType {
    INSERT_LINE,  // Chen 1 dong moi (truoc hoac sau con tro dong)
    DELETE_LINE,  // Xoa dong hien tai
    EDIT_LINE,    // Sua noi dung dong hien tai
    CLEAR_ALL,    // Xoa toan bo cac dong trong van ban
    BATCH         // Gop nhieu thao tac lien tiep thanh 1 buoc Undo (Replace All, BEGIN..COMMIT, Auto-Group)
}
