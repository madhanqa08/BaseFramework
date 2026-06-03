package com.appscrip.framework.pages;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
public class LoginPage
{
    WebDriver driver;
    public LoginPage(WebDriver driver)
    {
        this.driver = driver;

    }
    //write you test code here...
    private final By profile_icon = By.xpath("//div[@id='profile_svg_header']");
    private final By sing_popup = By.xpath("//div[@class='mainSigningSection ']");

    public void load_url(String url)
    {
        System.out.println("Page Object Model is Printing");
        driver.get(url);
    }
    public boolean isprofilepresent()
    {
        return  driver.findElement(profile_icon).isDisplayed();
    }
    public boolean ispopupresent()
    {
        return driver.findElement(sing_popup).isDisplayed();
    }

    public LoginPage clickprofileicon()
    {
        driver.findElement(profile_icon).click();
        return this;
    }


}
