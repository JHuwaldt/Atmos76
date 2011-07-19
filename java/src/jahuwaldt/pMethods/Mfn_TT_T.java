/*
*   Mfn_TT_T -- Calculates Mach number as a function of TT and T.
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


/**
*  Calculates the Mach number based on total temperature
*  and static temperature.
*
*  <p>  Modified by:  Joseph A. Huwaldt   </p>
*
*  @author   Joseph A. Huwaldt  Date: October 18, 1998
*  @version  May 10, 2001
**/
public class Mfn_TT_T extends ParamMethod implements AtmosSharedData {
	
	/**
	*  Constructor for this method.
	*
	*  @param   TT  Label for the "total temperature" parameter.
	*  @param   T   Label for the "static temperature" parameter.
	**/
	public Mfn_TT_T(String TT, String T) {
		inputLabels = new String[2];
		inputLabels[0] = TT;
		inputLabels[1] = T;
	}
	
	
	/**
	*  Calculates the Mach number based on total temperature and static temperature.
	*  Method:  M = sqrt(2/(gam-1)*( (TT/T) - 1))
	*
	*  @param   inputs  Array of input parameters.
	*                   [0=total temperature (TT), 1=static temperature at altitude (T)].
	*  @return  Mach number (M).
	**/
	public float calc(float[] inputs) {
		float TT = inputs[0];
		float T = inputs[1];
		double	gam = GAMMA;
		
		float M = (float)Math.sqrt((2./(gam-1.)*(TT/T - 1.)));
		
		return M;
	}

}
