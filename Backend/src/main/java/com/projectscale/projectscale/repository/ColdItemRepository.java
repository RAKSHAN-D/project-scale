// cold item repository file

package com.projectscale.projectscale.repository;

import com.projectscale.projectscale.entity.ColdItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ColdItemRepository extends JpaRepository<ColdItem, Long> {
    Page<ColdItem> findByUser_Id(Long userId, Pageable pageable);
}

