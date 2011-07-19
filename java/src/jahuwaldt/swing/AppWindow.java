/**
*   Please feel free to use any fragment of the code in this file that you need
*   in your own work. As far as I am concerned, it's in the public domain. No
*   permission is necessary or required. Credit is always appreciated if you
*   use a large chunk or base a significant product on one of my examples,
*   but that's not required either.
*
*   This code is distributed in the hope that it will be useful,
*   but WITHOUT ANY WARRANTY; without even the implied warranty of
*   MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
*
*      --- Joseph A. Huwaldt
**/
package jahuwaldt.swing;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.lang.reflect.*;
import java.util.*;

/**
*  This class represents a basic document window in my Java applications.
*
*  <p>  Modified by:  Joseph A. Huwaldt    </p>
*
*  @author    Joseph A. Huwaldt    Date:  February 8, 2000
*  @version   August 5, 2003
**/
public class AppWindow extends JFrame {

	/**
	*  A list of all open document windows.
	**/
	private static Vector openWindows = new Vector();
	
	/**
	*  A reference to this window's menu bar.
	**/
	protected JMenuBar menuBar = new JMenuBar();
	
	/**
	*  A flag indicating that the user has asked the program to quit.
	*  If this flag is true, then when the last window is closed, the
	*  program will exit.
	**/
	protected static boolean quitFlag = false;
	
	/**
	*  The default menu definitions
	**/
	private static final 
		String[][] fileMStrings = { { "New", "N", null },
									{ "Open...", "O", null },
									{ null, null, null },
									{ "Close", "W", "handleClose" },
									{ "Save", "S", null },
									{ "Save As...", null, null },
									{ null, null, null },
									{ "Quit", "Q", "handleQuit" } };

	private static final 
		String[][] fileMStringsMacOS = { { "New", "N", null },
									{ "Open...", "O", null },
									{ null, null, null },
									{ "Close", "W", "handleClose" },
									{ "Save", "S", null },
									{ "Save As...", null, null } };

	private static final 
		String[][] editMStrings = { { "Undo", "Z", null },
									{ null, null, null },
									{ "Cut", "X", null },
									{ "Copy", "C", null },
									{ "Paste", "V", null } };

	//-------------------------------------------------------------------------
	/**
	*  Constructor that takes a string that becomes the title of the
	*   window.
	*
	*  @param  str  Title to be placed on the window.
	**/
	public  AppWindow( String str ) {
		super( str );

		// Add this window to the list of open windows.
		openWindows.addElement( this );

		// Set up some specifics for this window.
		getContentPane().setBackground( SystemColor.window );
		setSize( 300, 200 );
		AppUtilities.positionWindow( this, 300, 200 );

		// Closing should be handled by windowClosing window listener code.
		setDefaultCloseOperation( WindowConstants.DO_NOTHING_ON_CLOSE );

		// Define a window listener that handles closing the window.
		this.addWindowListener( new WindowAdapter() {
				public  void windowClosing( WindowEvent e ) {
					AppWindow.this.handleWindowClosing( e );
				}
			} );
		
	}

	/**
	*  Initializes and displays the menus associated with this window.
	*
	*  @throws NoSuchMethodException if this method is unable to find the methods called
	*          out for handling each menu item.
	**/
	public void initMenus() throws NoSuchMethodException {

		// Set up the file menu.
		JMenu fileMenu = null;
		if (AppUtilities.isMacOSX())
			fileMenu = AppUtilities.buildMenu( this, "File", fileMStringsMacOS );
		else
			fileMenu = AppUtilities.buildMenu( this, "File", fileMStrings );
		menuBar.add( fileMenu );

		// Set up the edit menu.
		JMenu editMenu = AppUtilities.buildMenu( this, "Edit", editMStrings );
		menuBar.add( editMenu );
			
		// Add the menu bar to this frame.
		this.setJMenuBar( menuBar );
	}

	//-------------------------------------------------------------------------
	/**
	*  Handle the user requesting a new document window.
	*  If it is inappropriate for the application to create a new document
	*  window, then this method should do nothing.  The default
	*  implementation does nothing.
	**/
	public void handleNew( ActionEvent event) { }
	
	/**
	*  Handle the user choosing "Close" from the File menu.  This implementation
	*  dispatches a "Window Closing" event on the current window.
	**/
	public void handleClose( ActionEvent event ) {
		dispatchEvent( new WindowEvent( this, WindowEvent.WINDOW_CLOSING ) );
	}

	/**
	*  Handle the user choosing "Quit" from the File menu.
	**/
	public synchronized void handleQuit( ActionEvent event ) {
		
		if (!quitFlag) {
			//	Set the quit flag so that the application quits when the last window is closed.
			quitFlag = true;
		
			//	Start a new thread to cycle through all the open windows and close them.
			//	The separate thread is required to prevent a hang in MacOS X.
			Runnable runme = new Runnable() {
				public void run() {
					// Loop over all the open windows, closing them one at a time.
					// When the last window is closed.  The application will quit.
					int length = openWindows.size();
					AppWindow[] array = new AppWindow[length];
					openWindows.copyInto(array);
					for (int i=0; i < length; ++i) {
						AppWindow next = array[i];
						if ( next != AppWindow.this )
							next.dispatchEvent( new WindowEvent( next, WindowEvent.WINDOW_CLOSING ) );
					}
					
					dispatchEvent( new WindowEvent( AppWindow.this, WindowEvent.WINDOW_CLOSING ) );
				}
			};
			//	Run this thread on the Swing event dispach thread to prevent hangs.
			SwingUtilities.invokeLater(runme);
		}
		
	}

	/**
	*  Executed when a window closing event occures for this window.
	*  This implementation disposes the window, removes the window from the list of open windows,
	*  and if there are no other open windows, quits the application.
	*  
	**/
	public synchronized void handleWindowClosing( WindowEvent e ) {
		
		// Remove this window from the list of open windows.
		openWindows.removeElement( this );
		
		// Dispose of this window's resources.
		this.dispose();

		if ( openWindows.isEmpty() ) {
			
			//	The last window has been closed.
			if (quitFlag || !AppUtilities.isMacOS())
				// If the user asked to quit, then exit the program.
				System.exit( 0 );
			
			else
				// On a Mac we create a new document window when the last window is closed
				// instead of exiting the program.
				handleNew( null );
		}
		
	}
	
}


