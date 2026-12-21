package dsa.editor.ui;

import dsa.editor.core.IntArray;
import dsa.editor.core.UndoRedoEditor;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * Giao dien Console truc quan cho Trinh soan thao co Undo/Redo.
 * SU DUNG BufferedReader (java.io) de doc du lieu toc do cao, KHONG dung java.util.Scanner.
 * Hien thi dong thoi:
 * 1. Noi dung van ban + vi tri con tro '|'
 * 2. So do lien ket 2 chieu [DAU] <-> ... <-> [CUOI]
 * 3. Trang thai 2 ngan xep undoStack va redoStack theo thoi gian thuc!
 */
public class ConsoleEditorApp {

    public static void main(String[] args) throws IOException {
        UndoRedoEditor editor = new UndoRedoEditor();
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

        System.out.println("==========================================================================");
        System.out.println(" DO AN MON CTDL & GT (DASA230179) - DE TAI #6: TRINH SOAN THAO UNDO/REDO");
        System.out.println(" CTDL Tu Cai Dat: Danh Sach Lien Ket Kep (2 Sentinel) + 2 Ngan Xep LIFO");
        System.out.println("==========================================================================");
        printHelp();
        printState(editor);

        while (true) {
            System.out.print("\nNhap lenh (go HELP de xem huong dan) > ");
            String line = reader.readLine();
            if (line == null) {
                break;
            }
            CommandParser parsed = CommandParser.parse(line);
            String cmd = parsed.command;
            String arg = parsed.argument;

            if (cmd.length() == 0) {
                continue;
            }

            switch (cmd) {
                case "CHAR":
                case "C":
                    if (arg.length() == 0) {
                        System.out.println("[!] Vui long nhap 1 ky tu. Vi du: C A");
                    } else {
                        for (int i = 0; i < arg.length(); i++) {
                            editor.insertChar(arg.charAt(i));
                        }
                        printState(editor);
                    }
                    break;

                case "TEXT":
                case "T":
                    if (arg.length() == 0) {
                        System.out.println("[!] Vui long nhap chuoi can chen. Vi du: T Xin chao DSA");
                    } else {
                        editor.insertText(arg);
                        printState(editor);
                    }
                    break;

                case "NL":
                    editor.insertChar('\n');
                    printState(editor);
                    break;

                case "BS":
                    if (!editor.backspace()) {
                        System.out.println("[!] Con tro dang o dau van ban, khong the Backspace!");
                    }
                    printState(editor);
                    break;

                case "DEL":
                    if (!editor.deleteRight()) {
                        System.out.println("[!] Con tro dang o cuoi van ban, khong the Delete!");
                    }
                    printState(editor);
                    break;

                case "LEFT":
                case "L":
                    if (!editor.moveLeft()) {
                        System.out.println("[!] Con tro da o dau van ban!");
                    }
                    printState(editor);
                    break;

                case "RIGHT":
                case "R":
                    if (!editor.moveRight()) {
                        System.out.println("[!] Con tro da o cuoi van ban!");
                    }
                    printState(editor);
                    break;

                case "HOME":
                    editor.moveHome();
                    printState(editor);
                    break;

                case "END":
                    editor.moveEnd();
                    printState(editor);
                    break;

                case "GOTO":
                    int idx = CommandParser.parseNonNegativeInt(arg);
                    if (idx < 0 || idx > editor.getBuffer().size()) {
                        System.out.println("[!] Chi so khong hop le (0.." + editor.getBuffer().size() + ")");
                    } else {
                        editor.moveToIndex(idx);
                        printState(editor);
                    }
                    break;

                case "UNDO":
                case "U":
                    if (!editor.undo()) {
                        System.out.println("[!] undoStack dang rong - khong co thao tac de Undo!");
                    }
                    printState(editor);
                    break;

                case "REDO":
                case "Y":
                    if (!editor.redo()) {
                        System.out.println("[!] redoStack dang rong - khong co thao tac de Redo!");
                    }
                    printState(editor);
                    break;

                case "FIND":
                    IntArray positions = editor.search(arg);
                    if (positions.isEmpty()) {
                        System.out.println("[Ket qua tim kiem] Khong tim thay \"" + arg + "\"");
                    } else {
                        StringBuilder sb = new StringBuilder("[Ket qua tim kiem] Tim thay ");
                        sb.append(positions.size()).append(" vi tri tai chi so: ");
                        for (int i = 0; i < positions.size(); i++) {
                            if (i > 0) sb.append(", ");
                            sb.append(positions.get(i));
                        }
                        System.out.println(sb);
                    }
                    break;

                case "CLEAR":
                    if (!editor.clearAll()) {
                        System.out.println("[!] Van ban dang rong!");
                    }
                    printState(editor);
                    break;

                case "DEMO":
                    runPresentationDemo(editor);
                    break;

                case "HELP":
                    printHelp();
                    break;

                case "EXIT":
                case "QUIT":
                    System.out.println("Tam biet! Chuc nhom bao ve Do an DSA dat 10/10!");
                    return;

                default:
                    System.out.println("[!] Lenh khong hop le: " + cmd + ". Go HELP de xem danh sach lenh.");
            }
        }
    }

    public static void printState(UndoRedoEditor editor) {
        System.out.println("--------------------------------------------------------------------------");
        System.out.println(" Van ban (con tro '|') : \"" + editor.getBuffer().toTextWithCursor().replace("\n", "\\n") + "\"");
        System.out.println(" Thong so : size = " + editor.getBuffer().size()
                + " | cursorIndex = " + editor.getBuffer().getCursorIndex());
        System.out.println(" DSLK Kep (2 Sentinel) : " + editor.getBuffer().toDebugChain(12));
        System.out.println(" UNDO Stack (LIFO) : " + editor.getUndoStack().toDebugString(4));
        System.out.println(" REDO Stack (LIFO) : " + editor.getRedoStack().toDebugString(4));
        System.out.println("--------------------------------------------------------------------------");
    }

    /**
     * Kich ban Demo tu dong minh hoa toan bo suc manh CTDL trong 10 phut bao cao truoc thay.
     */
    private static void runPresentationDemo(UndoRedoEditor editor) {
        System.out.println("\n>>> BAT DAU KICH BAN DEMO TU DONG MINH HOA CTDL <<<");
        editor.resetAll();

        System.out.println("\n[Buoc 1] Go tung ky tu 'D', 'S', 'A' (3 lenh INSERT_CHAR O(1)):");
        editor.insertChar('D');
        editor.insertChar('S');
        editor.insertChar('A');
        printState(editor);

        System.out.println("\n[Buoc 2] Di chuyen con tro sang trai 1 buoc (LEFT O(1)) va chen '_' O(1):");
        editor.moveLeft();
        editor.insertChar('_');
        printState(editor);

        System.out.println("\n[Buoc 3] Nhay ve cuoi (END O(1)) va chen cum tu \" 2026\" (INSERT_TEXT):");
        editor.moveEnd();
        editor.insertText(" 2026");
        printState(editor);

        System.out.println("\n[Buoc 4] Thuc hien UNDO 2 lan lien tiep (Ctrl+Z x2 - moi lan O(1)):");
        editor.undo();
        editor.undo();
        printState(editor);

        System.out.println("\n[Buoc 5] Thuc hien REDO 1 lan (Ctrl+Y - O(1)):");
        editor.redo();
        printState(editor);

        System.out.println("\n[Buoc 6] Go ky tu moi '#' -> Quan sat REDO Stack tu dong bi xoa sach!");
        editor.insertChar('#');
        printState(editor);
    }

    private static void printHelp() {
        System.out.println("CAC LENH THAO TAC TRUC QUAN:");
        System.out.println(" C <ky_tu> : Go tung ky tu tai con tro (VD: C A hoac C ABC)");
        System.out.println(" T <chuoi> : Chen ca cum tu/cau tai con tro trong 1 lenh (VD: T Hello DSA)");
        System.out.println(" NL : Xuong dong moi ('\\n')");
        System.out.println(" BS : Xoa ky tu ben trai con tro (Backspace - O(1))");
        System.out.println(" DEL : Xoa ky tu ben phai con tro (Delete - O(1))");
        System.out.println(" L / R : Di chuyen con tro sang Trai / Phai 1 buoc (O(1))");
        System.out.println(" HOME / END : Dua con tro ve Dau / Cuoi van ban (O(1))");
        System.out.println(" GOTO <k> : Nhay con tro den vi tri k (O(min(k, N-k)))");
        System.out.println(" U / UNDO : Hoan tac thao tac gan nhat - Ctrl+Z (O(1))");
        System.out.println(" Y / REDO : Lam lai thao tac vua Undo - Ctrl+Y (O(1))");
        System.out.println(" FIND <tu> : Tim tat ca vi tri xuat hien cua tu khoa");
        System.out.println(" CLEAR : Xoa toan bo van ban (co the Undo khoi phuc O(1)!)");
        System.out.println(" DEMO : Chay tu dong 6 buoc minh hoa khi thuyet trinh truoc Giang vien");
        System.out.println(" EXIT : Thoat chuong trinh");
    }
}
