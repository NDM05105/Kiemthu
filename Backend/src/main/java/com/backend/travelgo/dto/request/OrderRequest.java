package com.backend.travelgo.dto.request;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderRequest {
     Integer itemId;
     Integer accountId;
     Integer amountTicket;
     String address;

}
