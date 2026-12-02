package com.gusgraujo.atsoptimizer.application.usecase.credits;

import com.gusgraujo.atsoptimizer.application.port.CreditTransactionRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.UserRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.credits.CreditTransaction;
import com.gusgraujo.atsoptimizer.domain.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GetMyCreditsUseCase {

    private final UserRepositoryPort userRepository;
    private final CreditTransactionRepositoryPort creditTransactionRepository;

    public record Result(int credits, List<CreditTransaction> transactions) {}

    public Result execute(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));
        List<CreditTransaction> transactions = creditTransactionRepository.findByUserId(userId);
        return new Result(user.credits(), transactions);
    }
}
