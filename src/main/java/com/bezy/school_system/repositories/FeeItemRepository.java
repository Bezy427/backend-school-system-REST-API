
package com.bezy.school_system.repositories;

import com.bezy.school_system.entities.FeeItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FeeItemRepository extends JpaRepository<FeeItem, Long> {

    List<FeeItem> findByFeeStructure_Id(Long feeStructureId);

    void deleteByFeeStructure_Id(Long feeStructureId);

    boolean existsByFeeStructure_IdAndNameIgnoreCase(
            Long feeStructureId,
            String name
    );
}
