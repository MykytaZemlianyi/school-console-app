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
    public Course addNew(Course course) {
            em.persist(course);
        return course;
    }

    @Override
    public List<Course> findAll() {
            return em.createQuery(Constants.FIND_COURSES, Course.class).getResultList();
    }

    @Override
    public List<Course> findForStudent(Integer studentId) {
            return em.createQuery(Constants.FIND_COURSES_FOR_STUDENT, Course.class).setParameter("studentId", studentId)
                    .getResultList();
    }

    @Override
    public Course findById(Integer courseId) {
            return em.createQuery(Constants.FIND_COURSE_BY_ID, Course.class).setParameter("courseId", courseId)
                    .getSingleResult();
    }

}
