package com.crossplay.webdriver;


import com.crossplay.webdriver.adapters.PlaywrightNavigation;
import com.crossplay.webdriver.adapters.PlaywrightOptions;
import com.microsoft.playwright.Locator;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.openqa.selenium.By;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.devtools.DevTools;


public class CrossPlayDriver implements WebDriver, JavascriptExecutor, TakesScreenshot {

  private final boolean useSeleniumFallback;
  private final PlaywrightEngine playwrightEngine;
  private final WebDriver seleniumDriver;


  public CrossPlayDriver() {
    this(false, null);
  }

  public CrossPlayDriver(boolean useSeleniumFallback, Capabilities capabilities) {
    this.useSeleniumFallback = useSeleniumFallback;
    if (useSeleniumFallback) {
      this.playwrightEngine = null;
      this.seleniumDriver = SeleniumDriverFactory.create(capabilities);
    } else {
      this.playwrightEngine = new PlaywrightEngine(capabilities);
      this.seleniumDriver = null;
    }
  }


  @Override
  public void get(String url) {
    if (useSeleniumFallback) {
      seleniumDriver.get(url);
      return;
    }
    playwrightEngine.navigate(url);
  }

  @Override
  public String getCurrentUrl() {
    return useSeleniumFallback ? seleniumDriver.getCurrentUrl() : playwrightEngine.getCurrentUrl();
  }

  @Override
  public String getTitle() {
    return useSeleniumFallback ? seleniumDriver.getTitle() : playwrightEngine.getTitle();
  }

  @Override
  public List<WebElement> findElements(By by) {
    return useSeleniumFallback ? seleniumDriver.findElements(by)
        : playwrightEngine.findElements(by);
  }

  @Override
  public WebElement findElement(By by) {
    return useSeleniumFallback ? seleniumDriver.findElement(by) : playwrightEngine.findElement(by);
  }

  @Override
  public String getPageSource() {
    return useSeleniumFallback ? seleniumDriver.getPageSource() : playwrightEngine.getPageSource();
  }

  @Override
  public void close() {
    if (useSeleniumFallback) {
      seleniumDriver.close();
      return;
    }
    playwrightEngine.closePage();
  }

  @Override
  public void quit() {
    if (useSeleniumFallback) {
      seleniumDriver.quit();
      return;
    }
    playwrightEngine.closeBrowser();
  }

  @Override
  public Set<String> getWindowHandles() {
    return useSeleniumFallback ? seleniumDriver.getWindowHandles()
        : playwrightEngine.getWindowHandles();
  }

  @Override
  public String getWindowHandle() {
    return useSeleniumFallback ? seleniumDriver.getWindowHandle()
        : playwrightEngine.getWindowHandle();
  }

  @Override
  public TargetLocator switchTo() {
    return useSeleniumFallback ? seleniumDriver.switchTo() : playwrightEngine.switchTo();
  }

  @Override
  public Navigation navigate() {
    return useSeleniumFallback ? seleniumDriver.navigate()
        : new PlaywrightNavigation(playwrightEngine);
  }

  @Override
  public Options manage() {
    if (useSeleniumFallback) {
      return seleniumDriver.manage();
    } else {
      return new PlaywrightOptions(playwrightEngine);
    }
  }


  // JS
  @Override
  public Object executeScript(String script, Object... args) {
    return useSeleniumFallback ? ((JavascriptExecutor) seleniumDriver).executeScript(script, args)
        : playwrightEngine.executeScript(script, args);
  }

  @Override
  public Object executeAsyncScript(String script, Object... args) {
    return useSeleniumFallback ? ((JavascriptExecutor) seleniumDriver).executeAsyncScript(script,
        args) : playwrightEngine.executeAsyncScript(script, args);
  }


  // Screenshot
  @Override
  public <X> X getScreenshotAs(OutputType<X> target) throws WebDriverException {
    if (useSeleniumFallback) {
      return ((TakesScreenshot) seleniumDriver).getScreenshotAs(target);
    }
    byte[] data = playwrightEngine.screenshot();
    return target.convertFromPngBytes(data);
  }

  public CrossPlayWebDriverWait wait(Duration timeout) {
    return new CrossPlayWebDriverWait(this, timeout);
  }


  public boolean isUseSeleniumFallback() {
    return useSeleniumFallback;
  }

  public PlaywrightEngine getPlaywrightEngine() {
    return playwrightEngine;
  }

  // CrossPlayDriver.java
  public boolean isElementVisible(By locator) {
    if (useSeleniumFallback) {
      List<WebElement> els = seleniumDriver.findElements(locator);
      return !els.isEmpty() && els.get(0).isDisplayed();
    } else {
      Locator loc = playwrightEngine.getActivePage().locator(selector(locator));
      return loc.count() > 0 && loc.first().isVisible();
    }
  }

  public boolean isElementInvisible(By locator) {
    if (useSeleniumFallback) {
      List<WebElement> els = seleniumDriver.findElements(locator);
      return els.isEmpty() || !els.get(0).isDisplayed();
    } else {
      Locator loc = playwrightEngine.getActivePage().locator(selector(locator));
      return loc.count() == 0 || !loc.first().isVisible();
    }
  }

  public boolean isElementEnabled(By locator) {
    if (useSeleniumFallback) {
      return seleniumDriver.findElement(locator).isEnabled();
    } else {
      Locator loc = playwrightEngine.getActivePage().locator(selector(locator));
      return loc.first().isEnabled();
    }
  }

  public String getElementText(By locator) {
    if (useSeleniumFallback) {
      return seleniumDriver.findElement(locator).getText();
    } else {
      Locator loc = playwrightEngine.getActivePage().locator(selector(locator));
      return loc.first().innerText();
    }
  }

  public String getElementAttribute(By locator, String attribute) {
    if (useSeleniumFallback) {
      return seleniumDriver.findElement(locator).getAttribute(attribute);
    } else {
      Locator loc = playwrightEngine.getActivePage().locator(selector(locator));
      return loc.first().getAttribute(attribute);
    }
  }

  public boolean isElementSelected(By locator) {
    if (useSeleniumFallback) {
      WebElement el = seleniumDriver.findElement(locator);
      return el.isSelected() || "true".equals(el.getAttribute("selected"));
    } else {
      Locator loc = playwrightEngine.getActivePage().locator(selector(locator));
      return loc.first().isChecked() || "true".equals(loc.first().getAttribute("selected"));
    }
  }

  public int countElements(By locator) {
    if (useSeleniumFallback) {
      return seleniumDriver.findElements(locator).size();
    } else {
      Locator loc = playwrightEngine.getActivePage().locator(selector(locator));
      return loc.count();
    }
  }

  // Utility to convert Selenium By to Playwright selector
  private String selector(By by) {
    String s = by.toString();
    if (s.startsWith("By.cssSelector: ")) {
      return s.replace("By.cssSelector: ", "");
    }
    if (s.startsWith("By.id: ")) {
      return "#" + s.replace("By.id: ", "");
    }
    if (s.startsWith("By.className: ")) {
      return "." + s.replace("By.className: ", "");
    }
    if (s.startsWith("By.xpath: ")) {
      return s.replace("By.xpath: ", "");
    }
    throw new UnsupportedOperationException("Unsupported locator: " + by);
  }

  public void emulateDevice(int width, int height, double scaleFactor, boolean isMobile,
      boolean hasTouch, int orientation) {
    if (useSeleniumFallback) {
      emulateDeviceSelenium(width, height, scaleFactor, isMobile);
    } else {
      // Playwright
      // Note: orientation can be handled by rotating width/height if needed
    }
  }

  public void emulateDeviceSelenium(int width, int height, double deviceScaleFactor,
      boolean isMobile) {
    try {
      // Get ChromeDriver and DevTools
      ChromeDriver chromeDriver = (ChromeDriver) seleniumDriver;
      DevTools devTools = chromeDriver.getDevTools();
      devTools.createSession();

      // Load Emulation class dynamically
      Class<?> emulationClass = Class.forName(
          "org.openqa.selenium.devtools.v109.emulation.Emulation");

      // Get the setDeviceMetricsOverride method
      java.lang.reflect.Method setMetrics = emulationClass.getMethod(
          "setDeviceMetricsOverride",
          int.class, int.class, double.class, boolean.class,
          Optional.class, Optional.class, Optional.class, Optional.class,
          Optional.class, Optional.class, Optional.class, Optional.class,
          Optional.class, Optional.class
      );

      // Invoke dynamically
      setMetrics.invoke(null, width, height, deviceScaleFactor, isMobile,
          Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
          Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
          Optional.empty(), Optional.empty()
      );

    } catch (ClassNotFoundException e) {
      System.err.println("Selenium Emulation class not found. Device emulation not available.");
    } catch (Exception e) {
      e.printStackTrace();
    }
  }


}