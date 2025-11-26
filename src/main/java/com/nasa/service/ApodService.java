package com.nasa.service;

import com.nasa.model.ApodDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class ApodService {

    private final WebClient webClient;
    private final String apiKey;

    public ApodService(@Value("${nasa.api.base-url}") String baseUrl,
                       @Value("${nasa.api.key}") String apiKey,
                       WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl(baseUrl).build();
        this.apiKey = apiKey;
    }

    /**
     * Cached per "today" key.
     */
    @Cacheable(value = "apod", key = "'today'")
    public ApodDto getToday() {
        return fetchApod(null).block();
    }

    /**
     * Cached per date string key (yyyy-MM-dd).
     */
    @Cacheable(value = "apod", key = "#date")
    public ApodDto getByDate(String date) {
        return fetchApod(date).block();
    }

    public List<ApodDto> getRange(String start, String end, int maxDays) {
        LocalDate s = LocalDate.parse(start);
        LocalDate e = LocalDate.parse(end);
        long days = e.toEpochDay() - s.toEpochDay() + 1;
        int actual = (int) Math.min(Math.max(days, 0), maxDays);
        List<ApodDto> out = new ArrayList<>();
        for (int i = 0; i < actual; i++) {
            LocalDate d = s.plusDays(i);
            ApodDto dto = getByDate(d.toString()); // uses cache
            if (dto != null) out.add(dto);
        }
        return out;
    }

    public List<ApodDto> recent(int count) {
        LocalDate today = LocalDate.now();
        int capped = Math.min(30, Math.max(1, count));
        List<ApodDto> out = new ArrayList<>();
        for (int i = 0; i < capped; i++) {
            LocalDate d = today.minusDays(i);
            ApodDto dto = getByDate(d.toString());
            if (dto != null) out.add(dto);
        }
        return out;
    }

    private Mono<ApodDto> fetchApod(String date) {
        WebClient.RequestHeadersUriSpec<?> req = webClient.get();
        WebClient.RequestHeadersSpec<?> spec;
        if (date == null || date.isBlank()) {
            spec = req.uri(uriBuilder -> uriBuilder.queryParam("api_key", apiKey).build());
        } else {
            spec = req.uri(uriBuilder -> uriBuilder.queryParam("api_key", apiKey).queryParam("date", date).build());
        }
        return spec.accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(ApodDto.class)
                .onErrorResume(e -> {
                    // swallow and return empty Mono (null will be returned by block())
                    return Mono.empty();
                });
    }
}
