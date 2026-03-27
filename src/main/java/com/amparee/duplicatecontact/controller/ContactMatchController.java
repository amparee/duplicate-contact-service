package com.amparee.duplicatecontact.controller;

import com.amparee.duplicatecontact.dto.MatchResultDto;
import com.amparee.duplicatecontact.model.Contact;
import com.amparee.duplicatecontact.service.DuplicateContactService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(path = "/api/contacts", produces = MediaType.APPLICATION_JSON_VALUE)
public class ContactMatchController {

    private final DuplicateContactService duplicateContactService;

    public ContactMatchController(DuplicateContactService duplicateContactService) {
        this.duplicateContactService = duplicateContactService;
    }

    @PostMapping(path = "/matches", consumes = MediaType.APPLICATION_JSON_VALUE)
    public List<MatchResultDto> findMatches(@RequestBody(required = false) List<Contact> contacts) {
        return duplicateContactService.findMatches(contacts);
    }
}
