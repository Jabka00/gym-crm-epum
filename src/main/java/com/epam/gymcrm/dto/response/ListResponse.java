package com.epam.gymcrm.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "List wrapper")
public record ListResponse<T>(
        List<T> items
) {
}
