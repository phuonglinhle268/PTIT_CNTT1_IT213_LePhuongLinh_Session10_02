package org.example.it213_session10_bai2.util;

public final class MaskingUtils {

    private MaskingUtils() {}

    /**
     * Che mờ số tài khoản ngân hàng (Giữ lại 3 số đầu và 3 số cuối: 123456789 -> 123***789)
     */
    public static String maskAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.length() < 6) {
            return "******";
        }
        int len = accountNumber.length();
        String prefix = accountNumber.substring(0, 3);
        String suffix = accountNumber.substring(len - 3);
        return prefix + "*".repeat(len - 6) + suffix;
    }

    /**
     * Che mờ tên người dùng (Nguyễn Văn A -> N*** A)
     */
    public static String maskUsername(String username) {
        if (username == null || username.isBlank()) {
            return "***";
        }
        if (username.length() <= 2) {
            return username.charAt(0) + "*";
        }
        return username.charAt(0) + "***" + username.charAt(username.length() - 1);
    }
}