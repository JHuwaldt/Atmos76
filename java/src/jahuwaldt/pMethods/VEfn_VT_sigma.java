/*
*   VEfn_VT_sigma -- Calculates equivelent airspeed as a function of VT & sigma.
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
*  Calculates equivalent airspeed based on true airspeed and
*  the density ratio with altitude.
*
*  <p>  Modified by:  Joseph A. Huwaldt  </p>
*
*  @author   Joseph A. Huwaldt   Date:  October 18, 1998
*  @version  April 11, 2001
**/
public class VEfn_VT_sigma extends ParamMethod {
	
	/**
	*  Constructor for this method.
	*
	*  @param   VT		Label for the "true airspeed" parameter.
	*  @param   sigma	Label for the "density ratio" parameter.
	**/
	public VEfn_VT_sigma(String VT, String sigma) {
		inputLabels = new String[2];
		inputLabels[0] = VT;
		inputLabels[1] = sigma;
	}
	
	
	/**
	*  Calculates equivalent airspeed based on true airspeed and
	*  the density ratio with altitude.
	*  Method:  VE = VT*sqrt(sigma)
	*
	*  @param   inputs  Array of input parameters.
	*                   [0=true airspeed (VT), 1=density ratio with altitude (sigma)].
	*  @return  Equivalent airspeed (VE) in m/s.
	**/
	public float calc(float[] inputs) {
		float VT = inputs[0];
		float sigma = inputs[1];
		
		float VE = VT*(float)Math.sqrt(sigma);
		
		return VE;
	}

}
