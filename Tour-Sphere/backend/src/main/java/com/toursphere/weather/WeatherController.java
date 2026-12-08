package com.toursphere.weather;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Weather", description = "Live weather-aware travel intelligence (Open-Meteo when available)")
@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @Operation(summary = "Get current weather and 5-day forecast for coordinates")
    @GetMapping
    public WeatherDtos.WeatherResponse get(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(required = false) String label) {
        return weatherService.getWeather(lat, lng, label);
    }
}
