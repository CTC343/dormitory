package com.example.springboot.service.dto;

import lombok.*;
import java.util.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssistantSuggestedAction {
    private String type;
    private String moduleKey;
    private Map<String, Object> payload = new LinkedHashMap<>();
}
