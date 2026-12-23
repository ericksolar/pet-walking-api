package com.erick.pet_walking_api.controller;

import com.erick.pet_walking_api.dto.response.WalkerProfileResponse;
import com.erick.pet_walking_api.entity.ServiceType;
import com.erick.pet_walking_api.service.WalkerService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/walkers")
@RequiredArgsConstructor
public class WalkerController {

    private final WalkerService walkerService;

    @GetMapping
    public List<WalkerProfileResponse> findAvailable(@RequestParam(required = false) ServiceType serviceType) {
        return walkerService.findAvailable(serviceType);
    }
}
