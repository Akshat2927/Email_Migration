package com.mail.migration.Service;

import com.chilkatsoft.CkImap;
import com.chilkatsoft.CkString;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class GmailImapService {

    static {
        System.load("C:\\chilkat\\chilkat.dll");
    }

    public List<String> fetchRawEmails(String email, String appPassword) {

        CkImap imap = new CkImap();
        imap.put_Ssl(true);
        imap.put_Port(993);
        if (!imap.Connect("imap.gmail.com")) {
            throw new RuntimeException(imap.lastErrorText());
        }

        if (!imap.Login(email, appPassword)) {
            throw new RuntimeException(imap.lastErrorText());
        }

        imap.SelectMailbox("INBOX");

        int count = imap.get_NumMessages();
        List<String> rawEmails = new ArrayList<>();

        for (int i = 0; i < count; i++) {

            CkString mime = new CkString();

            boolean success = imap.FetchSingleAsMime(i + 1, true, mime);
            if (!success) {
                throw new RuntimeException(imap.lastErrorText());
            }

            rawEmails.add(mime.getString());
        }

        imap.Disconnect();
        return rawEmails;
    }
}

