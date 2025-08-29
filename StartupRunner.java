package com.example.healthrx.startup;

import com.example.healthrx.client.HiringClient;
import com.example.healthrx.config.AppProperties;
import com.example.healthrx.model.GenerateWebhookRequest;
import com.example.healthrx.model.GenerateWebhookResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class StartupRunner implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(StartupRunner.class);
    private final HiringClient client;
    private final AppProperties props;

    public StartupRunner(HiringClient client, AppProperties props) {
        this.client = client;
        this.props = props;
    }

    @Override
    public void run(ApplicationArguments args) {
        String generateUrl = props.getBaseUrl() + props.getGenerateWebhookPath();
        var req = new GenerateWebhookRequest(
                props.getCandidate().getName(),
                props.getCandidate().getRegNo(),
                props.getCandidate().getEmail()
        );

        Mono<GenerateWebhookResponse> responseMono = client.generateWebhook(generateUrl, req);

        responseMono.flatMap(resp -> {
            String regNo = props.getCandidate().getRegNo();
            String lastTwo = extractLastTwoDigits(regNo);
            boolean isOdd = isOdd(lastTwo);
            String finalQuery = isOdd ? props.getSql().getQ1() : props.getSql().getQ2();

            if (finalQuery == null || finalQuery.isBlank()) {
                return Mono.error(new IllegalStateException("Final SQL is empty. Please set app.sql.q1/q2 in application.yml"));
            }

            log.info("regNo={}, lastTwo={}, isOdd={}, choosing {}", regNo, lastTwo, isOdd, isOdd ? "Q1" : "Q2");

            return client.submitFinalQuery(resp.getWebhook(), resp.getAccessToken(), props.isUseBearerPrefix(), finalQuery);
        }).block();

        log.info("Flow completed.");
    }

    private static String extractLastTwoDigits(String regNo) {
        String digits = regNo.replaceAll("[^0-9]", "");
        if (digits.length() < 2) {
            throw new IllegalArgumentException("regNo must contain at least two digits: " + regNo);
        }
        return digits.substring(digits.length() - 2);
    }

    private static boolean isOdd(String lastTwo) {
        int val = Integer.parseInt(lastTwo);
        return (val % 2) == 1;
    }
}
