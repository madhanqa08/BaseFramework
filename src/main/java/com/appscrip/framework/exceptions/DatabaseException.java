package com.appscrip.framework.exceptions;

public class DatabaseException extends RuntimeException
{
    public DatabaseException(String message)
    {
        super(message);
        // throw new DatabaseException("Connection failed");
    }
}