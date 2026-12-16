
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

    @Transactional
    public PrincipalDto createPrincipal(RegisterPrincipalRequest request) {

        // Validate required credentials.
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

        // Check duplicate email.
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An account with this email already exists."
            );
        }

        // Check duplicate username.
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This username is already taken."
            );
        }

        // Encode password.
        String encodedPassword =
                passwordEncoder.encode(request.getPassword());

        // Create login account.
        User user = new User();

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(encodedPassword);
        user.setRole(Role.PRINCIPAL);

        // Create principal profile.
        Principal principal = new Principal();

        principal.setOfficeLocation(request.getOfficeLocation());
        principal.setStartDate(request.getStartDate());
        principal.setUsername(request.getUsername());
        principal.setEmail(request.getEmail());

        // Never store the plain-text password in the principal table.
        principal.setPassword(encodedPassword);

        principal.setRole(Role.PRINCIPAL);

        // Establish the one-to-one relationship.
        principal.setUser(user);
        user.setPrincipal(principal);

        // Save the user. User.principal has PERSIST cascade.
        userRepository.save(user);

        return principalMapper.toDto(principal);
    }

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

        principalMapper.update(request, principal);

        principalRepository.save(principal);

        return ResponseEntity.ok(principalMapper.toDto(principal));
    }

    @Transactional(readOnly = true)
    public List<PrincipalDto> getPrincipal() {

        return principalRepository.findAll()
                .stream()
                .map(principalMapper::toDto)
                .toList();
    }
}
