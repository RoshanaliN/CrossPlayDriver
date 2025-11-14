package com.crossplay.webdriver.adapters;

import com.crossplay.webdriver.PlaywrightEngine;
import org.openqa.selenium.Alert;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WindowType;

public class PlaywrightTargetLocator implements WebDriver.TargetLocator {

  private final PlaywrightEngine engine;

  public PlaywrightTargetLocator(PlaywrightEngine engine) {
    this.engine = engine;
  }

  @Override
  public WebElement activeElement() {
    throw new UnsupportedOperationException();
  }

  @Override
  public Alert alert() {
    return null;
  }

  @Override
  public WebDriver defaultContent() {
    return null;
  }

  @Override
  public WebDriver frame(int index) {
    throw new UnsupportedOperationException();
  }

  @Override
  public WebDriver frame(String nameOrId) {
    throw new UnsupportedOperationException();
  }

  @Override
  public WebDriver frame(WebElement frameElement) {
    throw new UnsupportedOperationException();
  }

  @Override
  public WebDriver parentFrame() {
    throw new UnsupportedOperationException();
  }

  @Override
  public WebDriver window(String nameOrHandle) {
    throw new UnsupportedOperationException();
  }

  @Override
  public WebDriver newWindow(WindowType typeHint) {
    throw new UnsupportedOperationException();
  }
}