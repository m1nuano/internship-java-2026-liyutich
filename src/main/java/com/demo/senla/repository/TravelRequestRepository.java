package com.demo.senla.repository;

import com.demo.senla.entity.TravelRequest;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface TravelRequestRepository extends JpaRepository<TravelRequest, Long>,
        JpaSpecificationExecutor<TravelRequest> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<TravelRequest> findForUpdateById(Long id);
}
