package ua.foxminded.zemlianyi.mykyta.school.console.app.logic;

import java.io.File;
import java.util.List;

import org.springframework.stereotype.Component;

import ua.foxminded.zemlianyi.mykyta.formula1reports.filereader.FileReaderService;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.CourseDbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.DbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.GroupDbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.StudentDbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.fileoperators.FileContentBreaker;
import ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata.DataProviderImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Component
public class DbService {
    DbManager dbManager;
    FileReaderService fileReaderService;
    StudentDbManager studentDbManager;
    GroupDbManager groupDbManager;
    CourseDbManager courseDbManager;

    FileContentBreaker fileContentBreakerImpl;
    DataProviderImpl dataProvider;

    public DbService(FileReaderService fileReaderService, FileContentBreaker fileContentBreakerImpl,
            DbManager dbManager, DataProviderImpl dataProvider) {
        this.fileReaderService = fileReaderService;
        this.fileContentBreakerImpl = fileContentBreakerImpl;
        this.dbManager = dbManager;
        this.dataProvider = dataProvider;
    }

    public void prepareDbBeforeStart() {
        dbManager.executeSqlBatchStatements(getSqlFileContent());
    }

    public void fillDBwithGeneratedData() {
        File firstNamesFile = new File(Constants.FIRST_NAME_FILE_PATH);
        List<String> firstNamesList = fileReaderService.getFileContent(firstNamesFile);
        File lastNamesFile = new File(Constants.LAST_NAME_FILE_PATH);
        List<String> lastNamesList = fileReaderService.getFileContent(lastNamesFile);
        File coursesNamesFile = new File(Constants.COURSES_NAME_FILE_PATH);
        List<String> coursesNamesList = fileReaderService.getFileContent(coursesNamesFile);

        dataProvider.generateAndPushToDB(firstNamesList, lastNamesList, coursesNamesList,
                Constants.GROUP_LIST_MAX_CAPACITY, Constants.STUDENT_LIST_MAX_CAPACITY);
    }

    public boolean isEmpty() {
        return (dbManager.getRowCount() == 0);
    }

    private List<String> getSqlFileContent() {

        File sqlFile = new File(Constants.TABLE_CREATION_SQL_FILE_PATH);
        return fileContentBreakerImpl.breakQueryFile(fileReaderService.getFileContent(sqlFile));
    }

}
