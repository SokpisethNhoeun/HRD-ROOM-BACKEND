package org.hrdroom.hrdroombackend.service;

import org.hrdroom.hrdroombackend.model.request.EventCategoryRequest;
import org.hrdroom.hrdroombackend.model.response.EventCategoryResponse;

import java.util.List;
import java.util.UUID;

public interface EventCategoryService {
    EventCategoryResponse createCategory(EventCategoryRequest request);
    EventCategoryResponse getCategoryById(UUID categoryId);
    List<EventCategoryResponse> getMyCategories();
    EventCategoryResponse updateCategory(UUID categoryId, EventCategoryRequest request);
    void deleteCategory(UUID categoryId);
}
