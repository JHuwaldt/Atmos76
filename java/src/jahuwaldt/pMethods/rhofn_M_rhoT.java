/*
*   rhofn_M_rhoT -- Calculates static density as a function of M and rhoT.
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
*  Calculates static density at altitude based on Mach
*  number and total density.
*
*  <p>  Modified by:  Joseph A. Huwaldt   </p>
*
*  @author   Joseph A. Huwaldt  Date: October 24, 1998
*  @version  April 10, 2001
**/
public class rhofn_M_rhoT extends ParamMethod implements AtmosSharedData {
	
	/**
	*  Constructor for this method.
	*
	*  @param   M     Label for the "Mach number" parameter.
	*  @param   rhoT  Label for the "total density" parameter.
	**/
	public rhofn_M_rhoT(String M, String rhoT) {
		inputLabels = new String[2];
		inputLabels[0] = M;
		inputLabels[1] = rhoT;
	}
	
	
	/**
	*  Calculates static density at altitude based on Mach number and total density.
	*  Method:  rho = rhoT/(1 + (gam-1)/2*M^2)^(1/(gam-1))
	*
	*  @param   inputs  Array of input parameters.
	*                   [0=Mach number (M), 1=total density (rhoT)].
	*  @return  Static density at altitude (rho) in kg/L.
	**/
	public float calc(float[] inputs) {
		float M = inputs[0];
		float rhoT = inputs[1];				//	Is in kg/L.
		double gam = GAMMA;
		
		double temp = 1. + 0.5*(gam-1.)*M*M;
		temp = Math.pow(temp, 1./(gam-1.));
		
		float rho = rhoT/(float)temp;
		
		return rho;
	}

}


