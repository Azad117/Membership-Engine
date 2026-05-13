package com.fsa.membership_engine.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class UserResponseDTO {

    private String email;
    private String tier;
    private String expiryDate;
    private List<String> features;
}