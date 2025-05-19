package com.studyapps.classbook.repository;

import com.studyapps.classbook.annotation.RealDbDataJpaTest;
import com.studyapps.classbook.dto.grade.GradeResponseDto;
import com.studyapps.classbook.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@RealDbDataJpaTest
class GradeRepositoryTest {
    @Autowired
    public GradeRepositoryTest(GradeRepository gradeRepository,
                               UserRepository userRepository,
                               TeacherRepository teacherRepository,
                               StudentRepository studentRepository,
                               SubjectRepository subjectRepository) {
        this.gradeRepository = gradeRepository;
        this.userRepository = userRepository;
        this.teacherRepository = teacherRepository;
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
    }

    private final GradeRepository gradeRepository;
    private final UserRepository userRepository;
    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final List<Grade> grades = new ArrayList<>();
    private final LocalDate startDate = LocalDate.of(2024, 1, 1);
    private final LocalDate endDate = LocalDate.of(2024, 3, 17);
    private User user1, user2, user3, user4;
    private Teacher teacher1, teacher2;
    private Student student1, student2;
    private Subject subject1, subject2;

    @BeforeEach
    void setUp() {
        // users: students, teachers, parents
        user1 = new User(null, "aanderson", "teacher1_pa$$",
                "Alice", "Anderson", "a.anderson@gmail.com", User.Role.TEACHER);
        userRepository.save(user1);
        teacher1 = new Teacher();
        teacher1.setExperienceYears((short) 3);
        teacher1.setUser(user1);
        teacherRepository.save(teacher1);

        user2 = new User(null, "bbrown", "teacher2_pa$$",
                "Bob", "Brown", "b.brown@gmail.com", User.Role.TEACHER);
        userRepository.save(user2);
        teacher2 = new Teacher();
        teacher2.setExperienceYears((short) 10);
        teacher2.setUser(user2);
        teacherRepository.save(teacher2);

        user3 = new User(null, "jdoe", "student1_pa$$",
                "John", "Doe", "john.doe@gmail.com", User.Role.STUDENT);
        userRepository.save(user3);
        student1 = new Student();
        student1.setUser(user3);
        student1.setAverageGrade(BigDecimal.valueOf(7.5));
        student1.setClassName("9A");
        student1.setBirthdate(LocalDate.of(2011, 06, 20));
        studentRepository.save(student1);

        user4 = new User(null, "jsmith", "student2_pa$$",
                "Jane", "Smith", "jane.smith@gmail.com", User.Role.STUDENT);
        userRepository.save(user4);
        student2 = new Student();
        student2.setUser(user4);
        student2.setAverageGrade(BigDecimal.valueOf(14.2));
        student2.setClassName("11B");
        student2.setBirthdate(LocalDate.of(2009, 04, 5));
        studentRepository.save(student2);

        //subjects
        subject1 = new Subject();
        subject1.setName("Biology");
        subject2 = new Subject();
        subject2.setName("Mathematics");
        subjectRepository.saveAll(List.of(subject1, subject2));

        // grades
        Grade grade1 = new Grade();
        grade1.setGradeValue((byte) 5);
        grade1.setGradeDate(startDate); // boundary value
        grade1.setStudent(student1);
        grade1.setSubject(subject1);
        grade1.setTeacher(teacher1);

        Grade grade2 = new Grade();
        grade2.setGradeValue((byte) 8);
        grade2.setGradeDate(startDate.plusDays(5));
        grade2.setStudent(student1);
        grade2.setSubject(subject2);
        grade2.setTeacher(teacher2);

        Grade grade3 = new Grade();
        grade3.setGradeValue((byte) 12);
        grade3.setGradeDate(endDate.minusDays(2));
        grade3.setStudent(student2);
        grade3.setSubject(subject1);
        grade3.setTeacher(teacher1);

        Grade grade4 = new Grade();
        grade4.setGradeValue((byte) 9);
        grade4.setGradeDate(endDate); // boundary value
        grade4.setStudent(student2);
        grade4.setSubject(subject2);
        grade4.setTeacher(teacher2);
        grades.addAll(List.of(grade1, grade2, grade3, grade4));
        gradeRepository.saveAll(grades);
    }

    @Test
    void findGradesStudentViewByStudentId_whenUserExists_returnsCorrectGrades() {
        List<Grade> actualGrades = gradeRepository.findByStudentId(student1.getId());
        List<Grade> expectedGrades = getExpectedGradesFilteredBy(
                Optional.of(student1.getId()), Optional.empty(), Optional.empty(), Optional.empty());
        assertGradesMatchExpected(actualGrades, expectedGrades);
    }

    @Test
    void findGradesStudentViewByStudentId_whenUserDoesNotExist_returnsEmptyList() {
        UUID nonExistentStudentId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        List<Grade> actualGrades = gradeRepository.findByStudentId(nonExistentStudentId);
        assertTrue(actualGrades.isEmpty());
    }

    @Test
    void findGradesStudentViewByStudentSubjectAndDateRange_allFiltersEmpty_returnsAllGrades() {
        List<GradeResponseDto> actualGrades = gradeRepository.findGradesStudentViewByStudentSubjectAndDateRange(
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
        List<Grade> expectedGrades = getExpectedGradesFilteredBy(
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
        System.out.println("DEBUG ========================");
        System.out.println("actualGrades:\n");
        System.out.println(actualGrades);
        System.out.println("expectedGrades:\n");
        System.out.println(expectedGrades);
        System.out.println("DEBUG ========================");
        assertGradeDTOsMatchExpected(actualGrades, expectedGrades);
    }

    @Test
    void findGradesStudentViewByStudentSubjectAndDateRange_allFilters_returnsCorrectGrades() {
        List<GradeResponseDto> actualGrades = gradeRepository.findGradesStudentViewByStudentSubjectAndDateRange(
                Optional.of(student1.getId()), Optional.of(subject1.getId()), Optional.of(startDate), Optional.of(endDate));
        List<Grade> expectedGrades = getExpectedGradesFilteredBy(
                Optional.of(student1.getId()), Optional.of(subject1.getId()), Optional.of(startDate), Optional.of(endDate));
        assertGradeDTOsMatchExpected(actualGrades, expectedGrades);
    }

    @Test
    void findGradesStudentViewByStudentSubjectAndDateRange_filterByStudent_returnsCorrectGrades() {
        List<GradeResponseDto> actualGrades = gradeRepository.findGradesStudentViewByStudentSubjectAndDateRange(
                Optional.of(student1.getId()), Optional.empty(), Optional.empty(), Optional.empty());
        List<Grade> expectedGrades = getExpectedGradesFilteredBy(
                Optional.of(student1.getId()), Optional.empty(), Optional.empty(), Optional.empty());
        assertGradeDTOsMatchExpected(actualGrades, expectedGrades);
    }

    @Test
    void findGradesStudentViewByStudentSubjectAndDateRange_filterBySubject_returnsCorrectGrades() {
        List<GradeResponseDto> actualGrades = gradeRepository.findGradesStudentViewByStudentSubjectAndDateRange(
                Optional.empty(), Optional.of(subject1.getId()), Optional.empty(), Optional.empty());
        List<Grade> expectedGrades = getExpectedGradesFilteredBy(
                Optional.empty(), Optional.of(subject1.getId()), Optional.empty(), Optional.empty());
        assertGradeDTOsMatchExpected(actualGrades, expectedGrades);
    }

    @Test
    void findGradesStudentViewByStudentSubjectAndDateRange_filterByStartDate_returnsCorrectGrades() {
        LocalDate customStartDate = startDate.plusDays(5); // equal to existing Grade2 date
        List<GradeResponseDto> actualGrades = gradeRepository.findGradesStudentViewByStudentSubjectAndDateRange(
                Optional.empty(), Optional.empty(), Optional.of(customStartDate), Optional.empty());
        List<Grade> expectedGrades = getExpectedGradesFilteredBy(
                Optional.empty(), Optional.empty(), Optional.of(customStartDate), Optional.empty());
        assertGradeDTOsMatchExpected(actualGrades, expectedGrades);
    }

    @Test
    void findGradesStudentViewByStudentSubjectAndDateRange_filterByEndDate_returnsCorrectGrades() {
        LocalDate customEndDate = endDate.minusDays(2); // equal to existing Grade3 date
        List<GradeResponseDto> actualGrades = gradeRepository.findGradesStudentViewByStudentSubjectAndDateRange(
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(customEndDate));
        List<Grade> expectedGrades = getExpectedGradesFilteredBy(
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(customEndDate));
        assertGradeDTOsMatchExpected(actualGrades, expectedGrades);
    }

    @Test
    void findGradesStudentViewByStudentSubjectAndDateRange_filterByStartDateAndEndDate_returnsCorrectGrades() {
        LocalDate customStartDate = startDate.plusDays(5); // equal to existing Grade2 date
        LocalDate customEndDate = endDate.minusDays(2); // equal to existing Grade3 date
        List<GradeResponseDto> actualGrades = gradeRepository.findGradesStudentViewByStudentSubjectAndDateRange(
                Optional.empty(), Optional.empty(), Optional.of(customStartDate), Optional.of(customEndDate));
        List<Grade> expectedGrades = getExpectedGradesFilteredBy(
                Optional.empty(), Optional.empty(), Optional.of(customStartDate), Optional.of(customEndDate));
        assertGradeDTOsMatchExpected(actualGrades, expectedGrades);
    }

    @Test
    void findGradesStudentViewByStudentSubjectAndDateRange_filterByStudentAndStartDate_returnsCorrectGrades() {
        LocalDate customStartDate = startDate.plusDays(5); // equal to existing Grade2 date
        List<GradeResponseDto> actualGrades = gradeRepository.findGradesStudentViewByStudentSubjectAndDateRange(
                Optional.of(student1.getId()), Optional.empty(), Optional.of(customStartDate), Optional.empty());
        List<Grade> expectedGrades = getExpectedGradesFilteredBy(
                Optional.of(student1.getId()), Optional.empty(), Optional.of(customStartDate), Optional.empty());
        assertGradeDTOsMatchExpected(actualGrades, expectedGrades);
    }

    @Test
    void findGradesStudentViewByStudentSubjectAndDateRange_whenStudentDoesNotExist_returnsEmptyList() {
        UUID nonExistentStudentId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        List<GradeResponseDto> actualGrades = gradeRepository.findGradesStudentViewByStudentSubjectAndDateRange(
                Optional.of(nonExistentStudentId), Optional.empty(), Optional.empty(), Optional.empty());
        assertTrue(actualGrades.isEmpty());
    }

    private List<Grade> getExpectedGradesFilteredBy(
            Optional<UUID> studentId,
            Optional<UUID> subjectId,
            Optional<LocalDate> startDate,
            Optional<LocalDate> endDate) {
        return grades.stream()
                .filter(grade -> studentId.map(id -> grade.getStudent().getId().equals(id)).orElse(true))
                .filter(grade -> subjectId.map(id -> grade.getSubject().getId().equals(id)).orElse(true))
                .filter(grade -> startDate.map(date ->
                                grade.getGradeDate().isEqual(date) || grade.getGradeDate().isAfter(date))
                        .orElse(true))
                .filter(grade -> endDate.map(date ->
                                grade.getGradeDate().isEqual(date) || grade.getGradeDate().isBefore(date))
                        .orElse(true))
                .collect(Collectors.toList());
    }

    private static void assertGradeDTOsMatchExpected(List<? extends GradeResponseDto> actualGrades, List<Grade> expectedGrades) {
        assertFalse(actualGrades.isEmpty());
        actualGrades.forEach(grade ->
                assertTrue(expectedGrades.stream().anyMatch(g -> g.getId().equals(grade.id())),
                        "Expected grade ID not found: " + grade.id()));
    }

    private static void assertGradesMatchExpected(List<Grade> actualGrades, List<Grade> expectedGrades) {
        assertFalse(actualGrades.isEmpty());
        actualGrades.forEach(grade ->
                assertTrue(expectedGrades.stream().anyMatch(g -> g.getId().equals(grade.getId())),
                        "Expected grade ID not found: " + grade.getId()));
    }
}