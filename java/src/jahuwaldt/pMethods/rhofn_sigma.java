/*
*   rhofn_sigma -- Calculates static density as a function of sigma.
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
*  Calculates the static air density based on density ratio.
*
*  <p>  Modified by:  Joseph A. Huwaldt    </p>
*
*  @author   Joseph A. Huwaldt  Date: October 12, 1998
*  @version  April 10, 2001
**/
public class rhofn_sigma extends ParamMethod implements AtmosSharedData {
	
	/**
	*  Constructor for this method.
	*
	*  @param   sigma  Label for the "density ratio" parameter.
	**/
	public rhofn_sigma(String sigma) {
		inputLabels = new String[1];
		inputLabels[0] = sigma;
	}
	
	
	/**
	*  Calculates the static air density based on density ratio.
	*  Method:  rho = RHO0*sigma
	*
	*  @param   inputs	Array of input parameters.
	*                   [0=density ratio (sigma)].
	*  @return  Density (rho) in kg/L.
	**/
	public float calc(float[] inputs) {
		float sigma = inputs[0];
		
		float density = atmosModel.RHO0()*sigma;
		
		return density;			//	rho is in kg/L or g/cm^3.
	}

}

