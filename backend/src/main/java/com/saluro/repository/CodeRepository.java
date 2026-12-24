package com.saluro.repository;

import com.saluro.model.Code;
import com.saluro.model.CodeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CodeRepository extends JpaRepository<Code, Long> {

    Optional<Code> findByCode(String code);

    @Query("SELECT c FROM Code c WHERE c.type = :type AND c.active = true AND c.createdFor.id = :userId ORDER BY c.createdAt DESC")
    List<Code> findActiveWithdrawalCodesByUser(@Param("type") CodeType type, @Param("userId") Long userId, Pageable pageable);

    @Query("SELECT c FROM Code c WHERE c.type = :type AND c.active = true ORDER BY c.createdAt DESC")
    List<Code> findActiveCodesByType(@Param("type") CodeType type, Pageable pageable);

    @Query("SELECT c FROM Code c WHERE c.type = 'WITHDRAWAL' AND c.active = true AND c.createdFor.id = :userId ORDER BY c.createdAt DESC")
    List<Code> findActiveWithdrawalCodesByUser(@Param("userId") Long userId, Pageable pageable);
}

