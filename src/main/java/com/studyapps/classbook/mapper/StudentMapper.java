package com.studyapps.classbook.mapper;

import com.studyapps.classbook.dto.student.StudentCreateRequestDto;
import com.studyapps.classbook.dto.student.StudentResponseDto;
import com.studyapps.classbook.dto.student.StudentUpdateRequestDto;
import com.studyapps.classbook.model.Student;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = {UserMapper.class})
public interface StudentMapper {
    @Mapping(source = "userCreateRequestDto", target = "user")
    Student toEntity(StudentCreateRequestDto studentCreateRequestDto);

    @Mapping(source = "user", target = "userResponseDto")
    StudentResponseDto toResponseDto(Student entity);

    void updateStudentFromDto(StudentUpdateRequestDto dto, @MappingTarget Student student);
}
