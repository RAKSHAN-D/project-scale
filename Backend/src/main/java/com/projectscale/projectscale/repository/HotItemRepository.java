package com.projectscale.projectscale.repository;

import com.projectscale.projectscale.entity.HotItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Optional;

public interface HotItemRepository extends JpaRepository<HotItem, Long> {
    Optional<HotItem> findByUser_IdAndItemKey(Long userId, String itemKey);
    boolean existsByUser_IdAndItemKey(Long userId, String itemKey);
    Page<HotItem> findByUser_Id(Long userId, Pageable pageable);
}
