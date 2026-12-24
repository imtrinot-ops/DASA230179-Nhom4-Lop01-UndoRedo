package dsa.editor.ui;

/**
 * Bo phan tich cu phap dong lenh tu cai dat (thay the hoan toan Scanner / StringTokenizer / Regex).
 * Tach 1 dong nhap thanh [command viet HOA, argument giu nguyen khoang trang].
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
            i++; // Bo qua dung 1 dau cach ngan cach giua ten lenh va tham so
        }
        String arg = (i <= n) ? rawLine.substring(i) : "";
        return new CommandParser(cmd, arg);
    }

    /**
     * Tu chuyen chuoi sang so nguyen khong am an toan (khong dung Scanner / try-catch).
     * Tra ve -1 neu chuoi khong hop le hoac tran int.
     */
    public static int parseNonNegativeInt(String s) {
        long val = parseNonNegativeLong(s);
        if (val < 0 || val > Integer.MAX_VALUE) {
            return -1;
        }
        return (int) val;
    }

    /**
     * Tu chuyen chuoi sang so long khong am (dung cho lenh MEMLIMIT <bytes>).
     * Tra ve -1 neu chuoi khong hop le.
     */
    public static long parseNonNegativeLong(String s) {
        if (s == null) return -1;
        String trimmed = s.trim();
        if (trimmed.length() == 0) return -1;
        long val = 0;
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (c < '0' || c > '9') return -1;
            if (val > (Long.MAX_VALUE - (c - '0')) / 10) return -1;
            val = val * 10 + (c - '0');
        }
        return val;
    }

    /**
     * Tach tham so dang "<tu_cu> | <tu_moi>" cho lenh REP / REPALL bang dau '|'.
     * Tra ve mang 2 phan tu [tu_cu, tu_moi] hoac null neu khong co dau '|'.
     * Ho tro ca chuoi thay the co dau cach (VD: "REP xin chao | hello world").
     */
    public static String[] splitByPipe(String arg) {
        if (arg == null) return null;
        int sep = -1;
        for (int i = 0; i < arg.length(); i++) {
            if (arg.charAt(i) == '|') {
                sep = i;
                break;
            }
        }
        if (sep < 0) {
            return null;
        }
        String left = arg.substring(0, sep);
        String right = arg.substring(sep + 1);
        // Bo 1 dau cach trang tri quanh dau '|' neu nguoi dung go "cu | moi"
        if (left.length() > 0 && left.charAt(left.length() - 1) == ' ') {
            left = left.substring(0, left.length() - 1);
        }
        if (right.length() > 0 && right.charAt(0) == ' ') {
            right = right.substring(1);
        }
        return new String[]{left, right};
    }
}
