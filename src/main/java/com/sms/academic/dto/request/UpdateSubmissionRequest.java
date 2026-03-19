package com.sms.academic.dto.request;

import lombok.Data;

@Data
public class UpdateSubmissionRequest {
    private String submissionText;
    private String attachmentUrl;
}
