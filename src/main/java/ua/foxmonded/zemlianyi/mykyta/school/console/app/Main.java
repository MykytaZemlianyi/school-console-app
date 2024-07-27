package ua.foxmonded.zemlianyi.mykyta.school.console.app;

import java.io.File;
import java.util.Arrays;
import java.util.List;

import org.postgresql.ds.PGSimpleDataSource;

import ua.foxminded.zemlianyi.mykyta.formula1reports.filereader.FileReaderServiceImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.Constants;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.DbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;
import ua.foxminded.zemlianyi.mykyta.school.console.app.filecontentbreaker.FileContentBreaker;
import ua.foxminded.zemlianyi.mykyta.school.console.app.filecontentbreaker.FileContentBreakerImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata.DataGeneratorImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata.DataProviderImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata.RandomIntSupplier;

public class Main {
    public static void main(String[] args) {

        PGSimpleDataSource dataSource = new PGSimpleDataSource();
        dataSource.setURL(Constants.JDBC_URL);
        dataSource.setUser(Constants.USERNAME);
        dataSource.setPassword(Constants.PASSWORD);

        DbManager dbManager = new DbManager(dataSource);

        FileReaderServiceImpl fileReaderService = new FileReaderServiceImpl();
        File sqlFile = new File(Constants.TABLE_CREATION_SQL_FILE_PATH);

        FileContentBreaker fileContentBreakerImpl = new FileContentBreakerImpl();
        List<String> sqlFileContent = fileContentBreakerImpl.breakQueryFile(fileReaderService.getFileContent(sqlFile));

        dbManager.executeSqlBatchStatements(sqlFileContent);

        RandomIntSupplier random = new RandomIntSupplier();
        DataGeneratorImpl dataGenerator = new DataGeneratorImpl(random);

        File firstNamesFile = new File(Constants.FIRST_NAME_FILE_PATH);
        List<String> firstNamesList = fileReaderService.getFileContent(firstNamesFile);
        File lastNamesFile = new File(Constants.LAST_NAME_FILE_PATH);
        List<String> lastNamesList = fileReaderService.getFileContent(lastNamesFile);
        File coursesNamesFile = new File(Constants.COURSES_NAME_FILE_PATH);
        List<String> coursesNamesList = fileReaderService.getFileContent(coursesNamesFile);

        DataProviderImpl dataProvider = new DataProviderImpl(dataGenerator, dbManager);

        dataProvider.generateAndPushToDB(firstNamesList, lastNamesList, coursesNamesList,
                Constants.GROUP_LIST_MAX_CAPACITY, Constants.STUDENT_LIST_MAX_CAPACITY);

        List<Group> groupList = dbManager.findGroupsWithStudentCount(24);
        for (int i = 0; i < groupList.size(); i++) {
            Group group = groupList.get(i);
            System.out.println(i + " | " + group.getName() + " | " + group.getStudentCount());
        }

        List<Student> studentList = dbManager.findStudentsByGroupName(groupList.get(0).getName());
        for (int i = 0; i < studentList.size(); i++) {
            Student student = studentList.get(i);
            System.out.println(i + " | " + student.getFirstName() + " | " + student.getLastName());
        }

        Student newStudent = new Student();

        newStudent.setFirstName("Mykyta");
        newStudent.setLastName("Zemlianyi");
        newStudent.setGroupId(1);
        newStudent.setCourseIdList(Arrays.asList(2, 4, 6));

        dbManager.addNewStudent(newStudent);
        dbManager.assignStudentToCourses(newStudent);
        dbManager.removeStudentFromCourse(201, 4);
    }
}
