package dsa.editor.ui;

import dsa.editor.core.SearchMatchList;
import dsa.editor.core.UndoRedoEditor;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * Giao dien dong lenh (Console CLI) truc quan cho Trinh soan thao van ban theo tung dong co Undo/Redo.
 * SU DUNG BufferedReader (java.io), TUYET DOI KHONG DUNG java.util.Scanner.
 *
 * Hien thi dong thoi:
 *   1. Noi dung van ban danh so dong + mui ten con tro dong '>'
 *   2. So do Danh sach lien ket kep [DAU] <-> [L1] <-> >[L2] <-> [CUOI]
 *   3. Trang thai 2 ngan xep UNDO/REDO + Dung luong bo nho lich su (bytes) + Che do Gop lenh
 */
public class ConsoleEditorApp {

    public static void main(String[] args) throws IOException {
        UndoRedoEditor editor = new UndoRedoEditor();
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in, "UTF-8"));

        System.out.println("==============================================================================");
        System.out.println("   DO AN MON CTDL & GT (DASA230179) - DE TAI #6: TRINH SOAN THAO UNDO / REDO");
        System.out.println("   CTDL Tu Cai Dat: DSLK Kep theo dong (2 Sentinel) + 2 Ngan xep mang vong");
        System.out.println("==============================================================================");
        printHelp();
        printState(editor);

        while (true) {
            String promptPrefix = editor.isGroupingActive()
                    ? ("[DANG GOP " + editor.getPendingGroupCount() + " lenh] ")
                    : "";
            System.out.print("\n" + promptPrefix + "Nhap lenh (go HELP de xem huong dan) > ");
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
                case "INS":
                case "I":
                    editor.insertLineAfter(arg);
                    printState(editor);
                    break;

                case "INSB":
                case "IB":
                    editor.insertLineBefore(arg);
                    printState(editor);
                    break;

                case "EDIT":
                case "E":
                    if (editor.getBuffer().isEmpty()) {
                        System.out.println("[!] Van ban dang rong, hay dung INS <noi_dung> de them dong truoc!");
                    } else if (!editor.editCurrentLine(arg)) {
                        System.out.println("[!] Noi dung moi giong het noi dung hien tai, khong co thay doi.");
                    } else {
                        printState(editor);
                    }
                    break;

                case "DEL":
                case "D":
                    if (!editor.deleteCurrentLine()) {
                        System.out.println("[!] Van ban dang rong, khong co dong nao de xoa!");
                    } else {
                        printState(editor);
                    }
                    break;

                case "UP":
                    if (!editor.moveUp()) {
                        System.out.println("[!] Con tro dang o dong dau tien (hoac van ban rong)!");
                    }
                    printState(editor);
                    break;

                case "DOWN":
                case "DN":
                    if (!editor.moveDown()) {
                        System.out.println("[!] Con tro dang o dong cuoi cung (hoac van ban rong)!");
                    }
                    printState(editor);
                    break;

                case "TOP":
                    if (!editor.moveTop()) {
                        System.out.println("[!] Van ban dang rong!");
                    }
                    printState(editor);
                    break;

                case "BOT":
                case "BOTTOM":
                    if (!editor.moveBottom()) {
                        System.out.println("[!] Van ban dang rong!");
                    }
                    printState(editor);
                    break;

                case "GOTO":
                    int targetLine = CommandParser.parseNonNegativeInt(arg);
                    if (targetLine < 1 || targetLine > editor.getBuffer().getLineCount()) {
                        System.out.println("[!] So dong khong hop le (1.." + editor.getBuffer().getLineCount() + ")");
                    } else {
                        editor.moveToLine(targetLine);
                        printState(editor);
                    }
                    break;

                case "UNDO":
                case "U":
                    if (!editor.undo()) {
                        System.out.println("[!] undoStack dang rong - khong con thao tac de Undo!");
                    }
                    printState(editor);
                    break;

                case "REDO":
                case "Y":
                    if (!editor.redo()) {
                        System.out.println("[!] redoStack dang rong - khong con thao tac de Redo!");
                    }
                    printState(editor);
                    break;

                case "FIND":
                    if (arg.length() == 0) {
                        System.out.println("[!] Hay nhap tu khoa can tim. Vi du: FIND DSA");
                    } else {
                        SearchMatchList matches = editor.find(arg);
                        if (matches.isEmpty()) {
                            System.out.println("[Tim kiem] Khong tim thay \"" + arg + "\" trong van ban.");
                        } else {
                            StringBuilder sb = new StringBuilder("[Tim kiem] Tim thay ");
                            sb.append(matches.size()).append(" vi tri (Dong:Cot): ");
                            for (int i = 0; i < matches.size(); i++) {
                                if (i > 0) sb.append(", ");
                                sb.append("L").append(matches.getLineNumber(i))
                                        .append(":").append(matches.getColIndex(i));
                            }
                            System.out.println(sb);
                        }
                    }
                    break;

                case "REP": {
                    String[] pair = CommandParser.splitByPipe(arg);
                    if (pair == null || pair[0].length() == 0) {
                        System.out.println("[!] Cu phap sai! Dung: REP <tu_cu> | <tu_moi>");
                    } else {
                        int count = editor.replaceInCurrentLine(pair[0], pair[1]);
                        System.out.println("[Thay the dong hien tai] Da thay the " + count + " vi tri.");
                        printState(editor);
                    }
                    break;
                }

                case "REPALL": {
                    String[] pair = CommandParser.splitByPipe(arg);
                    if (pair == null || pair[0].length() == 0) {
                        System.out.println("[!] Cu phap sai! Dung: REPALL <tu_cu> | <tu_moi>");
                    } else {
                        int count = editor.replaceAll(pair[0], pair[1]);
                        System.out.println("[Thay the toan van ban] Da thay the " + count
                                + " vi tri (da gop thanh 1 buoc Undo!).");
                        printState(editor);
                    }
                    break;
                }

                case "OPEN":
                    if (arg.trim().length() == 0) {
                        System.out.println("[!] Hay nhap duong dan file. Vi du: OPEN demo.txt");
                    } else {
                        try {
                            int loaded = editor.openFile(arg.trim());
                            System.out.println("[Mo file] Da nap thanh cong " + loaded + " dong tu: " + arg.trim());
                            printState(editor);
                        } catch (IOException e) {
                            System.out.println("[!] Khong the mo file: " + e.getMessage());
                        }
                    }
                    break;

                case "SAVE":
                    try {
                        int saved = editor.saveFile(arg);
                        System.out.println("[Luu file] Da luu thanh cong " + saved + " dong vao: "
                                + editor.getCurrentFilePath());
                    } catch (IOException e) {
                        System.out.println("[!] Khong the luu file: " + e.getMessage());
                    }
                    break;

                case "BEGIN":
                    if (!editor.beginGroup(arg)) {
                        System.out.println("[!] Da o trong che do gop thao tac! Hay go COMMIT de ket thuc.");
                    } else {
                        System.out.println("[Nang cao 1] Da bat dau gop nhieu thao tac thanh 1 buoc Undo. Go COMMIT khi xong!");
                    }
                    break;

                case "COMMIT":
                    int grouped = editor.commitGroup();
                    if (grouped < 0) {
                        System.out.println("[!] Chua bat dau phien BEGIN nao!");
                    } else {
                        System.out.println("[Nang cao 1] Da dong goi " + grouped + " thao tac thanh 1 buoc Undo!");
                        printState(editor);
                    }
                    break;

                case "GROUP": {
                    String mode = arg.trim().toUpperCase();
                    if ("ON".equals(mode)) {
                        editor.setAutoGroupEnabled(true);
                        System.out.println("[Nang cao 1] Da BAT che do tu dong gop (Auto-Group) cac lenh sua/chen lien tiep.");
                    } else if ("OFF".equals(mode)) {
                        editor.setAutoGroupEnabled(false);
                        System.out.println("[Nang cao 1] Da TAT che do tu dong gop.");
                    } else {
                        System.out.println("[!] Dung: GROUP ON hoac GROUP OFF (hien tai: "
                                + (editor.isAutoGroupEnabled() ? "ON" : "OFF") + ")");
                    }
                    printState(editor);
                    break;
                }

                case "MEMLIMIT": {
                    long bytes = CommandParser.parseNonNegativeLong(arg);
                    if (bytes < 0) {
                        System.out.println("[!] Hay nhap so byte >= 0 (0 = khong gioi han). Vi du: MEMLIMIT 600");
                    } else {
                        editor.setHistoryMemoryLimit(bytes);
                        if (bytes == 0) {
                            System.out.println("[Nang cao 2] Da TAT gioi han bo nho lich su (Undo/Redo khong gioi han).");
                        } else {
                            System.out.println("[Nang cao 2] Da dat gioi han bo nho lich su = " + bytes + " bytes.");
                        }
                        printState(editor);
                    }
                    break;
                }

                case "CLEAR":
                    if (!editor.clearAll()) {
                        System.out.println("[!] Van ban dang rong!");
                    } else {
                        printState(editor);
                    }
                    break;

                case "SHOW":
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
                    System.out.println("Tam biet! Chuc Nhom 4 bao ve Do an DSA dat 10/10!");
                    return;

                default:
                    System.out.println("[!] Lenh khong hop le: " + cmd + ". Go HELP de xem danh sach lenh.");
            }
        }
    }

    public static void printState(UndoRedoEditor editor) {
        String fileLabel = (editor.getCurrentFilePath() == null) ? "(Chua luu file)" : editor.getCurrentFilePath();
        String groupLabel = editor.isGroupingActive()
                ? ("BEGIN(" + editor.getPendingGroupCount() + " lenh)")
                : (editor.isAutoGroupEnabled() ? "AUTO-GROUP: ON" : "AUTO-GROUP: OFF");

        System.out.println("------------------------------------------------------------------------------");
        System.out.println("  File: " + fileLabel
                + " | So dong: " + editor.getBuffer().getLineCount()
                + " | Con tro dong: " + editor.getBuffer().getCursorLineNumber()
                + " | " + groupLabel);
        System.out.println("  NOI DUNG VAN BAN (mui ten '>' la vi tri con tro dong):");
        System.out.println(editor.getBuffer().toNumberedView(12));
        System.out.println("  DSLK Kep (moi nut=1 dong): " + editor.getBuffer().toDebugChain(6));
        System.out.println("  UNDO Stack (LIFO)        : " + editor.getUndoStack().toDebugString(4));
        System.out.println("  REDO Stack (LIFO)        : " + editor.getRedoStack().toDebugString(4));
        System.out.println("------------------------------------------------------------------------------");
    }

    /**
     * Kich ban Demo tu dong 6 buoc trinh dien day du chuc nang bat buoc + 2 yeu cau nang cao.
     */
    private static void runPresentationDemo(UndoRedoEditor editor) {
        System.out.println("\n>>> BAT DAU KICH BAN DEMO TU DONG (BAT BUOC + 2 YEU CAU NANG CAO) <<<");
        editor.resetAll();

        System.out.println("\n[Buoc 1] Chen 3 dong vao DSLK kep & sua dong 2 (O(1)):");
        editor.insertLineAfter("Dong 1: Mon DSA230179");
        editor.insertLineAfter("Dong 2: Nhom 4 lam DSA");
        editor.insertLineAfter("Dong 3: Trinh soan thao DSA");
        editor.moveUp();
        editor.editCurrentLine("Dong 2: Nhom 4 - Trinh soan thao DSA");
        printState(editor);

        System.out.println("\n[Buoc 2] Tim kiem & Thay the toan van ban \"DSA\" -> \"CTDL\" (gop 1 buoc Undo!):");
        int replaced = editor.replaceAll("DSA", "CTDL");
        System.out.println("  -> Da thay the " + replaced + " vi tri tren toan van ban.");
        printState(editor);

        System.out.println("\n[Buoc 3] UNDO 1 lan (hoan tac toan bo Replace All!) -> REDO 1 lan:");
        editor.undo();
        printState(editor);
        editor.redo();
        printState(editor);

        System.out.println("\n[Buoc 4 - Nang cao 1] Gop 3 thao tac lien tiep bang BEGIN..COMMIT thanh 1 buoc Undo:");
        editor.beginGroup("THEM_KET_LUAN");
        editor.moveBottom();
        editor.insertLineAfter("Dong 4: Tong ket bai bao cao");
        editor.insertLineAfter("Dong 5: Cam on thay!");
        editor.editCurrentLine("Dong 5: Cam on thay Le Quang Thai!");
        editor.commitGroup();
        printState(editor);

        System.out.println("\n[Buoc 5] Bam UNDO 1 lan duy nhat -> Go bo tron ven ca nhom 3 thao tac vua gop!");
        editor.undo();
        printState(editor);

        System.out.println("\n[Buoc 6 - Nang cao 2] Dat gioi han bo nho lich su MEMLIMIT 1400 bytes -> Day lenh cu nhat!");
        editor.setHistoryMemoryLimit(1400);
        printState(editor);
    }

    private static void printHelp() {
        System.out.println("DANH SACH LENH SOAN THAO (MOI NUT = 1 DONG):");
        System.out.println("  INS / I <text>       : Chen dong moi SAU dong hien tai (O(1))");
        System.out.println("  INSB / IB <text>     : Chen dong moi TRUOC dong hien tai (O(1))");
        System.out.println("  EDIT / E <text>      : Sua noi dung dong hien tai (O(1))");
        System.out.println("  DEL / D              : Xoa dong hien tai (O(1))");
        System.out.println("  UP / DOWN / TOP / BOT: Di chuyen con tro dong Len / Xuong / Dau / Cuoi (O(1))");
        System.out.println("  GOTO <so_dong>       : Nhay con tro toi dong k (toi uu 2 dau O(min(k, L-k)))");
        System.out.println("  UNDO / U             : Hoan tac thao tac gan nhat - Ctrl+Z");
        System.out.println("  REDO / Y             : Lam lai thao tac vua Undo - Ctrl+Y");
        System.out.println("  FIND <tu_khoa>       : Tim tat ca vi tri (Dong:Cot) cua tu khoa");
        System.out.println("  REP <cu> | <moi>     : Thay the tren dong hien tai (co Undo)");
        System.out.println("  REPALL <cu> | <moi>  : Thay the toan van ban (gop thanh 1 buoc Undo!)");
        System.out.println("  OPEN <file>          : Mo file van ban .txt (UTF-8)");
        System.out.println("  SAVE [file]          : Luu van ban ra file .txt (UTF-8)");
        System.out.println("  BEGIN [nhan]..COMMIT : [Nang cao 1] Gop nhieu thao tac lien tiep thanh 1 buoc Undo");
        System.out.println("  GROUP ON / OFF       : [Nang cao 1] Bat/tat tu dong gop sua/chen lien tiep");
        System.out.println("  MEMLIMIT <bytes>     : [Nang cao 2] Gioi han bo nho lich su (0 = khong gioi han)");
        System.out.println("  CLEAR / SHOW / DEMO  : Xoa het / Xem trang thai / Chay Demo tu dong 6 buoc");
        System.out.println("  EXIT / QUIT          : Thoat chuong trinh");
    }
}
