package com.radarsocial.services;

public interface EmailProvider {

    EmailSendResult send(EmailMessage message);
}

