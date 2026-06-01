package com.appscrip.framework.exceptions;

public class ApiRequestException extends RuntimeException
{
    public ApiRequestException(String message)
    {
        super(message);
    }
}