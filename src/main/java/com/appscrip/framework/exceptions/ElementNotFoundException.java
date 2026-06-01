package com.appscrip.framework.exceptions;

public class ElementNotFoundException extends RuntimeException
{
    public ElementNotFoundException(String message)
    {
        super(message);
    }
}