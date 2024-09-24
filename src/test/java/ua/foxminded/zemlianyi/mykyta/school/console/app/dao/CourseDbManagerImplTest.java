package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.CourseMapper;

class CourseDbManagerImplTest {

    CourseDbManagerImpl courseDbManager;

    @Autowired
    CourseMapper courseMapper;

    @Mock
    JdbcTemplate mockJdbcTemplate = mock(JdbcTemplate.class);

    Course course;

    @BeforeEach
    void setUp() {

        course = new Course();
        course.setName("very good course");
        course.setCourseDescription("description of course");

        courseDbManager = new CourseDbManagerImpl(mockJdbcTemplate, courseMapper);

    }

    @Test
    void addMultipleCourses_shouldUpdadeStudentTable_whenStudentListValid() {
        Course course1 = new Course();
        course1.setName("Math");

        Course course2 = new Course();
        course2.setName("Biology");

        List<Course> courseList = Arrays.asList(course1, course2);

        CourseDbManagerImpl coursedbManagerSpy = spy(courseDbManager);

        doReturn(course1).when(coursedbManagerSpy).addNewCourse(course1);
        doReturn(course2).when(coursedbManagerSpy).addNewCourse(course2);

        List<Course> updatedCourseList = coursedbManagerSpy.addMultipleCourses(courseList);

        verify(coursedbManagerSpy, times(2)).addNewCourse(any(Course.class));

        assertArrayEquals(courseList.toArray(), updatedCourseList.toArray());
    }

    @Test
    void addMultipleCourses_shouldThrowIllegalArgumentException_whenCourseListIsEmpty() {
        List<Course> emptyStudentList = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> {
            courseDbManager.addMultipleCourses(emptyStudentList);
        });
    }

    @Test
    void addMultipleCourses_shouldThrowIllegalArgumentException_whenCourseListIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            courseDbManager.addMultipleCourses(null);
        });
    }

    @Test
    void addMultipleCourses_shouldNotThrowException_whenAddNewCourseThrowsException() {
        course = new Course();
        List<Course> courseList = new ArrayList<>();

        courseList.add(course);

        assertDoesNotThrow(() -> {
            courseDbManager.addMultipleCourses(courseList);
        });
    }

    @Test
    void addNewCourse_shouldThrowIllegalArgumentException_whenCourseIsInvalid() {
        Course invalidCourse = new Course();
        assertThrows(IllegalArgumentException.class, () -> {
            courseDbManager.addNewCourse(invalidCourse);
        });

    }

    @Test
    void addNewCourse_shouldThrowIllegalArgumentException_whenCourseIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            courseDbManager.addNewCourse(null);
        });

    }

}
