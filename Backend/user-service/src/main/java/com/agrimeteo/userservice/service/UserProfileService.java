package com.agrimeteo.userservice.service;

import com.agrimeteo.userservice.domain.UserProfile;
import com.agrimeteo.userservice.dto.UserProfileRequest;
import com.agrimeteo.userservice.dto.UserProfileResponse;
import com.agrimeteo.userservice.exception.ConflictException;
import com.agrimeteo.userservice.exception.ResourceNotFoundException;
import com.agrimeteo.userservice.repository.UserProfileRepository;
import com.agrimeteo.userservice.security.CurrentUser;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserProfileService {

    private final UserProfileRepository repository;
    private final CurrentUser currentUser;

    public UserProfileService(UserProfileRepository repository, CurrentUser currentUser) {
        this.repository = repository;
        this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public List<UserProfileResponse> findAll() {
        return repository.findAll().stream().map(UserProfileResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public UserProfileResponse findById(Long id) {
        return UserProfileResponse.from(get(id));
    }

    /** Profil de l'utilisateur connecte, cree a partir du JWT lors de sa premiere connexion. */
    public UserProfileResponse me(Jwt jwt) {
        String username = currentUser.id();
        return UserProfileResponse.from(repository.findByUsername(username).orElseGet(() -> {
            UserProfile profile = new UserProfile();
            profile.setUsername(username);
            String email = jwt.getClaimAsString("email");
            profile.setEmail(email != null ? email : username + "@agrimeteo.local");
            String name = jwt.getClaimAsString("name");
            profile.setFullName(name != null && !name.isBlank() ? name : username);
            return repository.save(profile);
        }));
    }

    public UserProfileResponse create(UserProfileRequest request) {
        if (request.username() == null || request.username().isBlank()) {
            throw new IllegalArgumentException("username est obligatoire.");
        }
        if (repository.existsByUsername(request.username())) {
            throw new ConflictException("Ce nom d'utilisateur existe deja.");
        }
        if (repository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictException("Cette adresse e-mail est deja utilisee.");
        }
        UserProfile profile = new UserProfile();
        profile.setUsername(request.username());
        apply(profile, request);
        return UserProfileResponse.from(repository.save(profile));
    }

    public UserProfileResponse update(Long id, UserProfileRequest request) {
        UserProfile profile = get(id);
        if (repository.existsByEmailIgnoreCaseAndIdNot(request.email(), id)) {
            throw new ConflictException("Cette adresse e-mail est deja utilisee.");
        }
        apply(profile, request);
        return UserProfileResponse.from(profile);
    }

    public void delete(Long id) {
        repository.delete(get(id));
    }

    private UserProfile get(Long id) {
        UserProfile profile = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur " + id + " introuvable."));
        currentUser.checkOwner(profile.getUsername());
        return profile;
    }

    private void apply(UserProfile profile, UserProfileRequest request) {
        profile.setEmail(request.email());
        profile.setFullName(request.fullName());
        profile.setPhone(request.phone());
        profile.setRegion(request.region());
        if (currentUser.isAdmin() && request.active() != null) {
            profile.setActive(request.active());
        }
    }
}
