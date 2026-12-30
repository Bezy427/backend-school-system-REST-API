
package com.bezy.school_system.repositories;

import com.bezy.school_system.entities.Principal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PrincipalRepository extends JpaRepository<Principal, Long> {

    Optional<Principal> findByUserId(Long userId);
}
