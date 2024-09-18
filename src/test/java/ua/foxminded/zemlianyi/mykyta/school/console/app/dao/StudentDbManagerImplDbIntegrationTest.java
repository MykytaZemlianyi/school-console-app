package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.jdbc.DataJdbcTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.test.context.jdbc.Sql;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;

@Testcontainers
@DataJdbcTest
@ComponentScan(basePackages = "ua.foxminded.zemlianyi.mykyta.school")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Sql(scripts = { "/sql/clear_tables.sql",
        "/sql/sample_data.sql" }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class StudentDbManagerImplDbIntegrationTest {

    Student student;

    @Autowired
    StudentDbManagerImpl studentDbManager;

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16.0");

    @BeforeEach
    void setUp() {

        student = new Student();
        student.setFirstName("Mykyta");
        student.setLastName("Zemlianyi");
        student.setStudentId(1);
        student.setGroupId(10);
        student.setCourseIdList(Arrays.asList(1, 2, 3));

    }

    @Test
    void connectionEstablished() {
        assertThat(postgres.isCreated()).isTrue();
        assertThat(postgres.isRunning()).isTrue();
    }

    @Test
    void addNewStudent_shouldAddNewStudent_whenStudentIsValid() {
        Student newStudent = new Student();
        newStudent.setFirstName("Stan");
        newStudent.setLastName("Smith");
        newStudent.setGroupId(null);
        Student insertedStudent = studentDbManager.addNewStudent(newStudent);

        Student actualStudent = studentDbManager.findById(insertedStudent.getStudentId()).get(0);

        assertEquals(insertedStudent, actualStudent);
    }

    @Test
    void deleteStudent_shouldDeleteStudent_whenStudentIdIsCorrect() {
        Integer studentIdToDelete = 1;

        studentDbManager.deleteStudent(studentIdToDelete);
        assertTrue(studentDbManager.findById(studentIdToDelete).isEmpty());
    }

    @Test
    void assignStudentToGroup_shouldUpdateGroupId_whenInputCorrectStudentId() {
        Student updateStudent = new Student();
        updateStudent.setStudentId(1);
        updateStudent.setFirstName("Ivan");
        updateStudent.setLastName("Ivanov");
        updateStudent.setGroupId(2);

        studentDbManager.assignStudentToGroup(updateStudent);

        Integer updatedGroupId = studentDbManager.findById(updateStudent.getStudentId()).get(0).getGroupId();

        assertEquals(updateStudent.getGroupId(), updatedGroupId);

    }

}
