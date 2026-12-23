package com.erick.pet_walking_api.security;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.erick.pet_walking_api.repository.AppointmentRepository;
import com.erick.pet_walking_api.repository.WalkerProfileRepository;

import lombok.RequiredArgsConstructor;

// @Transactional(readOnly): estos métodos navegan relaciones LAZY (walker.getUser(), etc.)
@Component("access") // el nombre es el que usamos en SpEL: @access.isSelf(...)
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccessGuard {

    private final WalkerProfileRepository walkerProfileRepository;
    private final AppointmentRepository appointmentRepository;

    /** ¿El usuario de la URL es el mismo del token? */
    public boolean isSelf(Long userId, Authentication auth) {
        return userId != null && userId.equals(currentUserId(auth));
    }

    /** ¿Este perfil de paseador es mío? */
    public boolean ownsWalkerProfile(Long walkerId, Authentication auth) {
        return walkerProfileRepository.findById(walkerId)
                .map(w -> w.getUser().getId().equals(currentUserId(auth)))
                .orElse(false);
    }

    /** ¿Soy el paseador de esta cita? */
    public boolean isAppointmentWalker(Long appointmentId, Authentication auth) {
        return appointmentRepository.findById(appointmentId)
                .map(a -> a.getWalker().getUser().getId().equals(currentUserId(auth)))
                .orElse(false);
    }

    /** ¿Soy el dueño O el paseador de esta cita? */
    public boolean isAppointmentParticipant(Long appointmentId, Authentication auth) {
        Long me = currentUserId(auth);
        return appointmentRepository.findById(appointmentId)
                .map(a -> a.getOwner().getId().equals(me)
                        || a.getWalker().getUser().getId().equals(me))
                .orElse(false);
    }

    private Long currentUserId(Authentication auth) {
        return Long.valueOf(auth.getName());
    }
}
