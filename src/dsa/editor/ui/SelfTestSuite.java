package dsa.editor.ui;

import dsa.editor.core.SearchMatchList;
import dsa.editor.core.UndoRedoEditor;

import java.io.File;
import java.io.IOException;

/**
 * Bo kiem thu tu dong 16 Test Cases + Stress Benchmark 50.000 dong.
 * Kiem chung 100% cac chuc nang bat buoc va ca 2 yeu cau nang cao cua de tai #6!
 */
public class SelfTestSuite {
    private static int passed = 0;
    private static int failed = 0;

    private static void check(String testName, boolean condition, String detail) {
        if (condition) {
            passed++;
            System.out.println("  [PASS] " + testName);
        } else {
            failed++;
            System.out.println("  [FAIL] " + testName + " -> " + detail);
        }
    }

    public static void main(String[] args) throws IOException {
        System.out.println("=== CHAY BO KIEM THU TU DONG (16 TEST CASES) & BENCHMARK HIEU NANG ===");

        // TC01: Khoi tao rong & kiem tra bien an toan
        UndoRedoEditor ed = new UndoRedoEditor();
        check("TC01 - Khoi tao rong & cac thao tac bien an toan",
                ed.getBuffer().isEmpty()
                        && ed.getBuffer().getCursorLineNumber() == 0
                        && !ed.deleteCurrentLine()
                        && !ed.editCurrentLine("abc")
                        && !ed.moveUp()
                        && !ed.moveDown()
                        && !ed.moveTop()
                        && !ed.moveBottom()
                        && !ed.undo()
                        && !ed.redo(),
                "Trang thai khoi tao rong khong hop le");

        // TC02: Chen dong sau/truoc & bat bien con tro dong 1-based
        ed.insertLineAfter("Dong 1");
        ed.insertLineAfter("Dong 3");
        ed.insertLineBefore("Dong 2");
        check("TC02 - Chen dong sau/truoc & vi tri con tro dong",
                ed.getBuffer().getLineCount() == 3
                        && ed.getBuffer().getCursorLineNumber() == 2
                        && "Dong 2".equals(ed.getBuffer().getCurrentLineText())
                        && "Dong 1\nDong 2\nDong 3".equals(ed.getBuffer().toPlainText()),
                ed.getBuffer().toPlainText());

        // TC03: Di chuyen con tro dong (UP, DOWN, TOP, BOT, GOTO 2 dau)
        ed.moveUp();
        boolean atLine1 = ed.getBuffer().getCursorLineNumber() == 1 && !ed.moveUp();
        ed.moveBottom();
        boolean atLine3 = ed.getBuffer().getCursorLineNumber() == 3 && !ed.moveDown();
        ed.moveToLine(2);
        boolean atLine2 = ed.getBuffer().getCursorLineNumber() == 2 && "Dong 2".equals(ed.getBuffer().getCurrentLineText());
        check("TC03 - Di chuyen con tro dong UP/DOWN/TOP/BOT/GOTO",
                atLine1 && atLine3 && atLine2,
                "cursorLine=" + ed.getBuffer().getCursorLineNumber());

        // TC04: Sua noi dung dong + Undo/Redo khoi phuc dung oldText/newText
        ed.editCurrentLine("Dong 2 (da sua)");
        boolean editedOk = "Dong 2 (da sua)".equals(ed.getBuffer().getCurrentLineText());
        ed.undo();
        boolean undoEditOk = "Dong 2".equals(ed.getBuffer().getCurrentLineText());
        ed.redo();
        boolean redoEditOk = "Dong 2 (da sua)".equals(ed.getBuffer().getCurrentLineText());
        check("TC04 - Sua dong hien tai & Undo/Redo O(1)",
                editedOk && undoEditOk && redoEditOk,
                ed.getBuffer().toPlainText());

        // TC05: Xoa dong giua, xoa dong cuoi & Undo/Redo khoi phuc chinh xac con tro
        ed.deleteCurrentLine(); // Xoa Dong 2 -> con Dong 1, Dong 3; con tro xuong Dong 3 (line 2)
        boolean afterDelMid = ed.getBuffer().getLineCount() == 2
                && ed.getBuffer().getCursorLineNumber() == 2
                && "Dong 3".equals(ed.getBuffer().getCurrentLineText());
        ed.deleteCurrentLine(); // Xoa Dong 3 (dong cuoi) -> con Dong 1 (line 1)
        boolean afterDelLast = ed.getBuffer().getLineCount() == 1
                && ed.getBuffer().getCursorLineNumber() == 1
                && "Dong 1".equals(ed.getBuffer().getCurrentLineText());
        ed.undo(); // Khoi phuc Dong 3
        ed.undo(); // Khoi phuc Dong 2 (da sua)
        boolean afterUndoBoth = ed.getBuffer().getLineCount() == 3
                && ed.getBuffer().getCursorLineNumber() == 2
                && "Dong 1\nDong 2 (da sua)\nDong 3".equals(ed.getBuffer().toPlainText());
        check("TC05 - Xoa dong giua/cuoi & Undo khoi phuc dung vi tri con tro",
                afterDelMid && afterDelLast && afterUndoBoth,
                ed.getBuffer().toPlainText());

        // TC06: Undo toan bo ve rong & Redo toan bo khoi phuc 100%
        while (ed.undo()) { /* undo het */ }
        boolean emptyAfterUndo = ed.getBuffer().isEmpty() && ed.getBuffer().getCursorLineNumber() == 0;
        while (ed.redo()) { /* redo het */ }
        boolean restoredAfterRedo = ed.getBuffer().getLineCount() == 1
                && "Dong 1".equals(ed.getBuffer().toPlainText());
        check("TC06 - Undo toan bo ve rong & Redo toan bo khoi phuc 100%",
                emptyAfterUndo && restoredAfterRedo,
                ed.getBuffer().toPlainText());

        // TC07: Quy tac xoa sach redoStack khi phat sinh thao tac sua moi
        ed.undo(); // quay ve 2 dong, redoStack co 1 lenh
        ed.insertLineAfter("Nhanh moi");
        check("TC07 - Chinh sua moi tu dong xoa sach redoStack",
                ed.getRedoStack().isEmpty() && ed.getBuffer().getLineCount() == 3,
                "redoSize=" + ed.getRedoStack().size());

        // TC08: Clear All & Undo Clear All khoi phuc toan bo trong O(1)
        String beforeClear = ed.getBuffer().toPlainText();
        ed.clearAll();
        boolean clearedOk = ed.getBuffer().isEmpty() && ed.getBuffer().getCursorLineNumber() == 0;
        ed.undo();
        boolean unclearedOk = beforeClear.equals(ed.getBuffer().toPlainText());
        check("TC08 - Clear All va Undo Clear All khoi phuc O(1)",
                clearedOk && unclearedOk,
                ed.getBuffer().toPlainText());

        // TC09: Tim kiem (FIND) tren nhieu dong, ke ca xuat hien nhieu lan tren 1 dong
        UndoRedoEditor fr = new UndoRedoEditor();
        fr.insertLineAfter("DSA rat hay va DSA rat quan trong");
        fr.insertLineAfter("Hoc lap trinh Java");
        fr.insertLineAfter("Do an mon DSA nhom 4");
        SearchMatchList matches = fr.find("DSA");
        check("TC09 - Tim kiem tu khoa tra ve dung cap (Dong, Cot)",
                matches.size() == 3
                        && matches.getLineNumber(0) == 1 && matches.getColIndex(0) == 0
                        && matches.getLineNumber(1) == 1 && matches.getColIndex(1) == 15
                        && matches.getLineNumber(2) == 3 && matches.getColIndex(2) == 10,
                "matchCount=" + matches.size());

        // TC10: Thay the dong hien tai (REP) & Thay the toan van ban (REPALL) + Undo 1 buoc!
        fr.moveTop();
        int repLine = fr.replaceInCurrentLine("rat", "cuc");
        boolean repLineOk = repLine == 2
                && "DSA cuc hay va DSA cuc quan trong".equals(fr.getBuffer().getCurrentLineText());
        int repAll = fr.replaceAll("DSA", "CTDL");
        boolean repAllOk = repAll == 3
                && "CTDL cuc hay va CTDL cuc quan trong\nHoc lap trinh Java\nDo an mon CTDL nhom 4"
                .equals(fr.getBuffer().toPlainText());
        fr.undo(); // Chi 1 lan Undo phai hoan tac CA dong 1 va dong 3!
        boolean undoRepAllOk = "DSA cuc hay va DSA cuc quan trong\nHoc lap trinh Java\nDo an mon DSA nhom 4"
                .equals(fr.getBuffer().toPlainText());
        check("TC10 - Thay the dong hien tai & Thay the toan van ban (1 buoc Undo)",
                repLineOk && repAllOk && undoRepAllOk,
                fr.getBuffer().toPlainText());

        // TC11: Mo va Luu file .txt (UTF-8 tieng Viet)
        File tmpFile = File.createTempFile("dsa_editor_test_", ".txt");
        tmpFile.deleteOnExit();
        UndoRedoEditor ioEd = new UndoRedoEditor();
        ioEd.insertLineAfter("Xin chào thầy Lê Quang Thái");
        ioEd.insertLineAfter("Đề tài #6: Trình soạn thảo Undo/Redo");
        ioEd.insertLineAfter("");
        ioEd.insertLineAfter("Nhóm 4 - Lớp 01");
        int savedLines = ioEd.saveFile(tmpFile.getAbsolutePath());

        UndoRedoEditor ioReader = new UndoRedoEditor();
        int loadedLines = ioReader.openFile(tmpFile.getAbsolutePath());
        check("TC11 - Luu va Mo file van ban UTF-8 chinh xac 100%",
                savedLines == 4 && loadedLines == 4
                        && ioEd.getBuffer().toPlainText().equals(ioReader.getBuffer().toPlainText())
                        && ioReader.getUndoStack().isEmpty(),
                "saved=" + savedLines + ", loaded=" + loadedLines);

        // TC12 [NANG CAO 1A]: Gop nhieu thao tac lien tiep chu dong (BEGIN .. COMMIT)
        UndoRedoEditor grp = new UndoRedoEditor();
        grp.insertLineAfter("Goc");
        grp.beginGroup("SOAN_DOAN_VAN");
        grp.insertLineAfter("Cau 1");
        grp.insertLineAfter("Cau 2");
        grp.editCurrentLine("Cau 2 da chinh sua");
        grp.insertLineAfter("Cau 3");
        int groupedCount = grp.commitGroup();
        boolean beforeGrpUndo = grp.getBuffer().getLineCount() == 4 && grp.getUndoStack().size() == 2;
        grp.undo(); // 1 buoc Undo phai xoa sach ca 4 thao tac trong nhom!
        boolean afterGrpUndo = "Goc".equals(grp.getBuffer().toPlainText()) && grp.getBuffer().getLineCount() == 1;
        grp.redo(); // 1 buoc Redo phai tai tao lai toan bo!
        boolean afterGrpRedo = "Goc\nCau 1\nCau 2 da chinh sua\nCau 3".equals(grp.getBuffer().toPlainText());
        check("TC12 [Nang cao 1A] - Gop thao tac chu dong BEGIN..COMMIT thanh 1 buoc Undo/Redo",
                groupedCount == 4 && beforeGrpUndo && afterGrpUndo && afterGrpRedo,
                grp.getBuffer().toPlainText());

        // TC13 [NANG CAO 1B]: Tu dong gop thao tac lien tiep (Auto-Group / Coalescing)
        UndoRedoEditor auto = new UndoRedoEditor();
        auto.setAutoGroupEnabled(true);
        auto.insertLineAfter("A");
        auto.insertLineAfter("B");
        auto.insertLineAfter("C"); // 3 lenh chen lien tiep -> gop thanh 1 buoc!
        boolean coalescedInserts = auto.getUndoStack().size() == 1;
        auto.editCurrentLine("C1");
        auto.editCurrentLine("C2");
        auto.editCurrentLine("C3"); // 3 lenh sua lien tiep cung dong 3 -> gop thanh 1 buoc!
        boolean coalescedEdits = auto.getUndoStack().size() == 2;
        auto.undo(); // 1 buoc Undo quay thang C3 -> C!
        boolean undoEditJump = "C".equals(auto.getBuffer().getCurrentLineText());
        auto.undo(); // 1 buoc Undo nua xoa sach ca A, B, C!
        boolean undoInsertAll = auto.getBuffer().isEmpty();
        check("TC13 [Nang cao 1B] - Tu dong gop (Auto-Group) chen lien tiep & sua lien tiep cung 1 dong",
                coalescedInserts && coalescedEdits && undoEditJump && undoInsertAll,
                "undoSize=" + auto.getUndoStack().size() + ", text=" + auto.getBuffer().toPlainText());

        // TC14 [NANG CAO 2]: Gioi han bo nho lich su thao tac (MEMLIMIT + mang vong)
        UndoRedoEditor memEd = new UndoRedoEditor();
        memEd.setHistoryMemoryLimit(900); // Chi cho phep toi da 900 bytes lich su
        for (int i = 1; i <= 20; i++) {
            memEd.insertLineAfter("Dong du lieu so " + i + " kiem thu gioi han bo nho");
        }
        long usedBytes = memEd.getTotalHistoryMemoryBytes();
        int evicted = memEd.getEvictedHistoryCount();
        int undoableSteps = memEd.getUndoStack().size();
        // Van Undo chinh xac tat ca cac buoc con giu trong han muc bo nho!
        int actualUndone = 0;
        while (memEd.undo()) {
            actualUndone++;
        }
        check("TC14 [Nang cao 2] - Gioi han bo nho lich su tu day lenh cu nhat & Undo dung so buoc con lai",
                usedBytes <= 900 && evicted > 0 && undoableSteps < 20 && actualUndone == undoableSteps
                        && memEd.getBuffer().getLineCount() == 20 - undoableSteps,
                "usedBytes=" + usedBytes + ", evicted=" + evicted + ", undoable=" + undoableSteps);

        // TC15: Undo/Redo khong gioi han (1.000 buoc vuot xa suc chua khoi tao = 8)
        UndoRedoEditor unl = new UndoRedoEditor();
        for (int i = 1; i <= 1000; i++) {
            unl.insertLineAfter("Line " + i);
        }
        boolean pushed1000 = unl.getUndoStack().size() == 1000 && unl.getBuffer().getLineCount() == 1000;
        for (int i = 0; i < 1000; i++) {
            unl.undo();
        }
        boolean undone1000 = unl.getBuffer().isEmpty() && unl.getRedoStack().size() == 1000;
        for (int i = 0; i < 1000; i++) {
            unl.redo();
        }
        boolean redone1000 = unl.getBuffer().getLineCount() == 1000 && unl.getUndoStack().size() == 1000;
        check("TC15 - Undo/Redo khong gioi han 1.000 buoc lien tiep",
                pushed1000 && undone1000 && redone1000,
                "lines=" + unl.getBuffer().getLineCount());

        // TC16: Stress Benchmark 50.000 dong (chen giua + Undo + Redo)
        int N = 50_000;
        UndoRedoEditor bench = new UndoRedoEditor();
        bench.insertLineAfter("DONG DAU");
        bench.insertLineAfter("DONG CUOI");
        bench.moveTop(); // Dat con tro o DONG DAU de moi lan chen deu o GIUA danh sach (truoc DONG CUOI)

        long t0 = System.nanoTime();
        for (int i = 0; i < N; i++) {
            bench.insertLineAfter("Dong thu " + i);
        }
        long t1 = System.nanoTime();
        for (int i = 0; i < N; i++) {
            bench.undo();
        }
        long t2 = System.nanoTime();
        for (int i = 0; i < N; i++) {
            bench.redo();
        }
        long t3 = System.nanoTime();

        double insertMs = (t1 - t0) / 1_000_000.0;
        double undoMs = (t2 - t1) / 1_000_000.0;
        double redoMs = (t3 - t2) / 1_000_000.0;

        check("TC16 - Stress Benchmark 50.000 dong chen giua + 50.000 Undo + 50.000 Redo",
                bench.getBuffer().getLineCount() == N + 2 && insertMs < 1500 && undoMs < 1500 && redoMs < 1500,
                "lines=" + bench.getBuffer().getLineCount());

        System.out.println("\n--- SO LIEU THUC NGHIEM HIEU NANG (50.000 DONG VAN BAN) ---");
        System.out.printf("  * 50.000 phep CHEN DONG O GIUA (O(1)/phep) : %.2f ms%n", insertMs);
        System.out.printf("  * 50.000 phep UNDO lien tiep   (O(1)/phep) : %.2f ms%n", undoMs);
        System.out.printf("  * 50.000 phep REDO lien tiep   (O(1)/phep) : %.2f ms%n", redoMs);
        System.out.println("-----------------------------------------------------------");
        System.out.println("TONG KET KIEM THU: " + passed + " PASSED / " + failed + " FAILED.");
        if (failed > 0) {
            System.exit(1);
        }
    }
}
