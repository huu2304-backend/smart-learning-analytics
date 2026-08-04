# LỘ TRÌNH THỰC CHIẾN: TỪ YÊU CẦU ĐẾN SẢN PHẨM
## Smart Learning Analytics — Kim chỉ nam cho Fresher

> **Luật chơi:** Ở mỗi bước, tôi sẽ nói "làm gì" và "đọc gì để tự biết cách làm" — không đưa code mẫu, không đưa đáp án đầy đủ. Sau khi làm xong mỗi bước, quay lại đưa tôi xem, tôi sẽ **review** (không sửa hộ) — chỉ ra vấn đề, bạn tự sửa. Nếu bí quá 30-45 phút không ra hướng, quay lại hỏi tôi *gợi ý nhỏ*, không hỏi đáp án.

---

## GIAI ĐOẠN 0 — CHUẨN BỊ TƯ DUY & MÔI TRƯỜNG

### Nhiệm vụ
1. Tạo 1 file `PROJECT_LOG.md` trong repo — đây là "nhật ký kỹ sư" của bạn. Mỗi ngày ghi lại: hôm nay làm gì, gặp lỗi gì, tự sửa thế nào, học được gì mới. (Đây là thói quen senior nào cũng có — không phải để khoe, mà để 3 tháng sau bạn tự đọc lại và thấy mình đã tiến bộ ra sao, hoặc lục lại cách bạn từng fix 1 lỗi tương tự.)
2. Setup repo Git với cấu trúc 2 thư mục: `backend/` (Spring Boot) và `frontend/` (React), có README mô tả sơ bộ.
3. Cài đặt công cụ bạn đã có sẵn theo preference (IntelliJ, WebStorm, XAMPP/Azure Data Studio) — đảm bảo chạy được "Hello World" ở cả 2 phía trước khi đi tiếp.

### Tài liệu cần tự đọc
- Git branching convention cơ bản (không cần Git Flow phức tạp, chỉ cần hiểu `main`, `develop`, `feature/xxx`) — tự search "Git branch naming convention for personal project".
- Cấu trúc thư mục chuẩn của 1 Spring Boot project (`src/main/java/.../controller`, `service`, `repository`, `entity`, `dto`, `config`) — đọc chính Spring Initializr docs khi bạn generate project.

### Definition of Done (tiêu chí hoàn thành)
- [ ] Repo có cấu trúc rõ ràng, README có mô tả project (copy ý chính từ tài liệu BA trước).
- [ ] Backend chạy `mvn spring-boot:run` không lỗi, trả về 1 endpoint test đơn giản.
- [ ] Frontend chạy `npm start` không lỗi, render ra 1 trang trắng có chữ "Hello".

---

## GIAI ĐOẠN 1 — TỰ VIẾT LẠI YÊU CẦU KHÁCH HÀNG (đừng copy của tôi)

### Nhiệm vụ
Đây là bước quan trọng nhất mà tôi **cố tình không làm hộ bạn hoàn toàn**. Bạn hãy tự viết lại (không nhìn tài liệu BA tôi đã đưa):
1. Một đoạn mô tả bài toán bằng lời của chính bạn — như thể bạn đang giải thích cho một người bạn không biết gì về project này.
2. Tự liệt kê lại User Roles và ít nhất 10 User Stories (được phép khác với bản tôi đưa, miễn là hợp lý).
3. Tự vẽ lại (tay hoặc draw.io) sơ đồ luồng nghiệp vụ của **1 trong 3 tính năng cốt lõi** — chọn tính năng bạn thấy khó hiểu nhất, không chọn cái dễ.

### Vì sao phải tự làm lại dù tôi đã làm sẵn?
Đọc và hiểu ≠ tự tạo ra được. Nếu bạn không tự viết lại được User Story, nghĩa là bạn chưa thực sự "sở hữu" bài toán — và khi implement, bạn sẽ liên tục phải quay lại đọc tài liệu thay vì tự suy luận được logic nên viết thế nào.

### Câu hỏi tự kiểm tra trước khi qua bước tiếp
- Nếu khách hàng hỏi bạn "tại sao cần tính năng Dynamic Scheduling, không phải chỉ cần lịch cố định là đủ?" — bạn có trả lời được bằng lý do nghiệp vụ (không phải lý do kỹ thuật) không?
- Bạn có thể vẽ lại sơ đồ luồng mà không cần mở lại tài liệu cũ không?

---

## GIAI ĐOẠN 2 — TỰ THIẾT KẾ DATABASE (không copy schema tôi đưa)

### Nhiệm vụ
1. Dựa trên User Stories bạn tự viết ở Giai đoạn 1, tự vẽ ERD (Entity Relationship Diagram) — dùng draw.io hoặc dbdiagram.io.
2. Tự viết DDL script (`CREATE TABLE`) cho ít nhất 6 bảng lõi: `users`, `goals`, `study_plans`, `study_sessions`, `test_results`, `question_banks`.
3. Tự đặt câu hỏi và tự trả lời (ghi vào `PROJECT_LOG.md`): "Bảng nào cần đánh index? Cột nào nullable, cột nào not null? Khóa ngoại nào cần `ON DELETE CASCADE`, cái nào không?"

### Tài liệu cần tự đọc (không phải tôi giải thích lại)
- MySQL Official Docs — phần "Data Types" (để chọn đúng kiểu dữ liệu, VD: `DATETIME` vs `TIMESTAMP`, `ENUM` vs `VARCHAR` cho trạng thái).
- Bài viết bất kỳ về "Database Normalization 1NF 2NF 3NF" — tự tìm 1 bài, đọc, áp dụng kiểm tra lại schema bạn vừa vẽ.
- Baeldung.com — search "JPA OneToMany bidirectional" và "JPA fetch type lazy vs eager" (đây là 2 chủ đề fresher sai nhiều nhất, đọc kỹ trước khi code Entity).

### Cách tự kiểm tra chất lượng schema (không hỏi tôi trước)
Tự chạy DDL script trên XAMPP/MySQL thật, insert dữ liệu giả (5-10 dòng mỗi bảng), rồi tự viết vài câu `SELECT JOIN` để trả lời câu hỏi nghiệp vụ thật, ví dụ: "Lấy tất cả study_sessions của 1 user trong tuần này". Nếu câu SELECT quá phức tạp hoặc không ra kết quả đúng → schema có vấn đề, quay lại sửa.

### Definition of Done
- [ ] DDL script chạy được, tạo đủ bảng, không lỗi foreign key.
- [ ] Insert dữ liệu giả + chạy được ít nhất 3 câu JOIN phức tạp trả lời đúng câu hỏi nghiệp vụ.
- [ ] Ghi vào log: bạn đã đổi ý bao nhiêu lần so với thiết kế ban đầu, vì sao.

**→ Khi xong, đưa tôi xem DDL script để review — đây là điểm checkpoint đầu tiên tôi sẽ chấm kỹ.**

---

## GIAI ĐOẠN 3 — MODULE ĐẦU TIÊN: AUTH & USER (chưa liên quan AI)

### Nhiệm vụ
Xây module đăng ký/đăng nhập hoàn chỉnh:
1. Entity `User`, Repository, Service, Controller — CRUD cơ bản.
2. Mã hóa mật khẩu (không lưu plain text — đây là lỗi bảo mật cơ bản nhất mà fresher hay mắc).
3. Đăng nhập trả về token — tự tìm hiểu để chọn 1 trong 2 hướng: Spring Security + JWT (nâng cao, chuẩn production) hoặc Session-based đơn giản hơn (dễ làm trước).

### Tài liệu cần tự đọc
- Spring Security Official Reference (chỉ đọc phần "Getting Started" và "Authentication" — đừng đọc hết vì rất dài, dễ nản).
- Baeldung — "Spring Boot Security JWT" (bài hướng dẫn thực chiến, rất nhiều fresher dùng để học).
- `BCryptPasswordEncoder` — tự tìm hiểu cách hoạt động, tại sao không dùng MD5/SHA thường cho mật khẩu.

### Cách tự debug khi gặp lỗi (đừng hỏi tôi ngay)
Khi Spring Security báo lỗi 403 Forbidden dù bạn nghĩ code đúng — đây là lỗi fresher nào cũng gặp. Trước khi hỏi ai:
1. Đọc kỹ **toàn bộ stack trace** trong console, không chỉ dòng đầu tiên.
2. Google chính xác message lỗi (copy nguyên văn, không diễn giải lại).
3. Kiểm tra `SecurityFilterChain` config — đây là nguyên nhân 80% lỗi 403 ở người mới.

### Definition of Done
- [ ] Đăng ký user mới qua Postman thành công, mật khẩu trong DB đã được hash.
- [ ] Đăng nhập trả về token, dùng token gọi được 1 API cần xác thực.
- [ ] Gọi API không có token → trả về đúng lỗi 401, không phải lỗi 500.

---

## GIAI ĐOẠN 4 — MODULE NGHIỆP VỤ: GOAL, TEST, QUESTION BANK

### Nhiệm vụ
Xây CRUD đầy đủ cho `Goal`, `QuestionBank`, `Test`, `TestResult` — theo đúng kiến trúc `Controller → Service → Repository → DTO` đã học ở giai đoạn trước.

**Điểm khó cố tình để bạn tự vượt qua:** Khi thiết kế API nộp bài test (`POST /test-results`), bạn sẽ phải tự quyết định: Backend tự tính điểm hay Frontend tính rồi gửi điểm lên? (Gợi ý tư duy, không phải đáp án: ai là người bạn **tin tưởng** hơn để tính điểm chính xác, không bị gian lận?)

### Tài liệu cần tự đọc
- `@Valid` + Spring Validation annotations (`@NotNull`, `@Size`...) — Baeldung có bài rất đầy đủ.
- Cách viết `GlobalExceptionHandler` (`@ControllerAdvice`) để xử lý lỗi tập trung, tránh mỗi Controller tự try-catch lộn xộn.

### Câu hỏi tự kiểm tra
- Nếu 1 câu hỏi trong `question_banks` bị xóa, nhưng đã có học viên từng làm bài với câu hỏi đó (`test_result_details` tham chiếu tới) — hệ thống của bạn xử lý thế nào? Có bị lỗi không? (Đây chính là lúc bạn thấm thía vì sao Giai đoạn 6 sau này tôi sẽ nhắc "Soft Delete".)

### Definition of Done
- [ ] CRUD đầy đủ 4 entity trên, có DTO tách biệt với Entity.
- [ ] Test được đầy đủ luồng: tạo đề → học viên làm bài → nộp bài → xem điểm.
- [ ] Xử lý được tình huống dữ liệu bị thiếu/sai mà không crash server (trả lỗi rõ ràng).

**→ Checkpoint 2: đưa tôi xem cấu trúc Service layer (không cần full code) để tôi review cách bạn tách logic.**

---

## GIAI ĐOẠN 5 — BUSINESS LOGIC LÕI: DIAGNOSTIC RULE-BASED (chưa dùng AI)

### Nhiệm vụ
Đây là phần khó nhất và quan trọng nhất — **tự nghĩ thuật toán trên giấy trước khi code**.

1. Viết logic: dựa vào `test_result_details`, tính ra "mastery_score" (0-100%) cho từng `skill_tag` của 1 học viên.
2. Viết logic: nếu mastery_score của skill nào < ngưỡng (tự chọn ngưỡng, VD 60%) → gắn nhãn "điểm yếu" trong `diagnostic_reports`.
3. Áp dụng **Strategy Pattern** đã nói ở buổi trước — tạo interface `DiagnosticStrategy`, implement bản `RuleBasedDiagnosticStrategy`.

### Tài liệu cần tự đọc
- Bài viết về "Bayesian Knowledge Tracing" tôi gửi tuần trước — đọc lại phần cách BKT cập nhật xác suất sau mỗi câu trả lời, rồi tự đơn giản hóa thành công thức cộng/trừ điểm mastery_score của riêng bạn (không cần công thức Bayes thật, chỉ cần lấy ý tưởng).
- Strategy Pattern trong Java — tìm ví dụ minh họa đơn giản (không liên quan project) trước, hiểu xong mới áp dụng vào project.

### Cách tự kiểm tra logic đúng hay sai
Tự tạo dữ liệu test case cực đoan để kiểm tra:
- Học viên làm đúng 10/10 câu 1 skill → mastery_score phải cao.
- Học viên chưa làm câu nào của 1 skill → mastery_score nên là gì? (undefined? 0? 50% mặc định?) — đây là quyết định nghiệp vụ bạn phải tự chọn và giải thích được lý do.
- Học viên làm đúng dần theo thời gian (từ sai nhiều → sai ít) → mastery_score phải phản ánh xu hướng tăng, không chỉ tính trung bình cộng đơn thuần (vì trung bình cộng sẽ "lag" so với tiến bộ thật).

### Definition of Done
- [ ] Có ít nhất 5 test case (JUnit hoặc thủ công qua Postman) chứng minh logic đúng với các tình huống trên.
- [ ] Interface `DiagnosticStrategy` tồn tại, code Controller/Service khác không phụ thuộc trực tiếp vào implementation cụ thể.

**→ Checkpoint 3 — quan trọng nhất: đưa tôi xem cách bạn tính mastery_score, tôi sẽ review sâu logic này vì đây là "trái tim" của cả hệ thống.**

---

## GIAI ĐOẠN 6 — BUSINESS LOGIC: SCHEDULING RULE-BASED

### Nhiệm vụ
Tự viết thuật toán: dựa vào `diagnostic_reports` (điểm yếu), `available_time_slots` (giờ rảnh), và số ngày còn lại đến `exam_date` → tự động sinh ra danh sách `study_sessions`.

**Gợi ý tư duy (không phải thuật toán):** Đây thực chất là bài toán phân bổ tài nguyên có ràng buộc — bạn có N giờ rảnh, M kỹ năng cần cải thiện với độ ưu tiên khác nhau, làm sao chia thời gian hợp lý? Không cần thuật toán tối ưu phức tạp (không cần Linear Programming) — bắt đầu bằng greedy algorithm đơn giản: skill yếu nhất được phân nhiều giờ nhất.

### Tài liệu cần tự đọc
- Đọc lại bài Forgetting Curve/SM-2 tôi gửi trước — áp dụng ý tưởng: nếu 1 skill đã học rồi nhưng lâu chưa ôn lại, nên được ưu tiên xuất hiện lại trong lịch.
- Tìm hiểu "Greedy Algorithm" cơ bản (khái niệm thuật toán, không phải thư viện) để hiểu cách tiếp cận "chọn tối ưu cục bộ từng bước".

### Definition of Done
- [ ] Với input giả định (VD: 45 ngày, 3 buổi/tuần, 2 skill yếu), hệ thống sinh ra lịch học hợp lý, không bị trùng giờ, không vượt quá thời gian rảnh đã khai báo.
- [ ] Tự viết được giải thích ngắn gọn (comment trong code hoặc log) tại sao thuật toán phân bổ như vậy — để sau này bạn hoặc người khác đọc lại hiểu được.

---

## GIAI ĐOẠN 7 — CRON JOB: PHÁT HIỆN LỆCH TIẾN ĐỘ

### Nhiệm vụ
1. Tự code Drift Score (công thức do bạn tự định nghĩa, dựa trên tỷ lệ Missed/Completed).
2. Dùng `@Scheduled` để chạy quét hàng ngày.
3. Khi phát hiện Drift Score vượt ngưỡng → gọi lại logic Giai đoạn 6 để sinh `study_plan` mới (version +1).

### Tài liệu cần tự đọc
- Spring Docs — "Scheduling Tasks" (phần chính thức, ngắn gọn).
- Tìm hiểu khái niệm **Idempotency** — tự đặt câu hỏi: nếu server restart giữa lúc cron job đang chạy, dữ liệu có bị lặp/hỏng không? Bạn xử lý thế nào?

### Definition of Done
- [ ] Test được cron job bằng cách set thời gian chạy ngắn (VD: mỗi 1 phút) trong môi trường dev, giả lập dữ liệu Missed, xác nhận nó tạo đúng plan mới.
- [ ] Đảm bảo chạy 2 lần liên tiếp không tạo ra 2 plan trùng lặp cho cùng 1 tình huống.

---

## GIAI ĐOẠN 8 — FRONTEND: KẾT NỐI TOÀN BỘ LUỒNG

### Nhiệm vụ
Không đi chi tiết UI/UX ở đây (đó là chủ đề riêng), nhưng nguyên tắc: xây Frontend theo đúng thứ tự đã code Backend — Auth trước, CRUD Goal/Test sau, hiển thị lộ trình/báo cáo cuối cùng.

### Tài liệu cần tự đọc
- React official docs — phần "useEffect" và "custom hooks" (để tách logic gọi API ra khỏi component, tránh code lộn xộn).
- Tìm hiểu thư viện `axios` hoặc `fetch` + cách xử lý JWT token (lưu ở đâu — localStorage hay cookie — và ưu nhược điểm bảo mật của từng cách, tự tìm hiểu, đây là câu hỏi phỏng vấn rất hay gặp).

### Definition of Done
- [ ] Luồng end-to-end chạy được thật: đăng ký → đăng nhập → khai báo goal → làm test → xem lộ trình rule-based → đánh dấu hoàn thành/bỏ lỡ → thấy lịch tự động đổi.

**→ Đây là điểm quan trọng: khi xong bước này, bạn đã có 1 sản phẩm DEMO ĐƯỢC hoàn chỉnh, dù chưa có AI thật. Đừng coi nhẹ cột mốc này.**

---

## GIAI ĐOẠN 9 — TÍCH HỢP AI (chỉ làm sau khi Giai đoạn 8 chạy ổn định)

### Nhiệm vụ
Thay `RuleBasedDiagnosticStrategy` bằng `AiDiagnosticStrategy` thật — gọi LLM API. Nhờ đã có Strategy Pattern từ Giai đoạn 5, phần code khác **không cần sửa gì**.

### Tài liệu cần tự đọc (tôi cố tình không giải thích trước)
- Anthropic API docs / OpenAI API docs — phần "structured output" hoặc "JSON mode" (tùy provider bạn chọn).
- Tự tìm hiểu cách viết prompt để AI trả về đúng format JSON khớp với DTO của bạn — đây là kỹ năng riêng gọi là Prompt Engineering, không có công thức cố định, phải tự thử-sai.

### Definition of Done
- [ ] Gọi AI thành công, parse JSON response không lỗi.
- [ ] Có cơ chế fallback: nếu AI API lỗi/timeout, hệ thống dùng lại `RuleBasedDiagnosticStrategy` thay vì crash.

---

## GIAI ĐOẠN 10 — TEST & DEPLOY

### Nhiệm vụ
- Viết ít nhất vài Unit Test cho phần logic quan trọng nhất (Diagnostic, Scheduling) — không cần coverage 100%, ưu tiên phần business logic lõi.
- Tự tìm hiểu cách deploy 1 Spring Boot + React project lên môi trường free tier (Render, Railway, hoặc VPS giá rẻ) để có link demo thật — rất quan trọng khi ứng tuyển Java Web Developer.

### Tài liệu cần tự đọc
- JUnit 5 + Mockito cơ bản.
- Docs deploy của platform bạn chọn (đọc chính docs của họ, đừng đọc blog trung gian dễ bị outdated).

---

## CÁCH DÙNG TÔI ĐÚNG CÁCH TRONG SUỐT LỘ TRÌNH NÀY

Vì bạn đã nói rõ ý muốn "tự học, tự đọc log", đây là quy tắc tương tác giữa chúng ta cho các buổi sau:

| Bạn nên hỏi tôi | Bạn KHÔNG nên hỏi tôi (tự làm trước) |
|---|---|
| "Tôi nghĩ nên làm theo cách X vì lý do Y, bạn review giúp có lỗ hổng gì không?" | "Viết code Entity Goal giúp tôi" |
| "Tôi đọc log lỗi này, tôi đoán nguyên nhân là A, nhưng thử fix chưa được, gợi ý hướng khác?" | "Sao code tôi bị lỗi, sửa giúp" |
| "Tôi không hiểu khái niệm X sau khi đọc docs, giải thích lại theo cách khác được không?" | "Tóm tắt hết docs Spring Security cho tôi" |

Mỗi lần bạn hoàn thành 1 Giai đoạn, quay lại nói **"tôi xong Giai đoạn N rồi"** kèm mô tả ngắn cách bạn làm (không cần dán hết code) — tôi sẽ review theo đúng vai trò senior thật: hỏi xoáy vào quyết định thiết kế của bạn, chỉ ra rủi ro, chứ không đưa code sửa sẵn.

**Chúc bạn code khỏe — bắt đầu từ Giai đoạn 0 ngay hôm nay.**
