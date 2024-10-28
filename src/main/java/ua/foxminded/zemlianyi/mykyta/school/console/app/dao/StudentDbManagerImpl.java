package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.PersistenceException;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Student;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Repository
public class StudentDbManagerImpl implements StudentDbManager {
    private final EntityManagerFactory entityManagerFactory;

    public StudentDbManagerImpl(EntityManagerFactory entityManagerFactory) {
        this.entityManagerFactory = entityManagerFactory;
    }

    /**
     * Adds a new student to the database.
     * 
     * @param student The student to be added. Must not be null and should have
     *                valid fields (i.e., first name and last name).
     * @return The student object with an updated student ID if successfully added;
     *         otherwise, returns the original student object.
     */
    @Override
    public Student addNewStudent(Student student) {
        persistStudent(student);
        return student;
    }

    /**
     * Assigns a student to a group in the database.
     * 
     * @param student The student to be assigned to a group. Must not be null and
     *                should have valid student ID and group ID.
     * @return
     */
    @Override
    public int assignStudentToGroup(Student student) {
        updateStudent(student);
        return 1;
    }

    /**
     * Assigns a student to multiple courses in the database.
     * 
     * @param student The student to be assigned to courses. Must not be null and
     *                should have a valid student ID and a non-empty list of course
     *                IDs.
     */
    @Override
    public int assignStudentToCourses(Student student) {
        updateStudent(student);
        return 1;

    }

    /**
     * Removes a student from a specific course in the database.
     * 
     * @param studentId The ID of the student to be removed. Must not be null.
     * @param courseId  The ID of the course from which the student is to be
     *                  removed. Must not be null.
     * @throws IllegalArgumentException if either student ID or course ID is null.
     */
    @Override
    public int removeStudentFromCourse(Student student) {
        updateStudent(student);
        return 1;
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

    private void persistStudent(Student student) {
        EntityManager em = entityManagerFactory.createEntityManager();
        EntityTransaction transaction = em.getTransaction();
        try {
            transaction.begin();
            em.persist(student);
            transaction.commit();
        } catch (PersistenceException e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    private void updateStudent(Student student) {
        EntityManager em = entityManagerFactory.createEntityManager();
        EntityTransaction transaction = em.getTransaction();
        try {
            transaction.begin();
            em.merge(student);
            transaction.commit();
        } catch (PersistenceException e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

}
