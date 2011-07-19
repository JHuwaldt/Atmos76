/*
*   TTfn_M_T -- Calculates total temperature as a function of M and T.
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
*  Calculates total temperature based on Mach number and
*  static temp at alititude.
*
*  <p>  Modified by:  Joseph A. Huwaldt    </p>
*
*  @author  Joseph A. Huwaldt   Date: October 24, 1998
*  @version April 11, 2001
**/
public class TTfn_M_T extends ParamMethod implements AtmosSharedData {
	
	/**
	*  Constructor for this method.
	*
	*  @param   M	Label for the "Mach number" parameter.
	*  @param   T	Label for the "static temperature" parameter.
	**/
	public TTfn_M_T(String M, String T) {
		inputLabels = new String[2];
		inputLabels[0] = M;
		inputLabels[1] = T;
	}
	
	
	/**
	*  Calculates total temperature based on Mach number and static temp at alititude.
	*  Method:  TT = T*(1 + (gam-1)/2*M^2)
	*
	*  @param   inputs  Array of input parameters.
	*                   [0=Mach number (M), 1=static temperature at altitude (T)].
	*  @return  Total temperature (TT) in Kelvin.
	**/
	public float calc(float[] inputs) {
		float M = inputs[0];
		float T = inputs[1];				//	Is in K
		
		float TT = T*(1F + 0.5F*(GAMMA-1F)*M*M);
		
		return TT;
	}

}


