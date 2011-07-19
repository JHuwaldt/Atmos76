/*
*  Atmosphere  -- A Java Application that calculates the 1976 Standard Atmosphere parameters.
*  Copyright (C) 1998-2008, Joseph A. Huwaldt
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
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.util.Date;
import java.text.NumberFormat;
import java.text.DecimalFormat;
import java.text.DateFormat;
import java.net.URL;
import java.net.MalformedURLException;
import java.io.File;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.HyperlinkEvent;
import javax.swing.event.HyperlinkListener;

import com.Ostermiller.util.Browser;

import net.roydesign.mac.MRJAdapter;
import net.roydesign.app.QuitJMenuItem;
import net.roydesign.app.AboutJMenuItem;
import net.roydesign.ui.StandardMacAboutFrame;

import jahuwaldt.swing.MDIApplication;
import jahuwaldt.swing.AppUtilities;
import jahuwaldt.swing.SplashScreen;
import jahuwaldt.swing.MacOSUtilities;
import jahuwaldt.util.ExponentialFormat;
import jahuwaldt.util.BrowserHelp;
import jahuwaldt.tools.units.*;
import jahuwaldt.tools.ParamTools.*;
import jahuwaldt.pmethods.stdatmos.*;
import jahuwaldt.util.URLFactory;


/**
*  Application to calculate the parameters related to a standard atmosphere model.
*
*  <p>  Modified by:  Joseph A. Huwaldt   </p>
*
*  @author  Joseph A. Huwaldt   Date: September 29, 1998
*  @version January 27, 2008
**/
public class Atmosphere extends MDIApplication {
	private static final short	fWidth = 680;			//	Application frame width & height.
	private static final short	fHeight = 440;
	private static final String aName = "1976 Standard Atmosphere";	//	Application/Applet Title or Name.
	private static final String	aVersion = "Version 1.3.3";		//	Version string.
	private static final String aAuthor = "Joseph A. Huwaldt";	//	Author string.
	private static final String aModDate = "January 27, 2008";	//	Modification date string.
	private static final String cwYear = "1998-2008";			//	Copywrite year.
	
	//	URL to location where resources (images) are stored.
	private static URL resourceBase;
	
	//  The default file name given to this application.
	private static final String kAppName = "Atmosphere";
	
	// Definition for our application's menus.
	private static final 
		String[][] fileMStrings = { { "New", "N", "handleNew" },
									{ "Open...", "O", null },
									{ null, null, null },
									{ "Close", "W", "handleClose" },
									{ "Save", "S", null },
									{ "Save As...", null, "handleSaveAs" } };

	private static final 
		String[][] editMStrings = { { "Undo", "Z", null },
									{ null, null, null },
									{ "Cut", "X", null },
									{ "Copy", "C", null },
									{ "Paste", "V", null } };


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

			//  Initialize the Browser Opener class.
			Browser.init();
			
			// Display splash screen at applications startup.
			resourceBase = URLFactory.newURL("clsloader:.");
			URL resource = URLFactory.newURL(resourceBase, "images/Splash.gif");
			SplashScreen splash = new SplashScreen(resource, null, SplashScreen.ONE_SECOND*4);

			// Create an instance of our application.
			Atmosphere application = new Atmosphere();
		
		} catch (ParamException e) {
			JOptionPane.showMessageDialog( null, e.getMessage(), "Parameter Error",
								JOptionPane.ERROR_MESSAGE );
			e.printStackTrace();
			System.exit(0);
		    
	    } catch (MalformedURLException e) {
			JOptionPane.showMessageDialog( null, e.getMessage(), "Parameter Display Error",
						JOptionPane.ERROR_MESSAGE );
			e.printStackTrace();
			System.exit(0);
			
	    } catch (Throwable e) {
			e.printStackTrace();
			AppUtilities.showException(null, "Unexpected Error",
					"Copy the following message and e-mail it to the author:", e);
			System.exit(0);
	    }
	    
	}
	
	/**
	*  Constructor for our standard atmosphere application.
	**/
	public Atmosphere() throws Exception {
	    super(aName);
		
		//  Create the menu bar.
		JMenuBar menuBar = createMenuBar();
	    
		// Add the menu bar to this application.
		//  Cause the application to stay open when the last window is closed under MacOS.
		//  When the last window is closed, a menu bar will remain for the application with no
		//  window open.  This is standard MacOS behavior and will do nothing on other platforms.
		setFramelessJMenuBar( menuBar );
		
		//  Create a main window frame for this application.
		new AtmosphereWindow();
		
	}
	

	//-----------------------------------------------------------------------------------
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
	private static JPanel layoutOrderedParams(ParamDatabase pdb, String[] pLabels) throws MalformedURLException {
		int	i = 0;
		int columns = 3;
		AutoParam theParam;
		AutoParamInput	thePI=null;
		int xPos=0, yPos=0;
		
		//	Set up for grid layout.
		GridBagConstraints constraints = new GridBagConstraints();
		GridBagLayout gridbag = new GridBagLayout();
		JPanel panel = new JPanel(gridbag);
		
		//	Loop over elements in database, placing each one in this container.
		int length = pLabels.length;
		while ( i < length ) {
			AppUtilities.buildConstraints(constraints, xPos,yPos, 1,1, 100/columns, 10);
			constraints.fill = GridBagConstraints.BOTH;		//	How the component should fill cell.
			constraints.anchor = GridBagConstraints.CENTER;	//	Justification in cell
			
			//	Get the next element from database.
			theParam = (AutoParam)pdb.get(pLabels[i]);
			
			if (theParam == null)
				throw new NullPointerException("Parameter " + pLabels[i] + " not found in database.");
				
			//	Create text field for inputing this parameter's value.
			thePI = new AutoParamInput( theParam );
			gridbag.setConstraints(thePI, constraints);
			panel.add(thePI);
			
			++xPos;
			if (xPos >= columns) {
				xPos = 0;
				++yPos;
			}
			
			++i;
		}
		
		return panel;
	}
		

	/**
	*  Handle the user choosing the "New..." from the File
	*  menu.  Creates and returns a reference to a new document window.
	**/
	public Frame handleNew( ActionEvent event ) {
		Frame window = null;
		try {
		
		    // Create an new instance of this application's window.
		    window = new AtmosphereWindow();
		    
		} catch (ParamException e) {
			JOptionPane.showMessageDialog( null, e.getMessage(), "Parameter Error",
								JOptionPane.ERROR_MESSAGE );
			e.printStackTrace();
		    
	    } catch (MalformedURLException e) {
			JOptionPane.showMessageDialog( null, e.getMessage(), "Parameter Display Error",
								JOptionPane.ERROR_MESSAGE );
			e.printStackTrace();
			
	    } catch (Exception e) {
			e.printStackTrace();
			AppUtilities.showException(null, "Unexpected Error",
								"Copy the following message and e-mail it to the author:", e);
	    }

		return window;
	}


	/**
	*  Handle the user choosing the "Save As..." from the File
	*  menu.  Saves the values of each parameter to a text file.
	**/
	public void handleSaveAs( ActionEvent event ) {
		AtmosphereWindow topWindow = (AtmosphereWindow)getTopWindow();
		if (topWindow != null)
			topWindow.doSaveAs();
	}


	/**
	*  Initializes and displays the menus associated with this application.
	**/
	private JMenuBar createMenuBar() throws NoSuchMethodException {

		//  Create a menu bar.
		JMenuBar menuBar = new JMenuBar();
	
		// Set up the file menu.
		JMenu menu = AppUtilities.buildMenu( this, "File", fileMStrings );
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
		menu = AppUtilities.buildMenu( this, "Edit", editMStrings );
		menuBar.add( menu );
		
		//	Create an about menu item.
		AboutJMenuItem about = this.getAboutJMenuItem();
		about.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				//  Load in the application's icon image.
				Icon appIcon = null;
				try {
					URL imgURL = URLFactory.newURL(resourceBase, "images/Icon64x64.gif");
					appIcon = new ImageIcon(imgURL);
				} catch (Exception ex) {ex.printStackTrace();}
				
				//  Create a standard looking dialog box that displays the credits.
				String credits = "<html><body><b>Author:</b><br>" + aAuthor + "<br>";
				credits += "<a href=\"mailto:jhuwaldt@mac.com\">jhuwaldt@mac.com</a><br>";
				credits += "<br><b>Special thanks to:</b>";
				credits += "<br>MRJ Adapter: <a href=\"http://homepage.mac.com/sroy/mrjadapter/\">http://homepage.mac.com/sroy/mrjadapter/</a><br>";
				credits += "by Steve Roy:  <a href=\"sroy@mac.com\">sroy@mac.com</a><br>";
				credits += "<br>Browser Opener: <a href=\"http://www.ostermiller.org/utils/Browser.html\">http://www.ostermiller.org/utils/Browser.html</a><br>";
				credits += "by <a href=\"http://ostermiller.org/contact.pl?regarding=Java+Utilities\">Stephen Ostermiller</a>";
				credits += "<P ALIGN=CENTER><BR>" + aName + " comes with ABSOLUTELY NO WARRANTY;";
				credits += "<BR>This is free software, and you are welcome to redistribute ";
				credits += "it and it's source code under certain conditions.";
				credits += "<BR>Source code is available at:";
				credits += "<BR><a href=\"http://homepage.mac.com/jhuwaldt/java/\">";
				credits += "http://homepage.mac.com/jhuwaldt/java/</a></P>";
				credits += "</body></html>";
				StandardMacAboutFrame f = new StandardMacAboutFrame(aName, aVersion);
				f.setApplicationIcon(appIcon);
				f.setCopyright("Copyright " + cwYear + ", " + aAuthor);
				f.setCredits(credits, "text/html");
				f.setHyperlinkListener(new HyperlinkListener() {
					public void hyperlinkUpdate(HyperlinkEvent e) {
						if (e.getEventType() == HyperlinkEvent.EventType.ACTIVATED) {
							try {
								//  Display the selected URL in the default browser for this platform.
								Browser.displayURL(e.getURL().toString());
							} catch (Exception ex) {
								AppUtilities.showException(null, "Unexpected Error",
									"Copy the following message and e-mail it to the author:", ex);
								ex.printStackTrace();
							}
						}
					}
				});
				f.show();
			}
		});
		

		//	Create a "Help" menu for non-MacOS platforms.
		if (!about.isAutomaticallyPresent()) {
			//	Create Help menu.
			menu = new JMenu("Help");
			menuBar.add(menu);
			
			//	Add the "About" item to the Help menu.
			menu.add(about);
		}
		

		return menuBar;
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


	private static int windowCount = 0;
	
	/**
	*  The main window frame for this application.
	**/
	private class AtmosphereWindow extends JFrame {
	
		//  A database to hold our parameters.
		private ParamDatabase pdb = new ParamDatabase();
	
		/**
		*  Construct a new AtmosphereWindow instance.
		**/
		AtmosphereWindow() throws Exception {
			super (aName + (++windowCount>1?" " + String.valueOf(windowCount):""));
		
			//  Have the window dispose of itself when it closes.
			this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		
			//  Create a menu bar for this window.
			JMenuBar menuBar = createMenuBar();
			setJMenuBar(menuBar);
	    
			
			//	Create parameter objects for each of this program's parameters.
			initParams();
			
			//	Display input boxes for all the parameters in this window.
			int i = 0;
			pLabels = new String[18];
			pLabels[i] = "altitude";	++i;
			pLabels[i] = "rho";		++i;
			pLabels[i] = "P";		++i;
			pLabels[i] = "T";		++i;
			pLabels[i] = "a";		++i;
			pLabels[i] = "M";		++i;
			pLabels[i] = "VT";		++i;
			pLabels[i] = "VE";		++i;
			pLabels[i] = "VC";		++i;
			pLabels[i] = "qbar";	++i;
			pLabels[i] = "rhoT";	++i;
			pLabels[i] = "PT";		++i;
			pLabels[i] = "TT";		++i;
			pLabels[i] = "mu";		++i;
			pLabels[i] = "Re/l";	++i;
			pLabels[i] = "sigma";	++i;
			pLabels[i] = "delta";	++i;
			pLabels[i] = "theta";	++i;
			
			//	Layout the content of the frame.
			Container cp = this.getContentPane();
			cp.setLayout(new BorderLayout());
			
			// Create an info region at the top.
			cp.add("North", layoutInfoRgn(aName, aVersion, "Written by:  " + aAuthor, aModDate));

			//	Add the input parameters to be displayed to the window.
			cp.add("Center", layoutOrderedParams(pdb, pLabels));

			//  Size the window and then display it.
			AppUtilities.positionWindow( this, fWidth, fHeight );
		    this.show();
			
			//  Add this window to the list of open windows maintained by MDIApplication.
			addWindow(this);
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


		//	Get URL to the Help button image.
			URL helpIconURL = URLFactory.newURL(resourceBase, "images/HelpUp.gif");
			
			
		//	altitude parameter
			// Create calculation methods.
			ParamMethod[] methodLst = new ParamMethod[5];
			methodLst[0] = new hfn_delta("delta");
			methodLst[1] = new hfn_theta("theta");
			methodLst[2] = new hfn_sigma("sigma");
			methodLst[3] = new hfn_VE_M("VE", "M");
			methodLst[4] = new hfn_VE_VC("VE", "VC");
			// Create the new parameter object.
			URL imgURL = URLFactory.newURL(resourceBase, "images/altitude.gif");
			AutoParam aParam = new AutoParam("altitude", imgURL,
												Feet.getInstance(), methodLst, pdb );
			//	Add list of available units to the parameter.
			aParam.setAvailUnits(lengthUnits);
			//	Add a verifier method for this parameter.
			aParam.setParamVerifier( new AltitudeVerifier() );
			//	Add help information for this parameter.
			File resource = MacOSUtilities.getResource("altitude.html", "help", kAppName);
			BrowserHelp help = new BrowserHelp(new URL(docBase, resource.getPath()));
			aParam.addHelp(helpIconURL, help);
			aParam.setDescription("Geometric altitude above the Mean Sea Level.");
			
			
		//	theta parameter
			methodLst = new ParamMethod[3];
			methodLst[0] = new thetafn_h("altitude");
			methodLst[1] = new thetafn_T("T");
			methodLst[2] = new thetafn_a("a");
			imgURL = URLFactory.newURL(resourceBase, "images/theta.gif");
			aParam = new AutoParam("theta", imgURL, null, methodLst, pdb );
			aParam.setParamVerifier( new ThetaVerifier() );
			aParam.setNumberFormat(ratioNF);
			resource = MacOSUtilities.getResource("theta.html", "help", kAppName);
			help = new BrowserHelp(new URL(docBase, resource.getPath()));
			aParam.addHelp(helpIconURL, help);
			aParam.setDescription("Ratio of static temperature at altitude to that at sea level.");
			

		//	delta parameter
			methodLst = new ParamMethod[3];
			methodLst[0] = new deltafn_h("altitude");
			methodLst[1] = new deltafn_P("P");
			methodLst[2] = new deltafn_VC_M("VC", "M");
			imgURL = URLFactory.newURL(resourceBase, "images/delta.gif");
			aParam = new AutoParam("delta", imgURL, null, methodLst, pdb );
			aParam.setParamVerifier( new DeltaVerifier() );
			aParam.setNumberFormat(ratioNF);
			resource = MacOSUtilities.getResource("delta.html", "help", kAppName);
			help = new BrowserHelp(new URL(docBase, resource.getPath()));
			aParam.addHelp(helpIconURL, help);
			aParam.setDescription("Ratio of static pressure at altitude to that at sea level.");


		//	sigma parameter
			methodLst = new ParamMethod[3];
			methodLst[0] = new sigmafn_h("altitude");
			methodLst[1] = new sigmafn_rho("rho");
			methodLst[2] = new sigmafn_VE_VT("VE", "VT");
			imgURL = URLFactory.newURL(resourceBase, "images/sigma.gif");
			aParam = new AutoParam("sigma", imgURL, null, methodLst, pdb );
			aParam.setParamVerifier( new SigmaVerifier() );
			aParam.setNumberFormat(ratioNF);
			resource = MacOSUtilities.getResource("sigma.html", "help", kAppName);
			help = new BrowserHelp(new URL(docBase, resource.getPath()));
			aParam.addHelp(helpIconURL, help);
			aParam.setDescription("Ratio of static density at altitude to that at sea level.");


		//	density parameter
			methodLst = new ParamMethod[2];
			methodLst[0] = new rhofn_sigma("sigma");
			methodLst[1] = new rhofn_M_rhoT("M", "rhoT");
			imgURL = URLFactory.newURL(resourceBase, "images/rho.gif");
			aParam = new AutoParam("rho", imgURL, SlugsPerFoot3.getInstance(), methodLst, pdb );
			aParam.setAvailUnits(densUnits);
			aParam.setNumberFormat(densityNF);
			aParam.setParamVerifier( new DensityVerifier() );
			resource = MacOSUtilities.getResource("rho.html", "help", kAppName);
			help = new BrowserHelp(new URL(docBase, resource.getPath()));
			aParam.addHelp(helpIconURL, help);
			aParam.setDescription("Local static air density.");


		//	pressure parameter
			methodLst = new ParamMethod[2];
			methodLst[0] = new Pfn_delta("delta");
			methodLst[1] = new Pfn_PT_M("PT", "M");
			imgURL = URLFactory.newURL(resourceBase, "images/P.gif");
			aParam = new AutoParam("P", imgURL, PoundsForcePerSqFoot.getInstance(), methodLst, pdb );
			aParam.setAvailUnits(presUnits);
			aParam.setParamVerifier( new PressureVerifier() );
			resource = MacOSUtilities.getResource("P.html", "help", kAppName);
			help = new BrowserHelp(new URL(docBase, resource.getPath()));
			aParam.addHelp(helpIconURL, help);
			aParam.setDescription("Local static air pressure.");


		//	temperature parameter
			methodLst = new ParamMethod[2];
			methodLst[0] = new Tfn_theta("theta");
			methodLst[1] = new Tfn_M_TT("M", "TT");
			imgURL = URLFactory.newURL(resourceBase, "images/T.gif");
			aParam = new AutoParam("T", imgURL, DegFarenheit.getInstance(), methodLst, pdb );
			aParam.setAvailUnits(tempUnits);
			aParam.setParamVerifier( new TemperatureVerifier() );
			resource = MacOSUtilities.getResource("T.html", "help", kAppName);
			help = new BrowserHelp(new URL(docBase, resource.getPath()));
			aParam.addHelp(helpIconURL, help);
			aParam.setDescription("Local static air temperature.");


		//	speed of sound parameter
			methodLst = new ParamMethod[2];
			methodLst[0] = new afn_theta("theta");
			methodLst[1] = new afn_VT_M("VT", "M");
			imgURL = URLFactory.newURL(resourceBase, "images/a.gif");
			aParam = new AutoParam("a", imgURL, Knots.getInstance(), methodLst, pdb );
			aParam.setAvailUnits(spdUnits);
			aParam.setParamVerifier( new SpeedOfSoundVerifier() );
			resource = MacOSUtilities.getResource("a.html", "help", kAppName);
			help = new BrowserHelp(new URL(docBase, resource.getPath()));
			aParam.addHelp(helpIconURL, help);
			aParam.setDescription("Local speed of sound.");


		//	Mach number parameter
			methodLst = new ParamMethod[5];
			methodLst[0] = new Mfn_VT_a("VT", "a");
			methodLst[1] = new Mfn_PT_P("PT", "P");
			methodLst[2] = new Mfn_TT_T("TT", "T");
			methodLst[3] = new Mfn_rhoT_rho("rhoT", "rho");
			methodLst[4] = new Mfn_VC_delta("VC", "delta");
			imgURL = URLFactory.newURL(resourceBase, "images/Mach.gif");
			aParam = new AutoParam("M", imgURL, null, methodLst, pdb );
			resource = MacOSUtilities.getResource("Mach.html", "help", kAppName);
			help = new BrowserHelp(new URL(docBase, resource.getPath()));
			aParam.addHelp(helpIconURL, help);
			aParam.setDescription("Mach number (ratio of true airspeed to local speed of sound).");


		//	True airspeed parameter
			methodLst = new ParamMethod[2];
			methodLst[0] = new VTfn_M_a("M", "a");
			methodLst[1] = new VTfn_VE_sigma("VE", "sigma");
			imgURL = URLFactory.newURL(resourceBase, "images/VT.gif");
			aParam = new AutoParam("VT", imgURL, Knots.getInstance(), methodLst, pdb );
			aParam.setAvailUnits(spdUnits);
			aParam.setParamVerifier( new VTVerifier(pdb, "VC", "VE") );
			resource = MacOSUtilities.getResource("VT.html", "help", kAppName);
			help = new BrowserHelp(new URL(docBase, resource.getPath()));
			aParam.addHelp(helpIconURL, help);
			aParam.setDescription("True airspeed (speed of air molecules past vehicle).");


		//	Equivalent airspeed parameter
			methodLst = new ParamMethod[2];
			methodLst[0] = new VEfn_VT_sigma("VT", "sigma");
			methodLst[1] = new VEfn_qbar("qbar");
			imgURL = URLFactory.newURL(resourceBase, "images/VE.gif");
			aParam = new AutoParam("VE", imgURL, Knots.getInstance(), methodLst, pdb );
			aParam.setAvailUnits(spdUnits);
			aParam.setParamVerifier( new VEVerifier(pdb, "VC", "VT") );
			resource = MacOSUtilities.getResource("VE.html", "help", kAppName);
			help = new BrowserHelp(new URL(docBase, resource.getPath()));
			aParam.addHelp(helpIconURL, help);
			aParam.setDescription("Equivalent airspeed (speed at SL to get the same dynamic pressure).");


		//	Calibrated airspeed parameter
			ParamMethod method = new VCfn_PT_P("PT", "P");
			imgURL = URLFactory.newURL(resourceBase, "images/VC.gif");
			aParam = new AutoParam("VC", imgURL, Knots.getInstance(), method, pdb );
			aParam.setAvailUnits(spdUnits);
			aParam.setParamVerifier( new VCVerifier(pdb, "VE", "VT") );
			resource = MacOSUtilities.getResource("VC.html", "help", kAppName);
			help = new BrowserHelp(new URL(docBase, resource.getPath()));
			aParam.addHelp(helpIconURL, help);
			aParam.setDescription("Calibrated airspeed (as would be measured from a pitot tube airspeed sensor).");


		//	Dynamic pressure parameter
			method = new qbarfn_VE("VE");
			imgURL = URLFactory.newURL(resourceBase, "images/qbar.gif");
			aParam = new AutoParam("qbar", imgURL, PoundsForcePerSqFoot.getInstance(), method, pdb);
			aParam.setAvailUnits(presUnits);
			resource = MacOSUtilities.getResource("qbar.html", "help", kAppName);
			help = new BrowserHelp(new URL(docBase, resource.getPath()));
			aParam.addHelp(helpIconURL, help);
			aParam.setDescription("Dynamic pressure.");


		//	Total Pressure parameter
			method = new PTfn_M_P("M", "P");
			imgURL = URLFactory.newURL(resourceBase, "images/PT.gif");
			aParam = new AutoParam("PT", imgURL, PoundsForcePerSqFoot.getInstance(), method, pdb );
			aParam.setAvailUnits(presUnits);
			resource = MacOSUtilities.getResource("PT.html", "help", kAppName);
			help = new BrowserHelp(new URL(docBase, resource.getPath()));
			aParam.addHelp(helpIconURL, help);
			aParam.setDescription("Total or stagnation pressure.");


		//	Total Temperature parameter
			method = new TTfn_M_T("M", "T");
			imgURL = URLFactory.newURL(resourceBase, "images/TT.gif");
			aParam = new AutoParam("TT", imgURL, DegFarenheit.getInstance(), method, pdb );
			aParam.setAvailUnits(tempUnits);
			resource = MacOSUtilities.getResource("TT.html", "help", kAppName);
			help = new BrowserHelp(new URL(docBase, resource.getPath()));
			aParam.addHelp(helpIconURL, help);
			aParam.setDescription("Total or stagnation temperature.");


		//	Total Density parameter
			method = new rhoTfn_M_rho("M", "rho");
			imgURL = URLFactory.newURL(resourceBase, "images/rhoT.gif");
			aParam = new AutoParam("rhoT", imgURL, SlugsPerFoot3.getInstance(), method, pdb );
			aParam.setAvailUnits(densUnits);
			aParam.setNumberFormat(densityNF);
			resource = MacOSUtilities.getResource("rhoT.html", "help", kAppName);
			help = new BrowserHelp(new URL(docBase, resource.getPath()));
			aParam.addHelp(helpIconURL, help);
			aParam.setDescription("Total or stagnation density.");


		//	Dynamic Viscosity parameter
			method = new mufn_theta("theta");
			imgURL = URLFactory.newURL(resourceBase, "images/mu.gif");
			aParam = new AutoParam("mu", imgURL, PoundsPerFeetSecond.getInstance(), method, pdb );
			aParam.setAvailUnits(viscUnits);
			aParam.setNumberFormat(expNF);
			resource = MacOSUtilities.getResource("mu.html", "help", kAppName);
			help = new BrowserHelp(new URL(docBase, resource.getPath()));
			aParam.addHelp(helpIconURL, help);
			aParam.setDescription("Dynamic viscosity of the air.");


		//	Reynolds number per unit length parameter
			method = new RePerLfn_rho_VT_mu("rho", "VT", "mu");
			imgURL = URLFactory.newURL(resourceBase, "images/Repl.gif");
			aParam = new AutoParam("Re/l", imgURL, InvFeet.getInstance(), method, pdb );
			aParam.setAvailUnits(invLUnits);
			aParam.setNumberFormat(expNF);
			resource = MacOSUtilities.getResource("Repl.html", "help", kAppName);
			help = new BrowserHelp(new URL(docBase, resource.getPath()));
			aParam.addHelp(helpIconURL, help);
			aParam.setDescription("Reynolds number per unit length.");

			//	Have each parameter link up with the parameters that it depends on.
			AutoParam.linkAllParams(pdb);
			
		}

		/**
		*  Asks the user to select an output file and writes the parameters to it.
		**/
		void doSaveAs() {
			// Bring up a file chooser.
			FileDialog fd = new FileDialog( this, "Enter a name for the data file", FileDialog.SAVE );
			fd.show();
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
				out.write("//  File created by:  " + aName + ", " + aVersion);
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

	}   //  end class AtmosphereWindow
	
}   //  end class Atmosphere
