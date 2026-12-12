package com.dearstranger.service.email;

public interface EmailProvider {

    String name();

    void send(EmailMessage message);

    record EmailMessage(String from, String to, String subject, String htmlBody, String textBody) {
    }
}
