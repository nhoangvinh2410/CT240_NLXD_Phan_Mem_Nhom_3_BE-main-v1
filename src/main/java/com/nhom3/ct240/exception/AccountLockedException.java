package com.nhom3.ct240.exception;

import java.time.LocalDateTime;

public class AccountLockedException extends RuntimeException {
    private final long remainingMinutes;
    private final long remainingSeconds;
    private final LocalDateTime lockUntil;

    public AccountLockedException(
            LocalDateTime lockUntil,
            long remainingMinutes,
            long remainingSeconds) {
        super("Tài khoản của bạn đã bị tạm khóa 15 phút. Vui lòng thử lại sau "
                + remainingMinutes + " phút " + remainingSeconds + " giây.");
        this.lockUntil = lockUntil;
        this.remainingMinutes = remainingMinutes;
        this.remainingSeconds = remainingSeconds;
    }

    public long getRemainingMinutes() {
        return remainingMinutes;
    }

    public long getRemainingSeconds() {
        return remainingSeconds;
    }

    public LocalDateTime getLockUntil() {
        return lockUntil;
    }
}
