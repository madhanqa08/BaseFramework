package com.appscrip.framework.exceptions;

public class RetryLimitExceededException extends RuntimeException
{
    public RetryLimitExceededException(String message)
    {
        super(message);
    }
}