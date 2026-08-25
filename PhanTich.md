## 1. Phân Tích Lỗ Hổng Bảo Mật & Lỗi Logic

### 1.1. Lỗ Hổng Bảo Mật Nghiêm Trọng (Security Vulnerabilities)

- **Hardcode API Keys (Secret Key & Public Key) vào mã nguồn:**
    - **Vấn đề:** Khóa bí mật (`sk-lf-0987654321fedcba`) và khóa công khai (`pk-lf-1234567890abcdef`) được ghi trực tiếp trong `LangfuseConfig.java`.
    - **Hậu quả:** Khi mã nguồn được commit lên hệ thống quản lý phiên bản (Git/GitLab/GitHub), các khóa này sẽ bị lộ cho toàn bộ người có quyền đọc repo, dẫn đến nguy cơ bị chiếm quyền truy cập project trên Langfuse, giả mạo telemetry hoặc đánh cắp dữ liệu trace.
    - **Khắc phục:** Tách toàn bộ cấu hình nhạy cảm sang biến môi trường (`Environment Variables`) hoặc tệp cấu hình bên ngoài (`application.yml`), quản lý qua `@ConfigurationProperties`.

- **Rò rỉ thông tin cá nhân & dữ liệu tài chính nhạy cảm (PII - Personally Identifiable Information Leakage):**
    - **Vấn đề:** Số tài khoản nhận tiền (`toAccount`), tên người dùng (`user`) và số tiền giao dịch (`amount`) được đưa trực tiếp vào `input` và `output` của trace dưới dạng plain-text không qua che dấu/mã hóa.
    - **Hậu quả:** Vi phạm nghiêm trọng các tiêu chuẩn bảo mật dữ liệu tài chính/ngân hàng (PCI-DSS, GDPR, Nghị định 13/2023/NĐ-CP về bảo vệ dữ liệu cá nhân). Bất kỳ ai có quyền truy cập dashboard của Langfuse đều có thể đọc toàn bộ thông tin tài chính của khách hàng.
    - **Khắc phục:** Áp dụng cơ chế **Data Masking** (che mờ số tài khoản, ẩn thông tin định danh cá nhân) trước khi gửi dữ liệu sang hệ thống observability bên thứ ba.

### 1.2. Lỗi Kiến Trúc và Logic Nghiệp Vụ (Logic & Observability Design Flaws)

- **Thiếu định danh `userId` và `sessionId` trên Trace:**
    - **Vấn đề:** Trace chỉ khởi tạo với `.name()` và `.input()`, không gán trường `userId` hoặc `sessionId` chuẩn của Langfuse.
    - **Hậu quả:** Không thể nhóm các trace theo từng phiên giao dịch (`sessionId`) hoặc theo dõi toàn bộ hành vi/lịch sử giao dịch của một khách hàng cụ thể (`userId`) trên dashboard của Langfuse; gây khó khăn lớn cho việc điều tra sự cố (troubleshooting) và kiểm toán.
    - **Khắc phục:** Truyền trực tiếp `userId` (được hash/mã hóa hoặc định danh an toàn) và `sessionId` vào metadata/thuộc tính chuẩn của Trace.

- **Sử dụng `@Autowired` trên Field Injection:**
    - **Vấn đề:** Inject `LangfuseClient` thông qua Field Injection (`@Autowired private LangfuseClient langfuseClient;`).
    - **Hậu quả:** Khó khăn khi viết Unit Test (cần Mockito injection), vi phạm nguyên tắc immutability, dễ gây lỗi `NullPointerException` nếu bean chưa khởi tạo.
    - **Khắc phục:** Chuyển sang **Constructor Injection**.

- **Sử dụng `System.out.println` trong tầng Service:**
    - **Vấn đề:** Log trực tiếp ra console bằng `System.out.println`.
    - **Hậu quả:** Không kiểm soát được log level, không có timestamp, thread name, làm giảm hiệu năng hệ thống I/O.
    - **Khắc phục:** Sử dụng Logger chuẩn (`org.slf4j.Logger` qua Lombok `@Slf4j` hoặc `LoggerFactory`).