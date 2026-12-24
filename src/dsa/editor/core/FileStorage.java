package dsa.editor.core;

import dsa.editor.ds.DoublyLinkedLineBuffer;
import dsa.editor.ds.LineNode;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;

/**
 * Lop doc va ghi file van ban (.txt) ho tro UTF-8 bang luong chuan java.io.* (khong dung java.util.*).
 * Nap truc tiep tung dong vao Danh sach lien ket kep DoublyLinkedLineBuffer.
 */
public class FileStorage {

    /**
     * Mo file van ban va nap tung dong vao bo dem 'buffer' (thay the noi dung cu).
     * Tra ve so luong dong da doc duoc.
     */
    public static int loadIntoBuffer(String filePath, DoublyLinkedLineBuffer buffer) throws IOException {
        LineNode first = null;
        LineNode last = null;
        int count = 0;

        BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(filePath), "UTF-8")
        );
        try {
            String line;
            while ((line = br.readLine()) != null) {
                LineNode node = new LineNode(line);
                if (first == null) {
                    first = node;
                    last = node;
                } else {
                    last.next = node;
                    node.prev = last;
                    last = node;
                }
                count++;
            }
        } finally {
            br.close();
        }

        // Xoa noi dung cu trong buffer (neu co)
        if (!buffer.isEmpty()) {
            buffer.spliceOut(buffer.getHeadSentinel(), buffer.getTailSentinel(), buffer.getLineCount());
        }

        // Noi chuoi dong moi doc duoc vao buffer trong O(1)
        if (count > 0) {
            buffer.spliceIn(buffer.getHeadSentinel(), buffer.getTailSentinel(), first, last, count);
            buffer.restoreCursor(first, 1);
        } else {
            buffer.restoreCursor(buffer.getHeadSentinel(), 0);
        }
        return count;
    }

    /**
     * Luu toan bo cac dong trong bo dem 'buffer' ra file van ban UTF-8.
     * Tra ve so dong da ghi.
     */
    public static int saveFromBuffer(String filePath, DoublyLinkedLineBuffer buffer) throws IOException {
        BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filePath), "UTF-8")
        );
        int written = 0;
        try {
            LineNode head = buffer.getHeadSentinel();
            LineNode tail = buffer.getTailSentinel();
            for (LineNode p = head.next; p != tail; p = p.next) {
                if (written > 0) {
                    bw.newLine();
                }
                bw.write(p.text);
                written++;
            }
        } finally {
            bw.close();
        }
        return written;
    }
}
