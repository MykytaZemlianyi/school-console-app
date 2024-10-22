package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.util.List;

import org.hibernate.JDBCException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Repository
public class CourseDbManagerImpl implements CourseDbManager {
    private final EntityManagerFactory entityManagerFactory;

    public CourseDbManagerImpl(EntityManagerFactory entityManagerFactory) {
        this.entityManagerFactory = entityManagerFactory;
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
        EntityManager em = entityManagerFactory.createEntityManager();
        EntityTransaction transaction = em.getTransaction();

        try {
            transaction.begin();
            em.persist(course);
            transaction.commit();
        } catch (JDBCException e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw e;
        } finally {
            em.close();
        }

        return course;
    }

    /**
     * Retrieves and returns a list of all courses from the database.
     * 
     * @return A list of all courses present in the database. Each course includes
     *         its ID and name.
     */
    @Transactional(readOnly = true)
    @Override
    public List<Course> getCourses() {
        EntityManager em = entityManagerFactory.createEntityManager();

        try {
            return em.createQuery("SELECT c FROM Course c", Course.class).getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Returns a list of courses that a specific student is enrolled in.
     * 
     * @param studentId The ID of the student whose courses are to be retrieved.
     * @return A list of courses that the specified student is enrolled in.
     * @throws IllegalArgumentException if the student ID is null.
     */
    @Transactional(readOnly = true)
    @Override
    public List<Course> getCoursesForStudent(Integer studentId) {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            return em.createQuery("SELECT c FROM Course c JOIN c.students s WHERE s.id = :studentId", Course.class)
                    .setParameter("studentId", studentId).getResultList();
        } finally {
            em.close();
        }

    }

    @Transactional(readOnly = true)
    @Override
    public Course findById(Integer courseId) {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            return em.createQuery(Constants.FIND_COURSE_BY_ID, Course.class).setParameter("courseId", courseId)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }

}
