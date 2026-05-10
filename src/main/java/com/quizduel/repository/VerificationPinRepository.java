package com.quizduel.repository;


import com.quizduel.model.VerificationPin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface VerificationPinRepository extends JpaRepository<VerificationPin, Long> {
    Optional<VerificationPin> findByEmailAndPinAndUsedFalse(String email, String pin);
    Optional<VerificationPin> findVerificationPinByEmail(String email);
}