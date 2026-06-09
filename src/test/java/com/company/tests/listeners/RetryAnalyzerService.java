package com.company.tests.listeners;
import com.appscrip.framework.config.ConfigManager;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;
public class RetryAnalyzerService implements IRetryAnalyzer
{
    private int count = 0;
    @Override
    public boolean retry(ITestResult result)
    {
        int max = Integer.parseInt(ConfigManager.get("test.retry.service"));

        if (count < max)
        {
            count++;
            System.out.println("Retrying "
                    + result.getMethod().getMethodName()
                    + " : attempt " + count);

            return true;
        }

        return false;
    }
}
