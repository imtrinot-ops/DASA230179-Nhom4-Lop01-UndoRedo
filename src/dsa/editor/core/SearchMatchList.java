package dsa.editor.core;

public class SearchMatchList {
    private int[] lineNumbers;
    private int[] colIndices;
    private int size;

    public SearchMatchList() {
        this.lineNumbers = new int[8];
        this.colIndices = new int[8];
        this.size = 0;
    }

    public void add(int lineNumber, int colIndex) {
        if (size == lineNumbers.length) {
            int newCap = lineNumbers.length * 2;
            int[] biggerLines = new int[newCap];
            int[] biggerCols = new int[newCap];
            for (int i = 0; i < size; i++) {
                biggerLines[i] = lineNumbers[i];
                biggerCols[i] = colIndices[i];
            }
            lineNumbers = biggerLines;
            colIndices = biggerCols;
        }
        lineNumbers[size] = lineNumber;
        colIndices[size] = colIndex;
        size++;
    }

    public int getLineNumber(int index) {
        checkBounds(index);
        return lineNumbers[index];
    }

    public int getColIndex(int index) {
        checkBounds(index);
        return colIndices[index];
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    private void checkBounds(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Chi so ket qua tim kiem khong hop le: " + index);
        }
    }
}
