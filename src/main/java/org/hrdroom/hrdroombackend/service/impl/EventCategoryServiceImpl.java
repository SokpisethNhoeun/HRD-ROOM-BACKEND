package org.hrdroom.hrdroombackend.service.impl;

import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.exception.ForbiddenAccessException;
import org.hrdroom.hrdroombackend.exception.ResourceNotFoundException;
import org.hrdroom.hrdroombackend.model.entity.EventCategory;
import org.hrdroom.hrdroombackend.model.request.EventCategoryRequest;
import org.hrdroom.hrdroombackend.model.response.EventCategoryResponse;
import org.hrdroom.hrdroombackend.repository.EventCategoryRepository;
import org.hrdroom.hrdroombackend.service.EventCategoryService;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventCategoryServiceImpl implements EventCategoryService {

    private final EventCategoryRepository eventCategoryRepository;
    private final UserAuthenticated userAuthenticated;

    @Override
    @CacheEvict(value = "eventCategories", allEntries = true)
    public EventCategoryResponse createCategory(EventCategoryRequest request) {
        UUID userId = userAuthenticated.getCurrentUser().getUserId();
        EventCategory category = EventCategory.builder()
                .name(request.getName())
                .colorCode(request.getColorCode())
                .userId(userId)
                .build();
        return mapToResponse(eventCategoryRepository.insert(category));
    }

    @Override
    @Cacheable(value = "eventCategory", key = "#categoryId", unless = "#result == null")
    public EventCategoryResponse getCategoryById(UUID categoryId) {
        EventCategory category = eventCategoryRepository.findById(categoryId);
        if (category == null) {
            throw new ResourceNotFoundException("Category not found");
        }
        return mapToResponse(category);
    }

    @Override
    @Cacheable(value = "eventCategories", key = "@userAuthenticated.currentUser.userId", unless = "#result == null")
    public List<EventCategoryResponse> getMyCategories() {
        UUID userId = userAuthenticated.getCurrentUser().getUserId();
        return eventCategoryRepository.findByUserId(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = "eventCategories", allEntries = true),
            @CacheEvict(value = "eventCategory", key = "#categoryId")
    })
    public EventCategoryResponse updateCategory(UUID categoryId, EventCategoryRequest request) {
        EventCategory category = eventCategoryRepository.findById(categoryId);
        if (category == null) {
            throw new ResourceNotFoundException("Category not found");
        }
        
        UUID userId = userAuthenticated.getCurrentUser().getUserId();
        if (!category.getUserId().equals(userId)) {
            throw new ForbiddenAccessException("You do not have permission to update this category");
        }

        category.setName(request.getName());
        category.setColorCode(request.getColorCode());
        eventCategoryRepository.update(category);
        return mapToResponse(category);
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = "eventCategories", allEntries = true),
            @CacheEvict(value = "eventCategory", key = "#categoryId")
    })
    public void deleteCategory(UUID categoryId) {
        EventCategory category = eventCategoryRepository.findById(categoryId);
        if (category == null) {
            throw new ResourceNotFoundException("Category not found");
        }

        UUID userId = userAuthenticated.getCurrentUser().getUserId();
        if (!category.getUserId().equals(userId)) {
            throw new ForbiddenAccessException("You do not have permission to delete this category");
        }

        eventCategoryRepository.delete(categoryId);
    }

    private EventCategoryResponse mapToResponse(EventCategory category) {
        return EventCategoryResponse.builder()
                .categoryId(category.getCategoryId())
                .name(category.getName())
                .colorCode(category.getColorCode())
                .userId(category.getUserId())
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .build();
    }
}
