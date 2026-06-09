package com.company.tests.listeners;
import com.appscrip.framework.bugmanager.Manager;
import com.appscrip.framework.reporting.ExtentManager;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.company.tests.base.BaseTest;
import com.company.tests.base.Screenshoot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import java.io.IOException;
public class TestListener extends Screenshoot implements ITestListener
{
    ExtentReports reports = ExtentManager.getreport();
    ThreadLocal<ExtentTest> thread = new ThreadLocal<>();

    @Override
    public void onTestStart(ITestResult result)
    {
        ExtentTest test = reports.createTest(result.getMethod().getMethodName());
        thread.set(test);
    }
    @Override
    public void onTestSuccess(ITestResult result)
    {
        thread.get().log(Status.PASS,result.getMethod().getMethodName()+" Passed✅");
    }


    @Override
    public void onTestFailure(ITestResult result)
    {
        thread.get().log(Status.FAIL,result.getMethod().getMethodName()+" Failed❌");
        thread.get().log(Status.FAIL,result.getThrowable());

        Throwable throwable = result.getThrowable();
        String actualError = "";
        if (throwable != null)
        {
            actualError = throwable.toString();
        }
        try
        {
            WebDriver driver = ((BaseTest) result.getInstance()).getDriver();
            String path = takeScreenshoot(result.getMethod().getMethodName(),driver);
            thread.get().addScreenCaptureFromPath(path);
            Manager.managebug(result.getMethod().getMethodName(),actualError,path);
        }
        catch (IOException e)
        {
            e.printStackTrace();
        }
        catch (Exception e)
        {
            e.printStackTrace();
            thread.get().log(Status.WARNING,
                    "Bug logging failed : " + e.getMessage());
        }
    }

    @Override
    public void onFinish(ITestContext context)
    {
        reports.flush();
    }
}
