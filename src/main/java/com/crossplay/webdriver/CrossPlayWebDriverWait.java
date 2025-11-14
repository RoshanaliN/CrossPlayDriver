package com.crossplay.webdriver;

import java.time.Duration;
import java.util.List;
import java.util.function.Function;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

public class CrossPlayWebDriverWait {

  private final CrossPlayDriver driver;
  private final Duration timeout;
  private final long pollingMillis = 200L;

  public CrossPlayWebDriverWait(CrossPlayDriver driver, Duration timeout) {
    this.driver = driver;
    this.timeout = timeout;
  }

  // ---------------- Generic until ----------------
  public <T> T until(Function<CrossPlayWebDriverWait, T> condition) {
    long end = System.currentTimeMillis() + timeout.toMillis();
    Throwable lastError = null;

    while (System.currentTimeMillis() < end) {
      try {
        T result = condition.apply(this);
        if (result != null && (!(result instanceof Boolean) || (Boolean) result)) {
          return result;
        }
      } catch (Throwable t) {
        lastError = t;
      }

      try {
        Thread.sleep(pollingMillis);
      } catch (InterruptedException ignored) {
      }
    }

    throw new RuntimeException("Timeout waiting for condition", lastError);
  }

  // ---------------- Conditions ----------------

  public Boolean invisibilityOfElementLocated(By locator) {
    if (driver.isUseSeleniumFallback()) {
      List<WebElement> els = driver.findElements(locator);
      return els.isEmpty() || !els.get(0).isDisplayed();
    } else {
      return driver.isElementInvisible(locator);
    }
  }

  public Boolean visibilityOfElementLocated(By locator) {
    if (driver.isUseSeleniumFallback()) {
      List<WebElement> els = driver.findElements(locator);
      return !els.isEmpty() && els.get(0).isDisplayed();
    } else {
      return driver.isElementVisible(locator);
    }
  }

  public Boolean elementToBeClickable(By locator) {
    return visibilityOfElementLocated(locator) && (driver.isUseSeleniumFallback()
        ? driver.findElement(locator).isEnabled()
        : driver.isElementEnabled(locator));
  }

  public Boolean textToBePresentInElementLocated(By locator, String text) {
    if (driver.isUseSeleniumFallback()) {
      List<WebElement> els = driver.findElements(locator);
      return !els.isEmpty() && els.get(0).getText().contains(text);
    } else {
      return driver.getElementText(locator).contains(text);
    }
  }

  public Boolean attributeToBe(By locator, String attribute, String value) {
    if (driver.isUseSeleniumFallback()) {
      List<WebElement> els = driver.findElements(locator);
      if (els.isEmpty()) {
        return false;
      }
      return value.equals(els.get(0).getAttribute(attribute));
    } else {
      return value.equals(driver.getElementAttribute(locator, attribute));
    }
  }

  public Boolean elementToBeSelected(By locator) {
    if (driver.isUseSeleniumFallback()) {
      List<WebElement> els = driver.findElements(locator);
      return !els.isEmpty() && (els.get(0).isSelected() || "true".equals(
          els.get(0).getAttribute("selected")));
    } else {
      return driver.isElementSelected(locator);
    }
  }

  public Boolean titleContains(String text) {
    return driver.getTitle().contains(text);
  }

  public Boolean urlContains(String text) {
    return driver.getCurrentUrl().contains(text);
  }

  public Boolean numberOfElementsToBe(By locator, int expectedCount) {
    if (driver.isUseSeleniumFallback()) {
      return driver.findElements(locator).size() == expectedCount;
    } else {
      return driver.countElements(locator) == expectedCount;
    }
  }


}
