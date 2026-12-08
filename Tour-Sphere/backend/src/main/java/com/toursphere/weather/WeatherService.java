package com.toursphere.weather;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class WeatherService {
    private static final Logger log = LoggerFactory.getLogger(WeatherService.class);

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final boolean enabled;
    private final String baseUrl;

    public WeatherService(ObjectMapper objectMapper,
                          @Value("${toursphere.weather.enabled:true}") boolean enabled,
                          @Value("${toursphere.weather.base-url:https://api.open-meteo.com/v1/forecast}") String baseUrl) {
        this.objectMapper = objectMapper;
        this.enabled = enabled;
        this.baseUrl = baseUrl;
        this.restClient = RestClient.builder().build();
    }

    public WeatherDtos.WeatherResponse getWeather(double lat, double lng, String locationLabel) {
        if (!enabled) {
            return unavailable(lat, lng, locationLabel, "Weather provider is disabled by configuration.");
        }
        try {
            String url = baseUrl
                    + "?latitude=" + lat
                    + "&longitude=" + lng
                    + "&current=temperature_2m,apparent_temperature,wind_speed_10m,weather_code"
                    + "&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_sum"
                    + "&timezone=auto&forecast_days=5";
            String body = restClient.get().uri(URI.create(url)).retrieve().body(String.class);
            JsonNode root = objectMapper.readTree(body);
            JsonNode current = root.path("current");
            WeatherDtos.CurrentWeather currentWeather = new WeatherDtos.CurrentWeather(
                    num(current, "temperature_2m"),
                    num(current, "apparent_temperature"),
                    num(current, "wind_speed_10m"),
                    intVal(current, "weather_code"),
                    describe(intVal(current, "weather_code")),
                    text(current, "time")
            );
            JsonNode daily = root.path("daily");
            JsonNode dates = daily.path("time");
            JsonNode codes = daily.path("weather_code");
            JsonNode maxes = daily.path("temperature_2m_max");
            JsonNode mins = daily.path("temperature_2m_min");
            JsonNode precip = daily.path("precipitation_sum");
            List<WeatherDtos.DailyForecast> forecasts = new ArrayList<>();
            for (int i = 0; i < dates.size(); i++) {
                Integer code = codes.size() > i && !codes.get(i).isNull() ? codes.get(i).asInt() : null;
                Double p = precip.size() > i && !precip.get(i).isNull() ? precip.get(i).asDouble() : null;
                Double max = maxes.size() > i && !maxes.get(i).isNull() ? maxes.get(i).asDouble() : null;
                forecasts.add(new WeatherDtos.DailyForecast(
                        dates.get(i).asText(),
                        max,
                        mins.size() > i && !mins.get(i).isNull() ? mins.get(i).asDouble() : null,
                        code,
                        describe(code),
                        p,
                        suitability(code, p, max)
                ));
            }
            return new WeatherDtos.WeatherResponse(lat, lng, locationLabel, "open-meteo", true,
                    "Live forecast from Open-Meteo.", currentWeather, forecasts);
        } catch (Exception ex) {
            log.warn("Weather lookup failed for {},{}: {}", lat, lng, ex.getMessage());
            return unavailable(lat, lng, locationLabel,
                    "Live weather is unavailable right now (" + ex.getClass().getSimpleName() + "). No data fabricated.");
        }
    }

    private WeatherDtos.WeatherResponse unavailable(double lat, double lng, String label, String message) {
        return new WeatherDtos.WeatherResponse(lat, lng, label, "open-meteo", false, message, null, List.of());
    }

    private static Double num(JsonNode node, String field) {
        JsonNode v = node.get(field);
        return v == null || v.isNull() ? null : v.asDouble();
    }

    private static Integer intVal(JsonNode node, String field) {
        JsonNode v = node.get(field);
        return v == null || v.isNull() ? null : v.asInt();
    }

    private static String text(JsonNode node, String field) {
        JsonNode v = node.get(field);
        return v == null || v.isNull() ? null : v.asText();
    }

    private static String describe(Integer code) {
        if (code == null) return "Unknown";
        return switch (code) {
            case 0 -> "Clear sky";
            case 1, 2 -> "Partly cloudy";
            case 3 -> "Overcast";
            case 45, 48 -> "Fog";
            case 51, 53, 55, 56, 57 -> "Drizzle";
            case 61, 63, 65, 66, 67 -> "Rain";
            case 71, 73, 75, 77 -> "Snow";
            case 80, 81, 82 -> "Rain showers";
            case 85, 86 -> "Snow showers";
            case 95 -> "Thunderstorm";
            case 96, 99 -> "Thunderstorm with hail";
            default -> "Weather code " + code;
        };
    }

    private static String suitability(Integer code, Double precipitationMm, Double maxTempC) {
        if (code == null) return "Unknown";
        if (code >= 95 || (precipitationMm != null && precipitationMm > 20) || (maxTempC != null && (maxTempC > 40 || maxTempC < -5))) {
            return "Use caution / plan indoor activities";
        }
        if (code >= 61 || (precipitationMm != null && precipitationMm > 5)) {
            return "Fair for indoor or flexible plans";
        }
        if (maxTempC != null && maxTempC >= 15 && maxTempC <= 32) {
            return "Good for outdoor activities";
        }
        return "Generally suitable with preparation";
    }
}
