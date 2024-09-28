package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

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

}
