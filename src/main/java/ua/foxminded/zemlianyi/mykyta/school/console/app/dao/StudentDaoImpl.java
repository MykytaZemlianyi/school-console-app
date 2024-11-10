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
    public Student persist(Student student) {
        try {
            em.persist(student);
        } finally {
            em.close();
        }
        return student;
    }

    @Override
    public int update(Student detachedStudent) {
        try {
            em.merge(detachedStudent);
            return 1;
        } finally {
            em.close();
        }
    }

   
    @Override
    public List<Student> findByCourseName(String courseName) {
        try {
            return em.createQuery(Constants.FIND_STUDENTS_IN_COURSE, Student.class)
                    .setParameter("courseName", courseName).getResultList();
        } finally {
            em.close();
        }
    }

    
    @Override
    public int delete(Student student) {
        try {
            return em.createQuery(Constants.DELETE_STUDENT).setParameter("studentId", student.getStudentId())
                    .executeUpdate();
        } finally {
            em.close();
        }
    }

    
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
