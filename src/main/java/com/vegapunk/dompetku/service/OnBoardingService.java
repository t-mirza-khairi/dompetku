package com.vegapunk.dompetku.service;

import com.vegapunk.dompetku.config.properties.OnboardingProperties;
import com.vegapunk.dompetku.error.enums.ErrorCode;
import com.vegapunk.dompetku.error.exception.ApiException;
import com.vegapunk.dompetku.model.entity.Account;
import com.vegapunk.dompetku.model.entity.Category;
import com.vegapunk.dompetku.model.entity.User;
import com.vegapunk.dompetku.model.enums.CurrencyCode;
import com.vegapunk.dompetku.model.enums.SetupOption;
import com.vegapunk.dompetku.model.request.OnboardingSetupRequest;
import com.vegapunk.dompetku.repository.AccountRepository;
import com.vegapunk.dompetku.repository.CategoryRepository;
import com.vegapunk.dompetku.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class OnBoardingService {

    private final AccountRepository accountRepository;
    private final CategoryRepository categoryRepository;
    private final OnboardingProperties onboardingProperties;
    private final UserRepository userRepository;

    @Transactional
    public String onboardingSetup(OnboardingSetupRequest request, User user) {
        if (request.setupOption() != SetupOption.USE_DEFAULT || userRepository.isOnboardingSetup(user.getId())) {
            throw new ApiException(ErrorCode.ONBOARDING_SETUP_NOT_ALLOWED);
        }

        var accounts = onboardingProperties.accounts().stream()
            .map(account -> Account.builder()
                .name(account.name())
                .type(account.type())
                .balance(account.balance())
                .users(user)
                .currencyCode(CurrencyCode.IDR)
                .build())
            .toList();

        accountRepository.saveAll(accounts);

        var categories = onboardingProperties.categories().stream()
            .map(category -> Category.builder()
                .name(category.name())
                .type(category.type())
                .users(user)
                .build())
            .toList();

        categoryRepository.saveAll(categories);

        user.setOnboardingSetup(true);
        userRepository.save(user);

        return "Onboarding setup Succcess";
    }
}
