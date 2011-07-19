/*
*   afn_VT_M -- Calculates speed of sound as a function of M and VT.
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

import jahuwaldt.tools.ParamTools.ParamMethod;


/**
*  Calculates the speed of sound based on true airspeed
*  and Mach number.
*
*  <p>  Modified by:  Joseph A. Huwaldt  </p>
*
*  @author   Joseph A. Huwaldt   Date:  October 18, 1998
*  @version  April 11, 2001
**/
public class afn_VT_M extends ParamMethod {
	
	/**
	*  Constructor for this method.
	*
	*  @param   VT	Label for the "true airspeed" parameter.
	*  @param   M	Label for the "Mach number" parameter.
	**/
	public afn_VT_M(String VT, String M) {
		inputLabels = new String[2];
		inputLabels[0] = VT;
		inputLabels[1] = M;
	}
	
	
	/**
	*  Calculates the speed of sound based on true airspeed and Mach number.
	*  Method:  a = VT/M
	*
	*  @param   inputs	Array of input parameters.
	*                   [0=true airspeed (VT), 1=Mach number (M)].
	*  @return  Speed of sound at altitude (a).
	**/
	public float calc(float[] inputs) {
		float VT = inputs[0];
		float M = inputs[1];
		
		float a = VT/M;
		
		return a;
	}

}


