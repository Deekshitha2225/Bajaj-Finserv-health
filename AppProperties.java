package com.example.healthrx.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Configuration
@ConfigurationProperties(prefix = "app")
public class AppProperties {
    private String baseUrl;
    private String generateWebhookPath;
    private boolean useBearerPrefix = false;

    private Candidate candidate = new Candidate();
    private Sql sql = new Sql();

    public static class Candidate {
        @NotBlank
        private String name;
        @NotBlank
        private String regNo;
        @Email
        private String email;
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getRegNo() { return regNo; }
        public void setRegNo(String regNo) { this.regNo = regNo; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }

    public static class Sql {
        private String q1;
        private String q2;
        public String getQ1() { return q1; }
        public void setQ1(String q1) { this.q1 = q1; }
        public String getQ2() { return q2; }
        public void setQ2(String q2) { this.q2 = q2; }
    }

    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
    public String getGenerateWebhookPath() { return generateWebhookPath; }
    public void setGenerateWebhookPath(String generateWebhookPath) { this.generateWebhookPath = generateWebhookPath; }
    public boolean isUseBearerPrefix() { return useBearerPrefix; }
    public void setUseBearerPrefix(boolean useBearerPrefix) { this.useBearerPrefix = useBearerPrefix; }
    public Candidate getCandidate() { return candidate; }
    public void setCandidate(Candidate candidate) { this.candidate = candidate; }
    public Sql getSql() { return sql; }
    public void setSql(Sql sql) { this.sql = sql; }
}
