package com.mail.migration.Controller;

import com.mail.migration.Service.GmailMigrationService;
import com.mail.migration.Service.OutlookMigrationService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/migrate")
public class MigrationController {

    private final GmailMigrationService service;
    private final OutlookMigrationService outlookService;

    public MigrationController(GmailMigrationService service, OutlookMigrationService outlookService) {
        this.service = service;
        this.outlookService = outlookService;
    }

    @PostMapping("/gmail-to-gmail")
    public String migrate(
            @RequestParam String sourceEmail,
            @RequestParam String sourceAppPassword
    ) throws Exception {

        return service.migrate(
                sourceEmail,
                sourceAppPassword
        );
    }

        @PostMapping("/gmail-to-outlook")
        public String migration(
                @RequestParam String sourceEmail,
                @RequestParam String sourceAppPassword
        ) throws Exception {
            return outlookService.migrate(sourceEmail, sourceAppPassword);
        }
    }



