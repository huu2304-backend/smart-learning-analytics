# TÀI LIỆU PHÂN TÍCH NGHIỆP VỤ & THIẾT KẾ SƠ BỘ
## Dự án: Smart Learning Analytics (Hệ thống Phân tích và Quản lý Lộ trình Học tập thông minh)

**Người soạn thảo:** Senior Business Analyst & System Architect
**Ngày:** 28/07/2026
**Phạm vi:** Backend Java Spring Boot, Frontend React, tích hợp AI cho 3 tính năng cốt lõi

---

## PHẦN 1: XÁC ĐỊNH ĐỐI TƯỢNG NGƯỜI DÙNG (USER ROLES)

| Vai trò | Mô tả | Quyền hạn chính |
|---|---|---|
| **Học viên (Learner)** | Người dùng chính, đăng ký ôn thi chứng chỉ (IELTS, TOEIC...) | - Thiết lập mục tiêu học tập (Goal)<br>- Làm bài test/diagnostic<br>- Xem lộ trình học được AI sinh ra<br>- Điều chỉnh khung giờ rảnh<br>- Xem báo cáo tuần, dự báo điểm số<br>- Đánh dấu hoàn thành/bỏ lỡ buổi học |
| **Quản trị viên nội dung (Content Admin/Editor)** | Quản lý ngân hàng câu hỏi, tài liệu học | - CRUD Question Bank, Course Material<br>- Gắn tag kỹ năng (skill tag) cho từng câu hỏi<br>- Cấu hình bộ đề chuẩn theo từng chứng chỉ |
| **Quản trị viên hệ thống (System Admin)** | Quản lý vận hành, người dùng, cấu hình hệ thống | - Quản lý tài khoản, phân quyền<br>- Theo dõi log, giám sát AI Service (usage, chi phí API)<br>- Cấu hình tham số hệ thống (VD: ngưỡng cảnh báo trễ tiến độ) |
| **Hệ thống tự động (Scheduler/Cron Job Service)** | Tác nhân không giám sát trực tiếp bởi con người, chạy định kỳ | - Kích hoạt tái cấu trúc lịch học khi phát hiện lệch tiến độ<br>- Kích hoạt sinh báo cáo tuần tự động<br>- Gửi notification nhắc nhở |
| **AI Service (Internal Microservice/External API)** | Không phải "người dùng" theo nghĩa UI nhưng là actor quan trọng trong luồng nghiệp vụ | - Nhận request phân tích (diagnostic, scheduling, reporting)<br>- Trả về kết quả có cấu trúc (JSON) cho Backend xử lý tiếp |
| **Phụ huynh/Người giám sát (Guardian) — *tùy chọn mở rộng*** | Theo dõi tiến độ của học viên (đối tượng học sinh) | - Xem báo cáo tổng quan (read-only)<br>- Nhận thông báo cảnh báo |

> **Ghi chú kiến trúc:** "Hệ thống tự động" và "AI Service" không phải role đăng nhập trong bảng `users`, nhưng cần được mô hình hóa như **actor trong Use Case Diagram** vì chúng khởi tạo các luồng nghiệp vụ quan trọng (không do người dùng chủ động bấm nút).

---

## PHẦN 2: DANH SÁCH USER STORIES

### Epic A — Quản lý Lộ trình học tập (Study Plan Management)
*Bao gồm: AI Diagnostics (khởi tạo) + AI Dynamic Scheduling*

| # | User Story | Ghi chú kỹ thuật |
|---|---|---|
| A1 | Là một **Học viên**, tôi muốn khai báo mục tiêu điểm số và ngày thi để hệ thống hiểu được ràng buộc thời gian của tôi | Input: target_score, exam_date, current_level (optional) |
| A2 | Là một **Học viên**, tôi muốn khai báo khung giờ rảnh trong tuần (VD: sáng T2-T4, tối cuối tuần) để hệ thống chỉ xếp lịch vào thời gian tôi thực sự có thể học | Cần UI dạng calendar/time-slot picker |
| A3 | Là một **Học viên**, tôi muốn hệ thống tự động sinh lộ trình học chi tiết theo ngày/tuần dựa trên điểm yếu và thời gian còn lại | Trigger gọi AI Dynamic Scheduling Service |
| A4 | Là một **Học viên**, tôi muốn xem trực quan lộ trình học (dạng timeline/calendar) để nắm được kế hoạch tổng thể | |
| A5 | Là một **Học viên**, tôi muốn đánh dấu một buổi học là "đã hoàn thành" hoặc "bỏ lỡ" để hệ thống cập nhật tiến độ thực tế | Trigger sự kiện re-scheduling nếu bỏ lỡ |
| A6 | Là **Hệ thống tự động**, tôi muốn phát hiện khi học viên bỏ lỡ buổi học quá X ngày để tự động kích hoạt tái cấu trúc lộ trình | Cron job chạy định kỳ (VD: mỗi ngày 00:00) |
| A7 | Là một **Học viên**, tôi muốn nhận thông báo khi lộ trình của tôi được tái cấu trúc, kèm lý do thay đổi | Notification + giải trình minh bạch (explainability) |
| A8 | Là một **Học viên**, tôi muốn điều chỉnh thủ công mục tiêu (VD: dời ngày thi) để hệ thống sinh lại lộ trình phù hợp | |

### Epic B — Làm bài Test & Chẩn đoán (Testing & Diagnostics)
*AI Diagnostics*

| # | User Story | Ghi chú kỹ thuật |
|---|---|---|
| B1 | Là một **Học viên**, tôi muốn làm bài test đầu vào (placement test) để hệ thống xác định trình độ hiện tại của tôi | |
| B2 | Là một **Học viên**, tôi muốn làm các bài luyện tập theo từng kỹ năng (nghe, nói, đọc, viết, ngữ pháp, từ vựng) để tích lũy dữ liệu học tập | |
| B3 | Là một **Học viên**, tôi muốn xem báo cáo chẩn đoán chỉ ra tôi đang yếu ở kỹ năng/phần kiến thức nào sau mỗi bài test | Trigger AI Diagnostics Service phân tích lịch sử làm bài |
| B4 | Là một **Học viên**, tôi muốn xem điểm số dự báo (predicted score) cho kỳ thi thật dựa trên tiến độ hiện tại | Model dự báo cần input: lịch sử điểm, tốc độ tiến bộ, thời gian còn lại |
| B5 | Là một **Học viên**, tôi muốn hệ thống gợi ý bài tập/tài liệu cụ thể nhắm vào điểm yếu đã chẩn đoán | Liên kết Question Bank theo skill tag |
| B6 | Là **Quản trị viên nội dung**, tôi muốn gắn tag kỹ năng cho từng câu hỏi để AI Diagnostics có dữ liệu chuẩn để phân tích | Data quality là điều kiện tiên quyết cho AI Diagnostics |

### Epic C — Báo cáo & Phân tích (Reporting & Analytics)
*Natural Language Reporting*

| # | User Story | Ghi chú kỹ thuật |
|---|---|---|
| C1 | Là **Hệ thống tự động**, tôi muốn tổng hợp số liệu học tập của từng học viên vào cuối mỗi tuần để chuẩn bị dữ liệu cho báo cáo | Cron job hàng tuần |
| C2 | Là một **Học viên**, tôi muốn nhận báo cáo tuần bằng ngôn ngữ tự nhiên (không chỉ số liệu khô khan) để dễ hiểu tình hình học tập của mình | Gọi LLM sinh nhận xét dựa trên số liệu tổng hợp |
| C3 | Là một **Học viên**, tôi muốn nhận cảnh báo chủ động khi tiến độ học có nguy cơ không đạt mục tiêu | Cảnh báo dựa trên ngưỡng (rule-based) kết hợp AI |
| C4 | Là một **Học viên**, tôi muốn xem lại lịch sử các báo cáo tuần trước để so sánh tiến bộ theo thời gian | |
| C5 | Là **Quản trị viên hệ thống**, tôi muốn xem dashboard tổng quan usage của AI Service (số lượng request, chi phí) để kiểm soát ngân sách vận hành | |

---

## PHẦN 3: QUY TRÌNH NGHIỆP VỤ — "AI DYNAMIC SCHEDULING"

### Bước 1: Thu thập Input ban đầu
1. Học viên nhập **mục tiêu** (`target_score`, `exam_date`) và **năng lực hiện tại** (lấy từ kết quả Diagnostic Test gần nhất, hoặc mặc định "chưa xác định" nếu là user mới).
2. Học viên khai báo **khung giờ rảnh** (`available_time_slots`) theo tuần (VD: Thứ 2, 4, 6: 19h-21h; Thứ 7, CN: 8h-11h).
3. Backend validate dữ liệu:
   - `exam_date` phải > ngày hiện tại + số ngày tối thiểu (VD: ≥ 14 ngày).
   - Tổng số giờ rảnh/tuần phải đủ ngưỡng tối thiểu để đạt target (nếu không đủ → cảnh báo ngay, đề xuất học viên tăng giờ rảnh hoặc lùi mục tiêu).

### Bước 2: Hệ thống sinh lộ trình (Plan Generation)
4. Backend tổng hợp **payload phân tích** gồm: điểm yếu hiện tại (từ Diagnostic), số ngày còn lại, tổng số giờ rảnh, mục tiêu điểm số.
5. Backend gọi **AI Scheduling Service** (nội bộ hoặc qua LLM/optimization engine) với payload trên.
6. AI Service trả về **lộ trình khung** (structured JSON): danh sách các `StudySession` gồm ngày, khung giờ, kỹ năng cần học, mức độ ưu tiên (weight theo độ yếu).
7. Backend lưu lộ trình vào bảng `StudyPlan` + `StudySession`, đồng thời versioning (`plan_version = 1`).
8. Frontend hiển thị lộ trình dạng calendar/timeline cho học viên xác nhận hoặc yêu cầu điều chỉnh thủ công.

### Bước 3: Theo dõi thực thi (Execution Tracking)
9. Mỗi ngày, học viên tương tác với `StudySession`: đánh dấu **Hoàn thành (Completed)**, **Bỏ lỡ (Missed)**, hoặc **Dời lịch (Rescheduled by user)**.
10. Mỗi hành động cập nhật `session_status` và ghi log vào `StudyProgressLog`.

### Bước 4: Phát hiện lệch tiến độ (Drift Detection) — Cron Job
11. **Cron Job** chạy định kỳ (VD: 00:00 hàng ngày) quét toàn bộ học viên đang có lộ trình active.
12. Với mỗi học viên, tính **chỉ số lệch tiến độ (Drift Score)**, dựa trên:
    - Số buổi Missed liên tiếp hoặc tỷ lệ Missed/Completed trong X ngày gần nhất.
    - Khoảng cách còn lại đến `exam_date` so với khối lượng kiến thức chưa hoàn thành.
13. Nếu `Drift Score` vượt ngưỡng cấu hình (VD: > 30% buổi học bị bỏ lỡ trong 7 ngày) → kích hoạt **quy trình tái cấu trúc (Re-scheduling)**.

### Bước 5: Tái cấu trúc lộ trình (Auto Re-scheduling)
14. Backend tổng hợp lại payload mới: các session còn lại chưa hoàn thành + kiến thức chưa đạt + thời gian còn lại đã rút ngắn.
15. Gọi lại **AI Scheduling Service** để sinh **lộ trình mới** (có thể: nén thời lượng, tăng cường độ, ưu tiên lại theo điểm yếu mới nhất từ Diagnostic gần nhất).
16. Backend tạo bản ghi `StudyPlan` mới với `plan_version = n+1`, giữ liên kết lịch sử (`previous_plan_id`) để có thể truy vết/so sánh.
17. Hệ thống gửi **Notification** cho học viên: thông báo lộ trình đã được điều chỉnh, kèm lý do ngắn gọn (VD: "Bạn đã bỏ lỡ 4/10 buổi học trong tuần, lộ trình được tối ưu lại để vẫn kịp mục tiêu ngày 15/09").
18. Học viên có thể **chấp nhận** lộ trình mới hoặc **yêu cầu điều chỉnh thủ công thêm** (VD: đổi khung giờ rảnh) → quay lại Bước 2.

### Sơ đồ luồng tóm tắt

```
[Học viên nhập Goal + Time Slot]
        ↓
[Validate input] → (không hợp lệ) → [Cảnh báo & yêu cầu điều chỉnh]
        ↓ (hợp lệ)
[Backend gọi AI Scheduling Service]
        ↓
[Lưu StudyPlan v1 + StudySession] → [Hiển thị cho Học viên]
        ↓
[Học viên thực thi: Completed/Missed] → [Ghi StudyProgressLog]
        ↓
[Cron Job: tính Drift Score hàng ngày]
        ↓
   Drift Score > ngưỡng? ──(Không)──→ [Tiếp tục theo dõi]
        │(Có)
        ↓
[Gọi lại AI Scheduling Service với dữ liệu mới]
        ↓
[Tạo StudyPlan v(n+1)] → [Notify học viên] → [Học viên xác nhận/điều chỉnh]
```

---

## PHẦN 4: THIẾT KẾ DỮ LIỆU CỐT LÕI (CORE ENTITIES)

### 4.1 Danh sách bảng đề xuất

| Bảng (Entity) | Mục đích |
|---|---|
| **users** | Lưu thông tin tài khoản, vai trò (role), thông tin cá nhân |
| **goals** | Mục tiêu học tập của học viên (điểm target, ngày thi, loại chứng chỉ) |
| **study_plans** | Phiên bản lộ trình học được AI sinh ra (có versioning) |
| **study_sessions** | Từng buổi học cụ thể trong một lộ trình (ngày, giờ, kỹ năng, trạng thái) |
| **study_progress_logs** | Log lịch sử hành động của học viên trên từng session (completed/missed/rescheduled) |
| **available_time_slots** | Khung giờ rảnh theo tuần mà học viên khai báo |
| **question_banks** | Ngân hàng câu hỏi, gắn tag kỹ năng, độ khó |
| **skill_tags** | Danh mục kỹ năng/chủ điểm kiến thức (từ vựng, ngữ pháp, nghe hiểu...) |
| **tests** | Định nghĩa một bài test (placement test, practice test, mock test...) |
| **test_results** | Kết quả một lần học viên làm bài test |
| **test_result_details** | Chi tiết từng câu trả lời trong 1 lần làm bài (để phục vụ AI Diagnostics phân tích sâu) |
| **diagnostic_reports** | Kết quả phân tích chẩn đoán điểm yếu + điểm dự báo tại 1 thời điểm |
| **weekly_reports** | Báo cáo tuần dạng natural language + số liệu tổng hợp |
| **notifications** | Thông báo gửi tới học viên (nhắc nhở, cảnh báo, thông báo tái cấu trúc lịch) |
| **ai_service_logs** | Log các lần gọi AI Service (request/response, latency, chi phí) — phục vụ giám sát vận hành |

### 4.2 Mô tả quan hệ giữa các Entity

| Quan hệ | Loại | Giải thích |
|---|---|---|
| `users` — `goals` | 1 - n | Một học viên có thể có nhiều mục tiêu theo thời gian (nhưng thường chỉ 1 goal *active*) |
| `goals` — `study_plans` | 1 - n | Một goal có thể sinh ra nhiều phiên bản lộ trình (do tái cấu trúc nhiều lần) |
| `study_plans` — `study_sessions` | 1 - n | Một lộ trình gồm nhiều buổi học cụ thể |
| `study_plans` — `study_plans` (self-reference qua `previous_plan_id`) | 1 - 1 (chain) | Lưu vết lịch sử versioning giữa các lần tái cấu trúc |
| `study_sessions` — `study_progress_logs` | 1 - n | Một session có thể có nhiều log hành động (VD: đánh dấu rồi sửa lại) |
| `users` — `available_time_slots` | 1 - n | Một học viên khai báo nhiều khung giờ rảnh trong tuần |
| `question_banks` — `skill_tags` | n - n | Một câu hỏi có thể thuộc nhiều tag kỹ năng; một tag áp dụng cho nhiều câu hỏi → cần bảng trung gian `question_skill_tags` |
| `tests` — `question_banks` | n - n | Một bài test gồm nhiều câu hỏi; một câu hỏi có thể thuộc nhiều đề test → bảng trung gian `test_questions` |
| `users` — `test_results` | 1 - n | Một học viên có nhiều lần làm bài |
| `test_results` — `test_result_details` | 1 - n | Một lần làm bài gồm nhiều chi tiết câu trả lời |
| `test_result_details` — `question_banks` | n - 1 | Mỗi chi tiết trả lời tham chiếu đến 1 câu hỏi cụ thể |
| `users` — `diagnostic_reports` | 1 - n | Một học viên có nhiều báo cáo chẩn đoán theo từng mốc thời gian |
| `diagnostic_reports` — `test_results` | 1 - n (hoặc n-n) | Một báo cáo chẩn đoán có thể dựa trên nhiều kết quả test trong 1 khoảng thời gian |
| `users` — `weekly_reports` | 1 - n | Một học viên nhận nhiều báo cáo tuần theo thời gian |
| `users` — `notifications` | 1 - n | Một học viên nhận nhiều thông báo |
| `study_plans` — `ai_service_logs` | 1 - n (tùy chọn liên kết) | Ghi log mỗi lần gọi AI Service để sinh/tái cấu trúc lộ trình |

### 4.3 Sơ đồ quan hệ tổng quan (mô tả dạng ERD rút gọn)

```
users (1) ───< (n) goals
users (1) ───< (n) available_time_slots
users (1) ───< (n) test_results ───< (n) test_result_details >─── (n) question_banks
users (1) ───< (n) diagnostic_reports
users (1) ───< (n) weekly_reports
users (1) ───< (n) notifications

goals (1) ───< (n) study_plans (self-ref: previous_plan_id)
study_plans (1) ───< (n) study_sessions ───< (n) study_progress_logs

question_banks (n) ─── (n) skill_tags        [qua question_skill_tags]
tests (n) ─── (n) question_banks             [qua test_questions]
```

> **Lưu ý kiến trúc:** Nên tách `ai_service_logs` thành bảng độc lập (không ràng buộc FK cứng bắt buộc) vì đây là dữ liệu vận hành/giám sát (observability), có thể lưu ở NoSQL hoặc time-series DB riêng nếu volume lớn, thay vì bắt buộc chung 1 RDBMS với dữ liệu nghiệp vụ.

---

## GỢI Ý BƯỚC TIẾP THEO

Nếu bạn muốn, tôi có thể tiếp tục hỗ trợ:
1. Thiết kế chi tiết **API Specification** (REST endpoints) cho 3 module cốt lõi.
2. Vẽ **ERD trực quan** (diagram) thay vì mô tả dạng text.
3. Thiết kế **luồng tích hợp AI Service** (prompt engineering, kiến trúc microservice, xử lý bất đồng bộ với message queue nếu cần).
4. Xây dựng **Non-functional Requirements** (bảo mật dữ liệu học tập, khả năng mở rộng, chi phí AI API).
