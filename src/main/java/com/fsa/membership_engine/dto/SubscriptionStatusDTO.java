package com.fsa.membership_engine.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SubscriptionStatusDTO {

    private String tier;
    private String status;
    private String expiryDate;
    private long daysRemaining;
}
