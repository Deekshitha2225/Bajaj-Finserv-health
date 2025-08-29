package com.example.healthrx.client;

import com.example.healthrx.model.GenerateWebhookRequest;
import com.example.healthrx.model.GenerateWebhookResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class HiringClient {
    private static final Logger log = LoggerFactory.getLogger(HiringClient.class);
    private final WebClient webClient;

    public HiringClient(WebClient.Builder builder) {
        this.webClient = builder.build();
    }

    public Mono<GenerateWebhookResponse> generateWebhook(String url, GenerateWebhookRequest body) {
        log.info("Calling generateWebhook: {}", url);
        return webClient.post()
                .uri(url)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(GenerateWebhookResponse.class)
                .doOnNext(resp -> log.info("Received webhook and token"));
    }

    public Mono<String> submitFinalQuery(String webhookUrl, String accessToken, boolean useBearerPrefix, String finalQuery) {
        String authValue = useBearerPrefix ? ("Bearer " + accessToken) : accessToken;
        log.info("Submitting finalQuery to webhook: {}", webhookUrl);
        return webClient.post()
                .uri(webhookUrl)
                .header(HttpHeaders.AUTHORIZATION, authValue)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new FinalQuery(finalQuery))
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(body -> log.debug("Submission response: {}", body));
    }

    private record FinalQuery(String finalQuery) {}
}
