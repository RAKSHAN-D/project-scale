package com.projectscale.projectscale.controller;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.projectscale.projectscale.dto.*;
import com.projectscale.projectscale.services.UserService;
import jakarta.validation.Valid;
@RestController
@RequestMapping("/api/users")
public class UserController {

    /*
     * Important controller annotations:
     * @RequestBody  - converts the request JSON body into a Java DTO object.
     * @PathVariable - reads a value embedded in the URL path, such as /users/{id}.
     * @RequestParam - reads a query-string value, such as /users?page=0&size=10.
     * @Valid        - checks the validation rules declared inside the request DTO.
     */

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // ADMIN ONLY
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    // @RequestBody converts the JSON request body into a CreateUserRequest object.
    // @Valid checks validation annotations written inside CreateUserRequest.
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
        return ResponseEntity.status(201).body(userService.createUser(request));
    }
   
    //  AUTHENTICATED USERS
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    //  ADMIN ONLY
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<UserResponse>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection) {
        return ResponseEntity.ok(userService.getAllUsers(page, size, sortBy, sortDirection));
    }

    //  ADMIN ONLY (for now) and also allow users to update their own information
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or #id == authentication.principal.id")
    public ResponseEntity<UserResponse> updateUser(@PathVariable Long id,
                                                   // @RequestBody converts the JSON request body into an UpdateUserRequest object.
                                                   // @Valid checks validation annotations written inside UpdateUserRequest.
                                                   @Valid @RequestBody UpdateUserRequest updatedUser) {
        return ResponseEntity.ok(userService.updateUser(id, updatedUser));
    }

    //  ADMIN ONLY
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
