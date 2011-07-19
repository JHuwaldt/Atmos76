/*
*   VTfn_VE_sigma -- Calculates true airspeed as a function of VE and sigma.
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
*  Calculates the true airspeed based on equivalent airspeed
*  and density ratio at altitude.
*
*  <p>  Modified by:  Joseph A. Huwaldt  </p>
*
*  @author   Joseph A. Huwaldt   Date:  October 18, 1998
*  @version  April 11, 2001
**/
public class VTfn_VE_sigma extends ParamMethod {
	
	/**
	*  Constructor for this method.
	*
	*  @param   VE     Label for the "equivalent airspeed" parameter.
	*  @param   sigma  Label for the "static density ratio" parameter.
	**/
	public VTfn_VE_sigma(String VE, String sigma) {
		inputLabels = new String[2];
		inputLabels[0] = VE;
		inputLabels[1] = sigma;
	}
	
	
	/**
	*  Calculates the true airspeed based on equivalent airspeed
	*  and density ratio at altitude.
	*  Method:  VT = VE/sqrt(sigma)
	*
	*  @param   inputs  Array of input parameters.
	*                   [0=equivalent airspeed (VE),
	*                    1=density ratio with altitude (sigma)].
	*  @return  True airspeed (VT) in m/s.
	**/
	public float calc(float[] inputs) {
		float VE = inputs[0];
		float sigma = inputs[1];
		
		float VT = VE/(float)Math.sqrt(sigma);
		
		return VT;
	}

}


