package com.mail.migration.Service;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GmailMigrationService {

    private final GmailImapService source;
    private final DestinationGmailService destination;

    public GmailMigrationService(GmailImapService source,
                                 DestinationGmailService destination) {
        this.source = source;
        this.destination = destination;
    }

    public String migrate(
            String sourceEmail,
            String sourceAppPassword
    ) throws Exception {

        List<String> rawMails =
                source.fetchRawEmails(sourceEmail, sourceAppPassword);

        for (String raw : rawMails) {
            destination.insertMail( raw);
        }

        return "Migrated " + rawMails.size() + " emails";
    }
}

