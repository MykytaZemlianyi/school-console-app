package ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.HibernateException;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.CourseDbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.StudentDbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Student;
import ua.foxminded.zemlianyi.mykyta.school.console.app.logic.ListVerifyer;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Service
public class StudentServiceImpl implements StudentService {
    private static Logger logger = LogManager.getLogger(StudentServiceImpl.class.getName());
    StudentDbManager studentDbManager;
    CourseDbManager courseDbManager;

    public StudentServiceImpl(StudentDbManager studentDbManager, CourseDbManager courseDbManager) {
        this.studentDbManager = studentDbManager;
        this.courseDbManager = courseDbManager;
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
            logger.info("Trying to add new student: {} {}", student.getFirstName(), student.getLastName());
            return studentDbManager.persistStudent(student);
        } catch (DataAccessException e) {
            throw new IllegalArgumentException(Constants.ADD_STUDENT_ERROR);
        }
    }

    /**
     * Updates the database group relationships of the provided list of students.
     * 
     * @param studentList List of students whose group relations are to be updated.
     *                    Must not be null or empty.
     */
    public void updateStudentGroups(List<Student> studentList) {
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
    public int assignStudentToGroup(Student student) {

        if (student == null || student.getStudentId() == null || student.getGroup() == null) {
            logger.error(Constants.STUDENT_OBJECT_INVALID_MSG);
            throw new IllegalArgumentException(Constants.STUDENT_OBJECT_INVALID_MSG);
        }
        try {
            logger.info("Assigning student {} to group {}", student.getStudentId(), student.getGroup());
            return studentDbManager.updateStudent(student);
        } catch (DataAccessException e) {
            logger.error(Constants.DAO_EXCEPTION, e.getMessage());
            return 0;
        }

    }

    /**
     * Updates the database to reflect the course assignments of the provided list
     * of students.
     * 
     * @param studentList List of students whose course assignments are to be
     *                    updated. Must not be null or empty.
     */
    public void updateStudentCourses(List<Student> studentList) {
        ListVerifyer.verifyList(studentList, Constants.COURSE_LIST_NAME);
        studentList.stream().forEach(student -> {
            studentDbManager.updateStudent(student);
        });
    }

    @Override
    public int assignStudentToCourse(Integer studentId, Integer courseId) {
        Student student = findStudent(studentId);
        Course course = findCourse(courseId);

        if (student.getCourses().contains(course)) {
            throw new IllegalArgumentException("Student already assigned to this course");
        } else {
            student.addCourse(course);
        }

        try {
            logger.info("Assigning student {} to courses {}", studentId, courseId);
            Integer rowsAffected = studentDbManager.updateStudent(student);
            logger.info("Student assigned to the course successfully");
            return rowsAffected;
        } catch (DataAccessException e) {
            throw new IllegalArgumentException(Constants.DAO_EXCEPTION);
        }
    }

    @Override
    public int removeStudentFromCourse(Integer studentId, Integer courseId) {
        logger.info("Removing student {} from course {}", studentId, courseId);
        Student student = findStudent(studentId);
        Course course = findCourse(courseId);

        if (!student.getCourses().contains(course)) {
            throw new IllegalArgumentException("Student isn't assigned to this course");
        } else {
            student.removeCourse(course);
        }

        try {
            return studentDbManager.updateStudent(student);
        } catch (DataAccessException e) {
            throw new IllegalArgumentException(Constants.DAO_EXCEPTION);
        }

    }

    @Override
    public List<Student> findStudentsByCourseName(String courseName) {
        logger.info("Searching for students in course {}", courseName);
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
    public int deleteStudent(Integer studentId) {
        logger.info("Removing student with ID: {}", studentId);
        Student student = findStudent(studentId);

        try {
            int rowsAffected = studentDbManager.deleteStudent(student);
            if (rowsAffected == 0) {
                throw new IllegalArgumentException(Constants.DELETE_STUDENT_ERROR);
            }
            logger.debug("Student {} deleted", studentId);
            return rowsAffected;
        } catch (DataAccessException e) {
            throw new IllegalArgumentException(Constants.DELETE_STUDENT_ERROR);
        }

    }

    @Override
    public List<Student> findStudentsThatAreNotOnCourse(Integer courseId) {
        logger.info("Searching for students with courseId: {}", courseId);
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
    public Student findById(Integer studentId) {
        return findStudent(studentId);
    }

    private Student findStudent(Integer studentId) {
        try {
            logger.info(Constants.FIND_STUDENT_LOGGER_INFO, studentId);
            return studentDbManager.findById(studentId);
        } catch (DataAccessException e) {
            throw new IllegalArgumentException("Cannot find student with ID: " + studentId);
        }
    }

    private Course findCourse(Integer courseId) {
        try {
            logger.info(Constants.FIND_COURSE_LOGGER_INFO, courseId);
            return courseDbManager.findById(courseId);
        } catch (DataAccessException e) {
            throw new IllegalArgumentException("Cannot find course with ID: " + courseId);
        }
    }

}
