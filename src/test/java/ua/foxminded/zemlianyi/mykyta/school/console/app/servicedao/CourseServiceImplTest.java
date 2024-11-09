package ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao;

import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.dao.EmptyResultDataAccessException;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.CourseDaoImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Course;

@SpringBootTest(classes = { CourseServiceImpl.class })
class CourseServiceImplTest {
    @MockBean
    CourseDaoImpl courseDbManager;

    @Autowired
    CourseServiceImpl courseServiceImpl;

    @Test
    void addMultiple_shouldUpdadeStudentTable_whenStudentListValid() {
        Course course1 = new Course();
        course1.setName("Math");

        Course course2 = new Course();
        course2.setName("Biology");

        List<Course> courseList = Arrays.asList(course1, course2);

        doReturn(course1).when(courseDbManager).persist(course1);
        doReturn(course2).when(courseDbManager).persist(course2);

        List<Course> updatedCourseList = courseServiceImpl.addMultiple(courseList);

        verify(courseDbManager, times(2)).persist(any(Course.class));

        assertArrayEquals(courseList.toArray(), updatedCourseList.toArray());
    }

    @Test
    void addMultiple_shouldThrowIllegalArgumentException_whenCourseListIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            courseServiceImpl.addMultiple(null);
        });
    }

    @Test
    void addMultiple_shouldNotThrowException_whenaddNewThrowsException() {
        Course course = new Course();
        List<Course> courseList = new ArrayList<>();

        courseList.add(course);

        assertDoesNotThrow(() -> {
            courseServiceImpl.addMultiple(courseList);
        });
    }

    @Test
    void addMultiple_shouldThrowIllegalArgumentException_whenCourseListIsEmpty() {
        List<Course> emptyStudentList = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> {
            courseServiceImpl.addMultiple(emptyStudentList);
        });
    }

    @Test
    void addNew_shouldThrowIllegalArgumentException_whenCourseIsInvalid() {
        Course invalidCourse = new Course();
        assertThrows(IllegalArgumentException.class, () -> {
            courseServiceImpl.addNew(invalidCourse);
        });

    }

    @Test
    void addNew_shouldThrowIllegalArgumentException_whenCourseIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            courseServiceImpl.addNew(null);
        });

    }

    @Test
    void addNew_shouldThrowIllegalArgumentException_whenJdbcTemplateThrowsDataAccessException() {
        Course course = new Course();
        course.setName("Math");
        course.setCourseDescription("Mathematics course");

        doThrow(new EmptyResultDataAccessException(1)).when(courseDbManager).persist(course);

        assertThrows(IllegalArgumentException.class, () -> {
            courseServiceImpl.addNew(course);
        });
    }

    @Test
    void findAll_shouldReturnExpectedCourseList_whenCourseDbManagerReturnsExpectedCourse() {
        List<Course> expectedCourseList = new ArrayList<>();
        Course course1 = new Course();
        course1.setName("course 1");
        Course course2 = new Course();
        course1.setName("course 2");
        expectedCourseList.add(course1);
        expectedCourseList.add(course2);

        doReturn(expectedCourseList).when(courseDbManager).findAll();

        List<Course> actualCourseList = courseServiceImpl.findAll();

        assertArrayEquals(expectedCourseList.toArray(), actualCourseList.toArray());
    }

    @Test
    void findAll_shouldNotThrowException_whenJdbcTemplateThrowsDataAccessException() {
        doThrow(new EmptyResultDataAccessException(1)).when(courseDbManager).findAll();

        assertDoesNotThrow(() -> {
            courseServiceImpl.findAll();
        });
    }

    @Test
    void findAll_shouldReturnEmptyCourseList_whenJdbcTemplateThrowsDataAccessException() {
        doThrow(new EmptyResultDataAccessException(1)).when(courseDbManager).findAll();
        assertTrue(courseServiceImpl.findAll().isEmpty());
    }

    @Test
    void findForStudent_shouldReturnCourseList_whenCourseDbManagerReturnsExpectedCourses() {
        int studentId = 1;
        List<Course> expectedCourseList = new ArrayList<>();
        Course course1 = new Course();
        course1.setName("course 1");
        Course course2 = new Course();
        course1.setName("course 2");
        expectedCourseList.add(course1);
        expectedCourseList.add(course2);

        doReturn(expectedCourseList).when(courseDbManager).findForStudent(studentId);

        List<Course> actualCourseList = courseServiceImpl.findForStudent(studentId);

        assertArrayEquals(expectedCourseList.toArray(), actualCourseList.toArray());
    }

    @Test
    void findForStudent_shouldNotThrowException_whenJdbcTemplateThrowsDataAccessException() {
        int studentId = 1;

        doThrow(new EmptyResultDataAccessException(1)).when(courseDbManager).findForStudent(studentId);

        assertDoesNotThrow(() -> {
            courseServiceImpl.findForStudent(studentId);
        });
    }

    @Test
    void findForStudent_shouldReturnEmptyCourseList_whenJdbcTemplateThrowsDataAccessException() {
        int studentId = 1;

        doThrow(new EmptyResultDataAccessException(1)).when(courseDbManager).findForStudent(studentId);

        assertTrue(courseServiceImpl.findForStudent(studentId).isEmpty());
    }

}
