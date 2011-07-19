/*
*   Mfn_VC_delta -- Calculates Mach number as a function of VC and delta.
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
*  Calculates the Mach number based on calibrated
*  airspeed and pressure ratio.
*
*  <p>  Modified by:  Joseph A. Huwaldt   </p>
*
*  @author   Joseph A. Huwaldt  Date: October 27, 1998
*  @version  April 11, 2001
**/
public class Mfn_VC_delta extends ParamMethod implements AtmosSharedData {
	
	/**
	*  Constructor for this method.
	*
	*  @param   VC     Label for the "calibrated airspeed" parameter.
	*  @param   delta  Label for the "static pressure ratio" parameter.
	**/
	public Mfn_VC_delta(String VC, String delta) {
		inputLabels = new String[2];
		inputLabels[0] = VC;
		inputLabels[1] = delta;
	}
	
	
	/**
	*  Calculates the Mach number based on calibrated airspeed and pressure ratio.
	*  Method:  M = sqrt(2/(gam-1)*(( ((1+(gam-1)/2*(VC/a0)^2)^(gam/(gam-1)) - 1)/delta +
	*                   	+ 1)^(gam-1)/gam - 1))
	*
	*  @param   inputs  Array of input parameters.
	*                   [0=calibrated airspeed (VC), 1=pressure ratio with altitude (delta)].
	*  @return  Mach number (M).
	**/
	public float calc(float[] inputs) {
		float VC = inputs[0];				//	Is in m/s.
		float delta = inputs[1];
		double gam = GAMMA;
		double gamR = gam/(gam-1.);
		double a0 = atmosModel.a0();
		
		double temp = 1. + (gam-1.)*0.5/(a0*a0)*VC*VC;
		temp = ( Math.pow(temp, gamR) - 1. )/delta + 1.;
		temp = Math.pow(temp, 1./gamR) - 1.;
		
		float M = (float)Math.sqrt( 2./(gam-1.)*temp );
		
		return M;
	}

}


