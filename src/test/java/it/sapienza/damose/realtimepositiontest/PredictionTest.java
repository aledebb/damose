package it.sapienza.damose.realtimepositiontest;



import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.time.LocalTime;

import org.junit.jupiter.api.Test;

import it.sapienza.damose.realtimeposition.Prediction;

class PredictionTest {

    @Test
    void testPrediction() {
        assertDoesNotThrow(() -> {
            Prediction prediction = new Prediction();
            LocalTime now = LocalTime.now();
            String routeId = "3";
            prediction.getPrediction(now, routeId, null);
            prediction.getPrediction(now, routeId, null);
        });
    }
}