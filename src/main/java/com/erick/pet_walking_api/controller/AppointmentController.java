package com.erick.pet_walking_api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.erick.pet_walking_api.dto.request.CreateAppointmentRequest;
import com.erick.pet_walking_api.dto.response.AppointmentResponse;
import com.erick.pet_walking_api.service.AppointmentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping("/users/{userId}/appointments")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("@access.isSelf(#userId, authentication)")
    public AppointmentResponse create(@PathVariable Long userId,
            @Valid @RequestBody CreateAppointmentRequest request) {
        return appointmentService.create(userId, request);
    }

    // GET /users/{userId}/appointments
    @GetMapping("/users/{userId}/appointments")
    @PreAuthorize("hasRole('ADMIN') or @access.isSelf(#userId, authentication)")
    public List<AppointmentResponse> findByOwner(@PathVariable Long userId) {
        return appointmentService.findByOwner(userId);
    }

    // GET /walkers/{walkerId}/appointments
    @GetMapping("/walkers/{walkerId}/appointments")
    @PreAuthorize("hasRole('ADMIN') or @access.ownsWalkerProfile(#walkerId, authentication)")
    public List<AppointmentResponse> findByWalker(@PathVariable Long walkerId) {
        return appointmentService.findByWalker(walkerId);
    }

    // PATCH /appointments/{id}/confirm → @PatchMapping
    @PatchMapping("/appointments/{id}/confirm")
    @PreAuthorize("@access.isAppointmentWalker(#id, authentication)")
    public AppointmentResponse confirm(@PathVariable Long id) {
        return appointmentService.confirm(id);
    }

    // PATCH /appointments/{id}/cancel
    @PatchMapping("/appointments/{id}/cancel")
    @PreAuthorize("@access.isAppointmentParticipant(#id, authentication)")
    public AppointmentResponse cancel(@PathVariable Long id) {
        return appointmentService.cancel(id);
    }

    // PATCH /appointments/{id}/complete
    @PatchMapping("/appointments/{id}/complete")
    @PreAuthorize("@access.isAppointmentWalker(#id, authentication)")
    public AppointmentResponse complete(@PathVariable Long id) {
        return appointmentService.complete(id);
    }

}