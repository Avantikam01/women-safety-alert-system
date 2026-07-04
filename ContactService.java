package com.womensafety.service;

import com.womensafety.dto.ContactRequest;
import com.womensafety.exception.ApiException;
import com.womensafety.exception.ResourceNotFoundException;
import com.womensafety.model.EmergencyContact;
import com.womensafety.model.User;
import com.womensafety.repository.EmergencyContactRepository;
import com.womensafety.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ContactService {

    private static final int MAX_CONTACTS = 5;

    private final EmergencyContactRepository contactRepository;
    private final UserRepository userRepository;

    public ContactService(EmergencyContactRepository contactRepository, UserRepository userRepository) {
        this.contactRepository = contactRepository;
        this.userRepository = userRepository;
    }

    public List<EmergencyContact> getContacts(Long userId) {
        return contactRepository.findByUserId(userId);
    }

    public EmergencyContact addContact(Long userId, ContactRequest request) {
        long currentCount = contactRepository.countByUserId(userId);
        if (currentCount >= MAX_CONTACTS) {
            throw new ApiException("You can only add up to " + MAX_CONTACTS + " emergency contacts", HttpStatus.BAD_REQUEST);
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        EmergencyContact contact = new EmergencyContact();
        contact.setUser(user);
        contact.setName(request.getName());
        contact.setPhone(request.getPhone());
        contact.setRelationship(request.getRelationship());

        return contactRepository.save(contact);
    }

    public EmergencyContact updateContact(Long userId, Long contactId, ContactRequest request) {
        EmergencyContact contact = contactRepository.findById(contactId)
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found"));

        if (!contact.getUser().getId().equals(userId)) {
            throw new ApiException("You are not allowed to modify this contact", HttpStatus.FORBIDDEN);
        }

        contact.setName(request.getName());
        contact.setPhone(request.getPhone());
        contact.setRelationship(request.getRelationship());

        return contactRepository.save(contact);
    }

    public void deleteContact(Long userId, Long contactId) {
        EmergencyContact contact = contactRepository.findById(contactId)
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found"));

        if (!contact.getUser().getId().equals(userId)) {
            throw new ApiException("You are not allowed to delete this contact", HttpStatus.FORBIDDEN);
        }

        contactRepository.delete(contact);
    }
}
