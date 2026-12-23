package com.erick.pet_walking_api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.erick.pet_walking_api.dto.request.CreatePetRequest;
import com.erick.pet_walking_api.dto.response.PetResponse;
import com.erick.pet_walking_api.service.PetService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users/{userId}/pets")
@RequiredArgsConstructor
public class PetController {

    private final PetService petService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("@access.isSelf(#userId, authentication)")
    public PetResponse register(@PathVariable Long userId, @Valid @RequestBody CreatePetRequest request) {
        return petService.create(userId,request);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or @access.isSelf(#userId, authentication)")
    public List<PetResponse> findByOwner(@PathVariable Long userId) {
        return petService.findByOwner(userId);
    }

}
