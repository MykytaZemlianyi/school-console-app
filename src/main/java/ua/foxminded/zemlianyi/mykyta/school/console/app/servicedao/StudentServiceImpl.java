package ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.CourseDao;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.StudentDao;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Student;
import ua.foxminded.zemlianyi.mykyta.school.console.app.logic.ListVerifyer;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Service
public class StudentServiceImpl implements StudentService {
    private static Logger logger = LogManager.getLogger(StudentServiceImpl.class.getName());
    private StudentDao studentDao;
    private CourseDao courseDao;

    public StudentServiceImpl(StudentDao studentDao, CourseDao courseDao) {
        this.studentDao = studentDao;
        this.courseDao = courseDao;
    }

    @Transactional
    @Override
    public List<Student> addMultiple(List<Student> studentList) {
        ListVerifyer.verifyList(studentList, Constants.STUDENT_LIST_NAME);

        return studentList.stream().map(student -> {
            try {
                return persist(student);
            } catch (IllegalArgumentException e) {
                logger.warn(Constants.STUDENT_OBJECT_SKIP_MSG, student, e);
                return null;
            }

        }).filter(Objects::nonNull).collect(Collectors.toCollection(ArrayList::new));

    }

    @Transactional
    @Override
    public Student addNew(Student student) {
        return persist(student);
    }

    private Student persist(Student student) {
        if (student == null || !student.verify()) {
            logger.warn(Constants.STUDENT_OBJECT_INVALID_MSG);
            throw new IllegalArgumentException(Constants.STUDENT_OBJECT_INVALID_MSG);
        }
        try {
            logger.info("Trying to add new student: {} {}", student.getFirstName(), student.getLastName());
            return studentDao.persist(student);
        } catch (DataAccessException e) {
            throw new IllegalArgumentException(Constants.ADD_STUDENT_ERROR);
        }
    }

    @Transactional
    public void updateGroups(List<Student> studentList) {
        ListVerifyer.verifyList(studentList, Constants.COURSE_LIST_NAME);
        studentList.stream().forEach(student -> {
            try {
                assignStudentToGroup(student);
            } catch (IllegalArgumentException e) {
                logger.warn(Constants.STUDENT_OBJECT_SKIP_MSG, student, e);
            }

        });
    }

    @Transactional
    @Override
    public int assignToGroup(Student student) {
        return assignStudentToGroup(student);
    }

    private int assignStudentToGroup(Student student) {
        if (student == null || student.getStudentId() == null || student.getGroup() == null) {
            logger.error(Constants.STUDENT_OBJECT_INVALID_MSG);
            throw new IllegalArgumentException(Constants.STUDENT_OBJECT_INVALID_MSG);
        }

        if (!verifyGroupChanges(student)) {
            logger.error("Attempted to update fields other than group for student {}", student.getStudentId());
            throw new IllegalArgumentException("Only the group field can be updated using this method.");
        }

        try {
            logger.info("Assigning student {} to group {}", student.getStudentId(), student.getGroup());
            return studentDao.update(student);
        } catch (DataAccessException e) {
            logger.error(Constants.DAO_EXCEPTION, e.getMessage());
            return 0;
        }
    }

    private boolean verifyGroupChanges(Student student) {
        Student studentInDb = studentDao.findById(student.getStudentId());

        if (studentInDb == null) {
            logger.warn("Student with ID {} not found in database.", student.getStudentId());
            return false;
        }

        boolean sameFirstName = Objects.equals(student.getFirstName(), studentInDb.getFirstName());
        boolean sameLastName = Objects.equals(student.getLastName(), studentInDb.getLastName());
        boolean sameCourses = Objects.equals(student.getCourses(), studentInDb.getCourses());

        return sameFirstName && sameLastName && sameCourses;
    }

    @Transactional
    @Override
    public void updateCourses(List<Student> studentList) {
        ListVerifyer.verifyList(studentList, Constants.COURSE_LIST_NAME);
        studentList.stream().forEach(student -> studentDao.update(student));
    }

    @Transactional
    @Override
    public int assignToCourse(Integer studentId, Integer courseId) {
        Student student = findById(studentId);
        Course course = findCourse(courseId);

        if (student.getCourses().contains(course)) {
            throw new IllegalArgumentException("Student already assigned to this course");
        } else {
            student.addCourse(course);
        }

        try {
            logger.info("Assigning student {} to courses {}", studentId, courseId);
            Integer rowsAffected = studentDao.update(student);
            logger.info("Student assigned to the course successfully");
            return rowsAffected;
        } catch (DataAccessException e) {
            throw new IllegalArgumentException(Constants.DAO_EXCEPTION);
        }
    }

    @Transactional
    @Override
    public int removeCourse(Integer studentId, Integer courseId) {
        logger.info("Removing student {} from course {}", studentId, courseId);
        Student student = findById(studentId);
        Course course = findCourse(courseId);

        if (!student.getCourses().contains(course)) {
            throw new IllegalArgumentException("Student isn't assigned to this course");
        } else {
            student.removeCourse(course);
        }

        try {
            return studentDao.update(student);
        } catch (DataAccessException e) {
            throw new IllegalArgumentException(Constants.DAO_EXCEPTION);
        }

    }

    @Transactional
    @Override
    public int delete(Integer studentId) {
        logger.info("Removing student with ID: {}", studentId);
        Student student = findById(studentId);

        try {
            int rowsAffected = studentDao.delete(student);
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
    public List<Student> findByCourseName(String courseName) {
        logger.info("Searching for students in course {}", courseName);
        if (courseName == null || courseName.isEmpty() || courseName.isBlank()) {
            throw new IllegalArgumentException(Constants.EMPTY_COURSE_NAME_EXCEPTION);
        }
        try {
            return studentDao.findByCourseName(courseName);
        } catch (DataAccessException e) {
            logger.error(Constants.DAO_EXCEPTION, e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public List<Student> findUnenrolled(Integer courseId) {
        logger.info("Searching for students with courseId: {}", courseId);
        if (courseId == null) {
            logger.error(Constants.STUDENT_ID_NULL_MSG);
            throw new IllegalArgumentException(Constants.COURSE_ID_NULL_MSG);
        }
        try {
            return studentDao.findUnenrolled(courseId);
        } catch (DataAccessException e) {
            logger.error(Constants.DAO_EXCEPTION, e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public Student findById(Integer studentId) {
        try {
            logger.info(Constants.FIND_STUDENT_LOGGER_INFO, studentId);
            return studentDao.findById(studentId);
        } catch (DataAccessException e) {
            throw new IllegalArgumentException("Cannot find student with ID: " + studentId);
        }
    }

    private Course findCourse(Integer courseId) {
        try {
            logger.info(Constants.FIND_COURSE_LOGGER_INFO, courseId);
            return courseDao.findById(courseId);
        } catch (DataAccessException e) {
            throw new IllegalArgumentException("Cannot find course with ID: " + courseId);
        }
    }

}
