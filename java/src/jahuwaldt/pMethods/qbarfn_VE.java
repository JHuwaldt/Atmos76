/*
*   qbarfn_VE -- Calculates dynamic pressure as a function of VE.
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

import jahuwaldt.tools.ParamTools.*;
import jahuwaldt.tools.units.*;

/**
*  Calculates dynamic pressure based on equivalent airspeed.
*
*  <p>  Modified by:  Joseph A. Huwaldt   </p>
*
*  @author   Joseph A. Huwaldt  Date: October 18, 1998
*  @version  April 11, 2001
**/
public class qbarfn_VE extends ParamMethod implements AtmosSharedData {
	
	/**
	*  Constructor for this method.
	*
	* @param   VE  Label for the "equivalent airspeed" parameter.
	**/
	public qbarfn_VE(String VE) {
		inputLabels = new String[1];
		inputLabels[0] = VE;
	}
	
	
	/**
	*  Calculates dynamic pressure based on equivalent airspeed.
	*  Method:  qbar = 1/2*RHO0*VE^2
	*
	*  @param   inputs  Array of input parameters.
	*                   [0=equivalent airspeed (VE)].
	*  @return  Dynamic pressure (qbar) in N/m^2.
	**/
	public float calc(float[] inputs) {
		float VE = inputs[0];				//	Is in m/s
		float rho0 = atmosModel.RHO0();		//	Is in kg/L.
		
		//	Convert rho from reference units to kg/m^3
		Unit aUnit = KilogramsPerMeter3.getInstance();
		rho0 = (float)aUnit.convertFromRef( rho0 );
		
		float qbar = 0.5F*rho0*VE*VE;		//	Is in kg/m-s^2 or N/m^2.
		
		return qbar;
	}

}


