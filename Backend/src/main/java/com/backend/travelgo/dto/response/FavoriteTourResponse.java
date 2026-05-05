package com.backend.travelgo.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class FavoriteTourResponse {
    Integer tourId;
    String titleTour;
    LocalDate dateTour;
    BigDecimal price;
    String imageUrl;
}
