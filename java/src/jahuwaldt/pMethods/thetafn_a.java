/*
*   thetafn_a -- Calculates temperature ratio as a function of a.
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
*  Calculates the temperature ratio based on speed of sound.
*
*  <p>  Modified by:  Joseph A. Huwaldt   </p>
*
*  @author  Joseph A. Huwaldt   Date: October 13, 1998
*  @version April 11, 2001
**/
public class thetafn_a extends ParamMethod implements AtmosSharedData {
	
	/**
	*  Constructor for this method.
	*
	*  @param  a  Label for the "speed of sound" parameter.
	**/
	public thetafn_a(String a) {
		inputLabels = new String[1];
		inputLabels[0] = a;
	}
	
	
	/**
	*  Calculates the temperature ratio based on speed of sound.
	*  Method:  theta = (a/a0)^2
	*
	*  @param   inputs  Array of input parameters.
	*                   [0=speed of sound at altitude (a)].
	*  @return  Temperature ratio (T/To).
	**/
	public float calc(float[] inputs) {
		float a = inputs[0];
		
		float temp = a/atmosModel.a0();
		float theta = temp*temp;
		
		return theta;
	}

}
