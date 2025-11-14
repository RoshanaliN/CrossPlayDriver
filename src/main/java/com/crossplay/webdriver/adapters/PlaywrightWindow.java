package com.crossplay.webdriver.adapters;

import com.crossplay.webdriver.PlaywrightEngine;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebDriver;

public class PlaywrightWindow implements WebDriver.Window {

  private final PlaywrightEngine engine;

  public PlaywrightWindow(PlaywrightEngine engine) {
    this.engine = engine;
  }

  @Override
  public void maximize() {
    engine.maximizeWindow();
  }

  @Override
  public void minimize() {
    engine.minimizeWindow();
  }

  @Override
  public void fullscreen() {
    engine.fullscreenWindow();
  }

  @Override
  public Dimension getSize() {
    return engine.getWindowSize();
  }

  @Override
  public void setSize(Dimension targetSize) {
    engine.setWindowSize(targetSize.width, targetSize.height);
  }

  @Override
  public Point getPosition() {
    return engine.getWindowPosition();
  }

  @Override
  public void setPosition(Point targetPosition) {
    engine.setWindowPosition(targetPosition.x, targetPosition.y);
  }
}
