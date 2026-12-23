package com.erick.pet_walking_api.service;

import com.erick.pet_walking_api.dto.request.CreateWalkerProfileRequest;
import com.erick.pet_walking_api.dto.response.WalkerProfileResponse;
import com.erick.pet_walking_api.entity.ServiceType;
import com.erick.pet_walking_api.entity.User;
import com.erick.pet_walking_api.entity.WalkerProfile;
import com.erick.pet_walking_api.exception.BusinessException;
import com.erick.pet_walking_api.repository.WalkerProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WalkerService {

    private final WalkerProfileRepository walkerProfileRepository;
    private final UserService userService;

    @Transactional

    public WalkerProfileResponse createWalkerProfile(Long userId, CreateWalkerProfileRequest request){
        User user = userService.getUserOrThrow(userId);
        if (user.isWalker()) {
            throw new BusinessException("El usuario ya es paseador");
        }
        WalkerProfile walkerProfile = new WalkerProfile();
        user.becomeWalker(walkerProfile); // ya hace walkerProfile.setUser(user) y agrega el rol WALKER
        walkerProfile.setBio(request.bio());
        walkerProfile.setPricePerHour(request.pricePerHour());
        walkerProfile.setServiceType(request.serviceType());

        return WalkerProfileResponse.from(walkerProfileRepository.save(walkerProfile));

    }

    @Transactional(readOnly = true)
    public List<WalkerProfileResponse> findAvailable(ServiceType serviceType) {
        List<WalkerProfile> walkers;
        if (serviceType == null) {
            walkers = walkerProfileRepository.findByAvailableTrue();
        } else if (serviceType == ServiceType.BOTH) {
            walkers = walkerProfileRepository.findByAvailableTrueAndServiceTypeIn(List.of(ServiceType.BOTH));
        } else {
            walkers = walkerProfileRepository.findByAvailableTrueAndServiceTypeIn(List.of(serviceType, ServiceType.BOTH));
        }
        // Entity -> DTO
        return walkers.stream()
                .map(WalkerProfileResponse::from)
                .toList();
    }


}
