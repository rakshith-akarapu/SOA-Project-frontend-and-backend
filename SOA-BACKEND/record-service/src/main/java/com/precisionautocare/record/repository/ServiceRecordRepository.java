package com.precisionautocare.record.repository;

import com.precisionautocare.record.entity.ServiceRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceRecordRepository
        extends JpaRepository<ServiceRecord, Long> {
}