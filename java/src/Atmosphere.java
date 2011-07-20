/*
*  Atmosphere  -- A Java Application that calculates the 1976 Standard Atmosphere parameters.
*  Copyright (C) 1998-2011, Joseph A. Huwaldt
*  All Rights Reserved
*
*  This program is free software; you can redistribute it and/or
*  modify it under the terms of the GNU General Public License
*  as published by the Free Software Foundation; either version 2
*  of the License, or (at your option) any later version.
*  
*  This program is distributed in the hope that it will be useful,
*  but WITHOUT ANY WARRANTY; without even the implied warranty of
*  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
*  GNU General Public License for more details.
*
*  You should have received a copy of the GNU General Public License
*  along with this program; if not, write to the Free Software
*  Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
*  Or visit:  http://www.gnu.org/licenses/gpl.html
*/
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Container;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.FileDialog;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;
import java.util.ResourceBundle;
import java.util.jar.JarEntry;
import java.text.NumberFormat;
import java.text.DecimalFormat;
import java.text.DateFormat;
import java.net.URL;
import java.net.MalformedURLException;
import java.io.File;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.StringWriter;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.HyperlinkEvent;
import javax.swing.event.HyperlinkListener;

import com.centerkey.utils.BareBonesBrowserLaunch;

import net.roydesign.mac.MRJAdapter;
import net.roydesign.app.QuitJMenuItem;
import net.roydesign.app.AboutJMenuItem;
import net.roydesign.ui.StandardMacAboutFrame;

import jahuwaldt.swing.MDIApplication;
import jahuwaldt.swing.AppUtilities;
import jahuwaldt.swing.SplashScreen;
import jahuwaldt.swing.QuitListener;
import jahuwaldt.util.ExponentialFormat;
import jahuwaldt.util.BrowserHelp;
import jahuwaldt.io.FileUtils;
import jahuwaldt.io.JarUtils;
import jahuwaldt.tools.units.*;
import jahuwaldt.tools.ParamTools.*;
import jahuwaldt.pmethods.stdatmos.*;


/**
*  Application to calculate the parameters related to a 1976 standard atmosphere model.
*
*  <p>  Modified by:  Joseph A. Huwaldt   </p>
*
*  @author  Joseph A. Huwaldt   Date: September 29, 1998
*  @version July 19, 2011
**/
public class Atmosphere extends MDIApplication {
	private static final short	WIN_WIDTH = 680;					//	Application frame width & height.
	private static final short	WIN_HEIGHT = 440;
	
	//  A count of how many windows have been opened.
	private static int _windowCount = 0;
	
	/**
	*  The resource bundle for this application.
	*  The ResourceBundle below contains all of the strings used in this
	*  application.  ResourceBundles are useful for localizing applications.
	*  New localities can be added by adding additional properties files.
	**/
	private static final ResourceBundle _resBundle = ResourceBundle.getBundle("appStrings", java.util.Locale.getDefault());
	
	//	The base File for the help files used by this application.
	private static File _helpBase;

	//	An array of labels for the parameters in this program.
	private String[] pLabels;
	
	
	//-----------------------------------------------------------------------------------
	/**
	*  This is the "main" routine that is called when an application first
	*  starts up.
	**/
	public static void main (String args[]) {
	    
	    try {
			// Set the system look and feel to hide that hideous Java LAF.
			AppUtilities.setSystemLAF();

			//	Display splash screen at applications startup.
			URL resource = Atmosphere.class.getResource(_resBundle.getString("splashScreenImg"));
			SplashScreen splash = new SplashScreen(resource, null, SplashScreen.ONE_SECOND*5);

			// Create an instance of our application.
			Atmosphere application = new Atmosphere(_resBundle.getString("appName"));
		
		} catch (ParamException e) {
		    e.printStackTrace();
		    JOptionPane.showMessageDialog( null, e.getMessage(), _resBundle.getString("paramErrorTitle"),
													JOptionPane.ERROR_MESSAGE );
			System.exit(0);
		    
	    } catch (MalformedURLException e) {
		    e.printStackTrace();
		    JOptionPane.showMessageDialog( null, e.getMessage(), _resBundle.getString("paramDispErrorTitle"),
													JOptionPane.ERROR_MESSAGE );
			System.exit(0);
			
	    } catch (Throwable e) {
			e.printStackTrace();
			AppUtilities.showException(null, _resBundle.getString("unexpectedTitle"),
							_resBundle.getString("unexpectedMsg"), e);
			System.exit(0);
	    }
	    
	}
	
	/**
	*  Constructor for our standard atmosphere application.
	*
	*  @param aName The name for the application.
	**/
	public Atmosphere(String aName) throws Exception {
	    super(aName);
		
		//	Extract the help files from this application's JAR file into a temporary directory
		//	so that they can be accessed by a web browser.
		_helpBase = extractHelpFiles();
		
		//	Create a quit listener that deletes our help files which have been saved off.
		this.addQuitListener(new QuitListener() {
			public boolean quit() {
				//	Delete the temporary directory created earlier.
				FileUtils.deleteDirectory(_helpBase);
				return false;
			}
		});
		
		//  Create the menu bar.
		JMenuBar menuBar = createMenuBar(false);
	    
		// Add the menu bar to this application.
		//  Cause the application to stay open when the last window is closed under MacOS.
		//  When the last window is closed, a menu bar will remain for the application with no
		//  window open.  This is standard MacOS behavior and will do nothing on other platforms.
		setFramelessJMenuBar( menuBar );
		
		//  Create a main window frame for this application.
		AppWindow window = new AppWindow(aName);
		this.addWindow(window);
		window.setVisible(true);
		
	}
	

	//-----------------------------------------------------------------------------------
	/**
	*  Method that extracts the help files from this application's JAR file and saves them
	*  in a temporary directory.  A reference to the temporary directory is returned.
	**/
	private File extractHelpFiles() throws Exception {
		
		//	Get a reference to the JAR file that this program is running from.
		URL jarURL = this.getClass().getProtectionDomain().getCodeSource().getLocation();
		
		//	Create a temporary directory.
		File tmpDir = FileUtils.createTempDirectory("WingGeom");
		
		//	Extract the help directory from inside the JAR into the temporary directory.
		InputStream is = jarURL.openStream();
		JarUtils.extractJar(is, tmpDir, new JarEntry("help"));
		is.close();
		
		return tmpDir;
	}
	
	/**
	*  Return a reference to the help files as a URL.
	*
	*  @param fileName  The name of the particular help file requested.
	*  @return A URL pointing to the specified help file (which is in a temporary directory
	*          as it is extracted from this application's JAR file).
	**/
	public URL getHelpFileURL(String fileName) throws MalformedURLException {
		return new URL(_helpBase.toURI().toURL(), "help/" + fileName);
	}
	
	
	/**
	*  Handle the user choosing the "New..." from the File
	*  menu.  Creates and returns a reference to a new document window.
	**/
	public Frame handleNew( ActionEvent event ) {
		Frame window = null;
		try {
		
		    // Create an new instance of this application's window.
		    window = new AppWindow(_resBundle.getString("appName"));
			this.addWindow(window);
			window.setVisible(true);
		    
		} catch (ParamException e) {
			e.printStackTrace();
		    JOptionPane.showMessageDialog( null, e.getMessage(), _resBundle.getString("paramErrorTitle"),
													JOptionPane.ERROR_MESSAGE );
		    
	    } catch (MalformedURLException e) {
		    e.printStackTrace();
		    JOptionPane.showMessageDialog( null, e.getMessage(), _resBundle.getString("paramDispErrorTitle"),
													JOptionPane.ERROR_MESSAGE );
			
	    } catch (Exception e) {
			e.printStackTrace();
			AppUtilities.showException(null, _resBundle.getString("unexpectedTitle"),
							_resBundle.getString("unexpectedMsg"), e);
	    }
		
		return window;
	}


	/**
	*  Handle the user choosing the "Save As..." from the File
	*  menu.  Saves the values of each parameter to a text file.
	**/
	public void handleSaveAs( ActionEvent event ) {
		AppWindow topWindow = (AppWindow)getTopWindow();
		if (topWindow != null)
			topWindow.doSaveAs();
	}


	/**
	*  Initializes and displays the menus associated with this application.
	**/
	private JMenuBar createMenuBar(boolean windowsMenu) throws NoSuchMethodException {

		//  Create a menu bar.
		JMenuBar menuBar = new JMenuBar();
	
		// Set up the file menu.
		int row=0;
		String[][] menuStrings = new String[6][3];
		menuStrings[row][0] = _resBundle.getString("newItemText");
		menuStrings[row][1] = _resBundle.getString("newItemKey");
		menuStrings[row][2] = "handleNew";
		++row;
		menuStrings[row][0] = _resBundle.getString("openItemText");
		menuStrings[row][1] = _resBundle.getString("openItemKey");
		menuStrings[row][2] = null;
		++row;
		++row;	//	Blank line
		menuStrings[row][0] = _resBundle.getString("closeItemText");
		menuStrings[row][1] = _resBundle.getString("closeItemKey");
		menuStrings[row][2] = "handleClose";
		++row;
		menuStrings[row][0] = _resBundle.getString("saveItemText");
		menuStrings[row][1] = _resBundle.getString("saveItemKey");
		menuStrings[row][2] = null;
		++row;
		menuStrings[row][0] = _resBundle.getString("saveAsItemText");
		menuStrings[row][1] = null;
		menuStrings[row][2] = "handleSaveAs";

		JMenu menu = AppUtilities.buildMenu( this, _resBundle.getString("fileMenuText"), menuStrings );
		menuBar.add( menu );
		
		//  Add a Quit menu item.
		QuitJMenuItem quit = this.getQuitJMenuItem();
		quit.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				handleQuit(e);
			}
		});
		if (!quit.isAutomaticallyPresent()) {
			menu.addSeparator();
			menu.add(quit);
		}
			
		// Set up the edit menu.
		row=0;
		menuStrings = new String[6][3];
		menuStrings[row][0] = _resBundle.getString("undoItemText");
		menuStrings[row][1] = _resBundle.getString("undoItemKey");
		menuStrings[row][2] = null;
		++row;
		menuStrings[row][0] = _resBundle.getString("redoItemText");
		menuStrings[row][1] = null;
		menuStrings[row][2] = null;
		++row;
		++row;	//	Blank line.
		menuStrings[row][0] = _resBundle.getString("cutItemText");
		menuStrings[row][1] = _resBundle.getString("cutItemKey");
		menuStrings[row][2] = null;
		++row;
		menuStrings[row][0] = _resBundle.getString("copyItemText");
		menuStrings[row][1] = _resBundle.getString("copyItemKey");
		menuStrings[row][2] = null;
		++row;
		menuStrings[row][0] = _resBundle.getString("pasteItemText");
		menuStrings[row][1] = _resBundle.getString("pasteItemKey");
		menuStrings[row][2] = null;
		
		menu = AppUtilities.buildMenu( this, _resBundle.getString("editMenuText"), menuStrings );
		menuBar.add( menu );
		
		//  Create a Window's menu.
		if (windowsMenu) {
			menu = this.newWindowsMenu(_resBundle.getString("windowsMenuText"));
			menuBar.add(menu);
		}
		
		//	Create an about menu item.
		AboutJMenuItem about = createAboutMenuItem();

		//	Create a "Help" menu for non-MacOS platforms.
		if (!about.isAutomaticallyPresent()) {
			//	Create Help menu.
			menu = new JMenu(_resBundle.getString("helpMenuText"));
			menuBar.add(menu);
			
			//	Add the "About" item to the Help menu.
			menu.add(about);
		}
		
		return menuBar;
	}

	/**
	*  Create an about menu item for use in this application.
	**/
	public AboutJMenuItem createAboutMenuItem() {
	
		AboutJMenuItem about = this.getAboutJMenuItem();
		about.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				
				//  Load in the application's icon image.
				Icon appIcon = null;
				
				try {
					URL imgURL = this.getClass().getResource( _resBundle.getString("applicationIconURL") );
					appIcon = new ImageIcon(imgURL);
				} catch (Exception ex) {ex.printStackTrace();}
				
				if (appIcon == null)
					//  Use a generic icon since this app can't read it's custom icon.
					appIcon = UIManager.getIcon("OptionPane.informationIcon");
				
				//  Read in the about box text information.
				String credits = readAboutText(_resBundle.getString("aboutTextURLStr"));
				
				String aName = _resBundle.getString("appName");
				String aVersion = _resBundle.getString("appVersion");
				String aModDate = _resBundle.getString("appModDate");
				String copyright = _resBundle.getString("copyright");
				StandardMacAboutFrame f = new StandardMacAboutFrame(aName, aVersion + " - " + aModDate);
				f.setApplicationIcon(appIcon);
				f.setCopyright(copyright);
				f.setCredits(credits, "text/html");
				f.setHyperlinkListener(new HyperlinkListener() {
					public void hyperlinkUpdate(HyperlinkEvent e) {
						if (e.getEventType() == HyperlinkEvent.EventType.ACTIVATED) {
							//  Display the selected URL in the default browser for this platform.
							BareBonesBrowserLaunch.openURL(e.getURL().toString());
						}
					}
				});
				f.setVisible(true);
			}
		});
		
		return about;
	}

	/**
	*  Method that handles reading in the contents of the text region of the about box from a text file.
	**/
	private String readAboutText(String urlStr) {
		String text = null;
		try {
		
			URL url = this.getClass().getResource( urlStr);
			
			InputStreamReader reader = new InputStreamReader( url.openStream() );
			StringWriter writer = new StringWriter();
			int character = reader.read();
			while (character != -1) {
				writer.write(character);
				character = reader.read();
			}
			text = writer.toString();
			
		} catch (IOException e) {
			e.printStackTrace();
			
			//  Create a standard set of credits if we didn't find the text file.
			text = "<html><body><b>Author:</b><br>Joseph A. Huwaldt<br>";
			text += "<a href=\"mailto:jbhuw@me.com\">jbhuw@me.com</a><br>";
			text += "<P ALIGN=CENTER><BR>" + getResourceBundle().getString("appName") + " comes with ABSOLUTELY NO WARRANTY;";
			text += "</body></html>";
		}
		
		return text;
	}


	/**
	*  Format a number for output to a file.
	*  This method formats the given number using the supplied
	*  NumberFormat object.  It then adds spaces to the start
	*  of the formatted number until the string reaches the
	*  specified length.
	*
	*  @param  size   The overall length of the formatted number including
	*                 the decimal point, minus sign, "E" notation, etc.
	*  @param  nf     The NumberFormat to use when formatting this number.
	*  @param  number The number to be formatted.
	**/
	private static String formatNumber( int size, NumberFormat nf, float number ) {
		StringBuffer buffer = new StringBuffer( size );
		buffer.append( nf.format( number ) );
		addSpaces( size, buffer );
		return buffer.toString();
	}

	/**
	*  Method that adds spaces to the start of the formatted number
	*  (or any other string actually) until the string reaches the
	*  specified length.
	*
	*  @param  size   The overall length of the resulting string.  Spaces
	*                 will be added to the input string until it reaches
	*                 this length.
	*  @param  input  The input string to have the spaces added onto.
	*  @returns A reference to a new string containing the old string padded
	*           spaces.
	**/
	private static String addSpaces( int size, String input ) {
		StringBuffer buffer = new StringBuffer(size);
		buffer.append(input);
		addSpaces(size, buffer);
		return buffer.toString();
	}

	/**
	*  Method that adds spaces to the start of the formatted number
	*  (or any other string actually) until the string reaches the
	*  specified length.
	*
	*  @param  size   The overall length of the resulting string.  Spaces
	*                 will be added to the input string until it reaches
	*                 this length.
	*  @param  input  The input string buffer to have the spaces added onto.
	*  @returns The input string buffer is modified, but a reference to it
	*           is also returned.
	**/
	private static StringBuffer addSpaces( int size, StringBuffer input ) {
		int length = input.length();
		while ( length < size ) {
			input.insert( 0, " " );
			length += 1;
		}
		return input;
	}


	//-----------------------------------------------------------------------------------
	/**
	*  The main window frame for this application.
	**/
	private class AppWindow extends JFrame {
	
		//  A database to hold our parameters.
		private ParamDatabase pdb = new ParamDatabase();
	
		//	The application name.
		private String _appName = _resBundle.getString("appName");
		
		/**
		*  Construct a new AppWindow instance.
		**/
		public AppWindow(String aName) throws Exception {
			super (aName + (++_windowCount>1?" " + String.valueOf(_windowCount):""));
		
			//  Have the window dispose of itself when it closes.
			this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		
			this.setSize(WIN_WIDTH,WIN_HEIGHT);
			
			//  Create a menu bar for this window.
			JMenuBar menuBar = createMenuBar(true);
			setJMenuBar(menuBar);
			
			//	Create parameter objects for each of this program's parameters.
			initParams();
			
			//	Display input boxes for all the parameters in this window.
			int i = 0;
			List<String> pLabels = new ArrayList();
			pLabels.add("altitude");
			pLabels.add("rho");
			pLabels.add("P");
			pLabels.add("T");
			pLabels.add("a");
			pLabels.add("M");
			pLabels.add("VT");
			pLabels.add("VE");
			pLabels.add("VC");
			pLabels.add("qbar");
			pLabels.add("rhoT");
			pLabels.add("PT");
			pLabels.add("TT");
			pLabels.add("mu");
			pLabels.add("Re/l");
			pLabels.add("sigma");
			pLabels.add("delta");
			pLabels.add("theta");
			
			//	Layout the content of the frame.
			Container cp = this.getContentPane();
			cp.setLayout(new BorderLayout());
			
			// Create an info region at the top.
			cp.add(layoutInfoRgn(aName, _resBundle.getString("versionTxt") + " " + _resBundle.getString("appVersion"),
					_resBundle.getString("writtenByTxt") + "  " + _resBundle.getString("appAuthor"),
					_resBundle.getString("appModDate")), BorderLayout.NORTH);

			//	Add the input parameters to be displayed to the window.
			cp.add(layoutOrderedParams(pdb, pLabels), BorderLayout.CENTER);

			//  Size the window and position it.
			AppUtilities.positionWindow( this, WIN_WIDTH, WIN_HEIGHT );
		}
		

		/**
		*  Sets the title for this frame to the specified string.  Also notifies the main
		*  application class so that the "Windows" menu gets updated too.
		*
		*  @param  title The title to be displayed in the frame's border.
		*                A null value is treated as an empty string, "".
		**/
		public void setTitle(String title) {
			super.setTitle(title);
			Atmosphere.this.windowTitleChanged(this);
		}
		
		/**
		*  Creates and lays out a panel that contains the header information
		*  and "clear all" button.
		*
		*  @param  label1  The primary message to display in the info region.
		*  @param  label2  The secondary message to display in the info region.
		*  @return A panel containing the header information and clear all button.
		**/
		private JPanel layoutInfoRgn(String label1, String label2, String label3, String label4) {
			
			JPanel infoRgnPanel = new JPanel(new BorderLayout());
			
			// Place information labels.
			Box infoPanel1 = new Box(BoxLayout.Y_AXIS);
			JLabel infoLabel = new JLabel(label1);
			infoPanel1.add(infoLabel);
			infoPanel1.add(Box.createVerticalStrut(5));
			infoLabel = new JLabel(label2);
			infoPanel1.add(infoLabel);

			Box infoPanel2 = new Box(BoxLayout.Y_AXIS);
			infoLabel = new JLabel(label3);
			infoPanel2.add(infoLabel);
			infoPanel2.add(Box.createVerticalStrut(5));
			infoLabel = new JLabel(label4);
			infoPanel2.add(infoLabel);

			Box infoPanel3 = new Box(BoxLayout.X_AXIS);
			infoPanel3.add(infoPanel1);
			infoPanel3.add(Box.createHorizontalStrut(40));
			infoPanel3.add(infoPanel2);

			infoRgnPanel.add("West", infoPanel3);
			
			//	Place Clear button.
			JButton clearAllButton = new JButton("Clear All");
			clearAllButton.addActionListener(new ActionListener() {
					public void actionPerformed( ActionEvent evt ) {
						AutoParam.clearAllParams(pdb);
					}
				});
			clearAllButton.setToolTipText("Resets all the parameters in this window.");
			infoRgnPanel.add("East", clearAllButton);
			
			infoRgnPanel.setBorder(new EmptyBorder(10,20,10,20));
			
			return infoRgnPanel;
		}
		
		
		/**
		*  Lays out the selected parameters in the parameter database by
		*  adding them as components in a grid bag layout to a new panel
		*  and returning that panel.
		*
		*  @param  pdb      The parameter database being used by this
		*                   program.
		*  @param  pLabels  An list of string labels for the parameters that are
		*                   to be displayed.
		*  @return A panel containing all the parameter input boxes.
		**/
		private JPanel layoutOrderedParams(ParamDatabase pdb, List<String> pLabels) throws MalformedURLException {
			int columns = 3;
			int xPos=0, yPos=0;
			
			//	Set up for grid layout.
			GridBagConstraints constraints = new GridBagConstraints();
			GridBagLayout gridbag = new GridBagLayout();
			JPanel panel = new JPanel(gridbag);
			
			//	Loop over elements in database, placing each one in this container.
			for (String label : pLabels) {
				AppUtilities.buildConstraints(constraints, xPos,yPos, 1,1, 100/columns, 10);
				constraints.fill = GridBagConstraints.BOTH;		//	How the component should fill cell.
				constraints.anchor = GridBagConstraints.CENTER;	//	Justification in cell
				
				//	Get the next element from database.
				AutoParam theParam = (AutoParam)pdb.get(label);
				
				if (theParam == null)
					throw new NullPointerException(_resBundle.getString("paramNotFoundMsg1") + " " + label
								+ " " + _resBundle.getString("paramNotFoundMsg2"));
					
				//	Create text field for inputing this parameter's value.
				AutoParamInput thePI = new AutoParamInput( theParam );
				gridbag.setConstraints(thePI, constraints);
				panel.add(thePI);
				
				++xPos;
				if (xPos >= columns) {
					xPos = 0;
					++yPos;
				}
			}
			
			return panel;
		}

		
		/**
		*  Initialize all the parameter objects used by this program.
		**/
		public void initParams() throws Exception {
			URL docBase = AppUtilities.getDocumentBase();
			ExponentialFormat   expNF = new ExponentialFormat();
			DecimalFormat	densityNF = (DecimalFormat)NumberFormat.getInstance();
			densityNF.setMaximumFractionDigits(8);
			DecimalFormat	ratioNF = (DecimalFormat)NumberFormat.getInstance();
			ratioNF.setMaximumFractionDigits(6);
			
			//  Create lists of units according to type.
			Unit[] lengthUnits = new Unit[6];
			lengthUnits[0] = Centimeters.getInstance();
			lengthUnits[1] = Meters.getInstance();
			lengthUnits[2] = Kilometers.getInstance();
			lengthUnits[3] = Inches.getInstance();
			lengthUnits[4] = Feet.getInstance();
			lengthUnits[5] = StatuteMiles.getInstance();

			Unit[] densUnits = new Unit[5];
			densUnits[0] = GramsPerCentimeter3.getInstance();
			densUnits[1] = KilogramsPerMeter3.getInstance();
			densUnits[2] = SlugsPerFoot3.getInstance();
			densUnits[3] = PoundsPerInch3.getInstance();
			densUnits[4] = PoundsPerFoot3.getInstance();

			Unit[] presUnits = new Unit[4];
			presUnits[0] = NewtonsPerSqCentimeter.getInstance();
			presUnits[1] = NewtonsPerSqMeter.getInstance();
			presUnits[2] = PoundsForcePerSqFoot.getInstance();
			presUnits[3] = PoundsForcePerSqInch.getInstance();

			Unit[] tempUnits = new Unit[4];
			tempUnits[0] = Kelvin.getInstance();
			tempUnits[1] = DegCelsius.getInstance();
			tempUnits[2] = DegRankine.getInstance();
			tempUnits[3] = DegFarenheit.getInstance();

			Unit[] spdUnits = new Unit[5];
			spdUnits[0] = MetersPerSecond.getInstance();
			spdUnits[1] = KilometersPerHour.getInstance();
			spdUnits[2] = FeetPerSecond.getInstance();
			spdUnits[3] = Knots.getInstance();
			spdUnits[4] = MilesPerHour.getInstance();

			Unit[] viscUnits = new Unit[4];
			viscUnits[0] = Poise.getInstance();
			viscUnits[1] = KilogramsPerMeterSecond.getInstance();
			viscUnits[2] = PoundsPerFeetSecond.getInstance();
			viscUnits[3] = PoundsForceSecPerSqFeet.getInstance();

			Unit[] invLUnits = new Unit[4];
			invLUnits[0] = InvCentimeters.getInstance();
			invLUnits[1] = InvMeters.getInstance();
			invLUnits[2] = InvInches.getInstance();
			invLUnits[3] = InvFeet.getInstance();


		//	Get reference to the Help button image.
			URL helpIconURL = getResource("helpIconImg");
			
			
		//	altitude parameter
			// Create calculation methods.
			ParamMethod[] methodLst = new ParamMethod[5];
			methodLst[0] = new hfn_delta("delta");
			methodLst[1] = new hfn_theta("theta");
			methodLst[2] = new hfn_sigma("sigma");
			methodLst[3] = new hfn_VE_M("VE", "M");
			methodLst[4] = new hfn_VE_VC("VE", "VC");
			// Create the new parameter object.
			URL imgURL = getResource("altLabelImg");
			AutoParam aParam = new AutoParam("altitude", imgURL, Feet.getInstance(), methodLst, pdb );
			//	Add list of available units to the parameter.
			aParam.setAvailUnits(lengthUnits);
			//	Add a verifier method for this parameter.
			aParam.setParamVerifier( new AltitudeVerifier() );
			//	Add help information for this parameter.
			aParam.addHelp(helpIconURL, getHelp("altitude.html"));
			aParam.setDescription("Geometric altitude above the Mean Sea Level.");
			
			
		//	theta parameter
			methodLst = new ParamMethod[3];
			methodLst[0] = new thetafn_h("altitude");
			methodLst[1] = new thetafn_T("T");
			methodLst[2] = new thetafn_a("a");
			imgURL = getResource("thetaLabelImg");
			aParam = new AutoParam("theta", imgURL, null, methodLst, pdb );
			aParam.setParamVerifier( new ThetaVerifier() );
			aParam.setNumberFormat(ratioNF);
			aParam.addHelp(helpIconURL, getHelp("theta.html"));
			aParam.setDescription("Ratio of static temperature at altitude to that at sea level.");
			

		//	delta parameter
			methodLst = new ParamMethod[3];
			methodLst[0] = new deltafn_h("altitude");
			methodLst[1] = new deltafn_P("P");
			methodLst[2] = new deltafn_VC_M("VC", "M");
			imgURL = getResource("deltaLabelImg");
			aParam = new AutoParam("delta", imgURL, null, methodLst, pdb );
			aParam.setParamVerifier( new DeltaVerifier() );
			aParam.setNumberFormat(ratioNF);
			aParam.addHelp(helpIconURL, getHelp("delta.html"));
			aParam.setDescription("Ratio of static pressure at altitude to that at sea level.");


		//	sigma parameter
			methodLst = new ParamMethod[3];
			methodLst[0] = new sigmafn_h("altitude");
			methodLst[1] = new sigmafn_rho("rho");
			methodLst[2] = new sigmafn_VE_VT("VE", "VT");
			imgURL = getResource("sigmaLabelImg");
			aParam = new AutoParam("sigma", imgURL, null, methodLst, pdb );
			aParam.setParamVerifier( new SigmaVerifier() );
			aParam.setNumberFormat(ratioNF);
			aParam.addHelp(helpIconURL, getHelp("sigma.html"));
			aParam.setDescription("Ratio of static density at altitude to that at sea level.");


		//	density parameter
			methodLst = new ParamMethod[2];
			methodLst[0] = new rhofn_sigma("sigma");
			methodLst[1] = new rhofn_M_rhoT("M", "rhoT");
			imgURL = getResource("rhoLabelImg");
			aParam = new AutoParam("rho", imgURL, SlugsPerFoot3.getInstance(), methodLst, pdb );
			aParam.setAvailUnits(densUnits);
			aParam.setNumberFormat(densityNF);
			aParam.setParamVerifier( new DensityVerifier() );
			aParam.addHelp(helpIconURL, getHelp("rho.html"));
			aParam.setDescription("Local static air density.");


		//	pressure parameter
			methodLst = new ParamMethod[2];
			methodLst[0] = new Pfn_delta("delta");
			methodLst[1] = new Pfn_PT_M("PT", "M");
			imgURL = getResource("PLabelImg");
			aParam = new AutoParam("P", imgURL, PoundsForcePerSqFoot.getInstance(), methodLst, pdb );
			aParam.setAvailUnits(presUnits);
			aParam.setParamVerifier( new PressureVerifier() );
			aParam.addHelp(helpIconURL, getHelp("P.html"));
			aParam.setDescription("Local static air pressure.");


		//	temperature parameter
			methodLst = new ParamMethod[2];
			methodLst[0] = new Tfn_theta("theta");
			methodLst[1] = new Tfn_M_TT("M", "TT");
			imgURL = getResource("TLabelImg");
			aParam = new AutoParam("T", imgURL, DegFarenheit.getInstance(), methodLst, pdb );
			aParam.setAvailUnits(tempUnits);
			aParam.setParamVerifier( new TemperatureVerifier() );
			aParam.addHelp(helpIconURL, getHelp("T.html"));
			aParam.setDescription("Local static air temperature.");


		//	speed of sound parameter
			methodLst = new ParamMethod[2];
			methodLst[0] = new afn_theta("theta");
			methodLst[1] = new afn_VT_M("VT", "M");
			imgURL = getResource("aLabelImg");
			aParam = new AutoParam("a", imgURL, Knots.getInstance(), methodLst, pdb );
			aParam.setAvailUnits(spdUnits);
			aParam.setParamVerifier( new SpeedOfSoundVerifier() );
			aParam.addHelp(helpIconURL, getHelp("a.html"));
			aParam.setDescription("Local speed of sound.");


		//	Mach number parameter
			methodLst = new ParamMethod[5];
			methodLst[0] = new Mfn_VT_a("VT", "a");
			methodLst[1] = new Mfn_PT_P("PT", "P");
			methodLst[2] = new Mfn_TT_T("TT", "T");
			methodLst[3] = new Mfn_rhoT_rho("rhoT", "rho");
			methodLst[4] = new Mfn_VC_delta("VC", "delta");
			imgURL = getResource("machLabelImg");
			aParam = new AutoParam("M", imgURL, null, methodLst, pdb );
			aParam.addHelp(helpIconURL, getHelp("Mach.html"));
			aParam.setDescription("Mach number (ratio of true airspeed to local speed of sound).");


		//	True airspeed parameter
			methodLst = new ParamMethod[2];
			methodLst[0] = new VTfn_M_a("M", "a");
			methodLst[1] = new VTfn_VE_sigma("VE", "sigma");
			imgURL = getResource("VTLabelImg");
			aParam = new AutoParam("VT", imgURL, Knots.getInstance(), methodLst, pdb );
			aParam.setAvailUnits(spdUnits);
			aParam.setParamVerifier( new VTVerifier(pdb, "VC", "VE") );
			aParam.addHelp(helpIconURL, getHelp("VT.html"));
			aParam.setDescription("True airspeed (speed of air molecules past vehicle).");


		//	Equivalent airspeed parameter
			methodLst = new ParamMethod[2];
			methodLst[0] = new VEfn_VT_sigma("VT", "sigma");
			methodLst[1] = new VEfn_qbar("qbar");
			imgURL = getResource("VELabelImg");
			aParam = new AutoParam("VE", imgURL, Knots.getInstance(), methodLst, pdb );
			aParam.setAvailUnits(spdUnits);
			aParam.setParamVerifier( new VEVerifier(pdb, "VC", "VT") );
			aParam.addHelp(helpIconURL, getHelp("VE.html"));
			aParam.setDescription("Equivalent airspeed (speed at SL to get the same dynamic pressure).");


		//	Calibrated airspeed parameter
			ParamMethod method = new VCfn_PT_P("PT", "P");
			imgURL = getResource("VCLabelImg");
			aParam = new AutoParam("VC", imgURL, Knots.getInstance(), method, pdb );
			aParam.setAvailUnits(spdUnits);
			aParam.setParamVerifier( new VCVerifier(pdb, "VE", "VT") );
			aParam.addHelp(helpIconURL, getHelp("VC.html"));
			aParam.setDescription("Calibrated airspeed (as would be measured from a pitot tube airspeed sensor).");


		//	Dynamic pressure parameter
			method = new qbarfn_VE("VE");
			imgURL = getResource("qbarLabelImg");
			aParam = new AutoParam("qbar", imgURL, PoundsForcePerSqFoot.getInstance(), method, pdb);
			aParam.setAvailUnits(presUnits);
			aParam.addHelp(helpIconURL, getHelp("qbar.html"));
			aParam.setDescription("Dynamic pressure.");


		//	Total Pressure parameter
			method = new PTfn_M_P("M", "P");
			imgURL = getResource("PTLabelImg");
			aParam = new AutoParam("PT", imgURL, PoundsForcePerSqFoot.getInstance(), method, pdb );
			aParam.setAvailUnits(presUnits);
			aParam.addHelp(helpIconURL, getHelp("PT.html"));
			aParam.setDescription("Total or stagnation pressure.");


		//	Total Temperature parameter
			method = new TTfn_M_T("M", "T");
			imgURL = getResource("TTLabelImg");
			aParam = new AutoParam("TT", imgURL, DegFarenheit.getInstance(), method, pdb );
			aParam.setAvailUnits(tempUnits);
			aParam.addHelp(helpIconURL, getHelp("TT.html"));
			aParam.setDescription("Total or stagnation temperature.");


		//	Total Density parameter
			method = new rhoTfn_M_rho("M", "rho");
			imgURL = getResource("rhoTLabelImg");
			aParam = new AutoParam("rhoT", imgURL, SlugsPerFoot3.getInstance(), method, pdb );
			aParam.setAvailUnits(densUnits);
			aParam.setNumberFormat(densityNF);
			aParam.addHelp(helpIconURL, getHelp("rhoT.html"));
			aParam.setDescription("Total or stagnation density.");


		//	Dynamic Viscosity parameter
			method = new mufn_theta("theta");
			imgURL = getResource("muLabelImg");
			aParam = new AutoParam("mu", imgURL, PoundsPerFeetSecond.getInstance(), method, pdb );
			aParam.setAvailUnits(viscUnits);
			aParam.setNumberFormat(expNF);
			aParam.addHelp(helpIconURL, getHelp("mu.html"));
			aParam.setDescription("Dynamic viscosity of the air.");


		//	Reynolds number per unit length parameter
			method = new RePerLfn_rho_VT_mu("rho", "VT", "mu");
			imgURL = getResource("ReplLabelImg");
			aParam = new AutoParam("Re/l", imgURL, InvFeet.getInstance(), method, pdb );
			aParam.setAvailUnits(invLUnits);
			aParam.setNumberFormat(expNF);
			aParam.addHelp(helpIconURL, getHelp("Repl.html"));
			aParam.setDescription("Reynolds number per unit length.");

			//	Have each parameter link up with the parameters that it depends on.
			AutoParam.linkAllParams(pdb);
			
		}

		/**
		*  Method that uses the Java class loader to return the URL to a resource with the
		*  specified resource bundle item name.
		**/
		private URL getResource(String resName) {
			return this.getClass().getResource(_resBundle.getString(resName));
		}
		
		/**
		*  Method that returns a help method which loads the specified web page from
		*  the "help" sub-directory in the application's JAR file.
		**/
		private BrowserHelp getHelp(String fileName) throws FileNotFoundException, MalformedURLException {
			URL helpURL = getHelpFileURL(fileName);
			BrowserHelp help = new BrowserHelp(helpURL);
			return help;
		}
		
		/**
		*  Asks the user to select an output file and writes the parameters to it.
		**/
		void doSaveAs() {
			// Bring up a file chooser.
			FileDialog fd = new FileDialog( this, "Enter a name for the data file", FileDialog.SAVE );
			fd.setVisible(true);
			String fileName = fd.getFile();
			if ( fileName != null ) {

				// The user has supplied a file name/path.
				File theFile = new File( fd.getDirectory(), fileName );
				
				// Write out the values of all the parameters to a text file.
				writeParamDB(theFile);
			}
		}
		
		/**
		*  Method that writes out all the parameters in the parameter database
		*  to the specified text file.
		**/
		private void writeParamDB(File theFile) {
		
			try {
				//	Create a writer accessing the file.
				BufferedWriter out = new BufferedWriter(new FileWriter(theFile));
				
				//	Write out a header.
				out.write("//  File created by:  " + _resBundle.getString("appName") + ", " + _resBundle.getString("appVersion"));
				out.newLine();
				out.write("//  Date written:  " + DateFormat.getDateTimeInstance().format( new Date() ));
				out.newLine();
				out.newLine();
				
				// Now loop over all the parameters and write out each one.
				int length = pLabels.length;
				for (int i=0; i < length; ++i) {
					AutoParam theParam = (AutoParam) pdb.get(pLabels[i]);
					
					if (theParam.isDefined()) {
						//	Get an appropriate number format.
						NumberFormat nf = theParam.getNumberFormat();
						if (nf == null)
							nf = NumberFormat.getInstance();
					
						//	Get the label for the parameter.
						String label = theParam.getLabel();
					
						//	Get the units for the parameter.
						Unit unit = theParam.getUnits();
					
						//	Write out the parameter.
						if (theParam.isManuallyInput())
							out.write("Input   ");
						else
							out.write("        ");

						out.write( addSpaces(16, label + " = ") );
						out.write( formatNumber(16, nf, theParam.getValue()) );
						if (unit != null)
							out.write( " " + unit.getAbreviation() );
						out.newLine();

					}
				}

				//	Close the writer now that we are done with it.
				out.close();
				
			} catch (IOException e) {
				JOptionPane.showMessageDialog( this, e.toString(), "I/O Error",
							JOptionPane.ERROR_MESSAGE );
				
			} catch (Throwable e) {
				System.err.println("Error:  " + e);
				e.printStackTrace();
				JOptionPane.showMessageDialog( this, e.toString(), "Unknown Error",
							JOptionPane.ERROR_MESSAGE );
			}
		}

	}   //  end class AppWindow
	
}   //  end class Atmosphere
