package ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao;

import org.springframework.stereotype.Service;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.CourseDao;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.GroupDao;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.StudentDao;

@Service
public class DbManager {
    private StudentDao studentDao;
    private GroupDao groupDao;
    private CourseDao courseDao;

    public DbManager(StudentDao studentDao, GroupDao groupDao, CourseDao courseDao) {
        this.studentDao = studentDao;
        this.groupDao = groupDao;
        this.courseDao = courseDao;
    }

    public long getRowCount() {
        return studentDao.count() + groupDao.count() + courseDao.count();
    }
}
