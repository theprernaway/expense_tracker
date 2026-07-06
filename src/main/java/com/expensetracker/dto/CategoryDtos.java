package com.expensetracker.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

public class CategoryDtos {

    @Getter
    @Setter
    public static class CategoryRequest {
        @NotBlank
        private String name;
    }

    @Getter
    @Setter
    @AllArgsConstructor
    public static class CategoryResponse {
        private Long id;
        private String name;
    }
}
