package academy.utils;

import java.util.Locale;

/** Выбирает формат, в котором будет напечатан вывод */
public enum ReportFormat {
    JSON("json", ".json"),
    MARKDOWN("markdown", ".md"),
    ADOC("adoc", ".ad");

    private final String cliName;
    private final String extension;

    ReportFormat(String cliName, String extension) {
        this.cliName = cliName;
        this.extension = extension;
    }

    public String cliName() {
        return cliName;
    }

    public String extension() {
        return extension;
    }

    public static ReportFormat parse(String raw) {
        if (raw == null) throw new IllegalArgumentException("Format is required");
        String v = raw.trim().toLowerCase(Locale.ROOT);

        for (ReportFormat f : values()) {
            if (f.cliName.equals(v)) return f;
        }
        throw new IllegalArgumentException("Unsupported format: " + raw);
    }
}
