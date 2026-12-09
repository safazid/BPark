// This file contains material supporting section 3.7 of the textbook:
// "Object Oriented Software Engineering" and is issued under the open-source
// license found at www.lloseng.com 

package common;

/**
 * This interface implements the abstract method used to display
 * objects onto the client or server UIs.
 *
 * @author Dr Robert Lagani&egrave;re
 * @author Dr Timothy C. Lethbridge
 * @version July 2000
 */
public interface ChatIF 
{
	  /**
	   * Displays a message on the client UI. 
	   * This method must be overridden by any class implementing this interface.
	   *
	   * @param message the message to display on the UI
	   */
  public abstract void display(String message);
}
