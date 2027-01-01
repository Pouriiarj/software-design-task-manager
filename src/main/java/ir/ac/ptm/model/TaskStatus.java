package ir.ac.ptm.model;

/**
 * وضعیت انجام کار.
 */
public enum TaskStatus {
    UNDONE("انجام‌نشده"),
    DONE("انجام‌شده");

    private final String persianLabel;

    TaskStatus(String persianLabel) {
        this.persianLabel = persianLabel;
    }

    public String getPersianLabel() {
        return persianLabel;
    }
}
