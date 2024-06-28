package ua.foxmonded.zemlianyi.mykyta.school.console.app;

import java.io.File;

import org.postgresql.ds.PGSimpleDataSource;

import ua.foxminded.zemlianyi.mykyta.school.console.app.database.Constants;
import ua.foxminded.zemlianyi.mykyta.school.console.app.database.SqlTableCreator;

public class Main {
    public static void main(String[] args) {
        PGSimpleDataSource dataSource = new PGSimpleDataSource();
        dataSource.setURL(Constants.JDBC_URL);
        dataSource.setUser(Constants.USERNAME);
        dataSource.setPassword(Constants.PASSWORD);
        File sqlFile = new File(Constants.TABLE_CREATION_SQL_FILE_PATH);
        SqlTableCreator sqlTableCreator = new SqlTableCreator(dataSource);
        sqlTableCreator.createTables(sqlFile);
    }
}
