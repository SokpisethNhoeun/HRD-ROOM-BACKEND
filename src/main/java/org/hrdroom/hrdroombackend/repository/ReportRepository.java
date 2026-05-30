package org.hrdroom.hrdroombackend.repository;

import org.apache.ibatis.annotations.*;
import org.hrdroom.hrdroombackend.model.entity.Report;
import org.hrdroom.hrdroombackend.model.enumeration.ReportType;
import org.hrdroom.hrdroombackend.model.response.ReportSummaryResponse;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Mapper
public interface ReportRepository {

    @Select("""
        INSERT INTO reports (title, report_type, report_data, start_date, end_date, generated_at, user_id, assessment_id, classroom_id, subject_id)
        VALUES (#{title}, #{reportType}::report_type_enum, #{reportData}::jsonb, #{startDate}, #{endDate}, #{generatedAt}, #{userId}, #{assessmentId}, #{classroomId}, #{subjectId})
        RETURNING *
    """)
    @Results(id = "reportMap", value = {
            @Result(property = "reportId", column = "report_id"),
            @Result(property = "reportType", column = "report_type"),
            @Result(property = "reportData", column = "report_data"),
            @Result(property = "startDate", column = "start_date"),
            @Result(property = "endDate", column = "end_date"),
            @Result(property = "generatedAt", column = "generated_at"),
            @Result(property = "isDeleted", column = "is_deleted"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "assessmentId", column = "assessment_id"),
            @Result(property = "classroomId", column = "classroom_id"),
            @Result(property = "subjectId", column = "subject_id")
    })
    Report insert(Report report);

    @Insert("INSERT INTO report_classrooms (report_id, classroom_id) VALUES (#{reportId}, #{classroomId}) ON CONFLICT DO NOTHING")
    void insertClassroomLink(@Param("reportId") UUID reportId, @Param("classroomId") UUID classroomId);

    @Select("SELECT classroom_id FROM report_classrooms WHERE report_id = #{reportId}")
    List<UUID> findClassroomIdsByReportId(UUID reportId);

    @ResultMap("reportMap")

    @Select("SELECT * FROM reports WHERE report_id = #{reportId} AND is_deleted = false")
    Report findById(UUID reportId);

    @ResultMap("reportMap")
    @Select("""
        SELECT * FROM reports
        WHERE is_deleted = false
        ORDER BY generated_at DESC
        OFFSET #{offset} LIMIT #{size}
    """)
    List<Report> findAll(@Param("offset") int offset, @Param("size") int size);

    @ResultMap("reportMap")
    @Select("""
        SELECT * FROM reports
        WHERE is_deleted = false
          AND report_type = #{type}::report_type_enum
        ORDER BY generated_at DESC
        OFFSET #{offset} LIMIT #{size}
    """)
    List<Report> findByType(@Param("type") ReportType type,
                            @Param("offset") int offset,
                            @Param("size") int size);

    @Select("SELECT COUNT(*) FROM reports WHERE is_deleted = false")
    long countAll();

    @Select("SELECT COUNT(*) FROM reports WHERE is_deleted = false AND report_type = #{type}::report_type_enum")
    long countByType(@Param("type") ReportType type);

    @Select("SELECT COUNT(*) FROM reports WHERE is_deleted = false AND user_id = #{userId}")
    long countAllMy(@Param("userId") UUID userId);

    @Select("SELECT COUNT(*) FROM reports WHERE is_deleted = false AND report_type = #{type}::report_type_enum AND user_id = #{userId}")
    long countByTypeMy(@Param("type") ReportType type, @Param("userId") UUID userId);

    @Select("""
        SELECT
            COUNT(*) AS totalReports,
            COUNT(*) FILTER (WHERE report_type = 'ASSESSMENT') AS taskBasedReports,
            COUNT(*) FILTER (WHERE report_type = 'CLASS') AS classBasedReports,
            MAX(generated_at) AS lastGenerated
        FROM reports
        WHERE is_deleted = false
    """)
    ReportSummaryResponse findSummary();

    @Select("""
        SELECT
            COUNT(*) AS totalReports,
            COUNT(*) FILTER (WHERE report_type = 'ASSESSMENT') AS taskBasedReports,
            COUNT(*) FILTER (WHERE report_type = 'CLASS') AS classBasedReports,
            MAX(generated_at) AS lastGenerated
        FROM reports
        WHERE is_deleted = false
          AND user_id = #{userId}
    """)
    ReportSummaryResponse findSummaryByUserId(@Param("userId") UUID userId);

    @Update("UPDATE reports SET title = #{title} WHERE report_id = #{reportId} AND user_id = #{userId} AND is_deleted = false")
    void updateTitle(@Param("reportId") UUID reportId, @Param("title") String title, @Param("userId") UUID userId);

    @Update("""
        UPDATE reports
        SET report_data = #{reportData}::jsonb,
            generated_at = #{generatedAt}
        WHERE report_id = #{reportId}
          AND user_id = #{userId}
          AND is_deleted = false
    """)
    void updateReportData(@Param("reportId") UUID reportId,
                          @Param("reportData") String reportData,
                          @Param("generatedAt") Instant generatedAt,
                          @Param("userId") UUID userId);

    @Update("UPDATE reports SET is_deleted = true WHERE report_id = #{reportId} AND user_id = #{userId} AND is_deleted = false")
    void softDelete(@Param("reportId") UUID reportId, @Param("userId") UUID userId);

    @ResultMap("reportMap")
    @Select("""
        SELECT * FROM reports
        WHERE is_deleted = false
        AND user_id = #{userId}
        ORDER BY generated_at DESC
        OFFSET #{offset} LIMIT #{size}
    """)
    List<Report> findAllMy(@Param("offset") int offset, @Param("size") int size,@Param("userId") UUID userId);

    @ResultMap("reportMap")
    @Select("""
        SELECT * FROM reports
        WHERE is_deleted = false
          AND report_type = #{type}::report_type_enum
        AND user_id = #{userId}
        ORDER BY generated_at DESC
        OFFSET #{offset} LIMIT #{size}
    """)
    List<Report> findByTypeMy(@Param("type") ReportType type,
                            @Param("offset") int offset,
                            @Param("size") int size,
                            @Param("userId")  UUID userId
                              );

}
