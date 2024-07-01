package ua.foxmonded.zemlianyi.mykyta.school.console.app;

import java.io.File;
import java.util.List;

import org.postgresql.ds.PGSimpleDataSource;

import ua.foxminded.zemlianyi.mykyta.formula1reports.filereader.FileReaderServiceImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.database.Constants;
import ua.foxminded.zemlianyi.mykyta.school.console.app.database.SqlTableCreator;
import ua.foxminded.zemlianyi.mykyta.school.console.app.filecontentbreaker.FileContentBreaker;
import ua.foxminded.zemlianyi.mykyta.school.console.app.filecontentbreaker.FileContentBreakerImpl;

public class Main {
    public static void main(String[] args) {

        PGSimpleDataSource dataSource = new PGSimpleDataSource();
        dataSource.setURL(Constants.JDBC_URL);
        dataSource.setUser(Constants.USERNAME);
        dataSource.setPassword(Constants.PASSWORD);

        FileReaderServiceImpl fileReaderService = new FileReaderServiceImpl();
        File sqlFile = new File(Constants.TABLE_CREATION_SQL_FILE_PATH);
        SqlTableCreator sqlTableCreator = new SqlTableCreator(dataSource);

        FileContentBreaker fileContentBreakerImpl = new FileContentBreakerImpl();
        List<String> sqlFileContent = fileContentBreakerImpl.breakQueryFile(fileReaderService.getFileContent(sqlFile));
        sqlTableCreator.executeSqlStatement(sqlFileContent);

    }
}
