package com.akhterhunt.service;

import java.net.URI;
import java.time.Duration;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;

import com.akhterhunt.dto.RouteDTO;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class MapService {

    private static final Logger logger =
            LoggerFactory.getLogger(MapService.class);

    private final RestClient restClient;

    private final ObjectMapper objectMapper =
            new ObjectMapper();

    private long lastSearchTime = 0;


    // ==================================
    // HTTP CLIENT CONFIGURATION
    // ==================================

    public MapService() {

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(Duration.ofSeconds(15));

        factory.setReadTimeout(Duration.ofSeconds(30));

        this.restClient = RestClient.builder()

                .requestFactory(factory)

                .defaultHeader(
                        HttpHeaders.USER_AGENT,
                        "RideX-StudentProject/1.0")

                .defaultHeader(
                        HttpHeaders.ACCEPT,
                        MediaType.APPLICATION_JSON_VALUE)

                .build();
    }


    // ==================================
    // FETCH AND PARSE JSON
    // ==================================

    private JsonNode fetchJson(URI uri) {

        try {

            logger.info("Calling map API: {}", uri.getHost());

            String response = restClient.get()

                    .uri(uri)

                    .retrieve()

                    .body(String.class);

            if (response == null || response.isBlank()) {

                throw new RestClientException(
                        "Empty response from map API");
            }

            return objectMapper.readTree(response);

        } catch (RestClientException e) {

            logger.error("Map API request failed", e);

            throw e;

        } catch (Exception e) {

            logger.error("Map JSON parsing failed", e);

            throw new RestClientException(
                    "Unable to process map response", e);
        }
    }


    // ==================================
    // LOCATION SEARCH
    // ==================================

    public synchronized JsonNode searchLocation(
            String location) {

        if (location == null ||
                location.isBlank() ||
                location.length() > 150) {

            throw new IllegalArgumentException(
                    "Enter a valid location");
        }

        long now = System.currentTimeMillis();

        if (now - lastSearchTime < 1100) {

            throw new IllegalArgumentException(
                    "Please wait before searching again");
        }

        lastSearchTime = now;

        URI uri = UriComponentsBuilder

                .fromUriString(
                    "https://nominatim.openstreetmap.org/search")

                .queryParam("q", location.trim())

                .queryParam("format", "json")

                .queryParam("limit", 5)

                .queryParam("countrycodes", "in")

                .build()

                .encode()

                .toUri();

        return fetchJson(uri);
    }


    // ==================================
    // CALCULATE ROAD DISTANCE
    // ==================================

    public RouteDTO calculateRoute(
            double pickupLat,
            double pickupLng,
            double dropLat,
            double dropLng) {

        validateCoordinates(pickupLat, pickupLng);

        validateCoordinates(dropLat, dropLng);


        // OSRM requires longitude,latitude

        String coordinates = String.format(

                Locale.ROOT,

                "%.6f,%.6f;%.6f,%.6f",

                pickupLng,
                pickupLat,
                dropLng,
                dropLat
        );


        // OSRM API URL

        String url =
                "https://router.project-osrm.org/route/v1/driving/"
                + coordinates
                + "?overview=full&geometries=geojson";


        // Fetch JSON response

        JsonNode response = fetchJson(URI.create(url));


        // Validate response

        if (response == null ||
                !"Ok".equals(response.path("code").asText()) ||
                !response.path("routes").isArray() ||
                response.path("routes").isEmpty()) {

            throw new IllegalArgumentException(
                    "Route not available");
        }


        // Get first available route

        JsonNode route = response.path("routes").get(0);

        if (!route.path("distance").isNumber() ||
                !route.path("duration").isNumber() ||
                !route.path("geometry").isObject()) {

            throw new RestClientException(
                    "Invalid route response from OSRM");
        }


        // Convert meters into kilometers

        double distance =
                route.path("distance").asDouble() / 1000.0;


        // Convert seconds into minutes

        double duration =
                route.path("duration").asDouble() / 60.0;


        // Validate distance and duration

        if (!Double.isFinite(distance) ||
                !Double.isFinite(duration) ||
                distance < 0.1 ||
                distance > 1000 ||
                duration <= 0) {

            throw new IllegalArgumentException(
                    "Invalid route distance or duration");
        }


        // Round to two decimal places

        distance = Math.round(distance * 100.0) / 100.0;

        duration = Math.round(duration * 100.0) / 100.0;


        // Route geometry

        String geometry =
                route.path("geometry").toString();


        // Console output

        logger.info(
                "Route calculated: {} km, {} minutes",
                distance, duration);


        // Return route details

        return new RouteDTO(
                distance,
                duration,
                geometry
        );
    }


    // ==================================
    // VALIDATE COORDINATES
    // ==================================

    private void validateCoordinates(
            double lat, double lng) {

        if (!Double.isFinite(lat) ||
                !Double.isFinite(lng) ||
                lat < -90 ||
                lat > 90 ||
                lng < -180 ||
                lng > 180) {

            throw new IllegalArgumentException(
                    "Invalid location coordinates");
        }
    }
}