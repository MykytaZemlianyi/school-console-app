package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Component;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Component
public class CourseDbManagerImpl implements CourseDbManager {
    private static Logger logger = LogManager.getLogger(CourseDbManagerImpl.class);
    private final JdbcTemplate jdbcTemplate;
    private final RowMapper<Course> courseMapper;

    @PersistenceContext
    private EntityManager em;

    public CourseDbManagerImpl(JdbcTemplate jdbcTemplate, RowMapper<Course> courseMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.courseMapper = courseMapper;
    }

    /**
     * Adds a new course to the database.
     * 
     * @param course The course to be added. Must not be null and should have a
     *               valid name and description.
     * @return The course object with an updated course ID if successfully added;
     *         otherwise, returns the original course object.
     */
    @Override
    public Course addNewCourse(Course course) {
        Course updatedCourse = course;
        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();
        int rowsAffected = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(Constants.INSERT_INTO_COURSE,
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, updatedCourse.getName());
            ps.setString(2, updatedCourse.getCourseDescription());
            return ps;
        }, keyHolder);

        if (rowsAffected != 0) {
            updatedCourse.setCourseId((Integer) keyHolder.getKey());
            logger.debug(Constants.UPDATE_SUCCESS_LOG, rowsAffected, updatedCourse.getCourseId());
            return updatedCourse;
        } else {
            logger.debug(Constants.UPDATE_ERROR_LOG, rowsAffected);
            return null;
        }
    }

    public Course addNewCourseH(Course course) {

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
