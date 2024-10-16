package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.PersistenceContext;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Repository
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
    @Transactional
    public Course addNewCourse(Course course) {
        em.persist(course);
        return course;
    }
//        Course updatedCourse = course;
//        int courseId = em.createQuery(Constants.INSERT_INTO_COURSE).setParameter("courseName", course.getName())
//                .setParameter("courseDescription", course.getCourseDescription()).executeUpdate();
//        course.setCourseId(courseId);
//        return updatedCourse;

    /**
     * Retrieves and returns a list of all courses from the database.
     * 
     * @return A list of all courses present in the database. Each course includes
     *         its ID and name.
     */
    @Override
    @Transactional(readOnly = true)
    public List<Course> getCourses() {
        return em.createQuery("SELECT c FROM Course c", Course.class).getResultList();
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
