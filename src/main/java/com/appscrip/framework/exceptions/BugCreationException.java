package com.appscrip.framework.exceptions;

public class BugCreationException extends RuntimeException
{
    public BugCreationException(String message, Exception e)
    {
        super(message);
    }
}
