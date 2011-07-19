/*
*   thetafn_T -- Calculates temperature ratio as a function of T.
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
*  Calculates the temperature ratio based on
*  temperature at altitude.
*
*  <p>  Modified by:  Joseph A. Huwaldt    </p>
*
*  @author  Joseph A. Huwaldt   Date: October 13, 1998
*  @version April 11, 2001
**/
public class thetafn_T extends ParamMethod implements AtmosSharedData {
	
	/**
	*  Constructor for this method.
	*
	*  @param   T  Label for the "static temperature" parameter.
	**/
	public thetafn_T(String T) {
		inputLabels = new String[1];
		inputLabels[0] = T;
	}
	
	
	/**
	*  Calculates the temperature ratio based on temperature at altitude.
	*  Method:  theta = T/T0
	*
	*  @param   inputs  Array of input parameters.
	*                   [0=temperature at altitude (T)].
	*  @return  Temperature ratio (T/To).
	**/
	public float calc(float[] inputs) {
		float T = inputs[0];				//	In Kelvin.
		
		float theta = T/atmosModel.T0();
		
		return theta;
	}

}
