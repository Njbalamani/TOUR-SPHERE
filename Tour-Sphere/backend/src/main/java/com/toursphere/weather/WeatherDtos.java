package com.toursphere.weather;

import java.time.Instant;
import java.util.List;

public final class WeatherDtos {
    private WeatherDtos() {}

    public record WeatherResponse(
            double latitude,
            double longitude,
            String locationLabel,
            String provider,
            boolean live,
            String message,
            CurrentWeather current,
            List<DailyForecast> forecast
    ) {}

    public record CurrentWeather(
            Double temperatureC,
            Double apparentTemperatureC,
            Double windSpeedKph,
            Integer weatherCode,
            String condition,
            String time
    ) {}

    public record DailyForecast(
            String date,
            Double maxTempC,
            Double minTempC,
            Integer weatherCode,
            String condition,
            Double precipitationMm,
            String travelSuitability
    ) {}
}
