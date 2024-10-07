package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Student;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Main;

@Testcontainers
@SpringBootTest(classes = { Main.class })
@ActiveProfiles("test")
@ComponentScan(basePackages = "ua.foxminded.zemlianyi.mykyta.school.console.app")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Sql(scripts = { "/sql/clear_tables.sql",
        "/sql/sample_data.sql" }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class StudentDbManagerImplDbIntegrationTest {
    Student student = new Student();
    @Autowired
    StudentDbManagerImpl studentDbManager;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16.0");

    @Test
    void connectionEstablished() {
        assertThat(postgres.isCreated()).isTrue();
        assertThat(postgres.isRunning()).isTrue();
    }

    @Test
    void addNewStudent_shouldAddNewStudent_whenStudentIsValid() {
        student.setFirstName("Stan");
        student.setLastName("Smith");
        student.setGroupId(2);

        Student insertedStudent = studentDbManager.addNewStudent(student);

        Student actualStudent = studentDbManager.findById(insertedStudent.getStudentId());

        assertEquals(insertedStudent, actualStudent);
    }

    @Test
    void addNewStudent_shouldSetGroupIdNull_whenGroupIdIsNull() {
        Student insertedStudent = new Student();
        insertedStudent.setFirstName("Max");
        insertedStudent.setLastName("Maximov");
        insertedStudent.setGroupId(null);

        Student actualStudent = studentDbManager.addNewStudent(insertedStudent);

        assertNull(actualStudent.getGroupId());

    }

    @Test
    void deleteStudent_shouldDeleteStudent_whenStudentIdIsCorrect() {
        Integer studentIdToDelete = 1;

        int rowsAffected = studentDbManager.deleteStudent(studentIdToDelete);

        assertEquals(1, rowsAffected);

        assertThrows(EmptyResultDataAccessException.class, () -> {
            studentDbManager.findById(studentIdToDelete);
        });
    }

    @Test
    void assignStudentToGroup_shouldUpdateGroupId_whenInputCorrectStudentId() {
        student.setStudentId(1);
        student.setFirstName("Ivan");
        student.setLastName("Ivanov");
        student.setGroupId(2);

        studentDbManager.assignStudentToGroup(student);

        Integer updatedGroupId = studentDbManager.findById(student.getStudentId()).getGroupId();

        assertEquals(student.getGroupId(), updatedGroupId);

    }

    @Test
    void assignStudentToCourses_shouldUpdateCourseIdForStudent_whenInputCorrectStudentId() {
        student.setStudentId(2);
        student.setCourseIdList(Arrays.asList(2));

        studentDbManager.assignStudentToCourses(student);

        List<Integer> expectedStudentIdList = Arrays.asList(1, 2);

        List<Integer> actualStudentIdList = findCourseIdListForStudent(student.getStudentId());

        assertArrayEquals(expectedStudentIdList.toArray(), actualStudentIdList.toArray());
    }

    @Test
    void removeStudentFromCourse_shouldRemoveStudentFromCourse_whenInputCOrrectStudentId() {
        Integer studentId = 1;
        Integer courseId = 2;

        studentDbManager.removeStudentFromCourse(studentId, courseId);

        List<Integer> expectedStudentIdList = Arrays.asList(1);

        List<Integer> actualStudentIdList = findCourseIdListForStudent(studentId);

        assertArrayEquals(expectedStudentIdList.toArray(), actualStudentIdList.toArray());
    }

    private List<Integer> findCourseIdListForStudent(Integer studentId) {
        return jdbcTemplate.query("Select course_Id From school_schema.student_courses Where student_id = ?",
                (rs, rowNum) -> rs.getInt("course_id"), studentId);
    }

}
