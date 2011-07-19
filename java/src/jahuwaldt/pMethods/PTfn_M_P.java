/*
*   PTfn_M_P -- Calculates total pressure as a function of M and P.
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
*  Calculates total pressure based on Mach number and
*  static pressure at alititude.
*
*  <p>  Modified by:  Joseph A. Huwaldt    </p>
*
*  @author  Joseph A. Huwaldt   Date: October 18, 1998
*  @version April 11, 2001
**/
public class PTfn_M_P extends ParamMethod implements AtmosSharedData {
	
	/**
	*  Constructor for this method.
	*
	*  @param   M	Label for the "Mach number" parameter.
	*  @param   P	Label for the "static pressure" parameter.
	**/
	public PTfn_M_P(String M, String P) {
		inputLabels = new String[2];
		inputLabels[0] = M;
		inputLabels[1] = P;
	}
	
	
	/**
	*  Calculates total pressure based on Mach number and static pressure at alititude.
	*  Method:  PT = P*(1 + (gam-1)/2*M^2)^( gam/(gam-1) )
	*
	*  @param   inputs  Array of input parameters.
	*                   [0=Mach number (M), 1=static pressure at altitude (P)].
	*  @return  Total pressure (PT) in N/m^2.
	**/
	public float calc(float[] inputs) {
		float M = inputs[0];
		float P = inputs[1];				//	Is in N/m^2
		double gam = GAMMA;
		
		double temp = 1. + 0.5*(gam-1.)*M*M;
		temp = Math.pow(temp, gam/(gam-1.));
		
		float PT = P*(float)temp;
		
		return PT;
	}

}


