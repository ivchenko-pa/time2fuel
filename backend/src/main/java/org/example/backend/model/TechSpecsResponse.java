package org.example.backend.model;

import java.util.List;

public record TechSpecsResponse(String status,
                                String message,
                                List<TechSpec> specs) {
}
