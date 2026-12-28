package com.esportify.backend.repository;

import com.esportify.backend.entity.Tournament;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import com.esportify.backend.enums.TournamentStatus;
import java.util.List;

public interface TournamentRepository extends JpaRepository<Tournament, Long>, JpaSpecificationExecutor<Tournament> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Tournament e where e.id = :id")
    Optional<Tournament> findForUpdate(@Param("id") Long id);
    @Query("select t.id from Tournament t where t.status <> :status order by t.id")
    List<Long> findIdsByStatusNot(@Param("status") TournamentStatus status);
}
