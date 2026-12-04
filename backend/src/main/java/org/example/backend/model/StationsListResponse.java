package org.example.backend.model;

import java.util.List;

public record StationsListResponse(Boolean ok, String message,List<Station> stations) {
}
