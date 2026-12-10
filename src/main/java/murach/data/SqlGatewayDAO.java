package murach.data;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import murach.util.SQLUtil;
import murach.util.ConnectionPool;

public class SqlGatewayDAO {

    public static String executeSql(String sqlStatement) {
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();

        if (connection == null) {
            return "<p>Error: Unable to connect to the database.</p>";
        }

        String sqlResult = "";
        try (Statement statement = connection.createStatement()) {
            sqlStatement = sqlStatement.trim();
            if (sqlStatement.length() >= 6) {
                String sqlType = sqlStatement.substring(0, 6);
                if (sqlType.equalsIgnoreCase("select")) {
                    try (ResultSet resultSet = statement.executeQuery(sqlStatement)) {
                        sqlResult = SQLUtil.getHtmlTable(resultSet);
                    }
                } else {
                    int i = statement.executeUpdate(sqlStatement);
                    if (i == 0) {
                        sqlResult = "<p>The statement executed successfully.</p>";
                    } else {
                        sqlResult = "<p>The statement executed successfully.<br>"
                                + i + " row(s) affected.</p>";
                    }
                }
            }
        } catch (SQLException e) {
            sqlResult = "<p>Error executing the SQL statement: <br>"
                    + e.getMessage() + "</p>";
        } finally {
            pool.freeConnection(connection);
        }

        return sqlResult;
    }
}