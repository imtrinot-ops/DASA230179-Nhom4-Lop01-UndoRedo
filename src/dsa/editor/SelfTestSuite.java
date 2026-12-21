package dsa.editor.ui;

import dsa.editor.core.IntArray;
import dsa.editor.core.UndoRedoEditor;

/**
 * Bo kiem thu tu dong (12 Test Cases) + Do hieu nang thuc nghiem O(1) voi 100.000 thao tac.
 * Giup nhom chung minh chuong trinh chay dung 100% (40% diem) va co so lieu dua vao Bao cao!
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

    public static void main(String[] args) {
        System.out.println("=== CHAY BO KIEM THU TU DONG (12 TEST CASES) & BENCHMARK HIEU NANG ===");

        // Test 1: Trang thai khoi tao rong & bien
        UndoRedoEditor ed = new UndoRedoEditor();
        check("TC01 - Khoi tao rong & bien an toan",
                ed.getBuffer().isEmpty()
                        && !ed.backspace()
                        && !ed.deleteRight()
                        && !ed.moveLeft()
                        && !ed.moveRight()
                        && !ed.undo()
                        && !ed.redo(),
                "Trang thai rong khong dung");

        // Test 2: Go tung ky tu & kiem tra con tro
        ed.insertChar('A');
        ed.insertChar('B');
        ed.insertChar('C');
        check("TC02 - Insert tung ky tu O(1)",
                "ABC|".equals(ed.getBuffer().toTextWithCursor()) && ed.getBuffer().size() == 3,
                ed.getBuffer().toTextWithCursor());

        // Test 3: Di chuyen con tro Left/Home/End va chen vao giua
        ed.moveLeft();
        ed.moveLeft();
        ed.insertChar('X'); // A X | B C
        check("TC03 - Di chuyen con tro & chen giua O(1)",
                "AX|BC".equals(ed.getBuffer().toTextWithCursor()) && ed.getBuffer().getCursorIndex() == 2,
                ed.getBuffer().toTextWithCursor());

        // Test 4: Backspace va Delete tai giua van ban
        ed.backspace();   // Xoa 'X' -> A | B C
        ed.deleteRight(); // Xoa 'B' -> A | C
        check("TC04 - Backspace & Delete tai giua van ban",
                "A|C".equals(ed.getBuffer().toTextWithCursor()) && ed.getBuffer().size() == 2,
                ed.getBuffer().toTextWithCursor());

        // Test 5: Undo lien tiep khoi phuc dung ca van ban va vi tri con tro (ke ca Delete Right!)
        ed.undo(); // Khoi phuc 'B', cursor phai dung truoc 'B': A | B C
        String afterUndoDel = ed.getBuffer().toTextWithCursor();
        ed.undo(); // Khoi phuc 'X', cursor phai dung sau 'X': A X | B C
        String afterUndoBs = ed.getBuffer().toTextWithCursor();
        check("TC05 - Undo khoi phuc chinh xac vi tri con tro cho Delete & Backspace",
                "A|BC".equals(afterUndoDel) && "AX|BC".equals(afterUndoBs),
                "afterUndoDel=" + afterUndoDel + ", afterUndoBs=" + afterUndoBs);

        // Test 6: Undo ve trang thai rong ban dau roi Redo toan bo
        while (ed.undo()) { /* undo het */ }
        boolean emptyAfterAllUndo = "|".equals(ed.getBuffer().toTextWithCursor()) && ed.getBuffer().size() == 0;
        while (ed.redo()) { /* redo het */ }
        boolean restoredAfterAllRedo = "A|C".equals(ed.getBuffer().toTextWithCursor()) && ed.getBuffer().size() == 2;
        check("TC06 - Undo toan bo ve rong & Redo toan bo khoi phuc 100%",
                emptyAfterAllUndo && restoredAfterAllRedo,
                ed.getBuffer().toTextWithCursor());

        // Test 7: Quy tac xoa redoStack khi phat sinh thao tac chinh sua moi
        ed.undo();              // quay lai A|BC, redoStack dang co 1 phan tu
        ed.insertText("_DSA_"); // go moi -> redoStack phai bi clear!
        check("TC07 - Chinh sua moi tu dong xoa sach redoStack",
                ed.getRedoStack().isEmpty() && "A_DSA_|BC".equals(ed.getBuffer().toTextWithCursor()),
                ed.getBuffer().toTextWithCursor());

        // Test 8: Undo thao tac chen chuoi dai (INSERT_TEXT) trong 1 buoc O(1)
        ed.moveHome(); // di chuyen con tro di cho khac truoc khi Undo!
        ed.undo();     // Undo INSERT_TEXT "_DSA_" -> phai xoa ca 5 ky tu va dua con tro ve A|BC
        check("TC08 - Undo INSERT_TEXT sau khi da doi con tro di noi khac",
                "A|BC".equals(ed.getBuffer().toTextWithCursor()) && ed.getBuffer().getCursorIndex() == 1,
                ed.getBuffer().toTextWithCursor());

        // Test 9: Clear All va Undo Clear All trong O(1)
        ed.clearAll();
        boolean cleared = ed.getBuffer().isEmpty() && "|".equals(ed.getBuffer().toTextWithCursor());
        ed.undo();
        boolean uncleared = "A|BC".equals(ed.getBuffer().toTextWithCursor()) && ed.getBuffer().size() == 3;
        check("TC09 - Clear All va Undo Clear All khoi phuc O(1)",
                cleared && uncleared,
                ed.getBuffer().toTextWithCursor());

        // Test 10: MoveCursorToIndex (toi uu 2 dau)
        ed.moveEnd();
        ed.insertText("DEFGHIJ"); // ABCDEFGHIJ (size = 10)
        ed.moveToIndex(2);
        String pos2 = ed.getBuffer().toTextWithCursor();
        ed.moveToIndex(8);
        String pos8 = ed.getBuffer().toTextWithCursor();
        check("TC10 - Nhay con tro GOTO hai dau O(min(k, N-k))",
                "AB|CDEFGHIJ".equals(pos2) && "ABCDEFGH|IJ".equals(pos8),
                pos2 + " / " + pos8);

        // Test 11: Tim kiem chuoi con truc tiep tren DSLK kep
        UndoRedoEditor searchEd = new UndoRedoEditor();
        searchEd.insertText("DSA_LA_MON_HOC_DSA_HAY_NHAT_DSA");
        IntArray found = searchEd.search("DSA");
        check("TC11 - Tim kiem tu khoa truc tiep tren DSLK kep",
                found.size() == 3 && found.get(0) == 0 && found.get(1) == 15 && found.get(2) == 28,
                "found size=" + found.size());

        // Test 12: Benchmark thuc nghiem 100.000 thao tac Insert giua van ban + 100.000 Undo + 100.000 Redo
        int N = 100_000;
        UndoRedoEditor bench = new UndoRedoEditor();
        bench.insertText("DAU_CUOI");
        bench.moveToIndex(4); // Dat con tro ngay GIUA van ban (noi ArrayList se bi O(N^2)!)

        long t0 = System.nanoTime();
        for (int i = 0; i < N; i++) {
            bench.insertChar((char) ('a' + (i % 26)));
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

        check("TC12 - Stress Test 100.000 Insert giua van ban + 100.000 Undo + 100.000 Redo",
                bench.getBuffer().size() == N + 8 && insertMs < 1500 && undoMs < 1500 && redoMs < 1500,
                "Size=" + bench.getBuffer().size());

        System.out.println("\n--- SO LIEU THUC NGHIEM HIEU NANG (DUNG CHO BAO CAO NHOM) ---");
        System.out.printf(" * 100.000 phep CHEN GIUA van ban (O(1)/phep) : %.2f ms%n", insertMs);
        System.out.printf(" * 100.000 phep UNDO lien tiep (O(1)/phep)    : %.2f ms%n", undoMs);
        System.out.printf(" * 100.000 phep REDO lien tiep (O(1)/phep)    : %.2f ms%n", redoMs);
        System.out.println("-------------------------------------------------------------");
        System.out.println("TONG KET KIEM THU: " + passed + " PASSED / " + failed + " FAILED.");
        if (failed > 0) {
            System.exit(1);
        }
    }
}
