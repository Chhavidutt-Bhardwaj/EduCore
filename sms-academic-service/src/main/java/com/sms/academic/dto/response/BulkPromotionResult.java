package com.sms.academic.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulkPromotionResult {
    private int totalProcessed;
    private int promoted;
    private int detained;
    private int failed;  // errors
    private List<PromotionResponse> results;
    private List<String> errors;
}