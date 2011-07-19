/*
*   mufn_theta -- Calculates dynamic viscosity as a function of theta.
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
*  Calculates dynamic (absolute) viscosity as a function
*  of temperature ratio.
*
*  <p>  Modified by:  Joseph A. Huwaldt  </p>
*
*  @author   Joseph A. Huwaldt   Date:  January 31, 1999
*  @version  April 11, 2001
**/
public class mufn_theta extends ParamMethod {
	
	/**
	*  Constructor for this method.
	*
	*  @param  theta  Label for the "temperature ratio" parameter.
	**/
	public mufn_theta(String theta) {
		inputLabels = new String[1];
		inputLabels[0] = theta;
	}
	
	
	/**
	*  Calculates dynamic (absolute) viscosity as a function of temperature ratio.
	*  Method:  mu = 5.3041E-7*theta^(3/2)/(theta + 0.41644)
	*
	*  @param   inputs  Array of input parameters.
	*                   [0=static temperature ratio with altitude (theta)].
	*  @return  Dynamic viscosity (mu) in poise.
	**/
	public float calc(float[] inputs) {
		float theta = inputs[0];
		
		float mu = 5.3041E-7F*(float)Math.pow(theta,1.5)/(theta + 0.41644F);//	Units = lbf-sec/ft^2
		
		//	Convert mu from lbf-sec/ft^2 to reference units
		Unit aUnit = PoundsForceSecPerSqFeet.getInstance();
		mu = (float)aUnit.convertToRef( mu );
		
		return mu;
	}

}


