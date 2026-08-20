package ch.vinos3.backend.exception;

import java.util.Date;

public class AccountLockedException extends RuntimeException {

    private final Date lockedUntil;

    public AccountLockedException(Date lockedUntil) {
        super("Account is temporarily locked");
        this.lockedUntil = lockedUntil;
    }

    public Date getLockedUntil() {
        return lockedUntil;
    }
}
