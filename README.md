# Đồ án Cấu trúc dữ liệu và Giải thuật (DASA230179)

- **Tên nhóm:** Nhóm 4 - Lớp 01
- **Tên đề tài:** Đề tài #6 — Trình soạn thảo văn bản có Undo / Redo (mỗi nút là một dòng)
- **Giảng viên hướng dẫn:** ThS. Lê Quang Thái

## Danh sách thành viên

| STT | MSSV | Họ và tên | Vai trò & Gói phụ trách |
| :---: | :---: | :--- | :--- |
| 1 | `25133062` | Nguyễn Thị Sướng | Gói `dsa.editor.ds` (`LineNode`, `DoublyLinkedLineBuffer`) |
| 2 | `25133012` | Phạm Ngọc Diệp | Gói `dsa.editor.history` (`ActionType`, `EditAction`, `ActionStack`) |
| 3 | `25133078` | Nguyễn Hữu Trí | Gói `dsa.editor.core` (`UndoRedoEditor`, `SearchMatchList`, `FindReplaceEngine`, `FileStorage`) |
| 4 | `25133004` | Đinh Nguyễn Đức Anh | Gói `dsa.editor.ui` (`CommandParser`, `ConsoleEditorApp`, `SelfTestSuite`) |

## Các chức năng đã hoàn thiện (100% Bắt buộc + 2 Yêu cầu nâng cao)

### Chức năng bắt buộc
- Lưu văn bản bằng **Danh sách liên kết kép 2 nút canh (Sentinel)** — mỗi nút (`LineNode`) là **một dòng** văn bản.
- **Chèn dòng (trước/sau), xóa dòng, sửa dòng** đạt $O(1)$; **di chuyển con trỏ dòng** (`UP`, `DOWN`, `TOP`, `BOT` đạt $O(1)$; `GOTO k` tối ưu 2 đầu đạt $O(\min(k, L - k))$).
- **Undo và Redo không giới hạn số bước** bằng 2 ngăn xếp tự cài đặt (`ActionStack` dùng mảng vòng động nhân đôi, $O(1)$ khấu hao).
- **Tìm và thay thế** (`FIND`, `REP` trên dòng hiện tại, `REPALL` toàn văn bản gộp thành 1 bước Undo); **Mở và lưu file** `.txt` (hỗ trợ UTF-8).

### Yêu cầu nâng cao
- **Gộp nhiều thao tác liên tiếp thành 1 bước Undo:** Hỗ trợ cả 2 chế độ:
  1. Gộp chủ động: `BEGIN [nhãn]` ... `COMMIT` đóng gói nhiều thao tác thành 1 `BATCH`.
  2. Tự động gộp (`GROUP ON`): tự gộp các lệnh sửa liên tiếp trên cùng 1 dòng hoặc chèn liên tiếp nhiều dòng thành 1 bước Undo.
- **Giới hạn bộ nhớ dành cho lịch sử thao tác (`MEMLIMIT <bytes>`):** Theo dõi dung lượng ước lượng (bytes) của lịch sử; khi vượt hạn mức, `ActionStack` tự động đẩy (evict) thao tác cũ nhất từ đáy mảng vòng trong $O(1)$ và gán `null` chống rò rỉ bộ nhớ (*Object Loitering*).

## Cấu trúc thư mục

```text
DASA230179-Nhom4-Lop01-UndoRedo/
├── report/
│   └── BAO_CAO_DSA_UNDO_REDO.docx
├── src/
│   └── dsa/
│       └── editor/
│           ├── ds/                     # LineNode, DoublyLinkedLineBuffer (2 nút canh Sentinel)
│           ├── history/                # ActionType, EditAction, ActionStack (Mảng vòng động)
│           ├── core/                   # UndoRedoEditor, SearchMatchList, FindReplaceEngine, FileStorage
│           └── ui/                     # CommandParser, ConsoleEditorApp, SelfTestSuite (16 Tests)
├── .gitignore
└── README.md
```

## Hướng dẫn biên dịch & chạy chương trình

Tất cả cấu trúc dữ liệu chính được tự cài đặt **100% bằng Java thuần** (tuyệt đối không dùng `java.util.*`).

```bash
# 1. Biên dịch toàn bộ source code
javac -encoding UTF-8 -d out src/dsa/editor/ds/*.java src/dsa/editor/history/*.java src/dsa/editor/core/*.java src/dsa/editor/ui/*.java

# 2. Chạy bộ 16 Test Cases tự động & Benchmark 50.000 dòng
java -cp out dsa.editor.ui.SelfTestSuite

# 3. Chạy Trình soạn thảo tương tác (gõ DEMO để xem trình diễn tự động 6 bước)
java -cp out dsa.editor.ui.ConsoleEditorApp
```
