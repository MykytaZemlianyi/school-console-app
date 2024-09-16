package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import javax.sql.DataSource;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Component;

import ua.foxminded.zemlianyi.mykyta.school.console.app.Constants;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.CourseMapper;
import ua.foxminded.zemlianyi.mykyta.school.console.app.logic.ListVerifyer;

@Component
public class CourseDbManagerImpl implements CourseDbManager {
    private DataSource dataSource;
    private static Logger logger = LogManager.getLogger(CourseDbManagerImpl.class.getName());
    private final JdbcTemplate jdbcTemplate;
    private final RowMapper<Course> courseMapper = new CourseMapper();

    public CourseDbManagerImpl(DataSource dataSource, JdbcTemplate jdbcTemplate) {
        this.dataSource = dataSource;
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Adds multiple courses to the database.
     * 
     * @param courseList List of courses to be added.
     * @return A list of successfully added courses. Contains only those courses
     *         that were added successfully.
     * @throws IllegalArgumentException if the courseList is null or empty.
     */
    @Override
    public List<Course> addMultipleCourses(List<Course> courseList) {
        ListVerifyer.verifyList(courseList, Constants.COURSE_LIST_NAME);

        return courseList.stream().map(course -> {
            try {
                return addNewCourse(course);
            } catch (IllegalArgumentException e) {
                logger.warn(Constants.COURSE_OBJECT_SKIP_MSG, e, course);
                return null;
            }

        }).filter(Objects::nonNull).collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Adds a new course to the database.
     * 
     * @param course The course to be added. Must not be null and should have a
     *               valid name and description.
     * @return The course object with an updated course ID if successfully added;
     *         otherwise, returns the original course object.
     * @throws IllegalArgumentException if the course object is invalid.
     */
    @Override
    public Course addNewCourse(Course course) {
        if (course == null || !course.verify()) {
            logger.warn(Constants.COURSE_OBJECT_INVALID_MSG);
            throw new IllegalArgumentException(Constants.COURSE_OBJECT_INVALID_MSG);
        }
        Course updatedCourse = course;

        Map<String, Object> parameters = new HashMap<>();
        parameters.put("course_name", updatedCourse.getName());
        parameters.put("course_description", updatedCourse.getCourseDescription());

        SimpleJdbcInsert simpleJdbcInsert = new SimpleJdbcInsert(dataSource).withSchemaName("school_schema")
                .withTableName("courses").usingGeneratedKeyColumns("course_id");

        Number id = simpleJdbcInsert.executeAndReturnKey(parameters);

        updatedCourse.setCourseId(id.intValue());

        return updatedCourse;
    }

    /**
     * Retrieves and returns a list of all courses from the database.
     * 
     * @return A list of all courses present in the database. Each course includes
     *         its ID and name.
     */
    @Override
    public List<Course> getCourses() {
        return jdbcTemplate.query(Constants.GET_COURSE_TABLE, courseMapper);
    }

    /**
     * Returns a list of courses that a specific student is enrolled in.
     * 
     * @param studentId The ID of the student whose courses are to be retrieved.
     * @return A list of courses that the specified student is enrolled in.
     * @throws IllegalArgumentException if the student ID is null.
     */
    @Override
    public List<Course> getCoursesForStudent(Integer studentId) {
        return jdbcTemplate.query(Constants.FIND_COURSES_FOR_STUDENT, courseMapper, studentId);
    }

}
