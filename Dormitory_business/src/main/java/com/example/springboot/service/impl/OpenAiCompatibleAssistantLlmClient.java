package com.example.springboot.service.impl;

import com.example.springboot.service.AssistantLlmClient;
import com.example.springboot.service.dto.*;
import com.fasterxml.jackson.databind.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.*;

@Component
public class OpenAiCompatibleAssistantLlmClient implements AssistantLlmClient {
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${LLM_API_KEY:}")
    private String apiKey;

    @Value("${LLM_BASE_URL:https://api.openai.com}")
    private String baseUrl;

    @Value("${LLM_MODEL:gpt-4o-mini}")
    private String model;

    @Override
    public AssistantLlmResponse complete(AssistantLlmRequest b) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            return new AssistantLlmResponse(
                    "\u672a\u914d\u7f6e LLM_API_KEY\uff0c\u65e0\u6cd5\u8c03\u7528\u5927\u6a21\u578b\u3002",
                    new ArrayList<>());
        }
        try {
            HttpHeaders c = new HttpHeaders();
            c.setContentType(MediaType.APPLICATION_JSON);
            c.setBearerAuth(apiKey.trim());
            Map<String, Object> d = new LinkedHashMap<>();
            d.put("model", model);
            d.put("temperature", 0.2);
            d.put("messages", messages(b));
            ResponseEntity<Map> f =
                    restTemplate.postForEntity(endpoint(), new HttpEntity<>(d, c), Map.class);
            Object g = extractContent(f.getBody());
            if (g == null) {
                return new AssistantLlmResponse(
                        "\u5927\u6a21\u578b\u6682\u65f6\u6ca1\u6709\u8fd4\u56de\u5185\u5bb9\u3002",
                        new ArrayList<>());
            }
            return parseContent(g.toString());
        } catch (Exception e) {
            return new AssistantLlmResponse(
                    "\u5927\u6a21\u578b\u8bf7\u6c42\u5931\u8d25\uff1a" + e.getMessage(),
                    new ArrayList<>());
        }
    }

    private String endpoint() {
        String h = baseUrl == null ? "" : baseUrl.trim();
        if (h.endsWith("/")) {
            h = h.substring(0, h.length() - 1);
        }
        if (h.endsWith("/v1")) {
            return h + "/chat/completions";
        }
        return h + "/v1/chat/completions";
    }

    private List<Map<String, String>> messages(AssistantLlmRequest i) throws Exception {
        List<Map<String, String>> j = new ArrayList<>();
        j.add(
                message(
                        "system",
                        "You are an assistant inside a dormitory management system. "
                                + "Reply in Chinese. Return only compact JSON with keys: message and suggestedActions. "
                                + "suggestedActions is an array. Each item may use type navigate, setSearch, or openDraft only. "
                                + "Each item must include moduleKey and payload. Never suggest delete or save. "
                                + "Allowed modules: "
                                + objectMapper.writeValueAsString(i.getAllowedCapabilities())));
        j.add(message("user", i.getMessage()));
        return j;
    }

    private Map<String, String> message(String k, String l) {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("role", k);
        m.put("content", l);
        return m;
    }

    @SuppressWarnings("rawtypes")
    private Object extractContent(Map p) {
        if (p == null) {
            return null;
        }
        Object q = p.get("choices");
        if (!(q instanceof List) || ((List) q).isEmpty()) {
            return null;
        }
        Object r = ((List) q).get(0);
        if (!(r instanceof Map)) {
            return null;
        }
        Object s = ((Map) r).get("message");
        if (!(s instanceof Map)) {
            return null;
        }
        return ((Map) s).get("content");
    }

    private AssistantLlmResponse parseContent(String t) throws Exception {
        String u = stripCodeFence(t);
        JsonNode v;
        try {
            v = objectMapper.readTree(u);
        } catch (Exception w) {
            return new AssistantLlmResponse(t, new ArrayList<>());
        }
        AssistantLlmResponse x = new AssistantLlmResponse();
        x.setMessage(v.path("message").asText(t));
        JsonNode y = v.path("suggestedActions");
        if (y.isArray()) {
            for (JsonNode z : y) {
                AssistantSuggestedAction aa = new AssistantSuggestedAction();
                aa.setType(z.path("type").asText(""));
                aa.setModuleKey(z.path("moduleKey").asText(""));
                aa.setPayload(payloadMap(z.path("payload")));
                x.getSuggestedActions().add(aa);
            }
        }
        return x;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> payloadMap(JsonNode ab) {
        if (ab == null || !ab.isObject()) {
            return new LinkedHashMap<>();
        }
        Map<String, Object> ac = objectMapper.convertValue(ab, Map.class);
        return ac == null ? new LinkedHashMap<>() : ac;
    }

    private String stripCodeFence(String ad) {
        String ae = ad == null ? "" : ad.trim();
        if (ae.startsWith("```")) {
            int af = ae.indexOf('\n');
            int ag = ae.lastIndexOf("```");
            if (af >= 0 && ag > af) {
                return ae.substring(af + 1, ag).trim();
            }
        }
        return ae;
    }
}
