package br.com.leofe.runninginsightsapi.dto;

public record MetricsRecordsResponse(
        MetricRecordResponse longestDistance,
        MetricRecordResponse bestPace,
        MetricRecordResponse longestDuration,
        MetricRecordResponse highestElevationGain,
        MetricRecordResponse highestCadence,
        MetricRecordResponse highestTrainingEffect
) {
}
