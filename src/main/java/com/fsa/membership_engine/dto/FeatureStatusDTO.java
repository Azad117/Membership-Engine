package com.fsa.membership_engine.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FeatureStatusDTO {

        private String name;
        private String description;
        private boolean unlocked;
}
