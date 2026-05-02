package com.iare.weather;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import java.util.List;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/api")
public class WeatherController {

    private final RestTemplate restTemplate;
    private final MetarTranslatorService translatorService;
    private final ObjectMapper objectMapper;

    @Value("${weather.api.key}")
    private String apiKey;

    @Value("${weather.api.base-url}")
    private String baseUrl;

    @Value("${checkwx.api.key}")
    private String checkWxKey;

    @Value("${checkwx.api.base-url}")
    private String checkWxBaseUrl;

    public WeatherController(RestTemplate restTemplate, MetarTranslatorService translatorService, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.translatorService = translatorService;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/weather")
    public ResponseEntity<String> getWeather(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lon) {
        
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(baseUrl + "/weather")
                .queryParam("appid", apiKey)
                .queryParam("units", "metric");
                
        if (lat != null && lon != null) {
            builder.queryParam("lat", lat).queryParam("lon", lon);
        } else {
            builder.queryParam("q", city);
        }

        ResponseEntity<String> response = restTemplate.getForEntity(builder.toUriString(), String.class);
        return ResponseEntity.ok(response.getBody());
    }

    @GetMapping("/forecast")
    public ResponseEntity<String> getForecast(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lon) {
            
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(baseUrl + "/forecast")
                .queryParam("appid", apiKey)
                .queryParam("units", "metric");
                
        if (lat != null && lon != null) {
            builder.queryParam("lat", lat).queryParam("lon", lon);
        } else {
            builder.queryParam("q", city);
        }

        ResponseEntity<String> response = restTemplate.getForEntity(builder.toUriString(), String.class);
        return ResponseEntity.ok(response.getBody());
    }

    @GetMapping("/metar/{icao}")
    public ResponseEntity<JsonNode> getMetarData(@PathVariable String icao) {
        String url = checkWxBaseUrl + "/" + icao + "/decoded";
        
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-API-Key", checkWxKey);
        
        HttpEntity<String> entity = new HttpEntity<>(headers);
        ResponseEntity<JsonNode> response = restTemplate.exchange(url, HttpMethod.GET, entity, JsonNode.class);
        
        JsonNode body = response.getBody();
        if (body != null && body.has("data") && body.get("data").isArray()) {
            ArrayNode dataArray = (ArrayNode) body.get("data");
            if (dataArray.size() > 0) {
                ObjectNode firstMetar = (ObjectNode) dataArray.get(0);
                if (firstMetar.has("raw_text")) {
                    String rawText = firstMetar.get("raw_text").asText();
                    List<String> translations = translatorService.translateMetar(rawText);
                    
                    ArrayNode translationNode = objectMapper.valueToTree(translations);
                    firstMetar.set("translations", translationNode);
                }
            }
        }
        
        return ResponseEntity.ok(body);
    }
}
