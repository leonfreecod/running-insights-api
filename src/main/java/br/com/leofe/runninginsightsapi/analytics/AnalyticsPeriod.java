package br.com.leofe.runninginsightsapi.analytics;

import br.com.leofe.runninginsightsapi.exception.InvalidMetricsParameterException;

import java.time.LocalDate;
import java.util.Arrays;

public enum AnalyticsPeriod {

    SEVEN_DAYS("7", 7),
    THIRTY_DAYS("30", 30),
    NINETY_DAYS("90", 90),
    ALL("all", null);

    private final String value;
    private final Integer days;

    AnalyticsPeriod(String value, Integer days) {
        this.value = value;
        this.days = days;
    }

    public static AnalyticsPeriod from(String value) {
        return Arrays.stream(values())
                .filter(period -> period.value.equals(value))
                .findFirst()
                .orElseThrow(() -> new InvalidMetricsParameterException(
                        "Parâmetro period inválido. Valores aceitos: 7, 30, 90, all."
                ));
    }

    public String value() {
        return value;
    }

    public boolean isAll() {
        return this == ALL;
    }

    public LocalDate startDate(LocalDate endDate) {
        if (days == null) {
            throw new IllegalStateException(
                    "O início de period=all depende do histórico de treinos."
            );
        }

        return endDate.minusDays(days - 1L);
    }
}
