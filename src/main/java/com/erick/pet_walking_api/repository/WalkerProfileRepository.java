package com.erick.pet_walking_api.repository;

import com.erick.pet_walking_api.entity.ServiceType;
import com.erick.pet_walking_api.entity.WalkerProfile;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface WalkerProfileRepository extends JpaRepository<WalkerProfile, Long> {
    List<WalkerProfile> findByAvailableTrueAndServiceTypeIn(Collection<ServiceType> types);

    List<WalkerProfile> findByAvailableTrue();

    // Genera: select ... from walker_profiles where id=? FOR UPDATE
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select w from WalkerProfile w where w.id = :id")
    Optional<WalkerProfile> findByIdForUpdate(@Param("id") Long id);
}
