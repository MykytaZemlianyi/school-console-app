package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Repository
public class CourseDaoImpl implements CourseDao {
    private static Logger logger = LogManager.getLogger(CourseDaoImpl.class.getName());
    @PersistenceContext
    private EntityManager em;

    @Override
    public Course addNew(Course course) {
        try {
            em.persist(course);
            return course;
        } catch (DataAccessException e) {
            throw new IllegalArgumentException(Constants.ADD_COURSE_ERROR);
        }
    }

    @Override
    public List<Course> findAll() {
        try {
            return em.createQuery(Constants.FIND_COURSES, Course.class).getResultList();
        } catch (DataAccessException e) {
            logger.error(Constants.DAO_EXCEPTION, e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public List<Course> findForStudent(Integer studentId) {
        try {
            return em.createQuery(Constants.FIND_COURSES_FOR_STUDENT, Course.class).setParameter("studentId", studentId)
                    .getResultList();
        } catch (DataAccessException e) {
            logger.error(Constants.DAO_EXCEPTION, e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public Course findById(Integer courseId) {
        try {
            return em.createQuery(Constants.FIND_COURSE_BY_ID, Course.class).setParameter("courseId", courseId)
                    .getSingleResult();
        } catch (DataAccessException e) {
            throw new IllegalArgumentException(Constants.DAO_EXCEPTION, e);
        }

    }

}
