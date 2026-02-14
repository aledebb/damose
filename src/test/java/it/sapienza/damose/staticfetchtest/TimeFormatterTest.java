package it.sapienza.damose.staticfetchtest;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalTime;

import org.junit.jupiter.api.Test;

import it.sapienza.damose.staticfetch.TimeFormatter;

class TimeFormatterTest {

	@Test
    public void testTimeFormatter() {
        assertEquals(LocalTime.of(15, 30, 30), TimeFormatter.parseTime("15:30:30"));
        assertEquals(LocalTime.of(1, 15, 0), TimeFormatter.parseTime("25:15:00"));
    }

}
