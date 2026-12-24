# TrieuPhu
Ứng dụng trò chơi trắc nghiệm kiến thức trên Android lấy cảm hứng từ chương trình **Ai Là Triệu Phú**. Dự án được xây dựng với dữ liệu lưu trữ cục bộ bằng **Room Database**, hỗ trợ đầy đủ hiệu ứng chuyển câu hỏi, bộ đếm thời gian và các quyền trợ giúp kinh điển.

---

## Luật chơi
- Trả lời đúng liên tiếp **15 câu** để chiến thắng.
- Trả lời sai hoặc hết giờ là thất bại.

---

## Tính năng nổi bật

- **Hệ thống câu hỏi offline:** Câu hỏi được lưu trong **Room Database** (kèm KSP) và truy vấn qua DAO theo từng mốc độ khó. `Storage` giữ danh sách câu hỏi của ván hiện tại nên toàn bộ trò chơi chạy được khi không có mạng.
- **Trải nghiệm chơi:**
  - Chuyển câu bằng `ViewPager2` (`M003QuestionFrg` + `QuestionAdapter`).
  - Bộ đếm ngược riêng cho từng câu, hết giờ là thua.
  - Hiệu ứng đáp án đúng / sai.
  - Nhạc nền và âm thanh hiệu ứng được `MediaManager` quản lý.
- **Quyền trợ giúp** (mỗi quyền chỉ dùng 1 lần mỗi ván, biểu tượng chuyển sang trạng thái đã dùng cho các câu còn lại):
  - *50:50* – ẩn (`text`) ngẫu nhiên 2 đáp án sai.
  - *Hỏi ý kiến khán giả* (`AtaDialog`) – biểu đồ xác suất sinh động, tỉ lệ do `RandomAnswer` sinh ra.
- **Kết thúc ván chơi:** Trả lời sai hoặc hết giờ thì hiện dialog **Game Over**; trả lời đúng câu thứ 15 thì hiện dialog **Chiến thắng**.
- **Lưu và tiếp tục ván chơi:** Nhớ câu hiện tại, thời gian còn lại và các trợ giúp đã dùng (lưu bằng `SharedPreferences`), cho phép thoát ra và tiếp tục ván đang dở.
- **Lịch sử 10 lần chơi gần nhất:** Mỗi lần chơi lưu số câu đạt được, tổng thời gian hoàn thành, số trợ giúp còn lại và kết quả thắng / thua (đạt dưới 15 câu là thua).
- **Cài đặt:**
  - Chỉnh âm lượng.
  - Chọn thời gian mỗi câu từ 5–30 giây (bước 5 giây).
  - Khóa phần chỉnh thời gian khi ván đang tạm dừng chờ tiếp tục để không làm sai lệch ván đang chơi.
  - Cài đặt được nạp ngay khi ứng dụng khởi động (`App`).

---

## Công nghệ sử dụng

- **Ngôn ngữ:** Kotlin
- **Kiến trúc:** MVVM (Model - View - ViewModel)
  - ViewModel dùng chung qua `BaseVM`, `CommonVM`, `M001MainViewModel`, `MainViewModel`.
  - `BaseFragment` làm lớp cha cho các màn hình, `OnActionCallBack` để giao tiếp giữa fragment và activity.
- **Giao diện:** Android XML, View Binding, `ViewPager2`, các dialog tùy biến (`AtaDialog`, Game Over, Victory, Cài đặt, Lịch sử), Custom Animations.
- **Cơ sở dữ liệu:** Room Database + KSP (Kotlin Symbol Processing) gồm Entity, DAO và `AppDB`.
- **Lưu trữ cục bộ:** `SharedPreferences` qua `CommonUtils` (cài đặt, lịch sử chơi, ván đang chơi).
- **Âm thanh:** `MediaPlayer` (nhạc nền, âm thanh hiệu ứng, âm lượng) qua `MediaManager`.
- **Khởi tạo ứng dụng:** `Application` (`App`) khởi tạo Room và nạp cài đặt.
- **Công cụ:** Android Studio, Gradle, Git/GitHub

---

## Cấu trúc dự án

```text
app/src/main/java/com/quyln/trieuphu/
├── db/
│   ├── dao/            # DAO truy vấn câu hỏi
│   ├── entites/        # Entity (Question, ...)
│   └── AppDB.kt        # Room Database
├── model/
│   ├── App.kt          # Application, khởi tạo Room và nạp cài đặt
│   └── Storage.kt      # Giữ danh sách câu hỏi của ván chơi
├── repository/
│   ├── CommonUtils.kt  # Lưu cài đặt, lịch sử chơi (SharedPreferences)
│   ├── MediaManager    # Quản lý nhạc nền, âm thanh hiệu ứng, âm lượng
│   ├── OnActionCallBack
│   └── RandomAnswer    # Sinh tỉ lệ cho "Hỏi ý kiến khán giả"
├── view/
│   ├── adapter/        # QuestionAdapter
│   ├── base/           # BaseFragment
│   ├── dialog/         # AtaDialog, Game over, Victory, Settings, History
│   ├── fragment/       # Các màn hình (M003QuestionFrg, ...)
│   └── MainAct         # Activity chính
└── viewmodel/          # BaseVM, CommonVM, M001MainViewModel, MainViewModel
```
## Demo

<img src="demo/demo.gif" width="200" alt="TrieuPhu gameplay demo" />

## Screenshots

| Home | History | Settings |
| :---: | :---: | :---: |
| <img src="demo/home.png" width="150" alt="Home screen" /> | <img src="demo/history.png" width="150" alt="History screen" /> | <img src="demo/settings.png" width="150" alt="Settings screen" /> |
