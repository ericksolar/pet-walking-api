package com.erick.pet_walking_api.controller;

import com.erick.pet_walking_api.dto.request.CreateUserRequest;
import com.erick.pet_walking_api.dto.request.CreateWalkerProfileRequest;
import com.erick.pet_walking_api.dto.request.UpdateUserRequest;
import com.erick.pet_walking_api.dto.response.UserResponse;
import com.erick.pet_walking_api.dto.response.WalkerProfileResponse;
import com.erick.pet_walking_api.service.UserService;
import com.erick.pet_walking_api.service.WalkerService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final WalkerService walkerService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody CreateUserRequest request) {
        return userService.register(request);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> findAll() {
        return userService.findAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @access.isSelf(#id, authentication)")
    public UserResponse findById(@PathVariable Long id) {
        return userService.findById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @access.isSelf(#id, authentication)")
    public UserResponse update(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest request) {
        return userService.update(id, request);
    }

    @PostMapping("/{id}/walker-profile")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("@access.isSelf(#id, authentication)")
    public WalkerProfileResponse createWalkerProfile(@PathVariable Long id,
            @Valid @RequestBody CreateWalkerProfileRequest request) {
        return walkerService.createWalkerProfile(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN') or @access.isSelf(#id, authentication)")
    public void deleteUser(@PathVariable Long id) {
        userService.delete(id);
    }

}