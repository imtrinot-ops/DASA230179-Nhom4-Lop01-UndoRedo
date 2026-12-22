# Đồ án Cấu trúc dữ liệu và Giải thuật (DASA230179)

- **Tên nhóm:** Nhóm 4 - Lớp 01
- **Tên đề tài:** Đề tài #6 — Trình soạn thảo có Undo / Redo
- **Giảng viên hướng dẫn:** ThS. Lê Quang Thái

## Danh sách thành viên

| STT | MSSV | Họ và tên | Vai trò & Gói phụ trách |
| :---: | :---: | :--- | :--- |
| 1 | `25133062` | Nguyễn Thị Sướng | Gói `dsa.editor.ds` (`CharNode`, `DoublyLinkedTextBuffer`) |
| 2 | `25133012` | Phạm Ngọc Diệp | Gói `dsa.editor.history` (`ActionType`, `EditAction`, `ActionStack`) |
| 3 | `25133078` | Nguyễn Hữu Trí | Gói `dsa.editor.core` (`UndoRedoEditor`, `IntArray`, `TextSearchEngine`) |
| 4 | `25133004` | Đinh Nguyễn Đức Anh | Gói `dsa.editor.ui` (`CommandParser`, `ConsoleEditorApp`, `SelfTestSuite`) |

## Cấu trúc thư mục

```text
Undo_Redo/
├── report/                             # Báo cáo (.docx) và slide (.pptx)
├── src/
│   └── dsa/
│       └── editor/
│           ├── ds/                     # Danh sách liên kết kép 2 nút canh (Sentinel)
│           ├── history/                # 2 Ngăn xếp LIFO (Resizing Array Stack)
│           ├── core/                   # Bộ điều phối Undo/Redo, IntArray, TextSearchEngine
│           └── ui/                     # Parser, Console UI, SelfTestSuite (12 Tests)
└── README.md
```

## Hướng dẫn biên dịch & chạy chương trình

Tất cả cấu trúc dữ liệu chính được tự cài đặt **100% bằng Java thuần** (không dùng `java.util.*`).

```bash
# 1. Biên dịch toàn bộ source code
javac -d out src/dsa/editor/ds/*.java src/dsa/editor/history/*.java src/dsa/editor/core/*.java src/dsa/editor/ui/*.java

# 2. Chạy bộ 12 Test Cases tự động & Benchmark 100.000 thao tác
java -cp out dsa.editor.ui.SelfTestSuite

# 3. Chạy Trình soạn thảo tương tác (gõ DEMO để xem kịch bản minh họa)
java -cp out dsa.editor.ui.ConsoleEditorApp
```
