package com.akhterhunt.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.client.RestClientException;
import org.springframework.http.HttpStatus;

import com.akhterhunt.dto.RouteDTO;
import com.akhterhunt.service.MapService;

import tools.jackson.databind.JsonNode;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/customer/map")
@RequiredArgsConstructor
public class MapController {

    private final MapService mapService;


    // ==================================
    // SEARCH LOCATION
    // ==================================

    @GetMapping("/search")
    public JsonNode search(
            @RequestParam String location) {

        try {

            return mapService.searchLocation(location);

        } catch (IllegalArgumentException e) {

            throw new ResponseStatusException(

                    HttpStatus.BAD_REQUEST,

                    e.getMessage()

            );

        } catch (RestClientException e) {

            throw new ResponseStatusException(

                    HttpStatus.SERVICE_UNAVAILABLE,

                    "Location service unavailable",

                    e

            );
        }
    }


    // ==================================
    // CALCULATE ROUTE
    // ==================================

    @GetMapping("/route")
    public RouteDTO route(

            @RequestParam double pickupLat,

            @RequestParam double pickupLng,

            @RequestParam double dropLat,

            @RequestParam double dropLng) {

        try {

            return mapService.calculateRoute(

                    pickupLat,

                    pickupLng,

                    dropLat,

                    dropLng

            );

        } catch (IllegalArgumentException e) {

            throw new ResponseStatusException(

                    HttpStatus.BAD_REQUEST,

                    e.getMessage()

            );

        } catch (RestClientException e) {

            throw new ResponseStatusException(

                    HttpStatus.SERVICE_UNAVAILABLE,

                    "Routing service unavailable",

                    e

            );
        }
    }
}