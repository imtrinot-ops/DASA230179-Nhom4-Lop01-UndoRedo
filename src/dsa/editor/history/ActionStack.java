package dsa.editor.history;

/**
 * Ngan xep (Stack - LIFO) tu cai dat 100% bang MANG VONG DONG (Resizable Circular Array).
 * TUYET DOI KHONG SU DUNG java.util.Stack, java.util.ArrayDeque, hay java.util.Arrays.
 *
 * HO TRO DONG THOI CA YEU CAU BAT BUOC VA YEU CAU NANG CAO:
 * 1. Mac dinh (maxMemoryBytes == 0): Khong gioi han so buoc Undo/Redo! Khi mang day tu nhan doi
 *    kich thuoc (grow()) -> push dat O(1) khau hao (amortized O(1)).
 * 2. Khi bat gioi han bo nho (maxMemoryBytes > 0): Theo doi tong bo nho currentMemoryBytes.
 *    Neu vuot qua nguong maxMemoryBytes, tu dong day (evict) thao tac CU NHAT o DAY ngan xep
 *    trong O(1) nho chi so mang vong 'head' ma khong can dich chuyen toan bo mang!
 * 3. Moi thao tac pop(), clear(), evictOldest() deu gan null de tranh ro ri bo nho (Object Loitering).
 */
public class ActionStack {
    private static final int INITIAL_CAPACITY = 8;

    private EditAction[] data;
    private int head;                // Chi so phan tu DAY (cu nhat) trong mang vong
    private int size;                // So phan tu hien co; DINH nam tai (head + size - 1) % data.length
    private long maxMemoryBytes;     // 0 = khong gioi han; > 0 = gioi han bo nho (byte)
    private long currentMemoryBytes; // Tong uoc luong bo nho (byte) cua cac EditAction trong Stack
    private int evictedCount;        // Dem so lenh cu da bi loai bo do vuot gioi han bo nho

    public ActionStack() {
        this.data = new EditAction[INITIAL_CAPACITY];
        this.head = 0;
        this.size = 0;
        this.maxMemoryBytes = 0;
        this.currentMemoryBytes = 0;
        this.evictedCount = 0;
    }

    /**
     * Dat gioi han bo nho cho ngan xep (bytes). Truyen 0 de tat gioi han (khong gioi han so buoc).
     * Neu dang co du lieu vuot nguong moi, tu dong loai bo cac lenh cu nhat tu day len.
     */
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

    /**
     * Day 1 thao tac vao dinh Stack: O(1) khau hao.
     */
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

    /**
     * Lay va xoa thao tac o dinh Stack: O(1).
     */
    public EditAction pop() {
        if (size == 0) {
            throw new RuntimeException("Stack rong - khong the pop!");
        }
        int topIdx = (head + size - 1) % data.length;
        EditAction item = data[topIdx];
        data[topIdx] = null; // Tranh memory leak (object loitering)
        size--;
        currentMemoryBytes -= item.estimateMemoryBytes();
        if (size == 0) {
            head = 0;
            currentMemoryBytes = 0;
        }
        return item;
    }

    /**
     * Xem thao tac o dinh Stack ma khong xoa: O(1).
     */
    public EditAction peek() {
        if (size == 0) {
            throw new RuntimeException("Stack rong - khong the peek!");
        }
        int topIdx = (head + size - 1) % data.length;
        return data[topIdx];
    }

    /**
     * Thay the thao tac ngay tai dinh Stack (dung khi tu dong gop thao tac lien tiep): O(1).
     */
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

    /**
     * Xoa sach toan bo Stack va gan null tung o de GC giai phong bo nho ngay lap tuc.
     */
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

    /**
     * Loai bo phan tu CU NHAT o day Stack trong O(1) nho chi so mang vong head.
     */
    public void evictOldest() {
        if (size == 0) {
            return;
        }
        EditAction oldest = data[head];
        data[head] = null; // Giai phong tham chieu cho GC
        head = (head + 1) % data.length;
        size--;
        currentMemoryBytes -= oldest.estimateMemoryBytes();
        evictedCount++;
        if (size == 0) {
            head = 0;
            currentMemoryBytes = 0;
        }
    }

    /**
     * Dam bao tong bo nho khong vuot qua maxMemoryBytes (khi maxMemoryBytes > 0).
     * Giu lai it nhat 1 lenh moi nhat neu 1 lenh don le lon hon han muc, tru khi nguong bang 0.
     */
    private void enforceMemoryLimit() {
        if (maxMemoryBytes <= 0) {
            return;
        }
        while (size > 1 && currentMemoryBytes > maxMemoryBytes) {
            evictOldest();
        }
    }

    /**
     * Tu mo rong mang gap doi dung luong va trai thang mang vong ve chi so 0..size-1.
     */
    private void grow() {
        EditAction[] bigger = new EditAction[data.length * 2];
        for (int i = 0; i < size; i++) {
            bigger[i] = data[(head + i) % data.length];
        }
        data = bigger;
        head = 0;
    }

    /**
     * Bieu dien trang thai Stack tu DAY -> DINH kem thong tin dung luong bo nho.
     */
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
