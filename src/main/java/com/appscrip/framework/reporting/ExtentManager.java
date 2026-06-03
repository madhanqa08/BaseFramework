package com.appscrip.framework.reporting;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
public class ExtentManager
{
    public static ExtentReports getreport()
    {
        String path = System.getProperty("user.dir")+"//reports/index.html";
        ExtentSparkReporter reporter = new ExtentSparkReporter(path);
        reporter.config().setReportName("YOUR_NAME");
        reporter.config().setTheme(Theme.DARK);
        reporter.config().setDocumentTitle("PROJECT_NAME");
        ExtentReports extendReports = new ExtentReports();
        extendReports.attachReporter(reporter);
        extendReports.setSystemInfo("DESIGNATION","YOUR_NAME");
        return extendReports;
    }
}
