package com.vansh.notify;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.vansh.worker.JobWorker;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.postgresql.PGConnection;
import org.postgresql.PGNotification;

import jakarta.annotation.PostConstruct;

@Component
public class PgNotifyListener {

	private static final Logger logger = LogManager.getLogger(PgNotifyListener.class);
	@Autowired
    private DataSource dataSource;
	@Autowired
    private JobWorker jobWorker;
 
    @PostConstruct
    public void startListening() {
        Thread listener = new Thread(this::listenLoop, "pg-notify-listener");
        listener.setDaemon(true);
        listener.start();
    }
 
    private void listenLoop() {
        while (!Thread.currentThread().isInterrupted()) {
            try (Connection conn = dataSource.getConnection()) {
                PGConnection pgConn = conn.unwrap(PGConnection.class);
 
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("LISTEN new_job");
                }
                
                while (!Thread.currentThread().isInterrupted()) {
                    PGNotification[] notifications = pgConn.getNotifications(5000);
                    if (notifications != null && notifications.length > 0) {
                        logger.debug("Received {} notification(s) — waking worker", notifications.length);
                        jobWorker.onNotification();
                    }
                }
 
            } catch (SQLException e) {
            	if (Thread.currentThread().isInterrupted()) {
                    logger.info("LISTEN connection closed gracefully via application shutdown.");
                    break;
                }
                logger.error("LISTEN connection dropped: {}. Reconnecting in 3s...", e.getMessage());
                try { Thread.sleep(3000); } catch (InterruptedException ie) { break; }
            }
        }
    }

	
}
