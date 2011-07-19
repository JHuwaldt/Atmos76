/*
*   VEfn_qbar -- Calculates equivelent airspeed as a function of qbar.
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
*  Calculates equivalent airspeed based on dynamic pressure.
*
*  <p>  Modified by:  Joseph A. Huwaldt  </p>
*
*  @author   Joseph A. Huwaldt   Date:  November 2, 1999
*  @version  April 11, 2001
**/
public class VEfn_qbar extends ParamMethod implements AtmosSharedData {
	
	/**
	*  Constructor for this method.
	*
	*  @param   qbar  Label for the "dynamic pressure" parameter.
	**/
	public VEfn_qbar(String qbar) {
		inputLabels = new String[1];
		inputLabels[0] = qbar;
	}
	
	
	/**
	*  Calculates equivalent airspeed based on the dynamic pressure.
	*  Method:  VE = sqrt(2*qbar/RHO0)
	*
	*  @param   inputs  Array of input parameters.
	*                   [0=dynamic pressure (qbar)].
	*  @return  Equivalent airspeed (VE) in m/s.
	**/
	public float calc(float[] inputs) {
		float qbar = inputs[0];		
		float rho0 = atmosModel.RHO0();		//	Is in kg/L.
		
		//	Convert rho from reference units to kg/m^3
		Unit aUnit = KilogramsPerMeter3.getInstance();
		rho0 = (float)aUnit.convertFromRef( rho0 );
		
		float VE = (float)Math.sqrt(2.F*qbar/rho0);
		
		return VE;
	}

}
