package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.PersistenceException;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Student;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Repository
public class StudentDaoImpl implements StudentDao {
    private static Logger logger = LogManager.getLogger(StudentDaoImpl.class.getName());
    private final EntityManagerFactory entityManagerFactory;

    public StudentDaoImpl(EntityManagerFactory entityManagerFactory) {
        this.entityManagerFactory = entityManagerFactory;
    }

    @Override
    public Student persistStudent(Student student) {
        EntityManager em = entityManagerFactory.createEntityManager();
        EntityTransaction transaction = em.getTransaction();
        try {
            transaction.begin();
            em.persist(student);
            transaction.commit();
            return student;
        } catch (PersistenceException e) {
            if (transaction.isActive()) {
                logger.info(Constants.TRANSACTION_ROLLBACK_MSG, transaction);
                transaction.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public int updateStudent(Student detachedStudent) {
        EntityManager em = entityManagerFactory.createEntityManager();
        EntityTransaction transaction = em.getTransaction();
        try {
            transaction.begin();
            em.merge(detachedStudent);
            transaction.commit();
            return 1;
        } catch (PersistenceException e) {
            if (transaction.isActive()) {
                logger.info(Constants.TRANSACTION_ROLLBACK_MSG, transaction);
                transaction.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Finds and returns a list of students who are enrolled in a course with the
     * given name.
     * 
     * @param courseName The name of the course to search for. Must not be null.
     * @return A list of students enrolled in the specified course.
     */
    @Transactional(readOnly = true)
    @Override
    public List<Student> findStudentsByCourseName(String courseName) {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            return em.createQuery(Constants.FIND_STUDENTS_IN_COURSE, Student.class)
                    .setParameter("courseName", courseName).getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Deletes a student from the database based on the provided student ID.
     * 
     * @param studentId The ID of the student to be deleted. Must not be null.
     * @throws IllegalArgumentException if the student ID is null.
     */
    @Override
    public int deleteStudent(Student student) {
        EntityManager em = entityManagerFactory.createEntityManager();
        EntityTransaction transaction = em.getTransaction();
        try {
            transaction.begin();
            int rowsAffected = em.createQuery("DELETE FROM Student s WHERE s.studentId = :studentId")
                    .setParameter("studentId", student.getStudentId()).executeUpdate();
            transaction.commit();
            return rowsAffected;
        } catch (PersistenceException e) {
            if (transaction.isActive()) {
                logger.info(Constants.TRANSACTION_ROLLBACK_MSG, transaction);
                transaction.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Finds and returns a list of students who are not enrolled in the course with
     * the given ID.
     * 
     * @param courseId The ID of the course to search for. Must not be null.
     * @return A list of students not enrolled in the specified course.
     * @throws IllegalArgumentException if the course ID is null.
     */
    @Transactional(readOnly = true)
    @Override
    public List<Student> findStudentsThatAreNotOnCourse(Integer courseId) {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            return em.createQuery(Constants.FIND_STUDENTS_THAT_ARE_NOT_ON_COURSE, Student.class)
                    .setParameter("courseId", courseId).getResultList();
        } finally {
            em.close();
        }
    }

    @Transactional(readOnly = true)
    @Override
    public Student findById(Integer studentId) {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            return em.createQuery(Constants.FIND_STUDENT_BY_ID, Student.class).setParameter("studentId", studentId)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }

}
