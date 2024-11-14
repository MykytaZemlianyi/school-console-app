package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Student;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Main;

@Transactional
@Testcontainers
@SpringBootTest(classes = { Main.class })
@ActiveProfiles("test")
@ComponentScan(basePackages = "ua.foxminded.zemlianyi.mykyta.school.console.app")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Sql(scripts = { "/sql/clear_tables.sql",
        "/sql/sample_data.sql" }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class StudentDaoImplDbIntegrationTest {
    Student student = new Student();
    @Autowired
    StudentDaoImpl studentDbManager;

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16.0");

    @Test
    void connectionEstablished() {
        assertThat(postgres.isCreated()).isTrue();
        assertThat(postgres.isRunning()).isTrue();
    }

    @Test
    void persistStudent_shouldAddNewStudent_whenStudentIsValid() {
        student.setFirstName("Stan");
        student.setLastName("Smith");

        Student insertedStudent = studentDbManager.persist(student);

        Student actualStudent = studentDbManager.findById(insertedStudent.getStudentId());

        assertEquals(insertedStudent, actualStudent);
    }

    @Test
    void persistStudent_shouldSetGroupIdNull_whenGroupIdIsNull() {
        Student insertedStudent = new Student();
        insertedStudent.setFirstName("Max");
        insertedStudent.setLastName("Maximov");
        insertedStudent.setGroup(null);

        Student actualStudent = studentDbManager.persist(insertedStudent);

        assertNull(actualStudent.getGroup());

    }

    @Test
    void deleteStudent_shouldDeleteStudent_whenStudentIdIsCorrect() {
        Student studentToDelete = studentDbManager.findById(1);

        int rowsAffected = studentDbManager.delete(studentToDelete);
        assertEquals(1, rowsAffected);
        assertThrows(EmptyResultDataAccessException.class, () -> {
            studentDbManager.findById(1);
        });
    }

    @Test
    void updateStudent_shouldUpdateGroupId_whenInputCorrectStudentId() {
        Group groupToAssign = new Group();
        groupToAssign.setGroupId(2);
        groupToAssign.setName("BB-22");

        student.setStudentId(1);
        student.setFirstName("Ivan");
        student.setLastName("Ivanov");
        student.setGroup(groupToAssign);

        studentDbManager.update(student);

        Integer expectedGroupId = groupToAssign.getGroupId();
        Integer actualGroupId = studentDbManager.findById(student.getStudentId()).getGroup().getGroupId();
        assertEquals(expectedGroupId, actualGroupId);

    }

    @Test
    void updateStudent_shouldUpdateCourseIdForStudent_whenInputCorrectStudentId() {
        Course newCourse = new Course();
        newCourse.setCourseId(1);
        newCourse.setName("Computer Science");
        Student studentToUpdate = studentDbManager.findById(3);
        studentToUpdate.addCourse(newCourse);

        studentDbManager.update(studentToUpdate);
        Set<Course> expectedCourses = studentToUpdate.getCourses();

        Set<Course> actualCourses = studentDbManager.findById(3).getCourses();

        assertArrayEquals(expectedCourses.toArray(), actualCourses.toArray());
    }

    @Test
    void updateStudent_shouldRemoveStudentFromCourse_whenInputCOrrectStudentId() {
        Course course = new Course();
        course.setCourseId(1);
        course.setName("Computer Science");

        Student originalStudent = new Student();
        originalStudent.setStudentId(2);
        originalStudent.setFirstName("Mykyta");
        originalStudent.setLastName("Zemlianyi");
        originalStudent.addCourse(course);

        originalStudent.removeCourse(course);
        studentDbManager.update(originalStudent);

        Student modifiedStudent = studentDbManager.findById(2);
        Set<Course> courses = modifiedStudent.getCourses();

        assertTrue(courses.isEmpty());
    }

    @Test
    void findById_shouldReturnCorrectStudent_whenStudentId_isCorrect() {
        Student expectedStudent = new Student();
        expectedStudent.setStudentId(2);
        expectedStudent.setFirstName("Mykyta");
        expectedStudent.setLastName("Zemlianyi");

        Student actualStudent = studentDbManager.findById(2);

        assertEquals(expectedStudent, actualStudent);
    }

}
