package com.precisionautocare.booking.repository;

import com.precisionautocare.booking.entity.Technician;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface TechnicianRepository extends JpaRepository<Technician, Long> {

    List<Technician> findByAvailableTrue();

    List<Technician> findBySpecializationAndAvailableTrue(String specialization);

    List<Technician> findByServiceCenterIdAndAvailableTrue(Long serviceCenterId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Technician> findFirstByServiceCenterIdAndAvailableTrueOrderByIdAsc(Long serviceCenterId);
}
