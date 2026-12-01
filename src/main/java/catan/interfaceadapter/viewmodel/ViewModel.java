package catan.interfaceadapter.viewmodel;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/** Base for the view models. Views register a listener and redraw when a property changes. */
public abstract class ViewModel {
  private final PropertyChangeSupport support = new PropertyChangeSupport(this);

  /** Registers a listener for changes to this view model. */
  public void addPropertyChangeListener(PropertyChangeListener listener) {
    support.addPropertyChangeListener(listener);
  }

  /** Stops a listener from hearing changes to this view model. */
  public void removePropertyChangeListener(PropertyChangeListener listener) {
    support.removePropertyChangeListener(listener);
  }

  /** Tells the listeners that a property changed. Always fires, even if the value is unchanged. */
  protected void firePropertyChanged(String propertyName, Object newValue) {
    support.firePropertyChange(new PropertyChangeEvent(this, propertyName, null, newValue));
  }

  /** Returns the text, or an empty string for null, so views never have to check for null. */
  protected static String orEmpty(String text) {
    return text == null ? "" : text;
  }
}
