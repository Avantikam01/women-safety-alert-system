package com.womensafety.controller;

import com.womensafety.dto.ApiResponse;
import com.womensafety.dto.ContactRequest;
import com.womensafety.model.EmergencyContact;
import com.womensafety.security.AuthenticatedPrincipal;
import com.womensafety.service.ContactService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * CRUD endpoints for a user's emergency contacts (maximum of 5).
 */
@RestController
@RequestMapping("/api/contacts")
public class ContactController {

    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @GetMapping
    public ResponseEntity<List<EmergencyContact>> getContacts(@AuthenticationPrincipal AuthenticatedPrincipal principal) {
        return ResponseEntity.ok(contactService.getContacts(principal.getId()));
    }

    @PostMapping
    public ResponseEntity<EmergencyContact> addContact(@AuthenticationPrincipal AuthenticatedPrincipal principal,
                                                         @Valid @RequestBody ContactRequest request) {
        return ResponseEntity.ok(contactService.addContact(principal.getId(), request));
    }

    @PutMapping("/{contactId}")
    public ResponseEntity<EmergencyContact> updateContact(@AuthenticationPrincipal AuthenticatedPrincipal principal,
                                                            @PathVariable Long contactId,
                                                            @Valid @RequestBody ContactRequest request) {
        return ResponseEntity.ok(contactService.updateContact(principal.getId(), contactId, request));
    }

    @DeleteMapping("/{contactId}")
    public ResponseEntity<ApiResponse> deleteContact(@AuthenticationPrincipal AuthenticatedPrincipal principal,
                                                       @PathVariable Long contactId) {
        contactService.deleteContact(principal.getId(), contactId);
        return ResponseEntity.ok(ApiResponse.of(true, "Contact deleted successfully"));
    }
}
