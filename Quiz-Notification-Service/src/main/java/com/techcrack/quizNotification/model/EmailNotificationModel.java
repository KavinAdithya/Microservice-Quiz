package com.techcrack.quizNotification.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class EmailNotificationModel extends AbstractNotificationModel {
    private String to;
    private String subject;
    private String body;

    public EmailNotificationModel(UUID eventId, String to, String subject, String body) {
        super(eventId);
    }
}
