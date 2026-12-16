package com.projectscale.projectscale.controller;
import org.springframework.data.domain.Page;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity; 
import org.springframework.web.bind.annotation.* ;
import com.projectscale.projectscale.dto.ColdItemRequest;
import com.projectscale.projectscale.dto.ColdItemResponse;
import com.projectscale.projectscale.dto.ColdDataSummaryPage;
import com.projectscale.projectscale.services.ColdItemService;
@RestController
@RequestMapping("/api/cold-data")
public class ColdItemController {

    /*
     * Important controller annotations:
     * @RequestBody  - converts the request JSON body into a Java DTO object.
     * @PathVariable - reads a value embedded in the URL path, such as /user/{userId}.
     * @RequestParam - reads a query-string value, such as /cold-data?type=TYPE_A.
     * @Valid        - checks the validation rules declared inside the request DTO.
     */
    private final ColdItemService coldItemService;
    public ColdItemController(ColdItemService coldItemService) {
        this.coldItemService = coldItemService; // Constructor injection of the service
    }
    @PostMapping
    public ResponseEntity<ColdItemResponse> addColdData(@Valid @RequestBody ColdItemRequest request) {
        return ResponseEntity.status(201).body(coldItemService.addColdData(request));
    }
    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<ColdItemResponse>> getColdDataForUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection) {
        return ResponseEntity.ok(coldItemService.getColdDataForUser(userId, page, size, sortBy, sortDirection));
    }
    @GetMapping("/summary")
    public ResponseEntity<ColdDataSummaryPage> getSummaries(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "7") int size,
            @RequestParam(defaultValue = "userId") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection) {
        return ResponseEntity.ok(coldItemService.getSummaries(search, page, size, sortBy, sortDirection));
    }
    @GetMapping("/user/{userId}/item/{itemId}")
    public ResponseEntity<ColdItemResponse> getColdDataForUserAndItem(
            @PathVariable Long userId,
            @PathVariable Long itemId) {
        return ResponseEntity.ok(coldItemService.getColdDataForUserAndItem(userId, itemId));
    }
    @GetMapping
    public ResponseEntity<Page<ColdItemResponse>> getAllColdData(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection) {
        return ResponseEntity.ok(coldItemService.getAllColdData(page, size, sortBy, sortDirection));
    }
    @PutMapping("/{id}")
    public ResponseEntity<ColdItemResponse> updateColdData(@PathVariable Long id, @Valid @RequestBody ColdItemRequest request) {
        return ResponseEntity.ok(coldItemService.updateColdData(id, request));
    }
    @DeleteMapping("/item/{itemId}")
    public ResponseEntity<Void> deleteColdData( @PathVariable Long itemId) {
        coldItemService.deleteColdData(itemId);
        return ResponseEntity.noContent().build();
    }
}
