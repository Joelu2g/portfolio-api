package com.joelsongho.portfolio_api.seed;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class PortfolioDataSeedRunner implements ApplicationRunner {

    private final PortfolioDataSeeder portfolioDataSeeder;

    @Override
    public void run(ApplicationArguments args) {
        portfolioDataSeeder.seed();
    }
}
