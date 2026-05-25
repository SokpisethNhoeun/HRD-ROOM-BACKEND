package org.hrdroom.hrdroombackend.service.impl;

import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.model.enumeration.subject.SubjectSortBy;
import org.hrdroom.hrdroombackend.model.response.SubjectResponse;
import org.hrdroom.hrdroombackend.repository.SubjectRepository;
import org.hrdroom.hrdroombackend.service.SubjectService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class SubjectServiceImpl implements SubjectService {

    private final SubjectRepository subjectRepository;
    @Override
    @Cacheable(value = "subjects", key = "#page + '-' + #size + '-' + (#sortBy != null ? #sortBy.name() : 'none')")
    public List<SubjectResponse> getAllSubjects(Integer page, Integer size, SubjectSortBy sortBy) {
        if (sortBy == null) {
            sortBy = SubjectSortBy.NAME;
        }

        if(page > 1) page = 1;

        page = (page - 1) * size; // calculating offset
        return subjectRepository.findAll(page, size, sortBy);
    }
}
