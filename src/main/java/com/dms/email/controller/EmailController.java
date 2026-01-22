package com.dms.email.controller;

import com.dms.email.service.IEmailToDbService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/email")
@CrossOrigin
public class EmailController {
    private final IEmailToDbService service;

    public EmailController(IEmailToDbService service) {
        this.service = service;
    }

    @PostMapping("/sync")
    public String syncEmails() throws Exception {
        service.processEmails();
        return "Emails processed & Excel saved to DB";
    }
}
