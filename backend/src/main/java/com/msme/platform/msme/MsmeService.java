package com.msme.platform.msme;

import com.msme.platform.common.api.PagedResponse;
import com.msme.platform.common.exception.BadRequestException;
import com.msme.platform.common.exception.ResourceNotFoundException;
import com.msme.platform.user.UserEntity;
import com.msme.platform.user.UserRole;
import com.msme.platform.user.UserService;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class MsmeService {

    private final MsmeProfileRepository msmeProfileRepository;
    private final UserService userService;

    public MsmeProfileResponse create(MsmeProfileUpsertRequest request, Authentication authentication) {
        UserEntity user = userService.getCurrentUser(authentication);
        log.info("Creating MSME profile for user: {}, businessName: {}, monthlyRevenue: {}", user.getEmail(), request.businessName(), request.monthlyRevenue());
        
        MsmeProfileEntity profile = new MsmeProfileEntity();
        profile.setBusinessName(request.businessName());
        profile.setRegistrationNumber(request.registrationNumber());
        profile.setSector(request.sector());
        profile.setMonthlyRevenue(request.monthlyRevenue());
        profile.setOwner(user);
        MsmeProfileEntity saved = msmeProfileRepository.save(profile);
        log.info("Profile created successfully: id={}, owner={}, businessName={}", saved.getId(), user.getEmail(), request.businessName());
        return toResponse(saved);
    }

    public MsmeProfileResponse update(@NonNull Long id, MsmeProfileUpsertRequest request, Authentication authentication) {
        UserEntity user = userService.getCurrentUser(authentication);
        MsmeProfileEntity profile = loadAuthorizedProfile(id, user);
        profile.setBusinessName(request.businessName());
        profile.setRegistrationNumber(request.registrationNumber());
        profile.setSector(request.sector());
        profile.setMonthlyRevenue(request.monthlyRevenue());
        return toResponse(msmeProfileRepository.save(profile));
    }

    public MsmeProfileResponse getById(@NonNull Long id, Authentication authentication) {
        UserEntity user = userService.getCurrentUser(authentication);
        return toResponse(loadAuthorizedProfile(id, user));
    }

    public PagedResponse<MsmeProfileResponse> list(int page, int size, Authentication authentication) {
        UserEntity user = userService.getCurrentUser(authentication);
        Pageable pageable = PageRequest.of(page, size);
        Page<MsmeProfileEntity> profiles;
        if (user.getRole() == UserRole.ADMIN || user.getRole() == UserRole.LOAN_OFFICER) {
            profiles = msmeProfileRepository.findAll(pageable);
        } else {
            profiles = msmeProfileRepository.findByOwner(user, pageable);
        }

        return new PagedResponse<>(
                profiles.map(this::toResponse).getContent(),
                profiles.getNumber(),
                profiles.getSize(),
                profiles.getTotalElements(),
                profiles.getTotalPages());
    }

    public MsmeProfileEntity loadAuthorizedProfile(@NonNull Long profileId, UserEntity user) {
        MsmeProfileEntity profile = msmeProfileRepository.findById(profileId)
                .orElseThrow(() -> new ResourceNotFoundException("MSME profile not found"));

        if (user.getRole() == UserRole.ADMIN || user.getRole() == UserRole.LOAN_OFFICER) {
            return profile;
        }

        if (!profile.getOwner().getId().equals(user.getId())) {
            throw new BadRequestException("You can access only your own profile");
        }
        return profile;
    }

    private MsmeProfileResponse toResponse(MsmeProfileEntity profile) {
        Long ownerId = Objects.requireNonNull(profile.getOwner().getId(), "Owner id must not be null");
        return new MsmeProfileResponse(
                profile.getId(),
                profile.getBusinessName(),
                profile.getRegistrationNumber(),
                profile.getSector(),
                profile.getMonthlyRevenue(),
            ownerId);
    }
}
