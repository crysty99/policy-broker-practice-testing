package learning.assignment_insurance.controller;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import learning.assignment_insurance.dto.*;
import learning.assignment_insurance.dto.client.IdentifierChangeRequestSearchDTO;
import learning.assignment_insurance.dto.user.UserAuthDTO;
import learning.assignment_insurance.dto.user.UserDTO;
import learning.assignment_insurance.dto.user.UserSearchDTO;
import learning.assignment_insurance.model.entity.IdentifierChangeRequest;
import learning.assignment_insurance.model.entity.user.User;
import learning.assignment_insurance.service.client.IdentifierChangeRequestSearchServiceImpl;
import learning.assignment_insurance.service.client.IdentifierChangeServiceImpl;
import learning.assignment_insurance.service.user.UserAuthServiceImpl;
import learning.assignment_insurance.service.user.UserSearchServiceImpl;
import learning.assignment_insurance.service.user.UserServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@Validated
@RestController
public class UserController {

    private final UserServiceImpl userServiceImpl;
    private final UserAuthServiceImpl userAuthService;
    private final UserSearchServiceImpl userSearchService;
    private final IdentifierChangeServiceImpl identifierChangeService;
    private final IdentifierChangeRequestSearchServiceImpl identifierChangeRequestSearchService;

    @Autowired
    public UserController(UserServiceImpl userServiceImpl, UserAuthServiceImpl userAuthService, UserSearchServiceImpl userSearchService, IdentifierChangeServiceImpl identifierChangeService,  IdentifierChangeRequestSearchServiceImpl identifierChangeRequestSearchService) {
        this.userServiceImpl = userServiceImpl;
        this.userAuthService = userAuthService;
        this.userSearchService = userSearchService;
        this.identifierChangeService = identifierChangeService;
        this.identifierChangeRequestSearchService = identifierChangeRequestSearchService;
    }


    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/updateUser")
    public ResponseEntity<User> updateUser(@RequestParam("id") Long userId, @Valid @RequestBody UserDTO userDTO) {
        return ResponseEntity.ok(userServiceImpl.updateUser(userId, userDTO));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'BROKER')")
    @GetMapping("/getUserById")
    public ResponseEntity<Object> getUserById(@RequestParam("id") Long id) {
        return ResponseEntity.ok(userServiceImpl.getUserById(id));
    }

    @Operation(security = {}) // removes security
    @PostMapping("/auth/register")
    public ResponseEntity<Object> register(@Valid @RequestBody UserAuthDTO userAuthDTO) {
        User user = userAuthService.registerUser(userAuthDTO);
        return new ResponseEntity<>(
                Map.of("message", "User registered successfully", "username", user.getUsername()),
                HttpStatus.CREATED);
    }

    @Operation(security = {})
    @PostMapping("/auth/login")
    public ResponseEntity<Object> login(@Valid @RequestBody UserAuthDTO userAuthDTO) {
        String token = userAuthService.JWTLogin(userAuthDTO);
        return new ResponseEntity<>(
                Map.of("access_token", token),
                HttpStatus.OK);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'BROKER')")
    @PostMapping("/searchUser")
    public ResponseEntity<Page<User>> searchUser(@Valid @RequestBody UserSearchDTO userSearchDTO,
                                                 @RequestParam(name = "page", defaultValue = "0") Integer page,
                                                 @RequestParam(name = "size", defaultValue = "5") Integer size,
                                                 @RequestParam(name = "sort", defaultValue = "[{\"field\":\"username\",\"direction\":\"asc\"}]") String sort) {
        return ResponseEntity.ok(userSearchService.search(userSearchDTO, page, size, sort));
    }

    @PostMapping("/approveRequest")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> approveRequest(@RequestParam("id") Long id, Principal principal) {
        identifierChangeService.approveRequest(id, principal.getName());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/rejectRequest")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> rejectRequest(@RequestParam("id") Long id, @RequestBody ApproveRequestDTO dto, Principal principal) {
        identifierChangeService.rejectRequest(id, principal.getName(), dto.getReviewComment());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/searchRequests")
    @PreAuthorize("hasRole('ADMIN')")
    public Page<IdentifierChangeRequest> searchRequests(@Valid @RequestBody IdentifierChangeRequestSearchDTO dto,
                                                        @RequestParam(defaultValue = "0") Integer page,
                                                        @RequestParam(defaultValue = "20") Integer size,
                                                        @RequestParam(defaultValue = "[]") String sort) {
        return identifierChangeRequestSearchService.search(dto, page, size, sort);
    }

}
