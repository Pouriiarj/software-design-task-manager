package ir.ac.ptm.model;

/**
 * اولویت کارها با برچسب فارسی دقیق.
 */
public enum Priority {
    LOW("کم"),
    MEDIUM("متوسط"),
    HIGH("زیاد");

    private final String persianLabel;

    Priority(String persianLabel) {
        this.persianLabel = persianLabel;
    }

    public String getPersianLabel() {
        return persianLabel;
    }

    public static Priority fromInput(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("اولویت باید یکی از مقادیر کم، متوسط یا زیاد باشد.");
        }
        String trimmed = raw.trim();
        for (Priority priority : values()) {
            if (priority.persianLabel.equals(trimmed)) {
                return priority;
            }
        }
        throw new IllegalArgumentException("اولویت باید یکی از مقادیر کم، متوسط یا زیاد باشد.");
    }
}
