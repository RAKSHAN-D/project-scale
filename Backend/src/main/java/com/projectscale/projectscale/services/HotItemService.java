package com.projectscale.projectscale.services;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import com.projectscale.projectscale.dto.HotItemRequest;
import com.projectscale.projectscale.dto.HotItemResponse;
import com.projectscale.projectscale.dto.UpdateHotItemRequest;
import com.projectscale.projectscale.entity.HotItem;
import com.projectscale.projectscale.entity.User;
import com.projectscale.projectscale.repository.HotItemRepository;
import com.projectscale.projectscale.repository.UserRepository;
import com.projectscale.projectscale.exception.ResourceNotFoundException;
import com.projectscale.projectscale.exception.DuplicateResourceException;
import org.springframework.security.access.AccessDeniedException;
import com.projectscale.projectscale.util.PaginationHelper;

@Service
public class HotItemService {
    private static final Set<String> HOT_ITEM_SORT_FIELDS =
            Set.of("id", "userId", "itemKey", "updatedAt");

    private final HotItemRepository hotItemRepository;
    private final UserRepository userRepository;

    public HotItemService(HotItemRepository hotItemRepository, UserRepository userRepository) {
        this.hotItemRepository = hotItemRepository;
        this.userRepository = userRepository;
    }

    @PreAuthorize("hasRole('ADMIN') or #request.userId == authentication.principal.id")
    public HotItemResponse createHotItem(HotItemRequest request) {
        String itemKey = request.getItemKey().trim();
        Map<String, Object> value = request.getValue();

        if (hotItemRepository.existsByUser_IdAndItemKey(request.getUserId(), itemKey)) {
            throw new DuplicateResourceException("This user already has an item with this key.");
        }

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        HotItem hotItem = new HotItem();
        hotItem.setUser(user);
        hotItem.setItemKey(itemKey);
        hotItem.setValue(value);

        return toHotItemResponse(hotItemRepository.save(hotItem));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public Page<HotItemResponse> getAllHotItems(int page, int size, String sortBy, String sortDirection) {
        Pageable pageable = createPageRequest(page, size, sortBy, sortDirection);
        return hotItemRepository.findAll(pageable).map(this::toHotItemResponse);
    }

    @PreAuthorize("hasRole('ADMIN') or #userId == authentication.principal.id")
    public Page<HotItemResponse> getHotItemsForUser(Long userId, int page, int size,
            String sortBy, String sortDirection) {
        Pageable pageable = createPageRequest(page, size, sortBy, sortDirection);
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found");
        }
        return hotItemRepository.findByUser_Id(userId, pageable).map(this::toHotItemResponse);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public HotItemResponse getHotItemById(Long id) {
        return toHotItemResponse(getHotItemOrThrow(id));
    }

    @PreAuthorize("hasRole('ADMIN') or #userId == authentication.principal.id")
    public HotItemResponse getHotItemForUser(Long userId, Long id) {
        HotItem hotItem = getHotItemOrThrow(id);
        validateUserOwnsHotItem(hotItem, userId);
        return toHotItemResponse(hotItem);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void deleteHotItem(Long id) {
        HotItem hotItem = getHotItemOrThrow(id);
        hotItemRepository.delete(hotItem);
    }

    @PreAuthorize("hasRole('ADMIN') or #userId == authentication.principal.id")
    public void deleteHotItem(Long userId, Long id) {
        HotItem hotItem = getHotItemOrThrow(id);
        validateUserOwnsHotItem(hotItem, userId);
        hotItemRepository.delete(hotItem);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public HotItemResponse updateHotItem(Long id, UpdateHotItemRequest request) {
        HotItem hotItem = getHotItemOrThrow(id);
        return updateExistingHotItem(hotItem, request);
    }

    @PreAuthorize("hasRole('ADMIN') or #userId == authentication.principal.id")
    public HotItemResponse updateHotItem(Long userId, Long id, UpdateHotItemRequest request) {
        HotItem hotItem = getHotItemOrThrow(id);
        validateUserOwnsHotItem(hotItem, userId);
        return updateExistingHotItem(hotItem, request);
    }

    private HotItemResponse updateExistingHotItem(HotItem hotItem, UpdateHotItemRequest request) {
        if (request.getItemKey() != null && !request.getItemKey().trim().isEmpty()) {
            String newKey = request.getItemKey().trim();
            String currentKey = hotItem.getItemKey();

            if (!newKey.equals(currentKey)) {
                if (hotItemRepository.existsByUser_IdAndItemKey(
                        hotItem.getUser().getId(), newKey)) {
                    throw new DuplicateResourceException("This user already has an item with this key.");
                }
                hotItem.setItemKey(newKey);
            }
        }

        if (request.getValue() != null) {
            Map<String, Object> mergedValue = hotItem.getValue() == null
                    ? new HashMap<>()
                    : new HashMap<>(hotItem.getValue());
            mergedValue.putAll(request.getValue());
            hotItem.setValue(mergedValue);
        }

        return toHotItemResponse(hotItemRepository.save(hotItem));
    }

    private HotItem getHotItemOrThrow(Long id) {
        return hotItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hot item not found"));
    }

    private void validateUserOwnsHotItem(HotItem hotItem, Long userId) {
        if (!hotItem.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("Hot item does not belong to this user");
        }
    }

    private Pageable createPageRequest(int page, int size, String sortBy, String sortDirection) {
        Pageable pageable = PaginationHelper.createPageable(
                page, size, sortBy, sortDirection, "updatedAt", HOT_ITEM_SORT_FIELDS, 100);
        Sort.Order order = pageable.getSort().iterator().next();
        String property = order.getProperty().equals("userId") ? "user.id" : order.getProperty();
        Sort sort = Sort.by(order.withProperty(property));
        if (!property.equals("id")) {
            sort = sort.and(Sort.by("id"));
        }
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
    }

    private HotItemResponse toHotItemResponse(HotItem hotItem) {
        HotItemResponse response = new HotItemResponse();
        response.setId(hotItem.getId());
        response.setUserId(hotItem.getUser().getId());
        response.setItemKey(hotItem.getItemKey());
        response.setValue(hotItem.getValue());
        response.setUpdatedAt(hotItem.getUpdatedAt());
        return response;
    }
}
