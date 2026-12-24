package dsa.editor.ui;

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
            i++;
        }
        String arg = (i <= n) ? rawLine.substring(i) : "";
        return new CommandParser(cmd, arg);
    }

    public static int parseNonNegativeInt(String s) {
        long val = parseNonNegativeLong(s);
        if (val < 0 || val > Integer.MAX_VALUE) {
            return -1;
        }
        return (int) val;
    }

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

        if (left.length() > 0 && left.charAt(left.length() - 1) == ' ') {
            left = left.substring(0, left.length() - 1);
        }
        if (right.length() > 0 && right.charAt(0) == ' ') {
            right = right.substring(1);
        }
        return new String[]{left, right};
    }
}
