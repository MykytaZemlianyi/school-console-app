package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.util.List;

import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Student;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Repository
public class StudentDaoImpl implements StudentDao {
    @PersistenceContext
    private EntityManager em;

    @Override
    public Student addNew(Student student) {
        em.persist(student);
        return student;
    }

    @Override
    public int update(Student detachedStudent) {
        Student existingStudent = em.find(Student.class, detachedStudent.getStudentId());
        if (existingStudent != null) {
            em.merge(detachedStudent);
        } else {
            throw new IllegalArgumentException(Constants.UPDATE_NON_EXISTING_STUDENT_ERROR);
        }
        return 1;
    }

    @Override
    public List<Student> findByCourseName(String courseName) {
        return em.createQuery(Constants.FIND_STUDENTS_IN_COURSE, Student.class).setParameter("courseName", courseName)
                .getResultList();
    }

    @Override
    public int delete(Student student) {
        return em.createQuery(Constants.DELETE_STUDENT).setParameter("studentId", student.getStudentId())
                .executeUpdate();
    }

    @Override
    public List<Student> findUnenrolled(Integer courseId) {
        return em.createQuery(Constants.FIND_STUDENTS_THAT_ARE_NOT_ON_COURSE, Student.class)
                .setParameter("courseId", courseId).getResultList();
    }

    @Override
    public Student findById(Integer studentId) {
        return em.createQuery(Constants.FIND_STUDENT_BY_ID, Student.class).setParameter("studentId", studentId)
                .getSingleResult();
    }

}
