package com.yumigo.service;

import com.yumigo.dto.response.location.LocationResponse;
import com.yumigo.dto.request.location.LocationUpdateRequest;

public interface LocationService {

    LocationResponse updateLocation(Long partnerId, LocationUpdateRequest request);

    LocationResponse getLatestLocation(Long deliveryId);
}
