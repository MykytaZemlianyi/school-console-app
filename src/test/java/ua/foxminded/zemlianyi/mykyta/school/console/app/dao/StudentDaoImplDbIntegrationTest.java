package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.ComponentScan;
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
    StudentDao studentDao;

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16.0");

    @Test
    void save_shouldAddNewStudent_whenStudentIsValid() {
        student.setFirstName("Stan");
        student.setLastName("Smith");

        Student insertedStudent = studentDao.save(student);

        Student actualStudent = studentDao.findById(insertedStudent.getStudentId()).get();

        assertEquals(insertedStudent, actualStudent);
    }

    @Test
    void save_shouldSetGroupIdNull_whenGroupIdIsNull() {
        Student insertedStudent = new Student();
        insertedStudent.setFirstName("Max");
        insertedStudent.setLastName("Maximov");
        insertedStudent.setGroup(null);

        Student actualStudent = studentDao.save(insertedStudent);

        assertNull(actualStudent.getGroup());

    }

    @Test
    void delete_shouldDeleteStudent_whenStudentIdIsCorrect() {
        Student studentToDelete = studentDao.findById(1).get();

        studentDao.delete(studentToDelete);

        assertTrue(studentDao.findById(1).isEmpty());
    }

    @Test
    void save_shouldUpdateGroupId_whenInputCorrectStudentId() {
        Group groupToAssign = new Group();
        groupToAssign.setGroupId(2);
        groupToAssign.setName("BB-22");

        student.setStudentId(1);
        student.setFirstName("Ivan");
        student.setLastName("Ivanov");
        student.setGroup(groupToAssign);

        studentDao.save(student);

        Integer expectedGroupId = groupToAssign.getGroupId();
        Integer actualGroupId = studentDao.findById(student.getStudentId()).get().getGroup().getGroupId();
        assertEquals(expectedGroupId, actualGroupId);

    }

    @Test
    void save_shouldUpdateCourseForStudent_whenInputCorrectStudentId() {
        Course newCourse = new Course();
        newCourse.setCourseId(1);
        newCourse.setName("Computer Science");
        Student studentToUpdate = studentDao.findById(3).get();
        studentToUpdate.addCourse(newCourse);

        studentDao.save(studentToUpdate);
        Set<Course> expectedCourses = studentToUpdate.getCourses();

        Set<Course> actualCourses = studentDao.findById(3).get().getCourses();

        assertArrayEquals(expectedCourses.toArray(), actualCourses.toArray());
    }

    @Test
    void save_shouldCreateNewStudent_whenStudentDoesNotExist() {
        Student nonExistingStudent = new Student();
        nonExistingStudent.setStudentId(4);
        nonExistingStudent.setFirstName("Void");
        nonExistingStudent.setLastName("Voidovich");

        studentDao.save(nonExistingStudent);

        assertFalse(studentDao.findById(4).isEmpty());

    }

    @Test
    void save_shouldRemoveStudentFromCourse_whenInputCOrrectStudentId() {
        Course course = new Course();
        course.setCourseId(1);
        course.setName("Computer Science");

        Student originalStudent = studentDao.findById(2).get();

        originalStudent.removeCourse(course);
        studentDao.save(originalStudent);

        Student updatedStudent = studentDao.findById(2).get();

        assertTrue(updatedStudent.getCourses().isEmpty());
    }

    @Test
    void findById_shouldReturnCorrectStudent_whenStudentId_isCorrect() {
        Student expectedStudent = new Student();
        expectedStudent.setStudentId(2);
        expectedStudent.setFirstName("Mykyta");
        expectedStudent.setLastName("Zemlianyi");

        Student actualStudent = studentDao.findById(2).get();

        assertEquals(expectedStudent, actualStudent);
    }

}
