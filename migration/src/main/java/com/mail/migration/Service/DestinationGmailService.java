package com.mail.migration.Service;

import com.google.api.services.gmail.Gmail;
import com.google.api.services.gmail.model.Message;
import com.mail.migration.Config.GmailApiConfig;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Service
public class DestinationGmailService {

    private final GmailApiConfig config;

    public DestinationGmailService(GmailApiConfig config) {
        this.config = config;
    }

    public void insertMail(String rawMime) throws Exception {

        // Create Gmail client ONLY here
        Gmail gmail = config.gmailService();

        Message message = new Message();
        message.setRaw(
                Base64.getUrlEncoder()
                        .encodeToString(rawMime.getBytes(StandardCharsets.UTF_8))
        );

        gmail.users()
                .messages()
                .insert("me", message)
                .execute();
    }
}
