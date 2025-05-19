package com.studyapps.classbook.repository;

import com.studyapps.classbook.dto.grade.GradeResponseDto;
import com.studyapps.classbook.model.Grade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GradeRepository extends JpaRepository<Grade, UUID> {
    @Query("""
                SELECT new com.studyapps.classbook.dto.grade.GradeResponseDto(
                    g.id,
                    s.id,
                    sub.id,
                    t.id,
                    sub.name,
                    s.user.firstName,
                    s.user.lastName,
                    t.user.firstName,
                    t.user.lastName,
                    g.gradeValue,
                    g.gradeDate
                )
                FROM Grade g
                JOIN g.student s
                JOIN g.subject sub
                JOIN g.teacher t
                WHERE (:studentId IS NULL OR s.id = :studentId)
                    AND (:subjectId IS NULL OR sub.id = :subjectId)
                    AND (CAST(:startDate as DATE) IS NULL OR g.gradeDate >= :startDate)
                    AND (CAST(:endDate as DATE) IS NULL OR g.gradeDate <= :endDate)
            """)
    List<GradeResponseDto> findGradesStudentViewByStudentSubjectAndDateRange(
            @Param("studentId") Optional<UUID> studentId,
            @Param("subjectId") Optional<UUID> subjectId,
            @Param("startDate") Optional<LocalDate> startDate,
            @Param("endDate") Optional<LocalDate> endDate
    );

    List<Grade> findByStudentId(UUID studentId);
}