package org.hrdroom.hrdroombackend.repository;

import org.apache.ibatis.annotations.*;
import org.hrdroom.hrdroombackend.model.entity.AssessmentAssign;

import java.util.List;
import java.util.UUID;

@Mapper
public interface AssessmentAssignRepository {

    @Select("""
    INSERT INTO assessment_assigns (classroom_id, assessment_id)
    VALUES (#{classroomId}, #{assessmentId})
    RETURNING *;
    """)
    AssessmentAssign insert(AssessmentAssign assessmentAssign);

    @Select("SELECT * FROM assessment_assigns WHERE assessment_assign_id = #{assessmentAssignId}")
    AssessmentAssign findById(UUID assessmentAssignId);

    @Select("SELECT * FROM assessment_assigns WHERE assessment_id = #{assessmentId}")
    List<AssessmentAssign> findByAssessmentId(UUID assessmentId);

    @Select("SELECT * FROM assessment_assigns WHERE classroom_id = #{classroomId}")
    List<AssessmentAssign> findByClassroomId(UUID classroomId);

    @Delete("DELETE FROM assessment_assigns WHERE assessment_assign_id = #{assessmentAssignId}")
    void delete(UUID assessmentAssignId);

    @Select("SELECT EXISTS(SELECT 1 FROM assessment_assigns WHERE classroom_id = #{classroomId} AND assessment_id = #{assessmentId})")
    boolean existsByClassroomIdAndAssessmentId(UUID classroomId, UUID assessmentId);
}
