package dsa.editor.history;

public class ActionStack {
    private static final int INITIAL_CAPACITY = 8;

    private EditAction[] data;
    private int head;
    private int size;
    private long maxMemoryBytes;
    private long currentMemoryBytes;
    private int evictedCount;

    public ActionStack() {
        this.data = new EditAction[INITIAL_CAPACITY];
        this.head = 0;
        this.size = 0;
        this.maxMemoryBytes = 0;
        this.currentMemoryBytes = 0;
        this.evictedCount = 0;
    }

    public void setMaxMemoryBytes(long maxMemoryBytes) {
        if (maxMemoryBytes < 0) {
            throw new IllegalArgumentException("Gioi han bo nho khong duoc am!");
        }
        this.maxMemoryBytes = maxMemoryBytes;
        enforceMemoryLimit();
    }

    public long getMaxMemoryBytes() {
        return maxMemoryBytes;
    }

    public long getCurrentMemoryBytes() {
        return currentMemoryBytes;
    }

    public int getEvictedCount() {
        return evictedCount;
    }

    public void resetEvictedCount() {
        this.evictedCount = 0;
    }

    public void push(EditAction action) {
        if (action == null) {
            throw new IllegalArgumentException("Khong the push thao tac null vao Stack");
        }
        if (size == data.length) {
            grow();
        }
        int insertIdx = (head + size) % data.length;
        data[insertIdx] = action;
        size++;
        currentMemoryBytes += action.estimateMemoryBytes();
        enforceMemoryLimit();
    }

    public EditAction pop() {
        if (size == 0) {
            throw new RuntimeException("Stack rong - khong the pop!");
        }
        int topIdx = (head + size - 1) % data.length;
        EditAction item = data[topIdx];
        data[topIdx] = null;
        size--;
        currentMemoryBytes -= item.estimateMemoryBytes();
        if (size == 0) {
            head = 0;
            currentMemoryBytes = 0;
        }
        return item;
    }

    public EditAction peek() {
        if (size == 0) {
            throw new RuntimeException("Stack rong - khong the peek!");
        }
        int topIdx = (head + size - 1) % data.length;
        return data[topIdx];
    }

    public void replaceTop(EditAction updatedAction) {
        if (size == 0) {
            throw new RuntimeException("Stack rong - khong the replaceTop!");
        }
        if (updatedAction == null) {
            throw new IllegalArgumentException("Thao tac thay the khong duoc null");
        }
        int topIdx = (head + size - 1) % data.length;
        EditAction oldTop = data[topIdx];
        currentMemoryBytes -= oldTop.estimateMemoryBytes();
        data[topIdx] = updatedAction;
        currentMemoryBytes += updatedAction.estimateMemoryBytes();
        enforceMemoryLimit();
    }

    public void clear() {
        for (int i = 0; i < size; i++) {
            data[(head + i) % data.length] = null;
        }
        head = 0;
        size = 0;
        currentMemoryBytes = 0;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public int capacity() {
        return data.length;
    }

    public void evictOldest() {
        if (size == 0) {
            return;
        }
        EditAction oldest = data[head];
        data[head] = null;
        head = (head + 1) % data.length;
        size--;
        currentMemoryBytes -= oldest.estimateMemoryBytes();
        evictedCount++;
        if (size == 0) {
            head = 0;
            currentMemoryBytes = 0;
        }
    }

    private void enforceMemoryLimit() {
        if (maxMemoryBytes <= 0) {
            return;
        }
        while (size > 1 && currentMemoryBytes > maxMemoryBytes) {
            evictOldest();
        }
    }

    private void grow() {
        EditAction[] bigger = new EditAction[data.length * 2];
        for (int i = 0; i < size; i++) {
            bigger[i] = data[(head + i) % data.length];
        }
        data = bigger;
        head = 0;
    }

    public String toDebugString(int maxItems) {
        String memInfo = (maxMemoryBytes > 0)
                ? ("size=" + size + ", mem=" + currentMemoryBytes + "/" + maxMemoryBytes + "B, evicted=" + evictedCount)
                : ("size=" + size + ", mem=" + currentMemoryBytes + "B (khong gioi han)");
        if (size == 0) {
            return "[RONG] (" + memInfo + ")";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("[DAY -> ");
        int start = (size > maxItems) ? (size - maxItems) : 0;
        if (start > 0) {
            sb.append("...(").append(start).append(" lenh cu) -> ");
        }
        for (int i = start; i < size; i++) {
            EditAction act = data[(head + i) % data.length];
            sb.append(act.describe());
            if (i < size - 1) {
                sb.append(" | ");
            }
        }
        sb.append(" <- DINH] (").append(memInfo).append(")");
        return sb.toString();
    }
}
