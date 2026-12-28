package com.esportify.backend.repository;

import com.esportify.backend.entity.Scrim;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface ScrimRepository extends JpaRepository<Scrim, Long>, JpaSpecificationExecutor<Scrim> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Scrim e where e.id = :id")
    Optional<Scrim> findForUpdate(@Param("id") Long id);
}
