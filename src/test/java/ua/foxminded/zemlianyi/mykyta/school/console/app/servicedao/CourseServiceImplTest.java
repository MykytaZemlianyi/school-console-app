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

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.CourseDbManagerImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Course;

@SpringBootTest(classes = { CourseServiceImpl.class })
class CourseServiceImplTest {
    @MockBean
    CourseDbManagerImpl courseDbManager;

    @Autowired
    CourseServiceImpl courseServiceImpl;

    @Test
    void addMultipleCourses_shouldUpdadeStudentTable_whenStudentListValid() {
        Course course1 = new Course();
        course1.setName("Math");

        Course course2 = new Course();
        course2.setName("Biology");

        List<Course> courseList = Arrays.asList(course1, course2);

        doReturn(course1).when(courseDbManager).addNewCourse(course1);
        doReturn(course2).when(courseDbManager).addNewCourse(course2);

        List<Course> updatedCourseList = courseServiceImpl.addMultipleCourses(courseList);

        verify(courseDbManager, times(2)).addNewCourse(any(Course.class));

        assertArrayEquals(courseList.toArray(), updatedCourseList.toArray());
    }

    @Test
    void addMultipleCourses_shouldThrowIllegalArgumentException_whenCourseListIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            courseServiceImpl.addMultipleCourses(null);
        });
    }

    @Test
    void addMultipleCourses_shouldNotThrowException_whenAddNewCourseThrowsException() {
        Course course = new Course();
        List<Course> courseList = new ArrayList<>();

        courseList.add(course);

        assertDoesNotThrow(() -> {
            courseServiceImpl.addMultipleCourses(courseList);
        });
    }

    @Test
    void addMultipleCourses_shouldThrowIllegalArgumentException_whenCourseListIsEmpty() {
        List<Course> emptyStudentList = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> {
            courseServiceImpl.addMultipleCourses(emptyStudentList);
        });
    }

    @Test
    void addNewCourse_shouldThrowIllegalArgumentException_whenCourseIsInvalid() {
        Course invalidCourse = new Course();
        assertThrows(IllegalArgumentException.class, () -> {
            courseServiceImpl.addNewCourse(invalidCourse);
        });

    }

    @Test
    void addNewCourse_shouldThrowIllegalArgumentException_whenCourseIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            courseServiceImpl.addNewCourse(null);
        });

    }

    @Test
    void addNewCourse_shouldThrowIllegalArgumentException_whenJdbcTemplateThrowsDataAccessException() {
        Course course = new Course();
        course.setName("Math");
        course.setCourseDescription("Mathematics course");

        doThrow(new EmptyResultDataAccessException(1)).when(courseDbManager).addNewCourse(course);

        assertThrows(IllegalArgumentException.class, () -> {
            courseServiceImpl.addNewCourse(course);
        });
    }

    @Test
    void getCourses_shouldReturnExpectedCourseList_whenCourseDbManagerReturnsExpectedCourse() {
        List<Course> expectedCourseList = new ArrayList<>();
        Course course1 = new Course();
        course1.setName("course 1");
        Course course2 = new Course();
        course1.setName("course 2");
        expectedCourseList.add(course1);
        expectedCourseList.add(course2);

        doReturn(expectedCourseList).when(courseDbManager).getCourses();

        List<Course> actualCourseList = courseServiceImpl.getCourses();

        assertArrayEquals(expectedCourseList.toArray(), actualCourseList.toArray());
    }

    @Test
    void getCourses_shouldNotThrowException_whenJdbcTemplateThrowsDataAccessException() {
        doThrow(new EmptyResultDataAccessException(1)).when(courseDbManager).getCourses();

        assertDoesNotThrow(() -> {
            courseServiceImpl.getCourses();
        });
    }

    @Test
    void getCourses_shouldReturnEmptyCourseList_whenJdbcTemplateThrowsDataAccessException() {
        doThrow(new EmptyResultDataAccessException(1)).when(courseDbManager).getCourses();
        assertTrue(courseServiceImpl.getCourses().isEmpty());
    }

    @Test
    void getCoursesForStudent_shouldReturnExpectedCourseList_whenCourseDbManagerReturnsExpectedCourse() {
        int studentId = 1;
        List<Course> expectedCourseList = new ArrayList<>();
        Course course1 = new Course();
        course1.setName("course 1");
        Course course2 = new Course();
        course1.setName("course 2");
        expectedCourseList.add(course1);
        expectedCourseList.add(course2);

        doReturn(expectedCourseList).when(courseDbManager).getCoursesForStudent(studentId);

        List<Course> actualCourseList = courseServiceImpl.getCoursesForStudent(studentId);

        assertArrayEquals(expectedCourseList.toArray(), actualCourseList.toArray());
    }

    @Test
    void getCoursesForStudent_shouldNotThrowException_whenJdbcTemplateThrowsDataAccessException() {
        int studentId = 1;

        doThrow(new EmptyResultDataAccessException(1)).when(courseDbManager).getCoursesForStudent(studentId);

        assertDoesNotThrow(() -> {
            courseServiceImpl.getCoursesForStudent(studentId);
        });
    }

    @Test
    void getCoursesForStudent_shouldReturnEmptyCourseList_whenJdbcTemplateThrowsDataAccessException() {
        int studentId = 1;

        doThrow(new EmptyResultDataAccessException(1)).when(courseDbManager).getCoursesForStudent(studentId);

        assertTrue(courseServiceImpl.getCoursesForStudent(studentId).isEmpty());
    }

}
