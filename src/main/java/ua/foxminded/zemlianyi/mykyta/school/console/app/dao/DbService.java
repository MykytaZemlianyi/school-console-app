package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.io.File;
import java.util.List;
import org.postgresql.ds.PGSimpleDataSource;

import ua.foxminded.zemlianyi.mykyta.formula1reports.filereader.FileReaderService;
import ua.foxminded.zemlianyi.mykyta.formula1reports.filereader.FileReaderServiceImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.filecontentbreaker.FileContentBreakerImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata.DataGeneratorImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata.DataProviderImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata.RandomIntSupplier;
import ua.foxminded.zemlianyi.mykyta.school.console.app.logic.ResponseService;
import ua.foxmonded.zemlianyi.mykyta.school.console.app.Constants;
import ua.foxminded.zemlianyi.mykyta.school.console.app.logic.DataPreparator;

public class DbService {
    DbManager dbManager;
    FileReaderService fileReaderService;
    StudentDbManager studentDbManager;
    GroupDbManager groupDbManager;
    CourseDbManager courseDbManager;

    public DbService(PGSimpleDataSource dataSource) {
        this.dbManager = new DbManagerImpl(dataSource);
        this.studentDbManager = new StudentDbManagerImpl(dataSource);
        this.groupDbManager = new GroupDbManagerImpl(dataSource);
        this.courseDbManager = new CourseDbManagerImpl(dataSource);

        this.fileReaderService = new FileReaderServiceImpl();
    }

    public void prepareDbBeforeStart() {
        dbManager.executeSqlBatchStatements(getSqlFileContent());
    }

    private List<String> getSqlFileContent() {
        FileContentBreakerImpl fileContentBreakerImpl = new FileContentBreakerImpl();
        File sqlFile = new File(Constants.TABLE_CREATION_SQL_FILE_PATH);
        return fileContentBreakerImpl.breakQueryFile(fileReaderService.getFileContent(sqlFile));
    }

    public void fillDBwithGeneratedData() {
        File firstNamesFile = new File(Constants.FIRST_NAME_FILE_PATH);
        List<String> firstNamesList = fileReaderService.getFileContent(firstNamesFile);
        File lastNamesFile = new File(Constants.LAST_NAME_FILE_PATH);
        List<String> lastNamesList = fileReaderService.getFileContent(lastNamesFile);
        File coursesNamesFile = new File(Constants.COURSES_NAME_FILE_PATH);
        List<String> coursesNamesList = fileReaderService.getFileContent(coursesNamesFile);

        RandomIntSupplier random = new RandomIntSupplier();
        DataGeneratorImpl dataGenerator = new DataGeneratorImpl(random);

        DataProviderImpl dataProvider = new DataProviderImpl(dataGenerator, studentDbManager, groupDbManager,
                courseDbManager);

        dataProvider.generateAndPushToDB(firstNamesList, lastNamesList, coursesNamesList,
                Constants.GROUP_LIST_MAX_CAPACITY, Constants.STUDENT_LIST_MAX_CAPACITY);
    }

    public ResponseService getResponseService() {
        DataPreparator dataPreparator = new DataPreparator();
        return new ResponseService(studentDbManager, groupDbManager, courseDbManager, dataPreparator);
    }

}
