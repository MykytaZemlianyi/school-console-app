package ua.foxminded.zemlianyi.mykyta.school.console.app.logic;

import java.io.File;
import java.util.List;

import org.springframework.stereotype.Service;

import ua.foxminded.zemlianyi.mykyta.formula1reports.filereader.FileReaderService;
import ua.foxminded.zemlianyi.mykyta.school.console.app.fileoperators.FileContentBreaker;
import ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata.DataProviderImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;
import ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao.DbManager;

@Service
public class DbService {
    FileReaderService fileReaderService;

    FileContentBreaker fileContentBreakerImpl;
    DataProviderImpl dataProvider;
    DbManager dbManager;

    public DbService(FileReaderService fileReaderService, FileContentBreaker fileContentBreakerImpl,
            DataProviderImpl dataProvider, DbManager dbManager) {
        this.fileReaderService = fileReaderService;
        this.fileContentBreakerImpl = fileContentBreakerImpl;
        this.dataProvider = dataProvider;
        this.dbManager = dbManager;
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
}
