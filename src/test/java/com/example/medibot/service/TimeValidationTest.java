package com.example.medibot.service;

import org.junit.jupiter.api.Test;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TimeValidationTest {

    @Test
    void validTimeFormat_ShouldParseSuccessfully() {
        assertThat(LocalTime.parse("08:00", DateTimeFormatter.ofPattern("HH:mm"))).isNotNull();
        assertThat(LocalTime.parse("00:00", DateTimeFormatter.ofPattern("HH:mm"))).isNotNull();
        assertThat(LocalTime.parse("23:59", DateTimeFormatter.ofPattern("HH:mm"))).isNotNull();
        assertThat(LocalTime.parse("09:30", DateTimeFormatter.ofPattern("HH:mm"))).isNotNull();
    }

    @Test
    void invalidTimeFormat_ShouldThrow() {
        assertThrows(DateTimeParseException.class, () ->
                LocalTime.parse("25:00", DateTimeFormatter.ofPattern("HH:mm")));
        assertThrows(DateTimeParseException.class, () ->
                LocalTime.parse("08:60", DateTimeFormatter.ofPattern("HH:mm")));
        assertThrows(DateTimeParseException.class, () ->
                LocalTime.parse("8:00", DateTimeFormatter.ofPattern("HH:mm")));
    }

    @Test
    void timeRegex_ShouldMatchValidFormats() {
        String regex = "^([01]\\d|2[0-3]):([0-5]\\d)$";

        assertThat("08:00").matches(regex);
        assertThat("23:59").matches(regex);
        assertThat("00:00").matches(regex);
        assertThat("09:30").matches(regex);
    }

    @Test
    void timeRegex_ShouldRejectInvalidFormats() {
        String regex = "^([01]\\d|2[0-3]):([0-5]\\d)$";

        assertThat("25:00").doesNotMatch(regex);
        assertThat("08:60").doesNotMatch(regex);
        assertThat("8:00").doesNotMatch(regex);
        assertThat("08-00").doesNotMatch(regex);
        assertThat("abc").doesNotMatch(regex);
        assertThat("").doesNotMatch(regex);
    }
}
