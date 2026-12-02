// this is the colditem service file 
package com.projectscale.projectscale.services;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import com.projectscale.projectscale.dto.ColdItemRequest;
import com.projectscale.projectscale.dto.ColdItemResponse;
import com.projectscale.projectscale.dto.ColdDataSummaryPage;
import com.projectscale.projectscale.entity.ColdItem;
import com.projectscale.projectscale.entity.User;
import com.projectscale.projectscale.repository.ColdItemRepository;
import com.projectscale.projectscale.repository.ColdDataSummaryRepository;
import com.projectscale.projectscale.repository.UserRepository;

@Service
public class ColdItemService {
    private final ColdItemRepository coldItemRepository;
    private final UserRepository userRepository;
    private final ColdDataSummaryRepository coldDataSummaryRepository;

    public ColdItemService(ColdItemRepository coldItemRepository, UserRepository userRepository,
            ColdDataSummaryRepository coldDataSummaryRepository) {
        this.coldItemRepository = coldItemRepository;   // Constructor injection of the repository
        this.userRepository = userRepository;   // Constructor injection of the user repository
        this.coldDataSummaryRepository = coldDataSummaryRepository;
    }

    @PreAuthorize("hasRole('ADMIN')")
    public ColdDataSummaryPage getSummaries(String search, int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Page must be nonnegative and size must be between 1 and 100.");
        }
        return coldDataSummaryRepository.findSummaries(search.trim(), page, size);
    }

    @PreAuthorize("hasRole('ADMIN') or #request.userId == authentication.principal.id")
    public ColdItemResponse addColdData(ColdItemRequest request) {

    // 1. Basic Validation
    if (request.getUserId() == null ||
        request.getType() == null ||
        request.getPayload() == null || request.getPayload().isEmpty()) {
        throw new IllegalArgumentException("User ID, type, and payload are required.");
    }

    // 2. Extract values
    Long userId = request.getUserId();
    Map<String, Object> payload = request.getPayload();

    String type = request.getType().trim().toUpperCase();

    // 4. Fetch User from DB (VERY IMPORTANT)
    User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));

    // 5. Create Entity
    ColdItem newColdItem = new ColdItem();
    newColdItem.setUser(user);
    newColdItem.setType(type);
    newColdItem.setPayload(payload);
    // createdAt is auto-handled

    // 6. Save (use returned entity)
    ColdItem savedItem = coldItemRepository.save(newColdItem);

    // 7. Convert to ResponseDTO
    return toColdDataResponse(savedItem);
    }

    @PreAuthorize("hasRole('ADMIN') or #userId == authentication.principal.id")
    public Page<ColdItemResponse> getColdDataForUser(Long userId, int page, int size) {
        Pageable pageable = createPageRequest(page, size);
        if (userRepository.findById(userId).isEmpty()) {
            throw new RuntimeException("User not found");
        }
        return coldItemRepository.findByUser_Id(userId, pageable).map(this::toColdDataResponse);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public Page<ColdItemResponse> getAllColdData(int page, int size) {
        return coldItemRepository.findAll(createPageRequest(page, size)).map(this::toColdDataResponse);
    }

    @PreAuthorize("hasRole('ADMIN') or #userId == authentication.principal.id")
    public ColdItemResponse getColdDataForUserAndItem(Long userId, Long itemId) {
        ColdItem item = coldItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Cold data item not found."));
        if (!item.getUser().getId().equals(userId)) {
            throw new RuntimeException("Cold data item does not belong to the specified user.");
        }
        return toColdDataResponse(item);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public ColdItemResponse updateColdData(Long id, ColdItemRequest request) {
        ColdItem existingItem = coldItemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cold data item not found."));

        if (request.getPayload() != null && !request.getPayload().isEmpty()) {
            existingItem.setPayload(request.getPayload());
        }
        if (request.getType() != null) {
            existingItem.setType(request.getType().trim().toUpperCase());
        }

        ColdItem savedItem = coldItemRepository.save(existingItem);
        return toColdDataResponse(savedItem);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void deleteColdData(Long itemId) {
        if (!coldItemRepository.existsById(itemId)) {
            throw new RuntimeException("Cold data item not found");
        }
        coldItemRepository.deleteById(itemId);
    }

    private Pageable createPageRequest(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Page must be non-negative and size must be between 1 and 100.");
        }
        return PageRequest.of(page, size, Sort.by("id").ascending());
    }

    private ColdItemResponse toColdDataResponse(ColdItem item) {
        ColdItemResponse response = new ColdItemResponse();
        response.setId(item.getId());
        response.setData(item.getPayload());
        response.setType(item.getType());
        response.setUserId(item.getUser().getId());
        response.setCreatedAt(item.getCreatedAt());
        return response;
    }
}
