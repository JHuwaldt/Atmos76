/*
*   sigmafn_rho -- Calculates density ratio as a function of rho.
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
*  Calculates the density ratio based on air density
*  at altitude.
*
*  <p>  Modified by:  Joseph A. Huwaldt   </p>
*
*  @author   Joseph A. Huwaldt  Date: October 13, 1998
*  @version  April 10, 2001
**/
public class sigmafn_rho extends ParamMethod implements AtmosSharedData {
	
	/**
	*  Constructor for this method.
	*
	*  @param   rho  Label for the "static density" parameter.
	**/
	public sigmafn_rho(String rho) {
		inputLabels = new String[1];
		inputLabels[0] = rho;
	}
	
	
	/**
	*  Calculates the density ratio based on geometric altitude.
	*  Method:  sigma = rho/RHO0
	*
	*  @param   inputs  Array of input parameters.
	*                   [0=air density at altitude (rho)].
	*  @return  Density ratio (rho/rho_o).
	**/
	public float calc(float[] inputs) {
		float rho = inputs[0];				//	In kg/L or g/cm^3!
		
		float sigma = rho/atmosModel.RHO0();
		
		return sigma;
	}

}
