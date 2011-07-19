/*
*   Pfn_PT_M -- Calculates static pressure as a function of PT and M.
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
*  Calculates the static air pressure based on total
*  pressure and Mach number.
*
*  <p>  Modified by:  Joseph A. Huwaldt     </p>
*
*  @author  Joseph A. Huwaldt   Date: October 18, 1998
*  @version April 11, 2001
**/
public class Pfn_PT_M extends ParamMethod implements AtmosSharedData {
	
	/**
	*  Constructor for this method.
	*
	*  @param   PT  Label for the "total pressure" parameter.
	*  @param   M   Label for the "Mach number" parameter.
	**/
	public Pfn_PT_M(String PT, String M) {
		inputLabels = new String[2];
		inputLabels[0] = PT;
		inputLabels[1] = M;
	}
	
	
	/**
	*  Calculates the static air pressure based on total pressure and Mach number.
	*  Method:  P = PT/( 1 + (gam-1)/2*M^2)^( gam/(gam-1) )
	*
	*  @param   inputs  Array of input parameters.
	*                   [0=total pressure (PT), 1=Mach number (M)].
	*  @return  Pressure (P) in N/m^2.
	**/
	public float calc(float[] inputs) {
		float PT = inputs[0];
		float M = inputs[1];
		double gam = GAMMA;
		
		double temp = 1. + (gam-1.)/2.*M*M;
		temp = Math.pow(temp, gam/(gam-1));
		
		float pressure = PT/(float)temp;
		
		return pressure;
	}

}


