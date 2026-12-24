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

public class FileStorage {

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

        if (!buffer.isEmpty()) {
            buffer.spliceOut(buffer.getHeadSentinel(), buffer.getTailSentinel(), buffer.getLineCount());
        }

        if (count > 0) {
            buffer.spliceIn(buffer.getHeadSentinel(), buffer.getTailSentinel(), first, last, count);
            buffer.restoreCursor(first, 1);
        } else {
            buffer.restoreCursor(buffer.getHeadSentinel(), 0);
        }
        return count;
    }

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
