package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Group;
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

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16.0");

    @BeforeEach
    void setUp() {
        Group group1 = new Group();
        group1.setGroupId(1);
        group1.setGroupName("AA-11");

        Group group2 = new Group();
        group1.setGroupId(2);
        group1.setGroupName("BB-22");

        Course course1 = new Course();
        course1.setCourseId(1);
        course1.setName("Computer Science");
        course1.setCourseDescription("IT course");

        Course course2 = new Course();
        course2.setCourseId(2);
        course2.setName("Mathematics");
        course1.setCourseDescription("algebra course");

        Student student1 = new Student();
        student1.setStudentId(1);

    }

    @Test
    void connectionEstablished() {
        assertThat(postgres.isCreated()).isTrue();
        assertThat(postgres.isRunning()).isTrue();
    }

    @Test
    void addNewStudent_shouldAddNewStudent_whenStudentIsValid() {
        student.setFirstName("Stan");
        student.setLastName("Smith");

        Student insertedStudent = studentDbManager.addNewStudent(student);

        Student actualStudent = studentDbManager.findById(insertedStudent.getStudentId());

        assertEquals(insertedStudent, actualStudent);
    }

    @Test
    void addNewStudent_shouldSetGroupIdNull_whenGroupIdIsNull() {
        Student insertedStudent = new Student();
        insertedStudent.setFirstName("Max");
        insertedStudent.setLastName("Maximov");
        insertedStudent.setGroup(null);

        Student actualStudent = studentDbManager.addNewStudent(insertedStudent);

        assertNull(actualStudent.getGroup());

    }

    @Test
    void deleteStudent_shouldDeleteStudent_whenStudentIdIsCorrect() {
        Student studentToDelete = studentDbManager.findById(1);

        int rowsAffected = studentDbManager.deleteStudent(studentToDelete);
        assertEquals(1, rowsAffected);
        assertThrows(EmptyResultDataAccessException.class, () -> {
            studentDbManager.findById(1);
        });
    }

    @Test
    void assignStudentToGroup_shouldUpdateGroupId_whenInputCorrectStudentId() {
        Group groupToAssign = new Group();
        groupToAssign.setGroupId(2);
        groupToAssign.setGroupName("BB-22");

        student.setStudentId(1);
        student.setFirstName("Ivan");
        student.setLastName("Ivanov");
        student.setGroup(groupToAssign);

        studentDbManager.assignStudentToGroup(student);

        Integer expectedGroupId = groupToAssign.getGroupId();
        Integer actualGroupId = studentDbManager.findById(student.getStudentId()).getGroup().getGroupId();
        assertEquals(expectedGroupId, actualGroupId);

    }

    @Test
    void assignStudentToCourses_shouldUpdateCourseIdForStudent_whenInputCorrectStudentId() {
        Course newCourse = new Course();
        newCourse.setCourseId(1);
        newCourse.setName("Computer Science");
        Student studentToUpdate = studentDbManager.findById(3);
        studentToUpdate.addCourse(newCourse);

        studentDbManager.assignStudentToCourses(studentToUpdate);
        Set<Course> expectedCourses = studentToUpdate.getCourses();

        Set<Course> actualCourses = studentDbManager.findById(3).getCourses();

        assertArrayEquals(expectedCourses.toArray(), actualCourses.toArray());
    }

    @Test
    void removeStudentFromCourse_shouldRemoveStudentFromCourse_whenInputCOrrectStudentId() {
        Integer studentId = 1;

        Student originalStudent = studentDbManager.findById(studentId);

        Course courseToDelete = originalStudent.getCourses().iterator().next();

        Student studentToUpdate = originalStudent;
        studentToUpdate.removeCourse(courseToDelete);

        Set<Course> expectedCourses = studentToUpdate.getCourses();

        studentDbManager.removeStudentFromCourse(studentToUpdate);

        Set<Course> actualCourses = studentDbManager.findById(studentId).getCourses();

        assertArrayEquals(expectedCourses.toArray(), actualCourses.toArray());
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
