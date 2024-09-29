package ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.StudentDbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Student;
import ua.foxminded.zemlianyi.mykyta.school.console.app.logic.ListVerifyer;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Service
public class StudentServiceImpl implements StudentService {
    private static Logger logger = LogManager.getLogger(StudentServiceImpl.class.getName());
    StudentDbManager studentDbManager;

    public StudentServiceImpl(StudentDbManager studentDbManager) {
        this.studentDbManager = studentDbManager;
    }

    /**
     * Adds multiple students from a list to the database. Each student in the
     * provided list is added individually.
     * 
     * @param studentList List of students to be added.
     * @return A list of successfully added students. Contains only those students
     *         that were added successfully.
     * @throws IllegalArgumentException if the studentList is null or empty.
     */
    public List<Student> addMultipleStudents(List<Student> studentList) {
        ListVerifyer.verifyList(studentList, Constants.STUDENT_LIST_NAME);

        return studentList.stream().map(student -> {
            try {
                return addNewStudent(student);

            } catch (IllegalArgumentException e) {
                logger.warn(Constants.STUDENT_OBJECT_SKIP_MSG, student, e);
                return null;
            }

        }).filter(Objects::nonNull).collect(Collectors.toCollection(ArrayList::new));

    }

    @Override
    public Student addNewStudent(Student student) {
        if (student == null || !student.verify()) {
            logger.warn(Constants.STUDENT_OBJECT_INVALID_MSG);
            throw new IllegalArgumentException(Constants.STUDENT_OBJECT_INVALID_MSG);
        }
        try {
            return studentDbManager.addNewStudent(student);
        } catch (DataAccessException e) {
            logger.error(Constants.DAO_EXCEPTION, e.getMessage());
            return student;
        }
    }

    /**
     * Updates the database group relationships of the provided list of students.
     * 
     * @param studentList List of students whose group relations are to be updated.
     *                    Must not be null or empty.
     */
    public void updateStudentGroupRelationsInDB(List<Student> studentList) {
        ListVerifyer.verifyList(studentList, Constants.COURSE_LIST_NAME);
        studentList.stream().forEach(student -> {
            try {
                assignStudentToGroup(student);
            } catch (IllegalArgumentException e) {
                logger.warn(Constants.STUDENT_OBJECT_SKIP_MSG, student, e);
            }

        });
    }

    @Override
    public void assignStudentToGroup(Student student) {

        if (student == null || student.getStudentId() == null || student.getGroupId() == null) {
            logger.error(Constants.STUDENT_OBJECT_INVALID_MSG);
            throw new IllegalArgumentException(Constants.STUDENT_OBJECT_INVALID_MSG);
        }
        try {
            studentDbManager.assignStudentToGroup(student);
        } catch (DataAccessException e) {
            logger.error(Constants.DAO_EXCEPTION, e.getMessage());
        }

    }

    /**
     * Updates the database to reflect the course assignments of the provided list
     * of students.
     * 
     * @param studentList List of students whose course assignments are to be
     *                    updated. Must not be null or empty.
     */
    public void updateStudentCourseRelationsInDB(List<Student> studentList) {
        ListVerifyer.verifyList(studentList, Constants.COURSE_LIST_NAME);
        studentList.stream().forEach(student -> {
            try {
                assignStudentToCourses(student);
            } catch (IllegalArgumentException e) {
                logger.warn(Constants.STUDENT_OBJECT_SKIP_MSG, student, e);
            }
        });
    }

    @Override
    public void assignStudentToCourses(Student student) {
        if (student == null || student.getStudentId() == null || student.getCourseIdList() == null
                || student.getCourseIdList().isEmpty()) {
            logger.warn(Constants.STUDENT_OBJECT_INVALID_MSG);
            throw new IllegalArgumentException(Constants.STUDENT_OBJECT_INVALID_MSG);
        }
        try {
            studentDbManager.assignStudentToCourses(student);
        } catch (DataAccessException e) {
            logger.error(Constants.DAO_EXCEPTION, e.getMessage());
        }
    }

    @Override
    public void removeStudentFromCourse(Integer studentId, Integer courseId) {
        if (studentId == null) {
            logger.error(Constants.STUDENT_ID_NULL_MSG);
            throw new IllegalArgumentException(Constants.STUDENT_ID_NULL_MSG);
        }
        if (courseId == null) {
            logger.error(Constants.COURSE_ID_NULL_MSG);
            throw new IllegalArgumentException(Constants.COURSE_ID_NULL_MSG);
        }
        try {
            studentDbManager.removeStudentFromCourse(studentId, courseId);
        } catch (DataAccessException e) {
            logger.error(Constants.DAO_EXCEPTION, e.getMessage());
        }

    }

    @Override
    public List<Student> findStudentsByCourseName(String courseName) {
        if (courseName == null || courseName.isEmpty() || courseName.isBlank()) {
            throw new IllegalArgumentException(Constants.EMPTY_COURSE_NAME_EXCEPTION);
        }
        try {
            return studentDbManager.findStudentsByCourseName(courseName);
        } catch (DataAccessException e) {
            logger.error(Constants.DAO_EXCEPTION, e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public void deleteStudent(Integer studentId) {
        if (studentId == null) {
            logger.error(Constants.STUDENT_ID_NULL_MSG);
            throw new IllegalArgumentException(Constants.STUDENT_ID_NULL_MSG);
        }
        try {
            studentDbManager.deleteStudent(studentId);
        } catch (DataAccessException e) {
            logger.error(Constants.DAO_EXCEPTION, e.getMessage());
        }

    }

    @Override
    public List<Student> findStudentsThatAreNotOnCourse(Integer courseId) {
        if (courseId == null) {
            logger.error(Constants.STUDENT_ID_NULL_MSG);
            throw new IllegalArgumentException(Constants.COURSE_ID_NULL_MSG);
        }
        try {
            return studentDbManager.findStudentsThatAreNotOnCourse(courseId);
        } catch (DataAccessException e) {
            logger.error(Constants.DAO_EXCEPTION, e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public List<Student> findById(Integer studentId) {
        if (studentId == null) {
            logger.error(Constants.STUDENT_ID_NULL_MSG);
            throw new IllegalArgumentException(Constants.STUDENT_ID_NULL_MSG);
        }
        try {
            return studentDbManager.findById(studentId);
        } catch (DataAccessException e) {
            logger.error(Constants.DAO_EXCEPTION, e.getMessage());
            return new ArrayList<>();
        }
    }

}
