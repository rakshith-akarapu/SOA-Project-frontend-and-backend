
package com.precisionautocare.servicecenter.repository;

import com.precisionautocare.servicecenter.entity.ServiceCenter;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServiceCenterRepository
        extends JpaRepository<ServiceCenter, Long> {

    List<ServiceCenter> findByActiveTrue();

    List<ServiceCenter> findByCityIgnoreCase(String city);
}
