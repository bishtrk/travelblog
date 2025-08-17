package com.example.travel.directions;

import com.example.travel.directions.dto.GeocodedWaypoint;
import com.example.travel.directions.dto.Leg;
import com.example.travel.directions.dto.Route;
import com.example.travel.directions.dto.Step;
import com.example.travel.directions.dto.StepSummary;
import com.example.travel.directions.dto.LegSummary;
import com.example.travel.directions.dto.TransitDetails;
import com.example.travel.directions.model.DetailedDirections;
import com.example.travel.directions.model.DirectionSummary;
import com.example.travel.directions.model.Location;
import com.example.travel.directions.model.LocationEnd;
import com.example.travel.model.Destination;

import java.util.ArrayList;
import java.util.List;

public class DirectionsTransformer {

    /**
     * Builds a DirectionSummary from the full DetailedDirections JSON,
     * ignoring walking steps under 10 minutes, combining child walking instructions, etc.
     *
     * @param detailed       The full directions response (e.g., from Google).
     * @param originPoint    A string representing the origin name (e.g., "Zaventem").
     * @param destPoint      A string representing the destination name (e.g., "Brussels").
     * @param originCityDoc  A Destination document (for the origin city).
     * @return a DirectionSummary that captures high-level steps from origin to destination.
     */
    public static DirectionSummary buildSummary(
            DetailedDirections detailed,
            Destination originCityDoc,
            String originPoint,
            String destPoint
    ) {
        // 1) If routes are missing, return an empty summary
        if (detailed.getRoutes() == null || detailed.getRoutes().isEmpty()) {
            return null;
        }
        // 2) Grab the first route
        Route route = detailed.getRoutes().get(0);
        if (route.getLegs() == null || route.getLegs().isEmpty()) {
            return null;
        }

        // 3) For simplicity, assume there's only one leg
        Leg firstLeg = route.getLegs().get(0);

        // 4) Create the origin/destination Location objects from geocoded_waypoints + leg
        //    Typically geocoded_waypoints[0] is origin, [1] is destination
        GeocodedWaypoint originWaypoint = detailed.getGeocodedWaypoints().get(0);
        GeocodedWaypoint destinationWaypoint = detailed.getGeocodedWaypoints().get(1);

        double originLat = firstLeg.getStartLocation().getLat();
        double originLng = firstLeg.getStartLocation().getLng();
        double destLat   = firstLeg.getEndLocation().getLat();
        double destLng   = firstLeg.getEndLocation().getLng();

        // Build origin Location
        Location origin = new Location(
                originLat,
                originLng,
                firstLeg.getStartAddress(),            // name
                LocationEnd.ORIGIN,
                originWaypoint.getPlaceId(),           // placeId
                originWaypoint.getTypes()              // locationTypes
        );

        // Build destination Location
        Location destination = new Location(
                destLat,
                destLng,
                firstLeg.getEndAddress(),
                LocationEnd.DESTINATION,
                destinationWaypoint.getPlaceId(),
                destinationWaypoint.getTypes()
        );

        // 5) Build a list of LegSummary objects (though often there's only one)
        List<LegSummary> legSummaries = new ArrayList<>();

        // For each leg in the route
        for (Leg leg : route.getLegs()) {
            String legDistance = leg.getDistance().getText(); // e.g. "14.6 km"
            String legDuration = leg.getDuration().getText(); // e.g. "31 mins"

            List<StepSummary> stepSummaries = new ArrayList<>();

            // Build step summaries
            for (Step step : leg.getSteps()) {
                String travelMode = step.getTravelMode(); // "WALKING", "TRANSIT", etc.
                long durationValue = step.getDuration().getValue(); // in seconds

                if ("WALKING".equalsIgnoreCase(travelMode)) {
                    // Ignore walking if < 10 minutes
                    if (durationValue < 600) {
                        continue;
                    }
                    // Combine instructions from parent + child steps
                    String combinedInstructions = combineWalkingInstructions(step);

                    StepSummary s = new StepSummary(
                            "WALKING",
                            combinedInstructions,
                            step.getDistance().getText(),   // e.g. "0.2 km"
                            step.getDuration().getText(),   // e.g. "6 mins"
                            null, // departureStop
                            null, // arrivalStop
                            null, // headsign
                            null, // line
                            null  // numStops
                    );
                    stepSummaries.add(s);

                } else if ("TRANSIT".equalsIgnoreCase(travelMode)) {
                    TransitDetails td = step.getTransitDetails();
                    if (td == null) {
                        continue;
                    }
                    StepSummary s = new StepSummary(
                            "TRANSIT",
                            step.getHtmlInstructions(),
                            step.getDistance().getText(),
                            step.getDuration().getText(),
                            td.getDepartureStop().getName(),
                            td.getArrivalStop().getName(),
                            td.getHeadsign(),
                            td.getLine() != null ? td.getLine().getShortName() : null,
                            td.getNumStops()
                    );
                    stepSummaries.add(s);
                }
                // Optionally handle other travel modes if needed...
            }

            LegSummary legSummary = new LegSummary(legDistance, legDuration, stepSummaries);
            legSummaries.add(legSummary);
        }

        // 6) Return the final DirectionSummary
        DirectionSummary summary = new DirectionSummary();
        summary.setOriginRef(originCityDoc);
        summary.setOrigin(origin);
        summary.setDestination(destination);
        summary.setOriginName(originPoint);
        summary.setDestinationName(destPoint);
        summary.setLegs(legSummaries);

        return summary;
    }

    /**
     * Merges the parent's HTML instructions with all child steps' instructions.
     */
    private static String combineWalkingInstructions(Step step) {
        StringBuilder sb = new StringBuilder();
        sb.append(step.getHtmlInstructions());

        if (step.getSteps() != null && !step.getSteps().isEmpty()) {
            for (Step child : step.getSteps()) {
                sb.append(" -> ").append(child.getHtmlInstructions());
            }
        }
        return sb.toString();
    }
}
