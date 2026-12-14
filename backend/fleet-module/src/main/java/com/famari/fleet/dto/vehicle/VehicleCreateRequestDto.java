package com.famari.fleet.dto.vehicle;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * New vehicle, optionally with a trailer registered in the same request
 * (PHP storeVehicle: register_trailer checkbox + trailer_* fields).
 */
@Getter
@Setter
@NoArgsConstructor
public class VehicleCreateRequestDto extends VehicleRequestDto {

    /** Also register a trailer for this vehicle. */
    private boolean registerTrailer;

    @Valid
    private TrailerRequestDto trailer;

    @AssertTrue(message = "Trailer details are required when registering a trailer")
    public boolean isTrailerProvided() {
        return !registerTrailer || trailer != null;
    }
}
