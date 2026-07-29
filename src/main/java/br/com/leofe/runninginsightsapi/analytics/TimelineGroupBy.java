package br.com.leofe.runninginsightsapi.analytics;

import br.com.leofe.runninginsightsapi.exception.InvalidMetricsParameterException;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.TemporalAdjusters;
import java.util.Arrays;
import java.util.Locale;

public enum TimelineGroupBy {

    DAY("day"),
    WEEK("week"),
    MONTH("month");

    private static final Locale LABEL_LOCALE = Locale.of("pt", "BR");
    private static final DateTimeFormatter DAY_FORMATTER =
            DateTimeFormatter.ofPattern("d MMM", LABEL_LOCALE);

    private final String value;

    TimelineGroupBy(String value) {
        this.value = value;
    }

    public static TimelineGroupBy from(String value) {
        return Arrays.stream(values())
                .filter(groupBy -> groupBy.value.equals(value))
                .findFirst()
                .orElseThrow(() -> new InvalidMetricsParameterException(
                        "Parâmetro groupBy inválido. Valores aceitos: day, week, month."
                ));
    }

    public String value() {
        return value;
    }

    public LocalDate bucketStart(LocalDate date) {
        return switch (this) {
            case DAY -> date;
            case WEEK -> date.with(
                    TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)
            );
            case MONTH -> date.withDayOfMonth(1);
        };
    }

    public LocalDate bucketEnd(LocalDate bucketStart) {
        return switch (this) {
            case DAY -> bucketStart;
            case WEEK -> bucketStart.plusDays(6);
            case MONTH -> bucketStart.with(
                    TemporalAdjusters.lastDayOfMonth()
            );
        };
    }

    public LocalDate nextBucket(LocalDate bucketStart) {
        return switch (this) {
            case DAY -> bucketStart.plusDays(1);
            case WEEK -> bucketStart.plusWeeks(1);
            case MONTH -> bucketStart.plusMonths(1);
        };
    }

    public String label(LocalDate intervalStart, LocalDate intervalEnd) {
        return switch (this) {
            case DAY -> formatDay(intervalStart);
            case WEEK -> formatDay(intervalStart) + " - " + formatDay(intervalEnd);
            case MONTH -> intervalStart.getMonth()
                    .getDisplayName(TextStyle.SHORT, LABEL_LOCALE)
                    .replace(".", "") + " " + intervalStart.getYear();
        };
    }

    private String formatDay(LocalDate date) {
        return DAY_FORMATTER.format(date).replace(".", "");
    }
}
