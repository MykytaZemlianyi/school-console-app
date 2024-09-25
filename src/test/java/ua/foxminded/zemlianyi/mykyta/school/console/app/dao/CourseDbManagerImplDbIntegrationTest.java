package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.CourseMapper;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Main;

@Testcontainers
@SpringBootTest(classes = { Main.class })
@ActiveProfiles("test")
@ComponentScan(basePackages = "ua.foxminded.zemlianyi.mykyta.school")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Sql(scripts = { "/sql/clear_tables.sql",
        "/sql/sample_data.sql" }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class CourseDbManagerImplDbIntegrationTest {
    @Autowired
    CourseDbManagerImpl courseDbManager;
    @Autowired
    JdbcTemplate jdbcTemplate;

    Course course;

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16.0");

    @Test
    void addNewCourse__shouldAddCourse_whenCourseIsValid() {
        course = new Course();
        course.setName("very good course");
        course.setCourseDescription("description of course");

        Course expectedCourse = courseDbManager.addNewCourse(course);

        Course actualCourse = findCourse(expectedCourse.getCourseId());

        assertEquals(expectedCourse, actualCourse);

    }

    private Course findCourse(int courseId) {
        String sql = "SELECT * FROM school_schema.courses WHERE course_id = ?";
        return jdbcTemplate.query(sql, new CourseMapper(), courseId).get(0);
    }

    @Test
    void getCourses_shouldReturnCorrectCourseList_whenDbConnectionValid() {
        List<Course> expectedCourseList = new ArrayList<>();

        Course computerScience = new Course();
        computerScience.setCourseId(1);
        computerScience.setName("Computer Science");
        computerScience.setCourseDescription("IT course");
        expectedCourseList.add(computerScience);

        Course mathematics = new Course();
        mathematics.setCourseId(2);
        mathematics.setName("Mathematics");
        mathematics.setCourseDescription("algebra course");
        expectedCourseList.add(mathematics);

        List<Course> actualCourseList = courseDbManager.getCourses();

        assertEquals(2, actualCourseList.size());
        assertArrayEquals(expectedCourseList.toArray(), actualCourseList.toArray());
    }

    @Test
    void getCoursesForStudent_shouldReturnCorrectCoursesList_whenStudentExists() {
        List<Course> expectedCourseList = new ArrayList<>();
        Integer studentId = 1;

        Course course1 = new Course();
        course1.setCourseId(1);
        course1.setName("Computer Science");
        course1.setCourseDescription("IT course");
        expectedCourseList.add(course1);

        Course course2 = new Course();
        course2.setCourseId(2);
        course2.setName("Mathematics");
        course2.setCourseDescription("algebra course");
        expectedCourseList.add(course2);

        List<Course> actualCourseList = courseDbManager.getCoursesForStudent(studentId);

        assertArrayEquals(expectedCourseList.toArray(), actualCourseList.toArray());

    }

}
