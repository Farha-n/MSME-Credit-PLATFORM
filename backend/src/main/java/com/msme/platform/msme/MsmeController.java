package com.msme.platform.msme;

import com.msme.platform.common.api.ApiResponse;
import com.msme.platform.common.api.PagedResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/msme/profiles")
@RequiredArgsConstructor
public class MsmeController {

    private final MsmeService msmeService;

    @PostMapping
    public ApiResponse<MsmeProfileResponse> create(
            @Valid @RequestBody MsmeProfileUpsertRequest request,
            Authentication authentication) {
        return ApiResponse.ok("MSME profile created", msmeService.create(request, authentication));
    }

    @PutMapping("/{id}")
    public ApiResponse<MsmeProfileResponse> update(
            @PathVariable @NonNull Long id,
            @Valid @RequestBody MsmeProfileUpsertRequest request,
            Authentication authentication) {
        return ApiResponse.ok("MSME profile updated", msmeService.update(id, request, authentication));
    }

    @GetMapping("/{id}")
    public ApiResponse<MsmeProfileResponse> getById(@PathVariable @NonNull Long id, Authentication authentication) {
        return ApiResponse.ok("MSME profile fetched", msmeService.getById(id, authentication));
    }

    @GetMapping
    public ApiResponse<PagedResponse<MsmeProfileResponse>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {
        return ApiResponse.ok("MSME profiles fetched", msmeService.list(page, size, authentication));
    }
}
