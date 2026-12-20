package dsa.editor.core;

/**
 * Mang dong luu so nguyen tu cai dat (thay the hoan toan java.util.ArrayList<Integer>).
 * Su dung mang int[] nguyen thuy giup tiet kiem bo nho va tranh chi phi Autoboxing.
 */
public class IntArray {
    private int[] data;
    private int size;

    public IntArray() {
        this.data = new int[8];
        this.size = 0;
    }

    public void add(int value) {
        if (size == data.length) {
            int[] bigger = new int[data.length * 2];
            for (int i = 0; i < size; i++) {
                bigger[i] = data[i];
            }
            data = bigger;
        }
        data[size++] = value;
    }

    public int get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Chi so vuot pham vi: " + index);
        }
        return data[index];
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }
}
