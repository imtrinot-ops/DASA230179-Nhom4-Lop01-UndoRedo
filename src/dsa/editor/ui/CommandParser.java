package dsa.editor.ui;

/**
 * Bo phan tich cu phap dong lenh tu cai dat (thay the StringTokenizer / Scanner / split Regex).
 * Tach 1 dong nhap thanh 2 phan: [ten_lenh_viet_hoa, phan_tham_so_giu_nguyen_khoang_trang].
 */
public class CommandParser {
    public final String command;
    public final String argument;

    private CommandParser(String command, String argument) {
        this.command = command;
        this.argument = argument;
    }

    public static CommandParser parse(String rawLine) {
        if (rawLine == null) {
            return new CommandParser("", "");
        }
        int n = rawLine.length();
        int i = 0;
        while (i < n && rawLine.charAt(i) == ' ') {
            i++;
        }
        if (i == n) {
            return new CommandParser("", "");
        }
        int cmdStart = i;
        while (i < n && rawLine.charAt(i) != ' ') {
            i++;
        }
        String cmd = rawLine.substring(cmdStart, i).toUpperCase();
        if (i < n && rawLine.charAt(i) == ' ') {
            i++; // Bo qua dung 1 dau cach ngan cach giua lenh va tham so (giu dau cach trong van ban go!)
        }
        String arg = (i <= n) ? rawLine.substring(i) : "";
        return new CommandParser(cmd, arg);
    }

    /**
     * Tu chuyen chuoi thanh so nguyen an toan (khong can Scanner.nextInt).
     * Tra ve -1 neu chuoi khong phai so nguyen khong am hop le.
     */
    public static int parseNonNegativeInt(String s) {
        if (s == null) return -1;
        String trimmed = s.trim();
        if (trimmed.length() == 0) return -1;
        long val = 0;
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (c < '0' || c > '9') return -1;
            val = val * 10 + (c - '0');
            if (val > Integer.MAX_VALUE) return -1;
        }
        return (int) val;
    }
}
