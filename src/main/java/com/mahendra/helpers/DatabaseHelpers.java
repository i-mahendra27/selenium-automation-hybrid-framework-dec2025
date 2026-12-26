package com.mahendra.helpers;

import com.mahendra.exceptions.FrameworkException;
import com.mahendra.utils.LogUtils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DatabaseHelpers {
    public DatabaseHelpers() {
        super();
    }

    public static Connection getMySQLConnection(String hostName, String dbName, String userName, String password) throws SQLException {

        String connectionURL = "jdbc:mysql://" + hostName + ":3306/" + dbName;

        Connection conn = DriverManager.getConnection(connectionURL, userName, password);

        return conn;
    }

    /**
     * Opens a connection using the DB settings from the config files.
     */
    public static Connection getConnection() throws SQLException {
        return getMySQLConnection(
                PropertiesHelpers.getValue("DB_HOST"),
                PropertiesHelpers.getValue("DB_NAME"),
                PropertiesHelpers.getValue("DB_USER"),
                PropertiesHelpers.getValue("DB_PASSWORD"));
    }

    /**
     * Runs the given query and returns the first column of the first row.
     *
     * <p>The query is executed through a {@link PreparedStatement} so that values coming from the
     * application or the test data can be bound as parameters instead of being concatenated into
     * the SQL string.</p>
     *
     * @param query       SQL statement, may contain {@code ?} placeholders
     * @param parameters  values bound to the placeholders, in order of appearance
     * @return the first column of the first row, or {@code null} when there is no row
     */
    public static String getSingleValue(String query, Object... parameters) {
        try (Connection conn = getConnection();
             PreparedStatement statement = conn.prepareStatement(query)) {
            bindParameters(statement, parameters);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        } catch (SQLException e) {
            LogUtils.error("Cannot execute query: " + query, e);
            return null;
        }
    }

    /**
     * Counts the rows returned by the given query.
     *
     * <p>Use a query that returns a single numeric value, for example
     * {@code SELECT COUNT(*) FROM oc_customer WHERE email = ?}.</p>
     *
     * @param query       SQL statement, may contain {@code ?} placeholders
     * @param parameters  values bound to the placeholders, in order of appearance
     * @return the numeric value returned by the query, or {@code 0} when it cannot be parsed
     */
    public static int getRowCount(String query, Object... parameters) {
        String value = getSingleValue(query, parameters);
        if (value == null) {
            return 0;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Runs an INSERT / UPDATE / DELETE statement.
     *
     * <p>Use it for statements that change data, for example to switch a store setting on and
     * off again. The values are bound through a {@link PreparedStatement} as well.</p>
     *
     * @param query       SQL statement, may contain {@code ?} placeholders
     * @param parameters  values bound to the placeholders, in order of appearance
     * @return the number of affected rows, or {@code 0} when the statement cannot be executed
     */
    public static int executeUpdate(String query, Object... parameters) {
        try (Connection conn = getConnection();
             PreparedStatement statement = conn.prepareStatement(query)) {
            bindParameters(statement, parameters);
            return statement.executeUpdate();
        } catch (SQLException e) {
            LogUtils.error("Cannot execute update: " + query, e);
            return 0;
        }
    }

    /**
     * Runs the given query and returns all rows of the result set.
     *
     * <p>The query is executed through a {@link PreparedStatement} so that values coming from
     * the application or the test data can be bound as parameters instead of being concatenated
     * into the SQL string. Every row is returned as a map, the name of a column is the key of
     * its value.</p>
     *
     * @param query       SQL statement, may contain {@code ?} placeholders
     * @param parameters  values bound to the placeholders, in order of appearance
     * @return the rows of the result set, an empty list when the query returns no row
     */
    public static List<Map<String, Object>> getRows(String query, Object... parameters) {
        List<Map<String, Object>> rows = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement statement = conn.prepareStatement(query)) {
            bindParameters(statement, parameters);
            try (ResultSet rs = statement.executeQuery()) {
                ResultSetMetaData metaData = rs.getMetaData();
                int columnCount = metaData.getColumnCount();

                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 1; i <= columnCount; i++) {
                        row.put(metaData.getColumnLabel(i), rs.getObject(i));
                    }
                    rows.add(row);
                }
            }
        } catch (SQLException e) {
            LogUtils.error("Cannot execute query: " + query, e);
        }

        return rows;
    }

    /**
     * Builds a table name using the configured table prefix.
     *
     * <p>The prefix comes from {@code DB_TABLE_PREFIX} in the config files, so the tests do not
     * hard-code the schema prefix of the application under test.</p>
     *
     * @param tableName table name without the prefix, for example {@code customer}
     * @return the prefixed table name, for example {@code oc_customer}
     */
    public static String getTableName(String tableName) {
        if (tableName == null || tableName.isBlank()) {
            throw new FrameworkException("The table name must not be null or blank.");
        }

        String prefix = PropertiesHelpers.getValue("DB_TABLE_PREFIX");
        if (prefix == null) {
            prefix = "";
        }

        return prefix.trim() + tableName.trim();
    }

    /**
     * Binds the given values to the placeholders of the prepared statement.
     */
    private static void bindParameters(PreparedStatement statement, Object... parameters) throws SQLException {
        if (parameters == null) {
            return;
        }
        for (int i = 0; i < parameters.length; i++) {
            statement.setObject(i + 1, parameters[i]);
        }
    }
}
