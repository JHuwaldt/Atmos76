/*
*   thetafn_h -- Calculates temperature ratio as a function of h.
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
*  Calculates the temperature ratio based on geometric altitude.
*
*  <p>  Modified by:  Joseph A. Huwaldt  </p>
*
*  @author   Joseph A. Huwaldt   Date:  September 29, 1998
*  @version  April 11, 2001
**/
public class thetafn_h extends ParamMethod implements AtmosSharedData {
	
	/**
	*  Constructor for this method.
	*
	*  @param   h  Label for the "altitude" parameter.
	**/
	public thetafn_h(String h) {
		inputLabels = new String[1];
		inputLabels[0] = h;
	}
	
	
	/**
	*  Calculates the temperature ratio based on geometric altitude.
	*  Method:  Temperature Ratio from 1976 standard atmosphere.
	*
	*  @param   inputs  Array of input parameters.
	*                   [0=geometric altitude (h)].
	*  @return  Temperature ratio (T/To).
	**/
	public float calc(float[] inputs) {
		float h = inputs[0];
		
		atmosModel.setAltitude(h);		//	Set altitude in meters.
		
		float theta = atmosModel.getTemperatureRatio();
		
		return theta;
	}

}
