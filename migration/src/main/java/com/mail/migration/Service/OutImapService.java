package com.mail.migration.Service;

import com.chilkatsoft.CkEmail;
import com.chilkatsoft.CkImap;
import com.chilkatsoft.CkString;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class OutImapService {

    static {
        System.load("C:\\chilkat\\chilkat.dll");
    }

    public List<CkEmail> fetchEmails(String email, String appPassword) {

        CkImap imap = new CkImap();
        imap.put_Ssl(true);
        imap.put_Port(993);

        if (!imap.Connect("imap.gmail.com")) {
            throw new RuntimeException(imap.lastErrorText());
        }

        if (!imap.Login(email, appPassword)) {
            throw new RuntimeException(imap.lastErrorText());
        }

        if (!imap.SelectMailbox("INBOX")) {
            throw new RuntimeException(imap.lastErrorText());
        }

        int count = imap.get_NumMessages();
        List<CkEmail> emails = new ArrayList<>();

        for (int i = 1; i <= count; i++) {

            CkString mime = new CkString();
            boolean ok = imap.FetchSingleAsMime(i, false, mime);

            if (!ok) {
                throw new RuntimeException(imap.lastErrorText());
            }

            CkEmail mail = new CkEmail();
            if (!mail.SetFromMimeText(mime.getString())) {
                throw new RuntimeException("Failed to parse MIME");
            }

            emails.add(mail);
        }

        imap.Disconnect();
        return emails;
    }
}