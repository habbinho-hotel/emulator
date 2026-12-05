package polaris.database.migration;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;

class MigrationRunnerConfigurationTest {

    @Test
    void allowsLateVersionedMigrationsFromMergedBranches() throws SQLException {
        DataSource dataSource = mock(DataSource.class);
        Connection connection = mock(Connection.class);
        PreparedStatement tableQuery = mock(PreparedStatement.class);
        ResultSet noHistoryTable = mock(ResultSet.class);
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(tableQuery);
        when(tableQuery.executeQuery()).thenReturn(noHistoryTable);
        when(noHistoryTable.next()).thenReturn(true);

        assertTrue(MigrationRunner.flyway(dataSource).getConfiguration().isOutOfOrder());
    }
}
