package com.example.springboot.service.impl;

import com.example.springboot.service.AiServiceClient;
import com.example.springboot.service.dto.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;
import java.util.Map;

@Component
public class HttpAiServiceClient implements AiServiceClient {
    private final RestTemplate restTemplate;

    @Value("${ai.service.base-url:http://127.0.0.1:8000}")
    private String baseUrl;

    @Value("${ai.service.token:}")
    private String internalToken;

    public HttpAiServiceClient(
            @Value("${ai.service.connect-timeout-ms:2000}") int a,
            @Value("${ai.service.read-timeout-ms:10000}") int b) {
        SimpleClientHttpRequestFactory c = new SimpleClientHttpRequestFactory();
        c.setConnectTimeout(a);
        c.setReadTimeout(b);
        this.restTemplate = new RestTemplate(c);
    }

    @Override
    public AiServiceAnalyzeResponse analyze(AiServiceAnalyzeRequest d) {
        HttpHeaders f = headers();
        try {
            AiServiceAnalyzeResponse g =
                    restTemplate.postForObject(
                            endpoint("/v1/repair/analyze"),
                            new HttpEntity<>(d, f),
                            AiServiceAnalyzeResponse.class);
            if (g == null || g.getRequestId() == null) {
                throw new IllegalStateException("AI服务返回内容为空");
            }
            return g;
        } catch (RestClientException e) {
            throw new IllegalStateException("AI服务暂时不可用，请使用人工报修", e);
        }
    }

    @Override
    public void feedback(AiRepairFeedbackRequest h) {
        try {
            restTemplate.postForEntity(
                    endpoint("/v1/repair/feedback"), new HttpEntity<>(h, headers()), Map.class);
        } catch (RestClientException e) {
            throw new IllegalStateException("AI反馈服务暂时不可用", e);
        }
    }

    @Override
    public AiRepairMetricsResponse metrics() {
        try {
            ResponseEntity<AiRepairMetricsResponse> i =
                    restTemplate.exchange(
                            endpoint("/v1/repair/metrics"),
                            HttpMethod.GET,
                            new HttpEntity<>(headers()),
                            AiRepairMetricsResponse.class);
            if (i.getBody() == null) {
                throw new IllegalStateException("AI指标服务返回内容为空");
            }
            return i.getBody();
        } catch (RestClientException e) {
            throw new IllegalStateException("AI指标服务暂时不可用", e);
        }
    }

    private HttpHeaders headers() {
        HttpHeaders j = new HttpHeaders();
        j.setContentType(MediaType.APPLICATION_JSON);
        if (internalToken != null && !internalToken.trim().isEmpty()) {
            j.set("X-Internal-Token", internalToken.trim());
        }
        return j;
    }

    private String endpoint(String k) {
        String l = baseUrl == null ? "" : baseUrl.trim();
        while (l.endsWith("/")) {
            l = l.substring(0, l.length() - 1);
        }
        return l + k;
    }
}
