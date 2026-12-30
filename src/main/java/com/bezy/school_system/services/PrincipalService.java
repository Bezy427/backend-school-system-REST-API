
package com.bezy.school_system.services;

import com.bezy.school_system.dtos.PrincipalDto;
import com.bezy.school_system.dtos.RegisterPrincipalRequest;
import com.bezy.school_system.dtos.UpdatePrincipalRequest;
import com.bezy.school_system.entities.Principal;
import com.bezy.school_system.entities.Role;
import com.bezy.school_system.entities.User;
import com.bezy.school_system.mappers.PrincipalMapper;
import com.bezy.school_system.repositories.PrincipalRepository;
import com.bezy.school_system.repositories.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PrincipalService {

    private final PrincipalRepository principalRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final PrincipalMapper principalMapper;

    public PrincipalService(
            PrincipalRepository principalRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            PrincipalMapper principalMapper
    ) {
        this.principalRepository = principalRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.principalMapper = principalMapper;
    }

    // CREATE PRINCIPAL
    @Transactional
    public PrincipalDto createPrincipal(RegisterPrincipalRequest request) {

        if (request.getPassword() == null
                || request.getPassword().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password is required."
            );
        }

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Passwords do not match."
            );
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An account with this email already exists."
            );
        }

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This username is already taken."
            );
        }

        String encodedPassword =
                passwordEncoder.encode(request.getPassword());

        User user = new User();

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(encodedPassword);
        user.setRole(Role.PRINCIPAL);

        Principal principal = new Principal();

        principal.setOfficeLocation(request.getOfficeLocation());
        principal.setStartDate(request.getStartDate());
        principal.setUsername(request.getUsername());
        principal.setEmail(request.getEmail());
        principal.setPassword(encodedPassword);
        principal.setRole(Role.PRINCIPAL);

        principal.setUser(user);
        user.setPrincipal(principal);

        userRepository.save(user);

        return principalMapper.toDto(principal);
    }

    // UPDATE PRINCIPAL BY ID
    @Transactional
    public ResponseEntity<PrincipalDto> updatePrincipal(
            UpdatePrincipalRequest request,
            Long id
    ) {
        Principal principal = principalRepository.findById(id)
                .orElse(null);

        if (principal == null) {
            return ResponseEntity.notFound().build();
        }

        updatePrincipalDetails(request, principal);

        return ResponseEntity.ok(principalMapper.toDto(principal));
    }

    // GET CURRENTLY LOGGED-IN PRINCIPAL
    @Transactional(readOnly = true)
    public PrincipalDto getCurrentPrincipal() {

        Principal principal = getAuthenticatedPrincipal();

        return principalMapper.toDto(principal);
    }

    // UPDATE CURRENTLY LOGGED-IN PRINCIPAL
    @Transactional
    public PrincipalDto updateCurrentPrincipal(
            UpdatePrincipalRequest request
    ) {
        Principal principal = getAuthenticatedPrincipal();

        updatePrincipalDetails(request, principal);

        return principalMapper.toDto(principal);
    }


    private void updatePrincipalDetails(
            UpdatePrincipalRequest request,
            Principal principal
    ) {
        User user = principal.getUser();

        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Principal account is not linked to a user account."
            );
        }

        // UPDATE FIRST NAME
        if (request.getFirstName() != null
                && !request.getFirstName().isBlank()) {

            user.setFirstName(request.getFirstName().trim());
        }

        // UPDATE LAST NAME
        if (request.getLastName() != null
                && !request.getLastName().isBlank()) {

            user.setLastName(request.getLastName().trim());
        }

        // UPDATE EMAIL
        if (request.getEmail() != null
                && !request.getEmail().isBlank()) {

            String newEmail = request.getEmail().trim();

            if (!newEmail.equalsIgnoreCase(user.getEmail())
                    && userRepository.existsByEmail(newEmail)) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "This email address is already registered."
                );
            }

            user.setEmail(newEmail);
            principal.setEmail(newEmail);
        }

        // UPDATE USERNAME
        if (request.getUsername() != null
                && !request.getUsername().isBlank()) {

            String newUsername = request.getUsername().trim();

            if (!newUsername.equals(user.getUsername())
                    && userRepository.existsByUsername(newUsername)) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "This username is already taken."
                );
            }

            user.setUsername(newUsername);
            principal.setUsername(newUsername);
        }

        // CHANGE PASSWORD
        if (request.getPassword() != null
                && !request.getPassword().isBlank()) {

            if (request.getCurrentPassword() == null
                    || request.getCurrentPassword().isBlank()) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Current password is required."
                );
            }

            boolean passwordMatches = passwordEncoder.matches(
                    request.getCurrentPassword(),
                    user.getPassword()
            );

            System.out.println("CURRENT PASSWORD MATCHES: " + passwordMatches);

            if (!passwordMatches) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Current password is incorrect."
                );
            }

            if (!request.getPassword().equals(
                    request.getConfirmPassword()
            )) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "New passwords do not match."
                );
            }

            String encodedPassword =
                    passwordEncoder.encode(request.getPassword());

            user.setPassword(encodedPassword);
            principal.setPassword(encodedPassword);
        }
        System.out.println("PASSWORD UPDATE REQUEST RECEIVED");

        System.out.println(
                "CURRENT PASSWORD PROVIDED: "
                        + (request.getCurrentPassword() != null
                        && !request.getCurrentPassword().isBlank())
        );

        System.out.println(
                "NEW PASSWORD PROVIDED: "
                        + (request.getPassword() != null
                        && !request.getPassword().isBlank())
        );

        System.out.println(
                "CONFIRM PASSWORD PROVIDED: "
                        + (request.getConfirmPassword() != null
                        && !request.getConfirmPassword().isBlank())
        );
    }


    /// FIND AUTHENTICATED PRINCIPAL
    private Principal getAuthenticatedPrincipal() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "You must be logged in."
            );
        }

        String authenticatedIdentity = authentication.getName();

        System.out.println(
                "AUTHENTICATED IDENTITY: " + authenticatedIdentity
        );

        User user;

        // Your JWT currently uses the user ID as its subject.
        try {
            Long userId = Long.parseLong(authenticatedIdentity);

            user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Authenticated user account was not found."
                    ));

        } catch (NumberFormatException exception) {

            // Fallback if the JWT subject is an email address.
            user = userRepository.findByEmail(authenticatedIdentity)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Authenticated user account was not found."
                    ));
        }

        if (user.getRole() != Role.PRINCIPAL) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only principals can access these settings."
            );
        }

        return principalRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Principal profile was not found for this user."
                ));
    }

    // GET ALL PRINCIPALS
    @Transactional(readOnly = true)
    public List<PrincipalDto> getPrincipal() {

        return principalRepository.findAll()
                .stream()
                .map(principalMapper::toDto)
                .toList();
    }
}
