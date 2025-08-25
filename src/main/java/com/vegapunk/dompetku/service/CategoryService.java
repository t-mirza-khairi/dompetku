package com.vegapunk.dompetku.service;

import com.vegapunk.dompetku.error.enums.ErrorCode;
import com.vegapunk.dompetku.error.exception.ApiException;
import com.vegapunk.dompetku.model.entity.Category;
import com.vegapunk.dompetku.model.entity.User;
import com.vegapunk.dompetku.model.request.CreateCategoryRequest;
import com.vegapunk.dompetku.model.request.UpdateCategoryRequest;
import com.vegapunk.dompetku.model.response.ApiResponse;
import com.vegapunk.dompetku.model.response.CategoryResponse;
import com.vegapunk.dompetku.model.response.PagedResponse;
import com.vegapunk.dompetku.repository.CategoryRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Transactional
    public ApiResponse<CategoryResponse> createCategory(CreateCategoryRequest request, User user) {
        if (categoryRepository.existsByUsersAndNameIgnoreCase(user, request.name())) {
            throw new ApiException(ErrorCode.CATEGORY_ALREADY_EXISTS);
        }

        var category = Category.builder()
            .users(user)
            .name(request.name())
            .type(request.type())
            .build();

        var savedCategory = categoryRepository.save(category);

        return ApiResponse.<CategoryResponse>builder()
            .message("Success creating category")
            .data(CategoryResponse.builder()
                .id(savedCategory.getId())
                .name(savedCategory.getName())
                .type(savedCategory.getType())
                .createdAt(savedCategory.getCreatedAt())
                .build())
            .build();
    }

    public PagedResponse<CategoryResponse> getAllCategories(Pageable pageable, User user) {
        var categories = categoryRepository.findByUsers(user, pageable);

        var content = categories.stream()
            .map(category -> CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .type(category.getType())
                .createdAt(category.getCreatedAt())
                .build()
            ).toList();

        return PagedResponse.<CategoryResponse>builder()
            .page(pageable.getPageNumber())
            .totalPages(categories.getTotalPages())
            .content(content)
            .size(pageable.getPageSize())
            .last(categories.isLast())
            .totalElements(categories.getTotalElements())
            .build();
    }

    public ApiResponse<CategoryResponse> getCategoryById(UUID id, User user) {
        var category = categoryRepository.findByIdAndUsers(id, user)
            .orElseThrow(() -> new ApiException(ErrorCode.CATEGORY_NOT_FOUND));

        return ApiResponse.<CategoryResponse>builder()
            .message("Success getting category")
            .data(CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .type(category.getType())
                .createdAt(category.getCreatedAt())
                .build())
            .errors(null)
            .build();
    }

    @Transactional
    public ApiResponse<CategoryResponse> updateCategory(UUID id, @Valid UpdateCategoryRequest request, User user) {
        var category = categoryRepository.findByIdAndUsers(id, user)
            .orElseThrow(() -> new ApiException(ErrorCode.CATEGORY_NOT_FOUND));

        category.setName(request.name());
        category.setType(request.type());

        var savedCategory = categoryRepository.save(category);

        return ApiResponse.<CategoryResponse>builder()
            .message("Success updating category")
            .data(CategoryResponse.builder()
                .id(savedCategory.getId())
                .name(savedCategory.getName())
                .type(savedCategory.getType())
                .createdAt(savedCategory.getCreatedAt())
                .build())
            .build();
    }

    @Transactional
    public ApiResponse deleteCategory(UUID id, User user) {
        var category = categoryRepository.findByIdAndUsers(id, user)
            .orElseThrow(() -> new ApiException(ErrorCode.CATEGORY_NOT_FOUND));

        categoryRepository.delete(category);

        return ApiResponse.builder()
            .message("Success deleting category")
            .build();
    }
}
