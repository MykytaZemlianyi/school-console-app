package ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.CourseDao;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.logic.ListVerifyer;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Service
public class CourseServiceImpl implements CourseService {
    private static Logger logger = LogManager.getLogger(CourseServiceImpl.class.getName());
    private CourseDao courseDao;

    public CourseServiceImpl(CourseDao courseDao) {
        this.courseDao = courseDao;
    }

    @Transactional
    @Override
    public List<Course> addMultiple(List<Course> courseList) {
        ListVerifyer.verifyList(courseList, "courseList");

        return courseList.stream().map(course -> {
            try {
                return persist(course);
            } catch (IllegalArgumentException e) {
                logger.warn("Skipping course object -{}", e.getMessage());
                return null;
            }
        }).filter(Objects::nonNull).collect(Collectors.toCollection(ArrayList::new));
    }

    @Transactional
    @Override
    public Course addNew(Course course) {
        return persist(course);
    }

    private Course persist(Course course) {
        if (course == null || !course.verify()) {
            logger.warn(Constants.COURSE_OBJECT_INVALID_MSG);
            throw new IllegalArgumentException(Constants.COURSE_OBJECT_INVALID_MSG);
        }
        logger.info("Adding new course - {}", course.getName());
        return courseDao.save(course);
    }

    @Override
    public List<Course> findAll() {
        logger.info("Getting courses");
        return courseDao.findAll();
    }

    @Override
    public List<Course> findForStudent(Integer studentId) {
        logger.info("getting courses for student with ID: {}", studentId);
        return courseDao.findCoursesForStudent(studentId);
    }

    @Override
    public Course findById(Integer courseId) {
        logger.info("Searching for course with ID: {}", courseId);
        if (courseId == null) {
            logger.error(Constants.STUDENT_ID_NULL_MSG);
            throw new IllegalArgumentException(Constants.COURSE_ID_NULL_MSG);
        }
        return courseDao.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException(Constants.COURSE_FIND_BY_ID_ERROR + courseId));
    }
}
