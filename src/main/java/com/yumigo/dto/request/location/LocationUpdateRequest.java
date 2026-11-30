package com.yumigo.dto.request.location;

public record LocationUpdateRequest (
    Long deliveryId,
    Double latitude,
    Double longitude
){}
