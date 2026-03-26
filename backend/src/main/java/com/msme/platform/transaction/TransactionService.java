package com.msme.platform.transaction;

import com.msme.platform.common.api.PagedResponse;
import com.msme.platform.msme.MsmeService;
import com.msme.platform.user.UserEntity;
import com.msme.platform.user.UserService;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final MsmeService msmeService;
    private final UserService userService;

    @SuppressWarnings("null")
    public TransactionResponse create(@NonNull TransactionCreateRequest request, Authentication authentication) {
        UserEntity user = userService.getCurrentUser(authentication);
        Long msmeProfileId = request.msmeProfileId();
        var profile = msmeService.loadAuthorizedProfile(msmeProfileId, user);

        TransactionEntity entity = new TransactionEntity();
        entity.setMsmeProfile(profile);
        entity.setAmount(request.amount());
        entity.setType(request.type());
        entity.setTransactionDate(request.date());
        return toResponse(transactionRepository.save(entity));
    }

    public PagedResponse<TransactionResponse> listByProfile(
            @NonNull Long profileId,
            int page,
            int size,
            Authentication authentication) {
        UserEntity user = userService.getCurrentUser(authentication);
        var profile = msmeService.loadAuthorizedProfile(profileId, user);

        Page<TransactionEntity> txPage = transactionRepository.findByMsmeProfile(profile, PageRequest.of(page, size));
        return new PagedResponse<>(
                txPage.map(this::toResponse).getContent(),
                txPage.getNumber(),
                txPage.getSize(),
                txPage.getTotalElements(),
                txPage.getTotalPages());
    }

    public List<TransactionEntity> listRecentTransactions(@NonNull Long profileId, int months, Authentication authentication) {
        UserEntity user = userService.getCurrentUser(authentication);
        var profile = msmeService.loadAuthorizedProfile(profileId, user);
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusMonths(months);
        return transactionRepository.findByMsmeProfileAndTransactionDateBetween(profile, start, end);
    }

    private TransactionResponse toResponse(TransactionEntity entity) {
        return new TransactionResponse(
                entity.getId(),
                entity.getMsmeProfile().getId(),
                entity.getAmount(),
                entity.getType(),
                entity.getTransactionDate());
    }
}
