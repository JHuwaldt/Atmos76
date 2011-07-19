/*
*   Pfn_delta -- Calculates static pressure as a function of delta.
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
*  Calculates the static air pressure based on pressure
*  ratio.
*
*  <p>  Modified by:  Joseph A. Huwaldt   </p>
*
*  @author  Joseph A. Huwaldt  Date: October 13, 1998
*  @version April 11, 2001
**/
public class Pfn_delta extends ParamMethod implements AtmosSharedData {
	
	/**
	*  Constructor for this method.
	*
	*  @param   delta  Label for the "static pressure ratio" parameter.
	**/
	public Pfn_delta(String delta) {
		inputLabels = new String[1];
		inputLabels[0] = delta;
	}
	
	
	/**
	*  Calculates the static air pressure based on pressure ratio.
	*  Method:  P = P0*delta
	*
	*  @param   inputs  Array of input parameters.
	*                   [0=pressure ratio (delta)].
	*  @return  Pressure (P) in N/m^2.
	**/
	public float calc(float[] inputs) {
		float delta = inputs[0];
		
		float pressure = atmosModel.P0()*delta;
		
		return pressure;
	}

}
