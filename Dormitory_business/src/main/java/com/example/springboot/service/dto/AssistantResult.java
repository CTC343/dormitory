package com.example.springboot.service.dto;

import lombok.*;
import java.util.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssistantResult {
    private String module;
    private String title;
    private String description;
    private String route;
    private Map<String, Object> data = new LinkedHashMap<>();
}
