package com.akhterhunt.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.AllArgsConstructor;

@Getter
@Setter
@AllArgsConstructor
public class RouteDTO {

    private double distance;

    private double duration;

    private String geometry;

}