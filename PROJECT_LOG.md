# 📓 PROJECT LOG — Smart Learning Analytics
> **Nhật ký kỹ sư** — Ghi lại hành trình từ fresher đến sản phẩm thật.
> Mỗi ngày/mỗi buổi code: ghi lại ngay khi còn nhớ, đừng để đến hôm sau.

---

## 🗂️ Cấu trúc mỗi entry

```
## [Ngày] — [Giai đoạn] — [Tóm tắt 1 dòng]
### ✅ Hôm nay làm được
### ❌ Lỗi gặp phải
### 🔍 Nguyên nhân
### 🔧 Cách fix
### 💡 Học được gì mới
### ❓ Câu hỏi còn mở (chưa hiểu, cần đọc thêm)
### ⏭️ Kế hoạch buổi tiếp theo
```

---

## 📌 Quyết định thiết kế (Design Decisions)
> Mỗi khi bạn phải **chọn 1 trong nhiều cách**, ghi lại ở đây: chọn gì, vì sao không chọn cái còn lại.

| Ngày | Quyết định | Lý do chọn | Đã từ chối cái gì |
|------|-----------|------------|-------------------|
|-- day_of_week: 1 = Thứ Hai, 2 = Thứ Ba, ..., 7 = Chủ Nhật (theo ISO-8601)
- [Để sau] Nghiên cứu thuật toán forgetting curve/spaced repetition (SM-2) để tự động 
  nhắc lại kỹ năng đã lâu chưa ôn.
  Dữ liệu cần: created_at trong diagnostic_reports
  (đã có sẵn), có thể cần thêm bảng "review_history" riêng nếu muốn tách biệt lịch sử 
  ôn tập khỏi lịch sử chẩn đoán. Ưu tiên làm sau khi xong bản rule-based cơ bản (GD5-6).
  - Dùng ddl-auto=update trong giai đoạn dev, chuyển sang Flyway khi gần deploy (GD10).
  Lý do: đang tập trung học JPA Entity/annotation, chưa cần migration chuẩn ngay.
  - Tạm hoãn Spring Security/JWT để tập trung code CRUD nghiệp vụ trước.
    User_id sẽ truyền trực tiếp qua request (query param/body) thay vì lấy từ token.
    Cần quay lại thêm Auth thật ở giai đoạn sau, sửa lại các chỗ nhận user_id.

    @OnDelete là xoá data ở tầng DB, @PreRemove là xoá data ở tầng Entity. Cần chọn 1 trong 2, không dùng cả 2.

---

Ngày 2:
Self-Referencing(Tự tham chếu): 1 ban ghi có thể tham chiếu đến chính nó hoặc đến 1 ban ghi khác trong cùng bảng.
bảng Goal -mục tiêu học tập
1 user muốn đạt điểm bao nhiều và thi vào ngày nào
Bảng StudyPlan:
nhiều phiên bản version và có thể có nhiều previousPlan (quan hệ 1-nhiều tự tham chiếu) để theo dõi lịch sử thay đổi mục tiêu và kế hoạch theo thời gian.
-Bảng SkillTag:
Dùng để phân loại buổi học.Là bảng từ điển độc lập không bị xoá theo ai
-Bảng StudySession:
Ghi nhận ngày học,time start,time end, trạng thái (Planning/Completed/Missed),kĩ năng học
- Phát hiện: ddl-auto=update sinh cột created_at là NOT NULL nhưng KHÔNG có 
  DEFAULT CURRENT_TIMESTAMP ở tầng DB (khác với DDL tay đã viết). @CreationTimestamp 
  chỉ hoạt động khi insert qua Hibernate/JPA, không có tác dụng khi insert bằng SQL thuần.
  Đây là lý do thực tế cần Flyway khi làm nghiêm túc - để kiểm soát chính xác DDL, 
  không phụ thuộc vào cách Hibernate tự suy luận.
  - [Hoàn thành GD2] Database schema đầy đủ 12 bảng, verify bằng Entity + test 
  UNIQUE/CASCADE constraint thật trên MySQL. Bài học lớn nhất: debug FK error 
  bằng cách kiểm tra từng bước (SELECT trước khi INSERT/DELETE), không đoán mò.
  Đang dùng RuntimeException chung chung cho lỗi 'not found', cần thay bằng Custom Exception + GlobalExceptionHandler để trả đúng HTTP status code sau."

Đang dùng RuntimeException chung chung cho lỗi 'not found', cần thay bằng Custom Exception + GlobalExceptionHandler để trả đúng HTTP status code sau."
 — giờ chính là lúc thực hiện, vì bạn đã tự chứng kiến hậu quả thật của việc chưa làm việc này (2 API cùng bug giống nhau: getGoalById và trước đó createGoal).

 - Quyết định: 1 user có thể có nhiều Goal (không giới hạn ở DB), nhưng MVP giả định
   chỉ 1 Goal active tại 1 thời điểm, chưa thêm cột is_active/status.
   API GET /api/goals?userId=X trả về List (không phải object đơn) để không giới hạn tương lai.
   Cần bổ sung is_active nếu sau này thực sự cần nhiều Goal song song.




Ngày 3:
- [Hoàn thành] Full CRUD cho AvailableTimeSlot, test qua HTTP Client, cả 5 endpoint pass.
  Tốc độ làm nhanh hơn hẳn Goal vì đã quen pattern — nhưng vẫn mắc lỗi thứ tự tham số
  trong record (dù không phải lỗi thật, do tự đổi thứ tự khác gợi ý ban đầu) và thiếu
  Setter ở update() lúc đầu. Bài học: luôn tự đối chiếu kỹ giữa DTO/Entity, đừng tin
  vào "nhìn quen mắt".
  - [Quyết định kiến trúc quan trọng] Chọn Hướng B cho AI Dynamic Scheduling:
    Goal/examDate là "đường chân trời dài hạn", nhưng StudyPlan/StudySession chỉ
    sinh chi tiết theo TỪNG TUẦN (không sinh trước cả tháng). Mỗi tuần user tự chọn
    lại AvailableTimeSlot, hệ thống sinh lịch cho 7 ngày tới. Xử lý "bận đột xuất"
    không cần cơ chế re-schedule riêng phức tạp - tự nhiên được bù đắp khi tính lại
    ở tuần kế tiếp dựa trên tiến độ thực tế so với examDate.
    - [Phát hiện qua test thật] generateWeeklySessions() KHÔNG có tính Idempotent —
      gọi lại nhiều lần sẽ tạo trùng lặp StudySession cho cùng ngày. Đã verify bằng
      cách gọi API 2 lần, database có 6 dòng thay vì 3. Cần fix trước khi coi tính
      năng này hoàn thiện.
      - [Nợ kỹ thuật - đã cân nhắc, chưa fix] generateWeeklySessions() không có Idempotency check,
        có thể tạo trùng lặp session nếu gọi API 2 lần liên tiếp với cùng dữ liệu.
        Quyết định: chấp nhận rủi ro ở giai đoạn MVP vì tỷ lệ lỗi mạng/double-call thấp với
        quy mô user nhỏ. Sẽ fix bằng cách kiểm tra trùng theo TỪNG SLOT (không chặn cả API)
        khi làm tính năng sửa/xóa lịch, hoặc trước khi mở rộng user thật.
        - [Hoàn thành] StudySession: generateWeeklySessions() + CRUD cơ bản (get/getByPlan/updateStatus/delete).
          Đây là tính năng nghiệp vụ thật đầu tiên của dự án (không chỉ CRUD đơn thuần) —
          tự thiết kế và code được thuật toán tính ngày trong tuần (xử lý số âm/modulo),
          phân bổ skill round-robin. Phát hiện và ghi nhận nợ kỹ thuật Idempotency, quyết định
          hoãn fix vì rủi ro thấp ở giai đoạn MVP.
## 🐛 Bug Tracker cá nhân
> Ghi lại các lỗi đáng nhớ — để sau này gặp lỗi tương tự bạn tự tra cứu.

| # | Ngày | Lỗi (copy message) | Nguyên nhân | Cách fix | Tags |
|---|------|-------------------|------------|---------|------|
| 1 | | | | | |

---

## 📚 Tài liệu đã đọc
> Track những gì đã đọc, đừng đọc lại từ đầu mỗi lần.

| Ngày | Tài liệu | Link | Ghi chú / Điểm rút ra |
|------|---------|------|----------------------|
| | | | |

---

## 🏁 Checkpoint — Giai đoạn hoàn thành

| Giai đoạn | Mô tả | Ngày xong | Mentor review | Kết quả |
|----------|-------|----------|--------------|---------|
| Giai đoạn 0 | Chuẩn bị môi trường + PROJECT_LOG | | Xong  | ✅ |
| Giai đoạn 1 | Tự viết lại yêu cầu + User Stories | | Xong |  | ✅ |
| Giai đoạn 2 | Tự thiết kế Database + DDL | | Xong |  | ✅ |
| Giai đoạn 3 | Auth & User module | | Chưa | ⏳ |
| Giai đoạn 4 | Goal, Test, Question Bank CRUD | | Chưa | ⏳ |
| Giai đoạn 5 | Diagnostic Rule-Based + Strategy Pattern | | Chưa | ⏳ |
| Giai đoạn 6 | Scheduling Rule-Based | | Chưa | ⏳ |
| Giai đoạn 7 | Cron Job Drift Detection | | Chưa | ⏳ |
| Giai đoạn 8 | Frontend kết nối end-to-end | | Chưa | ⏳ |
| Giai đoạn 9 | Tích hợp AI (Gemini) | | Chưa | ⏳ |
| Giai đoạn 10 | Test & Deploy | | Chưa | ⏳ |

---

## 📅 Entries (Nhật ký theo ngày)

---

## 03/08/2026 — Giai đoạn 0 — Bắt đầu dự án

### ✅ Hôm nay làm được
- Đọc hiểu tài liệu BA/SA của dự án (business-logic.md)
- Đọc lộ trình thực chiến (lo-linh-thiet-ke.md)
- Tạo PROJECT_LOG.md

### ❌ Lỗi gặp phải
_(chưa có — mới bắt đầu)_

### 🔍 Nguyên nhân
_N/A_

### 🔧 Cách fix
_N/A_

### 💡 Học được gì mới
- Dự án có 3 AI core features: AI Diagnostics, AI Dynamic Scheduling, Natural Language Reporting
- Luồng quan trọng nhất: Goal → Time Slots → AI sinh Study Plan → Track → Drift Detection → Re-schedule
- `business-logic.md` và `Smart-Learning-Analytics_BA-SA-Document.md` là cùng 1 tài liệu, lưu 2 chỗ

### ❓ Câu hỏi còn mở
- _(Ghi vào đây khi bạn đọc docs và chưa hiểu điều gì)_

### ⏭️ Kế hoạch buổi tiếp theo
- Setup dependencies trong build.gradle (MySQL, JPA, Flyway, Lombok, Validation)
- Tự vẽ ERD trước khi code Entity
- Giai đoạn 0: đảm bảo app khởi động không lỗi sau khi thêm dependencies

---

<!-- COPY TEMPLATE NÀY MỖI LẦN MỞ BUỔI CODE MỚI -->
<!--
## DD/MM/YYYY — Giai đoạn X — [Tóm tắt 1 dòng]

### ✅ Hôm nay làm được

### ❌ Lỗi gặp phải

### 🔍 Nguyên nhân

### 🔧 Cách fix

### 💡 Học được gì mới

### ❓ Câu hỏi còn mở

### ⏭️ Kế hoạch buổi tiếp theo
-->
