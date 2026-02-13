package com.mail.migration.Service;

import com.chilkatsoft.CkEmail;
import com.chilkatsoft.CkString;
import org.springframework.stereotype.Service;

import java.util.List;

import com.chilkatsoft.CkByteData;

@Service
public class OutlookMigrationService {

    private final OutImapService source;
    private final DestinationOutlookService destination;

    public OutlookMigrationService(OutImapService source,
                                   DestinationOutlookService destination) {
        this.source = source;
        this.destination = destination;
    }

    public String migrate(String email, String appPassword) {

        List<CkEmail> mails = source.fetchEmails(email, appPassword);

        for (CkEmail mail : mails) {

            // ✅ Subject
            String subject = mail.subject();

            // ✅ Body (HTML → Plain text fallback)
            String body;
            CkString html = new CkString();

            if (mail.GetHtmlBody(html)
                    && html.getString() != null
                    && !html.getString().isBlank()) {

                body = html.getString();
            } else {
                CkString text = new CkString();
                mail.GetPlainTextBody(text);
                body = text.getString();
            }

            // ✅ Create Outlook message
            String messageId = destination.createMessage(subject, body);

            // ✅ Attachments (CORRECT for your Chilkat version)
            int count = mail.get_NumAttachments();
            for (int i = 0; i < count; i++) {

                String name = mail.getAttachmentFilename(i);
                String type = mail.getAttachmentContentType(i);

                CkByteData byteData = new CkByteData();
                boolean ok = mail.GetAttachmentData(i, byteData);

                if (!ok) {
                    throw new RuntimeException("Failed to read attachment: " + name);
                }

                byte[] data = byteData.toByteArray();
                destination.addAttachment(messageId, name, data, type);
            }
        }

        return "Migrated " + mails.size() + " emails to Outlook";
    }
}


