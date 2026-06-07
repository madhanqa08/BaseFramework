package com.appscrip.framework.config;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
public class ConfigManager
{
    private static final Properties properties = new Properties();
    static
    {
        try
        {
            InputStream inputStream = ConfigManager.class.getClassLoader().getResourceAsStream("config.properties");
            properties.load(inputStream);
        }
        catch (IOException e)
        {
            throw new RuntimeException("Unable to load config.properties file", e);
        }
    }

    public static String get(String key)
    {

        String value = properties.getProperty(key);

        if (value == null)
        {
            value = System.getenv(key);
        }
        return value;
    }

    public static boolean getBoolean(String key)
    {
        String value = properties.getProperty(key);

        if (value == null)
        {
            value = System.getenv(key);
        }
        if (value == null)
        {
            throw new RuntimeException("Missing configuration: " + key);
        }
        return Boolean.parseBoolean(value.trim());
    }

    public static int getInt(String key)
    {
        String value = properties.getProperty(key);

        if (value == null)
        {
            value = System.getenv(key);
        }
        if (value == null)
        {
            throw new RuntimeException("Missing configuration: " + key);
        }
        return Integer.parseInt(value.trim());
    }
}
