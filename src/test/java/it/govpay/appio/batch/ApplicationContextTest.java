package it.govpay.appio.batch;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import it.govpay.common.configurazione.service.ConfigurazioneService;
import it.govpay.common.logging.level.DynamicLogLevelService;
import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import com.zaxxer.hikari.HikariDataSource;

/**
 * Avvio del contesto su H2 in memoria: verifica che la configurazione comune di
 * govpay-common sia caricata e che i livelli di log letti dalla tabella
 * configurazione ({@code govpay.logging.livelli-dinamici.*}) siano attivi.
 */
@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:appiobatch;DB_CLOSE_DELAY=-1",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.jpa.hibernate.ddl-auto=create-drop"
})
class ApplicationContextTest {

	@Autowired
	private ApplicationContext context;

	@Test
	void livelliDiLogDinamiciAttivi() {
		assertNotNull(this.context.getBean(ConfigurazioneService.class));
		assertNotNull(this.context.getBean(DynamicLogLevelService.class));
	}

    @Autowired
    private DataSource dataSource;

    /**
     * #13: il pool usa READ_COMMITTED come il core GovPay, non il default del database.
     */
    @Test
    void isolamentoReadCommitted() throws SQLException {
        assertEquals("TRANSACTION_READ_COMMITTED", dataSource.unwrap(HikariDataSource.class).getTransactionIsolation());
        try (Connection connection = dataSource.getConnection()) {
            assertEquals(Connection.TRANSACTION_READ_COMMITTED, connection.getTransactionIsolation());
        }
    }
}
