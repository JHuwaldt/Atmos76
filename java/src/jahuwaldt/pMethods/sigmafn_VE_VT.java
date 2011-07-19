/*
*   sigmafn_VE_VT -- Calculates density ratio as a function of VE & VT.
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
*  Calculates the density ratio based on equivalent and true airspeed.
*
*  <p>  Modified by:  Joseph A. Huwaldt   </p>
*
*  @author   Joseph A. Huwaldt   Date:  October 18, 1998
*  @version  April 10, 2001
**/
public class sigmafn_VE_VT extends ParamMethod {
	
	/**
	*  Constructor for this method.
	*
	*  @param   VE  Label for the "equivalent airspeed" parameter.
	*  @param   VT  Label for the "true airspeed" parameter.
	**/
	public sigmafn_VE_VT(String VE, String VT) {
		inputLabels = new String[2];
		inputLabels[0] = VE;
		inputLabels[1] = VT;
	}
	
	
	/**
	*  Calculates the density ratio based on true and equivalent airspeed.
	*  Method:  sigma = (VE/VT)^2
	*
	*  @param   inputs  Array of input parameters.
	*                   [0=equivalent airspeed (VE), 1=true airspeed (VT)].
	*  @return  Density ratio (rho/rho_o).
	**/
	public float calc(float[] inputs) {
		float VE = inputs[0];
		float VT = inputs[1];
		
		float sigma = VE/VT;
		sigma *= sigma;
		
		return sigma;
	}

}


