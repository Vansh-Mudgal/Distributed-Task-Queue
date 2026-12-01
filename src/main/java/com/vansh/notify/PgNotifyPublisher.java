package com.vansh.notify;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import javax.sql.DataSource;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


@Component
public class PgNotifyPublisher {

	@Autowired
    private DataSource dataSource;
	private static final Logger logger = LogManager.getLogger(PgNotifyPublisher.class);
    
    public void notify(String channel, String payload) {
        try (Connection conn = dataSource.getConnection()) {
            try (PreparedStatement stmt = conn.prepareStatement("SELECT pg_notify(?, ?)")) {
                stmt.setString(1, channel);
                stmt.setString(2, payload);
                stmt.execute();
            }
        } catch (SQLException e) {
            logger.warn("pg_notify failed for channel '{}': {}", channel, e.getMessage());
        }
    }

	
}
