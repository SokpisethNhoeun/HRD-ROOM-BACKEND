package org.hrdroom.hrdroombackend.service.impl;

import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.exception.ResourceNotFoundException;
import org.hrdroom.hrdroombackend.mapper.SubjectMapper;
import org.hrdroom.hrdroombackend.model.entity.Subject;
import org.hrdroom.hrdroombackend.model.enumeration.subject.SubjectSortBy;
import org.hrdroom.hrdroombackend.model.request.SubjectRequest;
import org.hrdroom.hrdroombackend.model.response.SubjectResponse;
import org.hrdroom.hrdroombackend.repository.SubjectDetailRepository;
import org.hrdroom.hrdroombackend.repository.SubjectRepository;
import org.hrdroom.hrdroombackend.service.SubjectService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class SubjectServiceImpl implements SubjectService {

    private final SubjectRepository subjectRepository;
    private final SubjectDetailRepository subjectDetailRepository;
    private final SubjectMapper subjectMapper;

    @Override
    @Cacheable(value = "subjects", key = "#page + '-' + #size + '-' + (#sortBy != null ? #sortBy.name() : 'none')", unless = "#result == null")
    public List<SubjectResponse> getAllSubjects(Integer page, Integer size, SubjectSortBy sortBy) {
        if (sortBy == null) {
            sortBy = SubjectSortBy.NAME;
        }

        if (page < 1) page = 1;

        int offset = (page - 1) * size;
        return subjectRepository.findAll(offset, size, sortBy);
    }

    @Override
    @Cacheable(value = "teacherSubjects", key = "#teacherId", unless = "#result == null")
    public List<SubjectResponse> getSubjectsByTeacherId(UUID teacherId) {
        return subjectDetailRepository.findSubjectsByTeacherId(teacherId);
    }

    @Transactional
    @Override
    @Caching(evict = {
            @CacheEvict(value = "teacherSubjects", key = "#teacherId"),
            @CacheEvict(value = "userProfile", key = "#teacherId")
    })
    public void assignSubjectsToTeacher(UUID teacherId, List<UUID> subjectIds) {
        for (UUID subjectId : subjectIds) {
            if (!subjectDetailRepository.existsAssignment(subjectId, teacherId)) {
                subjectDetailRepository.assignSubjectToTeacher(subjectId, teacherId);
            }
        }
    }

    @Transactional
    @Override
    @Caching(evict = {
            @CacheEvict(value = "teacherSubjects", key = "#teacherId"),
            @CacheEvict(value = "userProfile", key = "#teacherId")
    })
    public void unassignSubjectFromTeacher(UUID teacherId, UUID subjectId) {
        subjectDetailRepository.unassignSubjectFromTeacher(subjectId, teacherId);
    }

    @Override
    @CacheEvict(value = "subjects", allEntries = true)
    public SubjectResponse createSubject(SubjectRequest subjectRequest) {
        Subject subject = subjectMapper.toEntity(subjectRequest);
        return subjectMapper.toResponse(subjectRepository.save(subject));
    }

    @Override
    public SubjectResponse getSubjectById(UUID subjectId) {
        Subject subject = subjectRepository.findById(subjectId);
        if (subject == null) {
            throw new ResourceNotFoundException("Subject not found with ID: " + subjectId);
        }
        return subjectMapper.toResponse(subject);
    }

    @Override
    @CacheEvict(value = "subjects", allEntries = true)
    public SubjectResponse updateSubject(UUID subjectId, SubjectRequest subjectRequest) {
        Subject existingSubject = subjectRepository.findById(subjectId);
        if (existingSubject == null) {
            throw new ResourceNotFoundException("Subject not found with ID: " + subjectId);
        }
        Subject subjectToUpdate = subjectMapper.toEntity(subjectRequest);
        subjectToUpdate.setSubjectId(subjectId);
        return subjectMapper.toResponse(subjectRepository.update(subjectToUpdate));
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = "subjects", allEntries = true),
            @CacheEvict(value = "teacherSubjects", allEntries = true)
    })
    public void deleteSubject(UUID subjectId) {
        Subject subject = subjectRepository.findById(subjectId);
        if (subject == null) {
            throw new ResourceNotFoundException("Subject not found with ID: " + subjectId);
        }
        subjectRepository.delete(subjectId);
    }
}
