package com.napier.devops;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DBConnection
{
    private static final Logger LOGGER =
            Logger.getLogger(DBConnection.class.getName());

    // Use environment variables to support local and Docker connections.
    public Connection connect()
    {
        String host = System.getenv().getOrDefault("DB_HOST", "world-db");
        String port = System.getenv().getOrDefault("DB_PORT", "3306");
        return connect(host + ":" + port, 30000);
    }

    public Connection connect(String location, int delay)
    {
        try
        {
            Class.forName("com.mysql.cj.jdbc.Driver");
        }
        catch (ClassNotFoundException e)
        {
            LOGGER.log(Level.SEVERE, "Could not load SQL driver", e);
            System.exit(-1);
        }

        // Allow time for the database to start.
        int retries = 10;
        for (int i = 0; i < retries; ++i)
        {
            LOGGER.info("Connecting to database...");
            try
            {
                Thread.sleep(delay);
                return DriverManager.getConnection(
                        "jdbc:mysql://" + location + "/world?useSSL=false&allowPublicKeyRetrieval=true",
                        "root",
                        "example");
            }
            catch (SQLException sqle)
            {
                if (LOGGER.isLoggable(Level.WARNING))
                {
                    LOGGER.log(Level.WARNING,
                            "Failed to connect to database attempt " + (i + 1), sqle);
                }
            }
            catch (InterruptedException ie)
            {
                LOGGER.log(Level.WARNING, "Database connection interrupted", ie);
                Thread.currentThread().interrupt();
                return null;
            }
        }
        return null;
    }

    // Only close the connection if one was established.
    public void disconnect(Connection con)
    {
        if (con != null)
        {
            try
            {
                con.close();
            }
            catch (Exception e)
            {
                LOGGER.log(Level.WARNING, "Error closing connection to database", e);
            }
        }
    }
}