/*
*   Tfn_M_TT -- Calculates static temperature as a function of M & TT.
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
*  Calculates static temperature at altitude based on
*  Mach number and total temp.
*
*  <p>  Modified by:  Joseph A. Huwaldt    </p>
*
*  @author  Joseph A. Huwaldt   Date: January 29, 1999
*  @version April 11, 2001
**/
public class Tfn_M_TT extends ParamMethod implements AtmosSharedData {
	
	/**
	*  Constructor for this method.
	*
	*  @param   M   Label for the "Mach number" parameter.
	*  @param   TT  Label for the "total temperature" parameter.
	**/
	public Tfn_M_TT(String M, String TT) {
		inputLabels = new String[2];
		inputLabels[0] = M;
		inputLabels[1] = TT;
	}
	
	
	/**
	*  Calculates static temperature at altitude based on Mach number and total temp.
	*  Method:  T = TT/(1 + (gam-1)/2*M^2)
	*
	*  @param   inputs  Array of input parameters.
	*                   [0=Mach number (M), 1=total temperature (TT)].
	*  @return  Static temperature at altitude (T) in Kelvin.
	**/
	public float calc(float[] inputs) {
		float M = inputs[0];
		float TT = inputs[1];				//	Is in K
		
		float T = TT/(1F + 0.5F*(GAMMA-1F)*M*M);
		
		return T;
	}

}


