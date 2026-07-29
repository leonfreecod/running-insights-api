package br.com.leofe.runninginsightsapi.controller;

import br.com.leofe.runninginsightsapi.dto.MetricsProgressResponse;
import br.com.leofe.runninginsightsapi.dto.MetricsRecordsResponse;
import br.com.leofe.runninginsightsapi.exception.GlobalExceptionHandler;
import br.com.leofe.runninginsightsapi.exception.InvalidMetricsParameterException;
import br.com.leofe.runninginsightsapi.service.MetricsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class MetricsControllerTest {

    @Mock
    private MetricsService metricsService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        mockMvc = MockMvcBuilders
                .standaloneSetup(new MetricsController(metricsService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(
                        new MappingJackson2HttpMessageConverter(objectMapper)
                )
                .build();
    }

    @Test
    void returnsProgressContract() throws Exception {
        when(metricsService.getProgress("30")).thenReturn(
                new MetricsProgressResponse(
                        "30",
                        LocalDate.of(2026, 6, 29),
                        LocalDate.of(2026, 7, 28),
                        12,
                        new BigDecimal("104.50"),
                        34200,
                        327,
                        148,
                        new BigDecimal("21.10")
                )
        );

        mockMvc.perform(get("/metrics/progress").param("period", "30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.period").value("30"))
                .andExpect(jsonPath("$.startDate").value("2026-06-29"))
                .andExpect(jsonPath("$.totalWorkouts").value(12))
                .andExpect(jsonPath("$.weightedAveragePaceSecondsPerKm")
                        .value(327));
    }

    @Test
    void returnsBadRequestForInvalidPeriod() throws Exception {
        when(metricsService.getProgress("14")).thenThrow(
                new InvalidMetricsParameterException(
                        "Parâmetro period inválido. Valores aceitos: 7, 30, 90, all."
                )
        );

        mockMvc.perform(get("/metrics/progress").param("period", "14"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(
                        "Parâmetro period inválido. Valores aceitos: 7, 30, 90, all."
                ));
    }

    @Test
    void returnsBadRequestForInvalidTimelineGroup() throws Exception {
        when(metricsService.getTimeline("30", "quarter")).thenThrow(
                new InvalidMetricsParameterException(
                        "Parâmetro groupBy inválido. Valores aceitos: day, week, month."
                )
        );

        mockMvc.perform(get("/metrics/timeline")
                        .param("period", "30")
                        .param("groupBy", "quarter"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void returnsBadRequestWhenRequiredParameterIsMissing() throws Exception {
        mockMvc.perform(get("/metrics/timeline").param("period", "30"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsNullRecordEntriesForEmptyHistory() throws Exception {
        when(metricsService.getRecords()).thenReturn(
                new MetricsRecordsResponse(null, null, null, null, null, null)
        );

        mockMvc.perform(get("/metrics/records"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.longestDistance").isEmpty())
                .andExpect(jsonPath("$.bestPace").isEmpty());
    }
}
