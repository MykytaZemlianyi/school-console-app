package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.CourseMapper;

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
    void addNewCourse_shouldReturnCorrectCourse_whenJdbcTemplateReturnsCorrectGeneratedKeys() {
        Course insertCourse = course;
        Course expectedCourse = course;
        expectedCourse.setCourseId(1);
        
        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();
        keyHolder.getKeyList().add(Map.of("course_id", 1));

        when(mockJdbcTemplate.update(any(PreparedStatementCreator.class), any(KeyHolder.class)))
                .thenAnswer(invocation -> {
                    KeyHolder providedKeyHolder = invocation.getArgument(1);
                    providedKeyHolder.getKeyList().add(Map.of("course_id", 1));
                    return 1;
                });

        Course actualCourse = courseDbManager.addNewCourse(insertCourse);
        assertEquals(expectedCourse, actualCourse);
    }

    @Test
    void addNewCourse_shouldReturnNull_whenErrorOccuresAddingNewCourse() {
        Course invalidCourse = new Course();

        when(mockJdbcTemplate.update(any(PreparedStatementCreator.class), any(KeyHolder.class))).thenReturn(0);

        Course updatedCourse = courseDbManager.addNewCourse(invalidCourse);

        assertNull(updatedCourse);
    }
}
