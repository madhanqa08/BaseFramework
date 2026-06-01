package com.appscrip.framework.logging;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LoggerManager
{
    private LoggerManager()
    {
        // Prevent object creation
    }

    public static Logger getLogger(Class<?> clazz)
    {
        return LogManager.getLogger(clazz);
    }
}