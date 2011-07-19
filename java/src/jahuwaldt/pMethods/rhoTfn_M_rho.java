/*
*   rhoTfn_M_rho -- Calculates total density as a function of M and rho.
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
*  Calculates total density based on Mach number and
*  static density at alititude.
*
*  <p>  Modified by:  Joseph A. Huwaldt   </p>
*
*  @author  Joseph A. Huwaldt   Date: October 24, 1998
*  @version April 11, 2001
**/
public class rhoTfn_M_rho extends ParamMethod implements AtmosSharedData {
	
	/**
	*  Constructor for this method.
	*
	*  @param   M	Label for the "Mach number" parameter.
	*  @param   rho	Label for the "static density" parameter.
	**/
	public rhoTfn_M_rho(String M, String rho) {
		inputLabels = new String[2];
		inputLabels[0] = M;
		inputLabels[1] = rho;
	}
	
	
	/**
	*  Calculates total density based on Mach number and static density at alititude.
	*  Method:  rhoT = rho*(1 + (gam-1)/2*M^2)^(1/(gam-1))
	*
	*  @param   inputs  Array of input parameters.
	*                   [0=Mach number (M), 1=static density at altitude (rho)].
	*  @return  Total density (rhoT) in kg/L.
	**/
	public float calc(float[] inputs) {
		float M = inputs[0];
		float rho = inputs[1];				//	Is in kg/L.
		double gam = GAMMA;
		
		double temp = 1. + 0.5*(gam-1.)*M*M;
		temp = Math.pow(temp, 1./(gam-1.));
		
		float rhoT = rho*(float)temp;
		
		return rhoT;
	}

}


