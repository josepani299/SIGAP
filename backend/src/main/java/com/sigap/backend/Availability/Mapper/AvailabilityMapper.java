package com.sigap.backend.Availability.Mapper;

import org.springframework.stereotype.Component;

import com.sigap.backend.Availability.Dto.AvailabilityResponse;
import com.sigap.backend.Availability.Entity.Availability;

@Component
public class AvailabilityMapper {

    public AvailabilityResponse toResponse(Availability availability) {
        return new AvailabilityResponse(
                availability.getId(),
                availability.getDayOfWeek(),
                availability.getStartTime(),
                availability.getEndTime());
    }
}
