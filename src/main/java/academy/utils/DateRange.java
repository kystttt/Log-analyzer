package academy.utils;

import java.time.LocalDate;

public record DateRange(LocalDate from, LocalDate to) {

    public static DateRange of(LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException("--from must be <= --to (inclusive range)");
        }
        return new DateRange(from, to);
    }

    public boolean contains(LocalDate d) {
        if (d == null) return false;
        if (from != null && d.isBefore(from)) return false;
        if (to != null && d.isAfter(to)) return false;
        return true;
    }
}
