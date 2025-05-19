package com.studyapps.classbook.mapper;

import com.studyapps.classbook.dto.grade.GradeCreateRequestDto;
import com.studyapps.classbook.dto.grade.GradeResponseDto;
import com.studyapps.classbook.model.Grade;
import com.studyapps.classbook.model.Student;
import com.studyapps.classbook.model.Subject;
import com.studyapps.classbook.model.Teacher;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface GradeMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "student", source = "student")
    @Mapping(target = "subject", source = "subject")
    @Mapping(target = "teacher", source = "teacher")
    Grade toEntity(GradeCreateRequestDto gradeCreateRequestDTO, Student student, Subject subject, Teacher teacher);

    @Mapping(target = "studentId", source = "student.id")
    @Mapping(target = "subjectId", source = "subject.id")
    @Mapping(target = "teacherId", source = "teacher.id")
    @Mapping(target = "subjectName", source = "subject.name")
    @Mapping(target = "studentFirstName", source = "student.user.firstName")
    @Mapping(target = "studentLastName", source = "student.user.lastName")
    @Mapping(target = "teacherFirstName", source = "teacher.user.firstName")
    @Mapping(target = "teacherLastName", source = "teacher.user.lastName")
    GradeResponseDto toGradeResponseDto(Grade grade);
}
