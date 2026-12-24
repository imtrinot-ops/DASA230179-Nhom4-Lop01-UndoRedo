package dsa.editor.core;

import dsa.editor.ds.DoublyLinkedLineBuffer;
import dsa.editor.ds.LineNode;

/**
 * Bo Tim kiem va Thay the tu cai dat truc tiep tren Danh sach lien ket kep theo tung dong.
 * Khong su dung java.util.* hay bieu thuc chinh quy (Regex).
 */
public class FindReplaceEngine {

    /**
     * Tim tat ca vi tri (so dong 1-based, chi so cot 0-based) xuat hien cua 'keyword'
     * tren toan bo cac dong cua DoublyLinkedLineBuffer.
     * Do phuc tap: O(T * M) trong truong hop xau nhat (T = tong so ky tu van ban, M = do dai keyword).
     */
    public static SearchMatchList findAll(DoublyLinkedLineBuffer buffer, String keyword) {
        SearchMatchList matches = new SearchMatchList();
        if (keyword == null || keyword.length() == 0 || buffer.isEmpty()) {
            return matches;
        }

        int keyLen = keyword.length();
        int lineNum = 1;
        for (LineNode p = buffer.getHeadSentinel().next; p != buffer.getTailSentinel(); p = p.next) {
            String text = p.text;
            int textLen = text.length();
            for (int col = 0; col + keyLen <= textLen; col++) {
                if (matchesAt(text, col, keyword)) {
                    matches.add(lineNum, col);
                }
            }
            lineNum++;
        }
        return matches;
    }

    /**
     * Dem so lan xuat hien khong chong lap cua 'target' trong chuoi 'source'.
     */
    public static int countNonOverlapping(String source, String target) {
        if (source == null || target == null || target.length() == 0) {
            return 0;
        }
        int sLen = source.length();
        int tLen = target.length();
        int count = 0;
        int i = 0;
        while (i + tLen <= sLen) {
            if (matchesAt(source, i, target)) {
                count++;
                i += tLen;
            } else {
                i++;
            }
        }
        return count;
    }

    /**
     * Tu cai dat thay the tat ca chuoi con 'target' bang 'replacement' trong 1 dong
     * bang StringBuilder (khong dung Regex / String.replaceAll).
     */
    public static String replaceAllInLine(String source, String target, String replacement) {
        if (source == null || target == null || target.length() == 0) {
            return source;
        }
        String safeRep = (replacement == null) ? "" : replacement;
        int sLen = source.length();
        int tLen = target.length();
        StringBuilder sb = new StringBuilder(sLen);
        int i = 0;
        while (i < sLen) {
            if (i + tLen <= sLen && matchesAt(source, i, target)) {
                sb.append(safeRep);
                i += tLen;
            } else {
                sb.append(source.charAt(i));
                i++;
            }
        }
        return sb.toString();
    }

    private static boolean matchesAt(String text, int startCol, String pattern) {
        int patLen = pattern.length();
        for (int j = 0; j < patLen; j++) {
            if (text.charAt(startCol + j) != pattern.charAt(j)) {
                return false;
            }
        }
        return true;
    }
}
