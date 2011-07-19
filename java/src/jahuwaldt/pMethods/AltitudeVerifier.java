/*
*   AltitudeVerifier -- Verifies that altitude inputs are reasonable.
*   
*   Copyright (C) 1999 - 2006 by Joseph A. Huwaldt
*   All rights reserved.
*   
*   This library is free software; you can redistribute it and/or
*   modify it under the terms of the GNU Library General Public
*   License as published by the Free Software Foundation; either
*   version 2 of the License, or (at your option) any later version.
*   
*   This library is distributed in the hope that it will be useful,
*   but WITHOUT ANY WARRANTY; without even the implied warranty of
*   MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
*   Library General Public License for more details.
**/
package jahuwaldt.pmethods.stdatmos;

import java.awt.Component;
import javax.swing.*;
import jahuwaldt.tools.ParamTools.ParamVerifier;


/**
*  <p>  Verifies that the altitude the user entered is between 0 and 86km.  </p>
*
*  <p>  Modified by:  Joseph A. Huwaldt  </p>
*
*  @author   Joseph A. Huwaldt   Date:  September 30, 1998
*  @version  October 3, 2001
**/
public class AltitudeVerifier implements ParamVerifier {
	
	/**
	*  Check to see if the input value is valid for this parameter.
	*
	*  @param   root   The root component containing the parameter input text field
	*                  for the parameter being verified.
	*  @param   value  The value of the parameter as input by the user.
	*  @return  If "value" is valid, it should be output.  If "value" is invalid or
	*           out of range, a valid value is output or Float.NaN if nothing else.
	*           If ParamInput (which calls this routine) recieves a value of Float.NaN,
	*           it will clear the parameter.
	**/
	public float check(Component root, float value) {
		float outValue = value;
		
		if (outValue < 0F) {
			outValue = 0F;
			
			JOptionPane.showMessageDialog ( root,
                                "Altitude must be positive (but less than 86000 meters).",
								"Out of Range",
								JOptionPane.ERROR_MESSAGE );

		} else if (outValue > 86000F) {
			outValue = 86000F;
			
			JOptionPane.showMessageDialog ( root,
								"Altitude must be less than 86000 meters (but positive).",
								"Out of Range",
								JOptionPane.ERROR_MESSAGE );
		}
		
		return outValue;
	}

}

