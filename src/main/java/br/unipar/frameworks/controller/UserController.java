package br.unipar.frameworks.controller;

import br.unipar.frameworks.dto.PageResponse;
import br.unipar.frameworks.dto.UserResponse;
import br.unipar.frameworks.model.User;
import br.unipar.frameworks.repository.UserRepository;
import br.unipar.frameworks.util.Pagination;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public PageResponse<UserResponse> listUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return PageResponse.from(userRepository.findAll(Pagination.page(page, size, "id"))
                .map(UserResponse::from));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUser(@PathVariable Long id, Authentication authentication) {
        User user = userRepository.findById(id).orElseThrow();
        if (!isAdmin(authentication) && !user.getEmail().equals(authentication.getName())) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(UserResponse.from(user));
    }

    @GetMapping("/search-safe")
    @PreAuthorize("hasRole('ADMIN')")
    public PageResponse<UserResponse> safeSearch(
            @RequestParam String term,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return searchUsers(term, page, size);
    }

    @GetMapping("/search-unsafe")
    @PreAuthorize("hasRole('ADMIN')")
    public PageResponse<UserResponse> unsafeSearch(
            @RequestParam String term,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return searchUsers(term, page, size);
    }

    private PageResponse<UserResponse> searchUsers(String term, int page, int size) {
        return PageResponse.from(userRepository.safeSearchByName(term, Pagination.page(page, size, "id"))
                .map(UserResponse::from));
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }
}
