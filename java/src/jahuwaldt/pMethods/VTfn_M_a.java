/*
*   VTfn_M_a -- Calculates true airspeed as a function of M and a.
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
*  Calculates the true airspeed based on Mach number and
*  the speed of sound at altitude.
*
*  <p>  Modified by:  Joseph A. Huwaldt  </p>
*
*  @author   Joseph A. Huwaldt   Date:  October 18, 1998
*  @version  April 11, 2001
**/
public class VTfn_M_a extends ParamMethod {
	
	/**
	*  Constructor for this method.
	*
	*  @param   M  Label for the "Mach number" parameter.
	*  @param   a  Label for the "speed of sound" parameter.
	**/
	public VTfn_M_a(String M, String a) {
		inputLabels = new String[2];
		inputLabels[0] = M;
		inputLabels[1] = a;
	}
	
	
	/**
	*  Calculates the true airspeed based on Mach number and the speed of sound
	*  at altitude.
	*  Method:  VT = M*a
	*
	*  @param   inputs	Array of input parameters.
	*						[0=Mach number (M), 1=speed of sound (a)].
	*  @return  True airspeed in m/sec (VT)
	**/
	public float calc(float[] inputs) {
		float M = inputs[0];
		float a = inputs[1];
		
		float VT = M*a;
		
		return VT;
	}

}

