package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Student;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Repository
public class StudentDaoImpl implements StudentDao {
    private static Logger logger = LogManager.getLogger(StudentDaoImpl.class.getName());
    @PersistenceContext
    private EntityManager em;

    @Override
    public Student addNew(Student student) {
        try {
            em.persist(student);
            return student;
        } catch (DataAccessException e) {
            throw new IllegalArgumentException(Constants.DAO_EXCEPTION, e);
        }
    }

    @Override
    public int update(Student detachedStudent) {
        try {
            Student existingStudent = em.find(Student.class, detachedStudent.getStudentId());
            if (existingStudent != null) {
                em.merge(detachedStudent);
                return 1;
            } else {
                logger.error("Student doesn't exist");
                return 0;
            }
        } catch (DataAccessException e) {
            logger.error(Constants.DAO_EXCEPTION, e.getMessage());
            return 0;
        }
    }

    @Override
    public List<Student> findByCourseName(String courseName) {
        try {
            return em.createQuery(Constants.FIND_STUDENTS_IN_COURSE, Student.class)
                    .setParameter("courseName", courseName).getResultList();
        } catch (DataAccessException e) {
            logger.error(Constants.DAO_EXCEPTION, e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public int delete(Student student) {
        try {
            return em.createQuery(Constants.DELETE_STUDENT).setParameter("studentId", student.getStudentId())
                    .executeUpdate();
        } catch (DataAccessException e) {
            logger.error(Constants.DAO_EXCEPTION, e.getMessage());
            return 0;
        }
    }

    @Override
    public List<Student> findUnenrolled(Integer courseId) {
        try {
            return em.createQuery(Constants.FIND_STUDENTS_THAT_ARE_NOT_ON_COURSE, Student.class)
                    .setParameter("courseId", courseId).getResultList();
        } catch (DataAccessException e) {
            logger.error(Constants.DAO_EXCEPTION, e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public Student findById(Integer studentId) {
        try {
            return em.createQuery(Constants.FIND_STUDENT_BY_ID, Student.class).setParameter("studentId", studentId)
                    .getSingleResult();
        } catch (DataAccessException e) {
            throw new IllegalArgumentException(Constants.DAO_EXCEPTION, e);
        }
    }

}
