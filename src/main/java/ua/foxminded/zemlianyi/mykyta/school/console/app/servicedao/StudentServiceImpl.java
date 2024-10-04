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

        if (student == null || student.getStudentId() == null || student.getGroupId() == null) {
            logger.error(Constants.STUDENT_OBJECT_INVALID_MSG);
            throw new IllegalArgumentException(Constants.STUDENT_OBJECT_INVALID_MSG);
        }
        try {
            return studentDbManager.assignStudentToGroup(student);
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
            try {
                assignStudentToCourses(student);
            } catch (IllegalArgumentException e) {
                logger.warn(Constants.STUDENT_OBJECT_SKIP_MSG, student, e);
            }
        });
    }

    @Override
    public int assignStudentToCourses(Student student) {
        if (student == null || student.getStudentId() == null || student.getCourseIdList() == null
                || student.getCourseIdList().isEmpty()) {
            logger.warn(Constants.STUDENT_OBJECT_INVALID_MSG);
            throw new IllegalArgumentException(Constants.STUDENT_OBJECT_INVALID_MSG);
        }
        try {
            int[][] rowsAffectedArr = studentDbManager.assignStudentToCourses(student);
            if (rowsAffectedArr != null) {
                return calculateTotalRowsAffected(rowsAffectedArr);
            } else {
                return 0;
            }
        } catch (DataAccessException e) {
            logger.error(Constants.DAO_EXCEPTION, e.getMessage());
            return 0;
        }
    }

    private int calculateTotalRowsAffected(int[][] rowsAffectedArr) {
        int totalRowsAffected = 0;
        for (int[] batch : rowsAffectedArr) {
            for (int count : batch) {
                if (count > 0) {
                    totalRowsAffected += count;
                }
            }
        }
        return totalRowsAffected > 0 ? totalRowsAffected : 0;
    }

    @Override
    public int removeStudentFromCourse(Integer studentId, Integer courseId) {
        if (studentId == null) {
            logger.error(Constants.STUDENT_ID_NULL_MSG);
            throw new IllegalArgumentException(Constants.STUDENT_ID_NULL_MSG);
        }
        if (courseId == null) {
            logger.error(Constants.COURSE_ID_NULL_MSG);
            throw new IllegalArgumentException(Constants.COURSE_ID_NULL_MSG);
        }
        try {
            return studentDbManager.removeStudentFromCourse(studentId, courseId);
        } catch (DataAccessException e) {
            logger.error(Constants.DAO_EXCEPTION, e.getMessage());
            return 0;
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
    public int deleteStudent(Integer studentId) {
        if (studentId == null) {
            logger.error(Constants.STUDENT_ID_NULL_MSG);
            throw new IllegalArgumentException(Constants.STUDENT_ID_NULL_MSG);
        }
        try {
            int rowsAffected = studentDbManager.deleteStudent(studentId);
            if (rowsAffected == 0) {
                throw new IllegalArgumentException(Constants.DELETE_STUDENT_ERROR);
            }
            return rowsAffected;
        } catch (DataAccessException e) {
            logger.error(Constants.DAO_EXCEPTION, e.getMessage());
            throw new IllegalArgumentException(Constants.DELETE_STUDENT_ERROR);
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
    public Student findById(Integer studentId) {
        if (studentId == null) {
            logger.error(Constants.STUDENT_ID_NULL_MSG);
            throw new IllegalArgumentException(Constants.STUDENT_ID_NULL_MSG);
        }
        try {
            List<Student> studentList = studentDbManager.findById(studentId);
            if (studentList != null && !studentList.isEmpty()) {
                return studentList.get(0);
            } else {
                throw new IllegalArgumentException(Constants.FIND_STUDENT_ERROR);
            }
        } catch (DataAccessException e) {
            logger.error(Constants.DAO_EXCEPTION, e.getMessage());
            throw new IllegalArgumentException(Constants.FIND_STUDENT_ERROR);
        }
    }

}
