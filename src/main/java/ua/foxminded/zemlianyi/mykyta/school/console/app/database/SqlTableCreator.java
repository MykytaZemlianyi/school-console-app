package ua.foxminded.zemlianyi.mykyta.school.console.app.database;

import java.sql.Statement;
import java.util.List;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class SqlTableCreator {

    public void createTables(List<String> queryList) {
        Connection connection = null;
        Statement statement = null;

        try {
            connection = DriverManager.getConnection(Constants.JDBC_URL, Constants.USERNAME, Constants.PASSWORD);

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
