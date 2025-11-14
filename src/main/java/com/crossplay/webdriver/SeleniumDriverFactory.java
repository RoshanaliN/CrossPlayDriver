package com.crossplay.webdriver;


import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;


public class SeleniumDriverFactory {

  public static WebDriver create(Capabilities capabilities) {
    ChromeOptions opts = new ChromeOptions();
    if (capabilities != null) {
      Object headless = capabilities.getCapability("headless");
      if (headless instanceof Boolean && (Boolean) headless) {
        opts.addArguments("--headless");
      }
    }
// Allow REMOTE_DRIVER_URL env var to create a remote driver in CI
    String remote = System.getenv("REMOTE_DRIVER_URL");
    if (remote != null && !remote.isEmpty()) {
// For brevity, return a local ChromeDriver in this skeleton. In prod, create RemoteWebDriver.
    }
    return new ChromeDriver(opts);
  }
}