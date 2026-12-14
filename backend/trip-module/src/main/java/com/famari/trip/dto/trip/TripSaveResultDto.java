package com.famari.trip.dto.trip;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Saved trip plus the message for the user (includes the SMS outcome, as in PHP).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TripSaveResultDto {

    private TripResponseDto trip;
    private String message;
}
