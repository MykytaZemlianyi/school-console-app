package ua.foxminded.zemlianyi.mykyta.school.console.app.database;

import java.sql.Statement;
import java.util.List;

import javax.sql.DataSource;
import org.postgresql.ds.PGSimpleDataSource;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class SqlTableCreator {
    DataSource dataSource;

    public SqlTableCreator(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void createTables(List<String> queryList) {
        if (queryList == null) {
            throw new IllegalArgumentException("query list should not be null");
        }

        Connection connection = null;
        Statement statement = null;

        try {

            connection = dataSource.getConnection();

            statement = connection.createStatement();

            for (String query : queryList) {
                statement.addBatch(query);
            }
            statement.executeBatch();

        } catch (SQLException e) {
            // TODO handle exception
            e.printStackTrace();
        } finally {
            try {

                if (statement != null) {
                    statement.close();
                }
                if (connection != null) {
                    connection.close();
                }

            } catch (SQLException e) {
                // TODO: handle exception
                e.printStackTrace();
            }
        }

    }
}
