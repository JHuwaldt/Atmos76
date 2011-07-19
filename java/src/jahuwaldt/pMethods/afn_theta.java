/*
*   afn_theta -- Calculates speed of sound as a function of theta.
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
*  Calculates the speed of sound at altitude based on
*  temperature ratio.
*
*  <p>  Modified by:  Joseph A. Huwaldt    </p>
*
*  @author  Joseph A. Huwaldt  Date: October 13, 1998
*  @version April 11, 2001
**/
public class afn_theta extends ParamMethod implements AtmosSharedData {
	
	/**
	*  Constructor for this method.
	*
	*  @param   theta  Label for the "temperature ratio" parameter.
	**/
	public afn_theta(String theta) {
		inputLabels = new String[1];
		inputLabels[0] = theta;
	}
	
	
	/**
	*  Calculates the speed of sound at altitude based on temperature ratio.
	*  Method:  a = a0*sqrt(theta)
	*
	*  @param   inputs  Array of input parameters.
	*                   [0=temperature ratio (theta)].
	*  @return  Speed of sound at altitude (a).
	**/
	public float calc(float[] inputs) {
		float theta = inputs[0];
		
		float a = atmosModel.a0()*(float)Math.sqrt(theta);
		
		return a;
	}

}
