package com.dms.email.dto;

import java.io.InputStream;
import java.time.LocalDateTime;

public class EmailExcelAttachment {

    private InputStream inputStream;
    private String senderEmail;
    private LocalDateTime receivedAt;
    private String subject;

    public EmailExcelAttachment(
            InputStream inputStream,
            String senderEmail,
            LocalDateTime receivedAt,
            String subject
    ) {
        this.inputStream = inputStream;
        this.senderEmail = senderEmail;
        this.receivedAt = receivedAt;
        this.subject = subject;
    }

    public InputStream getInputStream() {
        return inputStream;
    }

    public String getSenderEmail() {
        return senderEmail;
    }

    public LocalDateTime getReceivedAt() {
        return receivedAt;
    }

    public String getSubject() {
        return subject;
    }
}
