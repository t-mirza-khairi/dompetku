package com.vegapunk.dompetku.controller;

import com.vegapunk.dompetku.model.entity.User;
import com.vegapunk.dompetku.model.request.CreateCategoryRequest;
import com.vegapunk.dompetku.model.request.UpdateCategoryRequest;
import com.vegapunk.dompetku.model.response.ApiResponse;
import com.vegapunk.dompetku.model.response.CategoryResponse;
import com.vegapunk.dompetku.model.response.PagedResponse;
import com.vegapunk.dompetku.model.response.Response;
import com.vegapunk.dompetku.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/category")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping(
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<CategoryResponse>> createCategory(
        @RequestBody @Valid CreateCategoryRequest request,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.createCategory(request, user));
    }

    @GetMapping(
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<PagedResponse<CategoryResponse>> getAllCategories(
        @PageableDefault(sort = "name", direction = Sort.Direction.ASC) Pageable pageable,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(categoryService.getAllCategories(pageable, user));
    }

    @GetMapping(
        path = "/{id}",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<CategoryResponse>> getCategoryById(
        @PathVariable UUID id,
        @AuthenticationPrincipal User user
        ) {
        return ResponseEntity.ok(categoryService.getCategoryById(id, user));
    }

    @PutMapping(
        path = "/{id}",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<CategoryResponse>> updateCategoy(
        @PathVariable UUID id,
        @RequestBody @Valid UpdateCategoryRequest request,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(categoryService.updateCategory(id, request, user));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteCategory(
        @PathVariable UUID id, @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(categoryService.deleteCategory(id, user));
    }
}
