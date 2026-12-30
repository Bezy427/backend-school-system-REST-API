
package com.bezy.school_system.repositories;

import com.bezy.school_system.entities.SchoolSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SchoolSettingsRepository
        extends JpaRepository<SchoolSettings, Long> {

    Optional<SchoolSettings> findFirstByOrderByIdAsc();
}
