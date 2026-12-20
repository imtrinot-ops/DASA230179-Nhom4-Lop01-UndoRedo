package dsa.editor.core;

import dsa.editor.ds.CharNode;
import dsa.editor.ds.DoublyLinkedTextBuffer;

/**
 * Bo tim kiem tu khoa truc tiep tren Danh sach lien ket kep (khong dung ArrayList hay Regex).
 */
public class TextSearchEngine {

    /**
     * Tim tat ca vi tri xuat hien cua chuoi con 'pattern' trong bo dem van ban.
     * Duyet truc tiep qua cac CharNode cua DoublyLinkedTextBuffer.
     * Do phuc tap: O(N * M) trong truong hop xau nhat (N = do dai van ban, M = do dai pattern),
     * bo nho phu O(1) ngoai mang ket qua.
     */
    public static IntArray findAllOccurrences(DoublyLinkedTextBuffer buffer, String pattern) {
        IntArray results = new IntArray();
        if (pattern == null || pattern.length() == 0 || buffer.size() < pattern.length()) {
            return results;
        }

        int patLen = pattern.length();
        CharNode tail = buffer.getTailSentinel();
        int index = 0;

        for (CharNode start = buffer.getHeadSentinel().next; start != tail; start = start.next) {
            if (index + patLen > buffer.size()) {
                break; // Khong du ky tu con lai de khop
            }
            CharNode p = start;
            int j = 0;
            while (j < patLen && p != tail && p.ch == pattern.charAt(j)) {
                p = p.next;
                j++;
            }
            if (j == patLen) {
                results.add(index);
            }
            index++;
        }
        return results;
    }
}
