package org.hrdroom.hrdroombackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.model.request.EventCategoryRequest;
import org.hrdroom.hrdroombackend.model.response.ApiResponse;
import org.hrdroom.hrdroombackend.model.response.EventCategoryResponse;
import org.hrdroom.hrdroombackend.service.EventCategoryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/event-categories")
@RequiredArgsConstructor
@Tag(name = "Event Category Management", description = "Endpoints for managing user-defined event categories")
@SecurityRequirement(name = "bearerAuth")
public class EventCategoryController {

    private final EventCategoryService eventCategoryService;

    @PostMapping
    @Operation(summary = "Create a new event category")
    public ApiResponse<EventCategoryResponse> createCategory(@Valid @RequestBody EventCategoryRequest request) {
        EventCategoryResponse response = eventCategoryService.createCategory(request);
        return ApiResponse.success("Category created successfully", response, HttpStatus.CREATED);
    }

    @GetMapping("/my")
    @Operation(summary = "Get current user's event categories")
    public ApiResponse<List<EventCategoryResponse>> getMyCategories() {
        List<EventCategoryResponse> response = eventCategoryService.getMyCategories();
        return ApiResponse.success("Categories retrieved successfully", response);
    }

    @GetMapping("/{categoryId}")
    @Operation(summary = "Get an event category by ID")
    public ApiResponse<EventCategoryResponse> getCategoryById(@PathVariable UUID categoryId) {
        EventCategoryResponse response = eventCategoryService.getCategoryById(categoryId);
        return ApiResponse.success("Category retrieved successfully", response);
    }

    @PutMapping("/{categoryId}")
    @Operation(summary = "Update an event category")
    public ApiResponse<EventCategoryResponse> updateCategory(@PathVariable UUID categoryId, @Valid @RequestBody EventCategoryRequest request) {
        EventCategoryResponse response = eventCategoryService.updateCategory(categoryId, request);
        return ApiResponse.success("Category updated successfully", response);
    }

    @DeleteMapping("/{categoryId}")
    @Operation(summary = "Delete an event category")
    public ApiResponse<Void> deleteCategory(@PathVariable UUID categoryId) {
        eventCategoryService.deleteCategory(categoryId);
        return ApiResponse.success("Category deleted successfully", null);
    }
}
