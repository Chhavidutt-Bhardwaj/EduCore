package com.sms.analytics.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopicDifficulty {
    private String topicName;
    private Double difficultyScore;
    private Double studentSuccessRate;
    private Integer studentCount;
}
