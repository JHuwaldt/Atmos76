/*
*   Mfn_rhoT_rho -- Calculates Mach number as a function of rhoT and rho.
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
*  Calculates the Mach number based on total density
*  and static density.
*
*  <p>  Modified by:  Joseph A. Huwaldt   </p>
*
*  @author   Joseph A. Huwaldt  Date: October 18, 1998
*  @version  May 10, 2001
**/
public class Mfn_rhoT_rho extends ParamMethod implements AtmosSharedData {
	
	/**
	*  Constructor for this method.
	*
	*  @param   rhoT  Label for the "total density" parameter.
	*  @param   rho   Label for the "static density" parameter.
	**/
	public Mfn_rhoT_rho(String rhoT, String rho) {
		inputLabels = new String[2];
		inputLabels[0] = rhoT;
		inputLabels[1] = rho;
	}
	
	
	/**
	*  Calculates the Mach number based on total density and static density.
	*  Method:  M = sqrt(2/(gam-1)*( (rhoT/rho)^(gam-1) - 1))
	*
	*  @param   inputs  Array of input parameters.
	*                   [0=total density (rhoT), 1=static density at altitude (rho)].
	*  @return  Mach number (M).
	**/
	public float calc(float[] inputs) {
		float rhoT = inputs[0];
		float rho = inputs[1];
		double	gam1 = GAMMA - 1;
		
		float M = (float)Math.sqrt((2./gam1*(Math.pow(rhoT/rho, gam1) - 1.)));
		
		return M;
	}

}
