package com.shanick.santander.controller;

import com.shanick.santander.dto.CreateIdentityRequest;
import com.shanick.santander.model.Identity;
import com.shanick.santander.repository.IdentityRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/identities")
public class IdentityController {

    private final IdentityRepository identityRepository;

    public IdentityController(IdentityRepository identityRepository) {
        this.identityRepository = identityRepository;
    }

    @PostMapping
    public ResponseEntity<Identity> createIdentity(@RequestBody CreateIdentityRequest request) {
        Identity identity = new Identity(
                request.getEmployeeId(),
                request.getFirstName(),
                request.getLastName(),
                request.getEmail(),
                request.getDepartment()
        );

        Identity saved = identityRepository.save(identity);

        return ResponseEntity
                .created(URI.create("/api/v1/identities/" + saved.getId()))
                .body(saved);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Identity> getById(@PathVariable String id) {
        return identityRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}