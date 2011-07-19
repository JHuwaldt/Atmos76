/*
*   deltafn_P -- Calculates pressure ratio as a function of P.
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
import jahuwaldt.aero.*;


/**
*  Calculates the pressure ratio based on air pressure
*  at altitude.
*
*  <p>  Modified by:  Joseph A. Huwaldt    </p>
*
*  @author   Joseph A. Huwaldt  Date: October 13, 1998
*  @version  April 11, 2001
**/
public class deltafn_P extends ParamMethod implements AtmosSharedData {
	
	/**
	*  Constructor for this method.
	*
	*  @param   P  Label for the "static pressure" parameter.
	**/
	public deltafn_P(String P) {
		inputLabels = new String[1];
		inputLabels[0] = P;
	}
	
	
	/**
	*  Calculates the pressure ratio based on geometric altitude.
	*  Method:  delta = P/P0
	*
	*  @param   inputs  Array of input parameters.
	*                   [0=air pressure at altitude (P)].
	*  @return  Pressure ratio (P/Po).
	**/
	public float calc(float[] inputs) {
		float P = inputs[0];
		
		float delta = P/atmosModel.P0();
		
		return delta;
	}

}

