package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Student;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Repository
public class StudentDaoImpl implements StudentDao {
    private static Logger logger = LogManager.getLogger(StudentDaoImpl.class.getName());

    @PersistenceContext
    private EntityManager em;

    @Transactional
    @Override
    public Student persist(Student student) {
        try {
            em.persist(student);
        } finally {
            em.close();
        }
        return student;
    }

    @Transactional
    @Override
    public int update(Student detachedStudent) {
        try {
            em.merge(detachedStudent);
            return 1;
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
    @Override
    public List<Student> findByCourseName(String courseName) {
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
    @Transactional
    @Override
    public int delete(Student student) {
        try {
            int rowsAffected = em.createQuery("DELETE FROM Student s WHERE s.studentId = :studentId")
                    .setParameter("studentId", student.getStudentId()).executeUpdate();
            return rowsAffected;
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
    @Override
    public List<Student> findUnenrolled(Integer courseId) {
        try {
            return em.createQuery(Constants.FIND_STUDENTS_THAT_ARE_NOT_ON_COURSE, Student.class)
                    .setParameter("courseId", courseId).getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public Student findById(Integer studentId) {
        try {
            return em.createQuery(Constants.FIND_STUDENT_BY_ID, Student.class).setParameter("studentId", studentId)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }

}
