/*
*   VCVerifier -- Verifies that calibrated airspeed inputs are reasonable.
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
import jahuwaldt.tools.ParamTools.*;


/**
*  Verifies that the calibrated airspeed entered is not greater than VT or
*  less than VE.
*
*  <p>  Modified by:  Joseph A. Huwaldt   </p>
*
*  @author   Joseph A. Huwaldt    Date:  November 2, 1998
*  @version  October 7, 2001
**/
public class VCVerifier implements ParamVerifier {
	private ParamDatabase pdb;
	private String VElabel, VTlabel;
	
	/**
	*  Constructs a verifier.
	*
	*  @param  paramDB       A reference to the parameter database.  This is
	*                        required so that the verifier can extract the
	*                        values of other parameters.
	*  @param  labelVE       Label for the equivalent airspeed parameter.
	*  @param  labelVT       Label for the true airspeed parameter.
	**/
	public VCVerifier(ParamDatabase paramDB, String labelVE, String labelVT) {
		pdb = paramDB;
		VElabel = labelVE;
		VTlabel = labelVT;
	}
	
	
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
									"Calibrated airspeed can not be negative.",
									"Out of Range",
									JOptionPane.ERROR_MESSAGE );

		} else {
			AutoParam VEp = (AutoParam)pdb.get(VElabel);	//	Get reference to our VE parameter.
			float VE = VEp.getValueRU();
			AutoParam VTp = (AutoParam)pdb.get(VTlabel);	//	Get reference to our VT parameter.
			float VT = VTp.getValueRU();
			
			if ( VTp.isManuallyInput() && outValue > VT ) {
				outValue = VT;
				
				JOptionPane.showMessageDialog ( root,
									"Calibrated airspeed can not be greater than true airspeed.",
									"Out of Range",
									JOptionPane.ERROR_MESSAGE );
							
			} else if ( VEp.isManuallyInput() && outValue < VE ) {
				outValue = VE;
				
				JOptionPane.showMessageDialog ( root,
									"Calibrated airspeed can not be less than equivelent airspeed.",
									"Out of Range",
									JOptionPane.ERROR_MESSAGE );
			}
		}
		
		return outValue;
	}

}

