package ua.foxminded.zemlianyi.mykyta.school.console.app.database;

import ua.foxminded.zemlianyi.mykyta.formula1reports.filereader.FileReaderServiceImpl;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.sql.Connection;
import java.sql.SQLException;

public class SqlTableCreator {
    DataSource dataSource;
    private static Logger logger = LogManager.getLogger(SqlTableCreator.class);

    public SqlTableCreator(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void executeSqlStatement(List<String> queryList) {
        if (queryList == null) {
            logger.error("query list is null");
            throw new IllegalArgumentException("query list should not be null");
        }
        if (queryList.isEmpty()) {
            logger.warn("DB didn't update - query list is empty");
            return;
        }

        Connection connection = null;
        Statement statement = null;

        try {

            connection = dataSource.getConnection();

            statement = connection.createStatement();

            for (String query : queryList) {
                logger.info("executing statement - {}", query);
                statement.addBatch(query);
            }
            statement.executeBatch();

        } catch (SQLException e) {
            logger.error("There is an error occured when connecting to database - {}: {}, {}", e, connection,
                    statement);
        } finally {
            try {

                if (statement != null) {
                    statement.close();
                }
                if (connection != null) {
                    connection.close();
                }

            } catch (SQLException e) {
                logger.error("Unable to close connection or statement - {}: {}, {}", e, connection, statement);
            }
        }

    }

    public void createTables(File file) {
        FileReaderServiceImpl fileReaderSeviceImpl = new FileReaderServiceImpl();

        List<String> qeryFileConent = fileReaderSeviceImpl.getFileContent(file);

        List<String> queryList = breakQueryFile(qeryFileConent);

        executeSqlStatement(queryList);
    }

    private List<String> breakQueryFile(List<String> queryFileContent) {

        if (queryFileContent == null) {
            logger.error("query file content is null");
            throw new IllegalArgumentException("query file content is null");
        }

        List<String> queryList = new ArrayList<>();
        StringBuilder queryBuilder = new StringBuilder();

        for (String line : queryFileContent) {
            queryBuilder.append(line).append("\n");

            if (line.trim().endsWith(";")) {
                queryList.add(queryBuilder.toString().trim());
                queryBuilder.setLength(0);
            }
        }

        if (queryBuilder.length() > 0) {
            queryList.add(queryBuilder.toString().trim());
        }

        return queryList;
    }
}
