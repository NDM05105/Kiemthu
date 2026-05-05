package com.backend.travelgo.mapper;

import com.backend.travelgo.dto.response.VoucherResponse;
import com.backend.travelgo.entity.Promotion;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class PromotionMapper {
    public VoucherResponse toResponse(Promotion promotion){
        VoucherResponse response = new VoucherResponse();
        response.setCode(promotion.getCode());
        response.setDescription(promotion.getDescription());
        response.setPercentDecrease(promotion.getPercentDecrease());
        response.setStartDate(promotion.getStartDate());
        response.setEndDate(promotion.getEndDate());
        response.setTitle(promotion.getTitle());
        return response;
    }

    public List<VoucherResponse> toResponseList(Collection<Promotion> promotions) {
        return promotions.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

}
