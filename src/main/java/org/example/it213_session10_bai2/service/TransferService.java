package org.example.it213_session10_bai2.service;

import io.langfuse.client.LangfuseClient;
import io.langfuse.client.model.Trace;
import org.example.it213_session10_bai2.util.MaskingUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
public class TransferService {

    private static final Logger log = LoggerFactory.getLogger(TransferService.class);

    private final LangfuseClient langfuseClient;

    // Constructor Injection thay thế cho @Autowired trên trường
    public TransferService(LangfuseClient langfuseClient) {
        this.langfuseClient = langfuseClient;
    }

    /**
     * Xử lý giao dịch chuyển tiền với định danh phân tán và che mờ dữ liệu PII
     */
    public void processTransfer(String user, String toAccount, double amount, String sessionId) {
        // Tạo sessionId mặc định nếu không được truyền từ Client/Gateway
        String activeSessionId = (sessionId != null && !sessionId.isBlank())
                ? sessionId
                : "sess-" + UUID.randomUUID();

        // 1. Áp dụng Data Masking để bảo vệ dữ liệu PII
        String maskedUser = MaskingUtils.maskUsername(user);
        String maskedToAccount = MaskingUtils.maskAccountNumber(toAccount);

        // 2. Khởi tạo Trace có gắn userId, sessionId và metadata cấu trúc
        Trace trace = langfuseClient.trace(new Trace()
                .name("bank-transfer")
                .userId(user) // Định danh User tập trung trên Langfuse
                .sessionId(activeSessionId) // Phục vụ Session Replay và Trace Tracking
                .input(Map.of(
                        "sender", maskedUser,
                        "recipientAccount", maskedToAccount,
                        "transactionType", "INTERNAL_TRANSFER"
                ))
                .metadata(Map.of(
                        "environment", "production",
                        "service", "rikkeipay-transfer-service"
                ))
        );

        log.info("Bắt đầu xử lý giao dịch cho user: {}, sessionId: {}", maskedUser, activeSessionId);

        try {
            // Logic xử lý chuyển tiền nghiệp vụ tại đây...
            boolean transferSuccess = true;

            if (transferSuccess) {
                // 3. Ghi nhận output đã được che mờ và cập nhật trạng thái hoàn tất
                trace.output(Map.of(
                        "status", "SUCCESS",
                        "message", String.format("Chuyển tiền thành công từ %s sang %s", maskedUser, maskedToAccount)
                ));
                log.info("Giao dịch thành công cho user: {}", maskedUser);
            }
        } catch (Exception ex) {
            log.error("Lỗi khi xử lý chuyển tiền cho user: {}", maskedUser, ex);

            trace.output(Map.of(
                    "status", "FAILED",
                    "errorCode", "TRANSFER_PROCESSING_ERROR",
                    "errorMessage", ex.getMessage()
            ));
            throw ex;
        }
    }
}
