package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.util.List;

import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Repository
public class CourseDaoImpl implements CourseDao {
    @PersistenceContext
    private EntityManager em;

    @Override
    public Course persist(Course course) {
        try {
            em.persist(course);
        } finally {
            em.close();
        }
        return course;
    }

    @Override
    public List<Course> findAll() {

        try {
            return em.createQuery(Constants.FIND_COURSES, Course.class).getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Course> findForStudent(Integer studentId) {
        try {
            return em.createQuery(Constants.FIND_COURSES_FOR_STUDENT, Course.class).setParameter("studentId", studentId)
                    .getResultList();
        } finally {
            em.close();
        }

    }

    @Override
    public Course findById(Integer courseId) {
        try {
            return em.createQuery(Constants.FIND_COURSE_BY_ID, Course.class).setParameter("courseId", courseId)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }

}
