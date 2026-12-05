package com.example.springboot.service.dto;

import lombok.*;
import java.util.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssistantLlmResponse {
    private String message;
    private List<AssistantSuggestedAction> suggestedActions = new ArrayList<>();
}
