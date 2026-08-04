# 📚 Hướng Dẫn Entity — Smart Learning Analytics

> Tài liệu này giải thích từng bảng trong cơ sở dữ liệu theo ngôn ngữ dễ hiểu, dành cho người mới bắt đầu với JPA / Spring Boot.
> Đọc kèm với `PROJECT_LOG.md` để hiểu toàn bộ hành trình thiết kế.

---

## Mục lục

1. [Tổng quan sơ đồ quan hệ](#1-tổng-quan-sơ-đồ-quan-hệ)
2. [Giải thích các annotation dùng chung](#2-giải-thích-các-annotation-dùng-chung)
3. [users — Người dùng](#3-bảng-users)
4. [skill_tags — Nhãn kỹ năng](#4-bảng-skill_tags)
5. [goals — Mục tiêu học tập](#5-bảng-goals)
6. [available_time_slots — Khung giờ rảnh](#6-bảng-available_time_slots)
7. [study_plans — Kế hoạch học tập](#7-bảng-study_plans)
8. [study_sessions — Buổi học](#8-bảng-study_sessions)
9. [question_banks — Ngân hàng câu hỏi](#9-bảng-question_banks)
10. [tests — Bài kiểm tra](#10-bảng-tests)
11. [test_questions — Câu hỏi trong bài kiểm tra](#11-bảng-test_questions)
12. [test_results — Kết quả kiểm tra](#12-bảng-test_results)
13. [test_result_details — Chi tiết từng câu trả lời](#13-bảng-test_result_details)
14. [diagnostic_reports — Báo cáo chẩn đoán điểm yếu](#14-bảng-diagnostic_reports)
15. [Quy tắc xóa dữ liệu (CASCADE vs RESTRICT)](#15-quy-tắc-xóa-dữ-liệu)
16. [💡 Bài học thiết kế rút ra từ PROJECT_LOG](#16-bài-học-thiết-kế-rút-ra-từ-project_log)

---

## 1. Tổng quan sơ đồ quan hệ

Luồng nghiệp vụ chính của hệ thống:
> **Goal → Time Slots → AI sinh Study Plan → Track → Drift Detection → Re-schedule**

```
users
 ├──< goals                  (1 user có nhiều goal)
 │     └──< study_plans      (1 goal có nhiều phiên bản kế hoạch)
 │           └──< study_sessions   (1 plan có nhiều buổi học)
 │
 ├──< available_time_slots   (user đăng ký khung giờ rảnh trong tuần)
 │
 └──< test_results           (user làm bài và có kết quả)
       ├──< test_result_details   (chi tiết từng câu trả lời đúng/sai)
       └──< diagnostic_reports   (AI chẩn đoán điểm yếu từ kết quả)

skill_tags  ────── (bảng từ điển kỹ năng — dùng chung, không bị xóa theo ai)
 ├──< question_banks         (câu hỏi thuộc skill nào)
 ├──< study_sessions         (buổi học ôn skill nào)
 └──< diagnostic_reports     (chẩn đoán skill nào đang yếu)

tests
 └──< test_questions         (1 bài test chứa nhiều câu hỏi)
```

---

## 2. Giải thích các annotation dùng chung

Trước khi đọc từng bảng, hãy hiểu các từ khóa hay xuất hiện:

| Annotation | Ý nghĩa đơn giản |
|---|---|
| `@Entity` | Đánh dấu class Java này tương ứng với 1 bảng trong database |
| `@Table(name = "...")` | Chỉ định tên bảng trong database (nếu không có, JPA tự đặt theo tên class) |
| `@Id` | Trường này là **khóa chính** (Primary Key) |
| `@GeneratedValue(IDENTITY)` | Giá trị ID tự tăng — database tự tạo, không cần nhập |
| `@Column(nullable = false)` | Trường **bắt buộc phải có giá trị**, không được để trống (NOT NULL) |
| `@Column(unique = true)` | Giá trị phải **duy nhất**, không được trùng trong toàn bảng |
| `@Column(length = N)` | Giới hạn độ dài tối đa của chuỗi văn bản |
| `@ManyToOne` | Nhiều bản ghi ở bảng này → 1 bản ghi ở bảng kia (quan hệ n-1) |
| `@JoinColumn(name = "...")` | Tên cột **khóa ngoại** (Foreign Key) lưu trong database |
| `@Enumerated(EnumType.STRING)` | Lưu giá trị Enum dưới dạng chuỗi chữ (ví dụ `"PENDING"`) thay vì số |
| `@CreationTimestamp` | Tự động ghi thời điểm tạo bản ghi, không cần nhập tay |
| `@Builder.Default` | Khi dùng Builder pattern, trường này có giá trị mặc định nếu không truyền vào |
| `fetch = FetchType.LAZY` | **Không tải dữ liệu liên quan ngay**, chỉ tải khi thực sự truy cập — giúp tăng hiệu năng |
| `@OnDelete(action = CASCADE)` | Quy tắc xóa được đặt ở **tầng database** (khác với `cascade` của JPA ở tầng Java) |

---

## 3. Bảng `users`

> Lưu thông tin tài khoản người dùng. Đây là bảng trung tâm — hầu hết các bảng khác đều liên kết về đây.

| Trường | Kiểu dữ liệu | Ý nghĩa |
|---|---|---|
| `username` | `String` (tối đa 50 ký tự, unique) | Tên đăng nhập — phải **duy nhất** trong hệ thống, không được trùng với người khác |
| `password` | `String` | Mật khẩu (nên lưu dạng hash, không lưu plain text) |
| `createdAt` | `LocalDateTime` | Thời điểm tạo tài khoản — **tự động ghi**, không cần nhập |

> ⚠️ **Lưu ý từ PROJECT_LOG:** Spring Security / JWT chưa được thêm vào ở giai đoạn đầu.
> Hiện tại `user_id` được truyền trực tiếp qua request param/body thay vì lấy từ token.
> Cần **quay lại thêm Auth thật ở giai đoạn sau** và sửa lại tất cả các endpoint nhận `user_id`.

---

## 4. Bảng `skill_tags`

> Danh mục các kỹ năng/chủ đề học (ví dụ: "Listening", "Reading", "Grammar", "Vocabulary"...).
> Bảng này hoạt động như một **từ điển nhãn độc lập** — không bị xóa theo bất kỳ ai.

| Trường | Kiểu dữ liệu | Ý nghĩa |
|---|---|---|
| `name` | `String` (tối đa 100 ký tự, unique) | Tên của kỹ năng — phải **duy nhất**, ví dụ `"Listening"`, `"Grammar"` |

> 💡 **Thiết kế:** `skill_tags` được tách thành bảng riêng vì nó được dùng ở **nhiều chỗ khác nhau**
> (`question_banks`, `study_sessions`, `diagnostic_reports`). Nếu nhúng thẳng tên kỹ năng vào từng bảng dưới dạng `String`, khi cần đổi tên thì phải sửa hàng nghìn dòng dữ liệu.

---

## 5. Bảng `goals`

> Mục tiêu học tập của người dùng — ví dụ: "Đạt 750 điểm TOEIC vào ngày 30/09/2026".
> Đây là điểm khởi đầu của toàn bộ luồng nghiệp vụ.

| Trường | Kiểu dữ liệu | Ý nghĩa |
|---|---|---|
| `user` | FK → `users` | **Chủ nhân** của mục tiêu này. Nếu xóa user → goal cũng bị xóa theo (CASCADE) |
| `targetScore` | `Integer` | Điểm số mục tiêu muốn đạt được (ví dụ: `750`) |
| `examDate` | `LocalDate` | Ngày dự thi — chỉ lưu ngày, không có giờ |
| `createdAt` | `LocalDateTime` | Thời điểm tạo mục tiêu — tự động ghi |

---

## 6. Bảng `available_time_slots`

> Người dùng khai báo **khung giờ rảnh cố định trong tuần** để hệ thống dùng khi tự động lên lịch học.
> Ví dụ: "Thứ 2 từ 19:00 đến 21:00".

| Trường | Kiểu dữ liệu | Ý nghĩa |
|---|---|---|
| `user` | FK → `users` | Người dùng nào đăng ký khung giờ này. Xóa user → slot cũng xóa (CASCADE) |
| `dayOfWeek` | `Byte` | Ngày trong tuần theo chuẩn **ISO-8601**: `1` = Thứ Hai, `2` = Thứ Ba, ..., `7` = Chủ Nhật |
| `startTime` | `LocalTime` | Giờ bắt đầu rảnh (chỉ lưu giờ:phút, không có ngày) |
| `endTime` | `LocalTime` | Giờ kết thúc rảnh |

> 💡 **Quyết định thiết kế từ PROJECT_LOG:** Dùng số `1–7` theo chuẩn **ISO-8601** (`1 = Thứ Hai`)
> thay vì kiểu Mỹ (`0 = Chủ Nhật`). Lý do: nhất quán với Java `DayOfWeek` và dễ đọc hơn cho người dùng Việt Nam.

---

## 7. Bảng `study_plans`

> Kế hoạch học tập được hệ thống sinh ra dựa trên mục tiêu của user.
> Một goal có thể có **nhiều phiên bản** kế hoạch khi điều chỉnh theo kết quả học.

| Trường | Kiểu dữ liệu | Ý nghĩa |
|---|---|---|
| `goal` | FK → `goals` | Kế hoạch này phục vụ mục tiêu nào. Xóa goal → plan cũng xóa (CASCADE) |
| `previousPlan` | FK → `study_plans` (**tự tham chiếu**) | Kế hoạch phiên bản trước đó — `null` nếu là kế hoạch đầu tiên |
| `version` | `Integer` | Số phiên bản (`1`, `2`, `3`,...) — tăng mỗi khi kế hoạch được AI tái tạo |
| `createdAt` | `LocalDateTime` | Thời điểm tạo kế hoạch — tự động ghi |

> 💡 **Khái niệm Self-Referencing (Tự tham chiếu):** Một bản ghi có thể trỏ đến chính bảng của nó.
> `previousPlan` là FK trỏ về bảng `study_plans` chính nó — tạo thành một **chuỗi lịch sử**:
> `plan v3 → plan v2 → plan v1 → null`.
> Thiết kế này cho phép truy vết lịch sử điều chỉnh kế hoạch mà không cần bảng phụ.

---

## 8. Bảng `study_sessions`

> Mỗi **buổi học cụ thể** được lên lịch theo kế hoạch — ví dụ: "Thứ 2 ngày 05/08, từ 19:00–21:00, ôn Listening".

| Trường | Kiểu dữ liệu | Ý nghĩa |
|---|---|---|
| `studyPlan` | FK → `study_plans` | Buổi học này nằm trong kế hoạch nào. Xóa plan → session cũng xóa (CASCADE) |
| `skillTag` | FK → `skill_tags` | Buổi học này tập trung vào **kỹ năng nào**. Không thể xóa SkillTag nếu còn session (RESTRICT) |
| `sessionDate` | `LocalDate` | Ngày diễn ra buổi học |
| `startTime` | `LocalTime` | Giờ bắt đầu buổi học |
| `endTime` | `LocalTime` | Giờ kết thúc buổi học |
| `status` | `SessionStatus` (Enum) | Trạng thái: `PENDING` (chưa học), `COMPLETED` (đã xong), `MISSED` (bỏ lỡ) |

> `status` mặc định là `PENDING` khi tạo, sẽ được cập nhật bởi user hoặc Cron Job kiểm tra drift (Giai đoạn 7).

---

## 9. Bảng `question_banks`

> Kho lưu trữ tất cả các câu hỏi. Câu hỏi được **tái sử dụng** trong nhiều bài kiểm tra khác nhau.

| Trường | Kiểu dữ liệu | Ý nghĩa |
|---|---|---|
| `skillTag` | FK → `skill_tags` | Câu hỏi này kiểm tra **kỹ năng nào**. Không thể xóa SkillTag nếu còn câu hỏi (RESTRICT) |
| `content` | `String` (TEXT) | Nội dung câu hỏi — dùng kiểu `TEXT` của database để lưu văn bản dài tùy ý |
| `isDeleted` | `Boolean` | **Soft delete flag**: `false` = còn hoạt động, `true` = đã ẩn đi (xóa mềm) |

> 💡 **Kỹ thuật Soft Delete:** Thay vì `DELETE` thật, ta đánh dấu `isDeleted = true`.
> **Lý do:** Nếu xóa cứng, các bản ghi `test_result_details` và `test_questions` đang tham chiếu đến câu hỏi đó sẽ bị lỗi (vi phạm RESTRICT). Soft delete cho phép "ẩn" câu hỏi khỏi hệ thống mà không mất dữ liệu lịch sử thi của user.

---

## 10. Bảng `tests`

> Một **bộ đề kiểm tra** — chứa tiêu đề và thời gian tạo.
> Danh sách câu hỏi trong đề được quản lý ở bảng `test_questions`.

| Trường | Kiểu dữ liệu | Ý nghĩa |
|---|---|---|
| `title` | `String` | Tên bộ đề, ví dụ: `"Đề thi thử TOEIC tháng 8"` |
| `createdAt` | `LocalDateTime` | Thời điểm tạo bộ đề — tự động ghi |

---

## 11. Bảng `test_questions`

> Bảng **nối** (Junction Table) — kết nối bài kiểm tra với các câu hỏi từ ngân hàng.
> Quan hệ nhiều-nhiều: một bài test có nhiều câu hỏi, một câu hỏi xuất hiện trong nhiều bài test.

| Trường | Kiểu dữ liệu | Ý nghĩa |
|---|---|---|
| `test` | FK → `tests` | Bài kiểm tra nào chứa câu hỏi này. Xóa test → các dòng liên kết cũng xóa (CASCADE) |
| `question` | FK → `question_banks` | Câu hỏi nào được thêm vào. Không thể xóa câu hỏi nếu còn trong bài test (RESTRICT) |

> 🔒 **Unique Constraint `uk_test_question` trên `(test_id, question_id)`:**
> Đảm bảo **một câu hỏi không thể xuất hiện hai lần trong cùng một bài test**.
> Đây là ví dụ của *Composite Unique Constraint* — ràng buộc kết hợp nhiều cột.

---

## 12. Bảng `test_results`

> Lưu **kết quả tổng hợp** mỗi lần user hoàn thành một bài kiểm tra.

| Trường | Kiểu dữ liệu | Ý nghĩa |
|---|---|---|
| `user` | FK → `users` | Người dùng nào làm bài. Xóa user → kết quả cũng xóa (CASCADE) |
| `test` | FK → `tests` | Bài kiểm tra nào được làm. **Không được xóa** bài test nếu còn kết quả liên kết (RESTRICT) |
| `totalScore` | `Integer` | Tổng điểm đạt được — mặc định `0` khi mới tạo, cập nhật sau khi chấm xong |
| `takenAt` | `LocalDateTime` | Thời điểm làm bài — tự động ghi |

---

## 13. Bảng `test_result_details`

> Chi tiết từng câu trả lời — ghi lại chính xác user trả lời **đúng hay sai** ở từng câu hỏi.
> Dữ liệu này là nguyên liệu để AI chẩn đoán điểm yếu (→ `diagnostic_reports`).

| Trường | Kiểu dữ liệu | Ý nghĩa |
|---|---|---|
| `testResult` | FK → `test_results` | Thuộc về lần làm bài nào. Xóa kết quả → chi tiết cũng xóa (CASCADE) |
| `question` | FK → `question_banks` | Câu hỏi nào đã được trả lời. Không thể xóa câu hỏi nếu còn chi tiết (RESTRICT) |
| `isCorrect` | `Boolean` | `true` = trả lời đúng, `false` = trả lời sai |

> 🔒 **Unique Constraint `uk_result_question` trên `(test_result_id, question_id)`:**
> Một câu hỏi chỉ xuất hiện **một lần** trong một lần làm bài — tránh ghi trùng kết quả.

---

## 14. Bảng `diagnostic_reports`

> Kết quả **chẩn đoán điểm yếu** sau khi làm bài — AI phân tích user đang yếu kỹ năng nào và ở mức độ bao nhiêu.
> Đây là đầu ra quan trọng nhất của luồng AI, làm đầu vào cho việc tái tạo kế hoạch học.

| Trường | Kiểu dữ liệu | Ý nghĩa |
|---|---|---|
| `user` | FK → `users` | Báo cáo của người dùng nào. Xóa user → báo cáo cũng xóa (CASCADE) |
| `testResult` | FK → `test_results` | Báo cáo được tạo từ kết quả làm bài nào. Xóa kết quả → báo cáo cũng xóa (CASCADE) |
| `weakSkill` | FK → `skill_tags` | Kỹ năng nào đang **yếu** theo chẩn đoán. Không thể xóa SkillTag nếu còn báo cáo (RESTRICT) |
| `masteryScore` | `BigDecimal` (5 chữ số, 2 thập phân) | Điểm **thành thạo** kỹ năng — từ `0.00` đến `100.00`. Ví dụ `45.75` = đạt 45.75% |
| `createdAt` | `LocalDateTime` | Thời điểm tạo báo cáo — tự động ghi |

> 💡 **Tại sao dùng `BigDecimal` thay vì `Double`?**
> `Double` có lỗi làm tròn số nhị phân (ví dụ `0.1 + 0.2` cho ra `0.30000000000000004`).
> `BigDecimal` tính chính xác tuyệt đối — quan trọng khi làm việc với điểm số và tỉ lệ phần trăm.

> 🔒 **Unique Constraint `uk_diagnostic_skill` trên `(test_result_id, weak_skill_id)`:**
> Một kỹ năng chỉ có **một báo cáo** cho một lần thi — không tạo 2 chẩn đoán trùng skill.

> ⏳ **Roadmap (từ PROJECT_LOG):** Trong tương lai, cần nghiên cứu thuật toán **Forgetting Curve / Spaced Repetition (SM-2)** để tự động nhắc lại kỹ năng đã lâu chưa ôn. Trường `created_at` ở đây sẽ là dữ liệu đầu vào quan trọng. Có thể cần thêm bảng `review_history` nếu muốn tách biệt lịch sử ôn tập khỏi chẩn đoán.

---

## 15. Quy tắc xóa dữ liệu

### 🔴 ON DELETE CASCADE — "Xóa cha thì con tự mất"

Bản ghi con liên kết sẽ **tự động bị xóa** khi bản ghi cha bị xóa.

```
Xóa User         → tự xóa: goals, available_time_slots, test_results, diagnostic_reports
Xóa Goal         → tự xóa: study_plans
Xóa StudyPlan    → tự xóa: study_sessions
Xóa TestResult   → tự xóa: test_result_details, diagnostic_reports
Xóa Test (bộ đề) → tự xóa: test_questions (bản ghi liên kết đề–câu hỏi)
```

### 🟡 ON DELETE RESTRICT — "Không được xóa nếu còn con trỏ đến"

Database sẽ **từ chối lệnh xóa** nếu vẫn còn bản ghi con tham chiếu. Phải xóa/ẩn con trước.

```
Không xóa được SkillTag     nếu còn: question_banks, study_sessions, diagnostic_reports dùng nó
Không xóa được QuestionBank nếu còn: test_questions, test_result_details dùng nó
Không xóa được Test (bộ đề) nếu còn: test_results dùng nó
```

> **Tại sao phân biệt CASCADE và RESTRICT?**
> - **CASCADE** áp dụng cho dữ liệu "thuộc về" cá nhân user — khi user xóa tài khoản, toàn bộ dữ liệu riêng tư nên được dọn sạch.
> - **RESTRICT** bảo vệ dữ liệu **dùng chung** (câu hỏi, kỹ năng, bộ đề) — ngăn vô tình xóa một câu hỏi đang được tham chiếu trong kết quả thi của nhiều người, gây mất dữ liệu lịch sử không thể phục hồi.

---

## 16. 💡 Bài học thiết kế rút ra từ PROJECT_LOG

Phần này tổng hợp các quyết định và bài học quan trọng được ghi lại trong quá trình xây dựng entity.
Đây là những điều **người mới học hay bỏ qua** nhưng lại rất quan trọng trong thực tế.

---

### 16.1. `@OnDelete` (DB) vs `cascade` của JPA (Java) — KHÔNG dùng cả hai

```java
// ✅ ĐÚNG — chỉ chọn một trong hai:
// Cách 1: Hibernate xử lý ở tầng DATABASE (dùng trong project này)
@OnDelete(action = OnDeleteAction.CASCADE)

// Cách 2: JPA xử lý ở tầng JAVA khi gọi entityManager.remove()
@ManyToOne(cascade = CascadeType.REMOVE)
```

> **Giải thích sự khác biệt:**
>
> | | `@OnDelete` (DB-level) | JPA `cascade = REMOVE` (Java-level) |
> |---|---|---|
> | Xử lý ở đâu | Trực tiếp trong database | Trong JPA/Hibernate (tầng Java) |
> | Khi nào hoạt động | Bất kể ai xóa (kể cả query SQL thủ công) | Chỉ khi gọi `entityManager.remove()` |
> | Hiệu năng | Nhanh hơn (1 câu SQL duy nhất) | Chậm hơn (JPA load từng bản ghi rồi xóa) |
>
> **Kết luận:** Nếu dùng `@OnDelete`, **đừng thêm** `cascade = CascadeType.REMOVE` nữa —
> nếu không sẽ cố gắng xóa 2 lần, gây lỗi không rõ ràng.

---

### 16.2. Dùng `ddl-auto = update` khi học, chuyển sang Flyway khi deploy

```yaml
# application.yml — giai đoạn học/dev
spring:
  jpa:
    hibernate:
      ddl-auto: update   # Hibernate tự tạo/sửa bảng theo entity — tiện khi học
```

> **Vì sao không dùng `update` ở production?**
> `ddl-auto: update` chỉ **thêm** cột/bảng mới, không bao giờ **xóa** cột cũ hay sửa kiểu dữ liệu.
> Điều này dễ dẫn đến schema database bị "bẩn" theo thời gian — có cột thừa không ai dùng.
>
> **Flyway** (Giai đoạn 10) cho phép viết script migration SQL rõ ràng, kiểm soát từng thay đổi schema,
> an toàn cho production vì có thể rollback được.

---

### 16.3. Self-Referencing — Bảng tự tham chiếu chính mình

`StudyPlan.previousPlan` là FK trỏ về chính bảng `study_plans`.

```java
@JoinColumn(name = "previous_plan_id")   // nullable — plan đầu tiên sẽ là null
@ManyToOne(fetch = FetchType.LAZY)
private StudyPlan previousPlan;          // FK → study_plans(id)
```

> **Khi nào dùng self-referencing?**
> - Khi cần lưu **lịch sử phiên bản** của cùng một thực thể (như `StudyPlan`)
> - Khi cần biểu diễn **cây phân cấp** (category con của category cha)
> - Khi cần **linked list** (chuỗi các bản ghi liên kết nhau)
>
> **Lưu ý:** Cột FK tự tham chiếu **phải để nullable** (không có `nullable = false`)
> vì bản ghi đầu tiên trong chuỗi không có "cha" nào.

---

### 16.4. Bảng từ điển (Lookup Table) vs nhúng chuỗi trực tiếp

`skill_tags` là ví dụ điển hình của pattern **Lookup Table**:

```
❌ Cách tệ — nhúng tên kỹ năng trực tiếp:
study_sessions.skill_name = "Listening"   ← chuỗi thuần, không kiểm soát được

✅ Cách tốt — tách bảng từ điển:
study_sessions.skill_tag_id = 1  →  skill_tags(id=1, name="Listening")
```

> **Lợi ích của Lookup Table:**
> - Đổi tên kỹ năng chỉ cần sửa **1 dòng** trong `skill_tags`, ảnh hưởng tức thì đến toàn bộ dữ liệu.
> - Tránh lỗi chính tả ("Listenning" vs "Listening") — vì chỉ lưu ID, không lưu chuỗi.
> - Dễ JOIN và GROUP BY khi phân tích dữ liệu.

---

### 16.5. `FetchType.LAZY` — Không tải dữ liệu khi chưa cần

```java
@ManyToOne(fetch = FetchType.LAZY)   // ← LUÔN nên dùng LAZY cho @ManyToOne
@JoinColumn(name = "user_id")
private User user;
```

> **Tại sao luôn nên dùng LAZY?**
>
> Nếu dùng `FetchType.EAGER` (mặc định của `@ManyToOne`), mỗi khi load một `Goal`,
> Hibernate sẽ **tự động load cả bản ghi `User`** kèm theo — dù bạn không cần dùng.
>
> Với `LAZY`, JPA chỉ load `User` khi code thực sự gọi `goal.getUser()`.
> Điều này giảm đáng kể số câu SQL được thực thi — đặc biệt khi load danh sách nhiều bản ghi.
>
> **Cạm bẫy phổ biến:** Nếu truy cập `goal.getUser()` **sau khi đóng Session JPA** (ví dụ khi đã return từ Service),
> sẽ gặp lỗi `LazyInitializationException`. Giải pháp: dùng DTO để map dữ liệu ngay trong transaction.

---

### 16.6. Composite Unique Constraint — Ràng buộc kết hợp nhiều cột

```java
@Table(
    name = "test_questions",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_test_question",
        columnNames = {"test_id", "question_id"}   // ← kết hợp 2 cột
    )
)
```

> **Sự khác biệt với `@Column(unique = true)`:**
> - `@Column(unique = true)` → mỗi cột riêng lẻ phải duy nhất trong toàn bảng.
> - `@UniqueConstraint` → **tổ hợp** của nhiều cột phải duy nhất.
>
> Ví dụ: `test_id=1, question_id=5` đã tồn tại.
> Bạn vẫn có thể thêm `test_id=2, question_id=5` (cùng câu hỏi nhưng bài test khác) — hoàn toàn hợp lệ.
> Chỉ bị từ chối nếu thêm lại đúng `test_id=1, question_id=5`.

---

*Tài liệu được tạo và duy trì song song với source code — cập nhật lần cuối: 2026-08-04*
