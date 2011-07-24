/*
*   VTVerifier -- Verifies that true airspeed inputs are reasonable.
*   
*   Copyright (C) 1999 - 2011 by Joseph A. Huwaldt
*   All rights reserved.
*   
*   This library is free software; you can redistribute it and/or
*   modify it under the terms of the GNU Lesser General Public
*   License as published by the Free Software Foundation; either
*   version 2.1 of the License, or (at your option) any later version.
*   
*   This library is distributed in the hope that it will be useful,
*   but WITHOUT ANY WARRANTY; without even the implied warranty of
*   MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
*   Library General Public License for more details.
*
*  You should have received a copy of the GNU Lesser General Public License
*  along with this program; if not, write to the Free Software
*  Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
*  Or visit:  http://www.gnu.org/licenses/lgpl.html
**/
package jahuwaldt.js.pmethods.stdatmos;

import java.awt.Component;
import javax.swing.*;
import javax.measure.quantity.Velocity;

import jahuwaldt.js.param.Parameter;
import jahuwaldt.js.ParamTools.*;


/**
*  Verifies that the true airspeed entered is not less than VC or VE.
*
*  <p>  Modified by:  Joseph A. Huwaldt  </p>
*
*  @author   Joseph A. Huwaldt  Date:  November 2, 1998
*  @version  July 23, 2011
**/
public class VTVerifier implements ParamVerifier {
	private ParamDatabase pdb;
	private String VClabel, VElabel;
	
	/**
	*  Constructs a verifier.
	*
	*  @param  paramDB       A reference to the parameter database.  This is
	*                        required so that the verifier can extract the
	*                        values of other parameters.
	*  @param  labelVC       Label for the calibrated airspeed parameter.
	*  @param  labelVE       Label for the equivalent airspeed parameter.
	**/
	public VTVerifier(ParamDatabase paramDB, String labelVC, String labelVE) {
		pdb = paramDB;
		VClabel = labelVC;
		VElabel = labelVE;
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
	public Parameter check(Component root, Parameter value) {
		Parameter outValue = value;
		
		if (outValue.getValue() < 0) {
			outValue = Parameter.ZERO_VELOCITY;
			
			JOptionPane.showMessageDialog ( root,
									"True airspeed can not be negative.",
									"Out of Range",
									JOptionPane.ERROR_MESSAGE );

		} else {
			AutoParam<Velocity> VCp = (AutoParam)pdb.get(VClabel);	//	Get reference to our VC parameter.
			Parameter<Velocity> VC = VCp.get();
			AutoParam<Velocity> VEp = (AutoParam)pdb.get(VElabel);	//	Get reference to our VE parameter.
			Parameter<Velocity> VE = VEp.get();
			
			if ( VCp.isManuallyInput() && outValue.isLessThan(VC) ) {
				outValue = VC;
				
				JOptionPane.showMessageDialog ( root,
									"True airspeed can not be less than calibrated airspeed.",
									"Out of Range",
									JOptionPane.ERROR_MESSAGE );
				
			} else if ( VEp.isManuallyInput() && outValue.isLessThan(VE) ) {
				outValue = VE;
				
				JOptionPane.showMessageDialog ( root,
									"True airspeed can not be less  than equivelent airspeed.",
									"Out of Range",
									JOptionPane.ERROR_MESSAGE );
			}
		}
		
		return outValue;
	}

}
