package com.expensetracker.controller;

import com.expensetracker.dto.CategoryDtos.CategoryRequest;
import com.expensetracker.dto.CategoryDtos.CategoryResponse;
import com.expensetracker.security.AuthenticatedUserProvider;
import com.expensetracker.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    @PostMapping
    public ResponseEntity<CategoryResponse> create(@Valid @RequestBody CategoryRequest request) {
        var user = authenticatedUserProvider.getCurrentUser();
        return ResponseEntity.ok(categoryService.create(request, user));
    }

    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getAll() {
        var user = authenticatedUserProvider.getCurrentUser();
        return ResponseEntity.ok(categoryService.getAll(user));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        var user = authenticatedUserProvider.getCurrentUser();
        categoryService.delete(id, user);
        return ResponseEntity.noContent().build();
    }
}
