package ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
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
        List<Student> filteredList = ListVerifyer.filterObjectsInList(studentList);

        logger.info("Adding list of students {}", filteredList);
        return studentDao.saveAll(filteredList);

    }

    @Transactional
    @Override
    public Student addNew(Student student) {
        if (student == null || !student.verify()) {
            logger.warn(Constants.STUDENT_INVALID_MSG);
            throw new IllegalArgumentException(Constants.STUDENT_INVALID_MSG);
        }
        logger.info("Trying to add new student: {} {}", student.getFirstName(), student.getLastName());
        return studentDao.save(student);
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
            logger.error(Constants.STUDENT_INVALID_MSG);
            throw new IllegalArgumentException(Constants.STUDENT_INVALID_MSG);
        }

        if (!verifyGroupChanges(student)) {
            logger.error("Attempted to update fields other than group for student {}", student.getStudentId());
            throw new IllegalArgumentException("Only the group field can be updated using this method.");
        }

        logger.info("Assigning student {} to group {}", student.getStudentId(), student.getGroup());
        studentDao.save(student);
        return 1;
    }

    private boolean verifyGroupChanges(Student student) {
        Optional<Student> studentInDb = studentDao.findById(student.getStudentId());

        if (studentInDb.isEmpty()) {
            logger.warn("Student with ID {} not found in database.", student.getStudentId());
            return false;
        }
        Student fetchedStudent = studentInDb.get();
        boolean sameFirstName = Objects.equals(student.getFirstName(), fetchedStudent.getFirstName());
        boolean sameLastName = Objects.equals(student.getLastName(), fetchedStudent.getLastName());
        boolean sameCourses = Objects.equals(student.getCourses(), fetchedStudent.getCourses());

        return sameFirstName && sameLastName && sameCourses;
    }

    @Transactional
    @Override
    public void updateCourses(List<Student> studentList) {
        ListVerifyer.verifyList(studentList, Constants.COURSE_LIST_NAME);
        studentDao.saveAll(studentList);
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

        logger.info("Assigning student {} to courses {}", studentId, courseId);
        try {
            studentDao.save(student);
            logger.info("Student added to course successfully");
            return 1;
        } catch (IllegalArgumentException e) {
            logger.warn("Student hasn't been added to course");
            return 0;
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
            studentDao.save(student);
            logger.info("Student added to course successfully");
            return 1;
        } catch (IllegalArgumentException e) {
            logger.warn("Student hasn't been added to course");
            return 0;
        }
    }

    @Transactional
    @Override
    public int delete(Integer studentId) {
        logger.info("Removing student with ID: {}", studentId);
        Student student = findById(studentId);

        studentDao.delete(student);
        return 1;
    }

    @Override
    public List<Student> findByCourseName(String courseName) {
        logger.info("Searching for students in course {}", courseName);
        if (courseName == null || courseName.isEmpty() || courseName.isBlank()) {
            throw new IllegalArgumentException(Constants.EMPTY_COURSE_NAME_EXCEPTION);
        }
        return studentDao.findByCourseName(courseName);
    }

    @Override
    public List<Student> findUnenrolled(Integer courseId) {
        logger.info("Searching for students with courseId: {}", courseId);
        if (courseId == null) {
            logger.error(Constants.STUDENT_ID_NULL_MSG);
            throw new IllegalArgumentException(Constants.COURSE_ID_NULL_MSG);
        }
        return studentDao.findUnenrolled(courseId);
    }

    @Override
    public Student findById(Integer studentId) {
        logger.info(Constants.FIND_STUDENT_LOGGER_INFO, studentId);
        return studentDao.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException(Constants.STUDENT_FIND_BY_ID_ERROR));
    }

    private Course findCourse(Integer courseId) {
        logger.info(Constants.FIND_COURSE_LOGGER_INFO, courseId);
        return courseDao.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException(Constants.COURSE_FIND_BY_ID_ERROR));
    }

    public List<Student> findAll() {
        return studentDao.findAll();
    }

}
