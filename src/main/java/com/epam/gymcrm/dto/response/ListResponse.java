package com.epam.gymcrm.dto.response;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.List;

@Schema(description = "List wrapper")
public record ListResponse<T>(
        List<T> items
) {
}
