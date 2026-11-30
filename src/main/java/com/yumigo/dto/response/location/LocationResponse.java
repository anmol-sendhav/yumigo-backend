package com.yumigo.dto.response.location;

import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
public class LocationResponse {

    private Long deliveryId;
    private Double latitude;
    private Double longitude;
    private LocalDateTime updatedAt;
}
