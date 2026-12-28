package com.esportify.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.esportify.backend.entity.RevokedToken;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface RevokedTokenRepository
        extends JpaRepository<RevokedToken, Long> {

    Optional<RevokedToken> findByTokenHash(String tokenHash);

    @Query("SELECT CASE WHEN COUNT(rt) > 0 THEN true ELSE false END FROM RevokedToken rt WHERE rt.tokenHash = :tokenHash")
    boolean existsByTokenHash(@Param("tokenHash") String tokenHash);
}