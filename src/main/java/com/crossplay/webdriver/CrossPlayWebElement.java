package com.crossplay.webdriver;


import com.microsoft.playwright.ElementHandle;
import java.util.List;
import java.util.Map;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.Point;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;


public class CrossPlayWebElement implements WebElement {

  private final ElementHandle handle;
  private final org.openqa.selenium.WebElement seleniumElement;


  public CrossPlayWebElement(ElementHandle handle, org.openqa.selenium.WebElement seleniumElement) {
    this.handle = handle;
    this.seleniumElement = seleniumElement;
  }


  @Override
  public void click() {
    if (seleniumElement != null) {
      seleniumElement.click();
      return;
    }
    handle.click();
  }

  @Override
  public void submit() {
    if (seleniumElement != null) {
      seleniumElement.submit();
      return;
    }
    throw new UnsupportedOperationException();
  }

  @Override
  public void sendKeys(CharSequence... keysToSend) {
    if (seleniumElement != null) {
      seleniumElement.sendKeys(keysToSend);
      return;
    }
    StringBuilder sb = new StringBuilder();
    for (CharSequence c : keysToSend) {
      sb.append(c);
    }
    handle.type(sb.toString());
  }

  @Override
  public void clear() {
    if (seleniumElement != null) {
      seleniumElement.clear();
      return;
    }
    handle.fill("");
  }

  @Override
  public String getTagName() {
    if (seleniumElement != null) {
      return seleniumElement.getTagName();
    }
    return (String) handle.evaluate("e => e.tagName.toLowerCase()");
  }

  @Override
  public String getAttribute(String name) {
    if (seleniumElement != null) {
      return seleniumElement.getAttribute(name);
    }
    Object v = handle.getAttribute(name);
    return v == null ? null : v.toString();
  }

  @Override
  public boolean isSelected() {
    if (seleniumElement != null) {
      return seleniumElement.isSelected();
    }
    Object checked = handle.getAttribute("checked");
    return checked != null;
  }

  @Override
  public boolean isEnabled() {
    if (seleniumElement != null) {
      return seleniumElement.isEnabled();
    }
    Object disabled = handle.getAttribute("disabled");
    return disabled == null;
  }

  @Override
  public String getText() {
    if (seleniumElement != null) {
      return seleniumElement.getText();
    }

    String tagName = handle.evaluate("el => el.tagName").toString();
    if ("INPUT".equalsIgnoreCase(tagName) || "TEXTAREA".equalsIgnoreCase(tagName)) {
      return handle.inputValue().trim();
    }

    return handle.innerText().trim();
  }

  @Override
  public List<WebElement> findElements(By by) {
    if (seleniumElement != null) {
      return seleniumElement.findElements(by);
    }
    throw new UnsupportedOperationException();
  }

  @Override
  public WebElement findElement(By by) {
    if (seleniumElement != null) {
      return seleniumElement.findElement(by);
    }
    throw new UnsupportedOperationException();
  }

  @Override
  public boolean isDisplayed() {
    if (seleniumElement != null) {
      return seleniumElement.isDisplayed();
    }
    return (boolean) handle.isVisible();
  }

  @Override
  public Point getLocation() { // simplified bounding box
    Map<String, Number> box = (Map<String, Number>) handle.evaluate(
        "e => {const r=e.getBoundingClientRect(); return {x:r.x,y:r.y,width:r.width,height:r.height}};");
    return new Point(box.get("x").intValue(), box.get("y").intValue());
  }

  @Override
  public Dimension getSize() {
    Map<String, Number> box = (Map<String, Number>) handle.evaluate(
        "e => {const r=e.getBoundingClientRect(); return {x:r.x,y:r.y,width:r.width,height:r.height}};");
    return new Dimension(box.get("width").intValue(), box.get("height").intValue());
  }

  @Override
  public Rectangle getRect() {
    Point p = getLocation();
    Dimension d = getSize();
    return new Rectangle(p.x, p.y, d.width, d.height);
  }

  @Override
  public String getCssValue(String propertyName) {
    Object v = handle.evaluate("(e,p) => getComputedStyle(e).getPropertyValue(p)", propertyName);
    return v == null ? "" : v.toString();
  }

  @Override
  public <X> X getScreenshotAs(OutputType<X> target) throws WebDriverException {
    return null;
  }

  public ElementHandle getElementHandle() {
    return this.handle;
  }
}