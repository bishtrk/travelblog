package com.example.travel.core.attraction;

public class DestinationHelper {

    public String buildDestinationUbId(String country, String city) {
        // e.g. "germany_aachen"
        String countryPart = formatUbId(country);
        String cityPart = formatUbId(city);
        return countryPart + "_" + cityPart;
    }
    private String formatUbId(String input) {
        if (input == null) return "";
        return input.toLowerCase().replaceAll("\\s+", "-");
    }
}
