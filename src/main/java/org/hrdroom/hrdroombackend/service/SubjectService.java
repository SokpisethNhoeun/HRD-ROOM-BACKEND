package org.hrdroom.hrdroombackend.service;

import org.hrdroom.hrdroombackend.model.enumeration.subject.SubjectSortBy;
import org.hrdroom.hrdroombackend.model.request.SubjectRequest;
import org.hrdroom.hrdroombackend.model.response.SubjectResponse;

import java.util.List;

import java.util.UUID;

public interface SubjectService {
    List<SubjectResponse> getAllSubjects(Integer page, Integer size, SubjectSortBy sortBy);
    List<SubjectResponse> getSubjectsByTeacherId(UUID teacherId);
    void assignSubjectsToTeacher(UUID teacherId, List<UUID> subjectIds);
    void unassignSubjectFromTeacher(UUID teacherId, UUID subjectId);
    SubjectResponse createSubject(SubjectRequest subjectRequest);
    SubjectResponse getSubjectById(UUID subjectId);
    SubjectResponse updateSubject(UUID subjectId, SubjectRequest subjectRequest);
    void deleteSubject(UUID subjectId);
}
