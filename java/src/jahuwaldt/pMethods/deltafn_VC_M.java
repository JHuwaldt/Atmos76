/*
*   deltafn_VC_M -- Calculates pressure ratio as a function of VC & M.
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
*  Calculates the pressure ratio based on calibrated
*  airspeed and Mach number.
*
*  <p>  Modified by:  Joseph A. Huwaldt    </p>
*
*  @author   Joseph A. Huwaldt  Date: October 19, 1998
*  @version  April 11, 2001
**/
public class deltafn_VC_M extends ParamMethod implements AtmosSharedData {
	
	/**
	*  Constructor for this method.
	*
	*  @param   VC  Label for the "calibrated airspeed" parameter.
	*  @param   M   Label for the "Mach number" parameter.
	**/
	public deltafn_VC_M(String VC, String M) {
		inputLabels = new String[2];
		inputLabels[0] = VC;
		inputLabels[1] = M;
	}
	
	
	/**
	*  Calculates the pressure ratio based on calibrated airspeed and Mach number.
	*  Method:  delta = ((1 + (gam-1)/2*(VC/a0)^2)^(gam/(gam1-1)) - 1)/((1 + (gam-1)/2*
	*								M^2)^(gam/(gam-1)) - 1)
	*
	*  @param   inputs  Array of input parameters.
	*                   [0=calibrated airpseed (VC), 1=Mach number (M)].
	*  @return  Pressure ratio (P/Po).
	**/
	public float calc(float[] inputs) {
		float VC = inputs[0];				//	In N/m^2
		float M = inputs[1];
		
		double a0 = atmosModel.a0();
		double gam = GAMMA;
		
		double VCr = VC/a0;
		VCr *= VCr;							//	(VC/a0)^2
		
		double gamR = gam/(gam-1.);
		double gam2 = 0.5*(gam-1.);
		
		float Num = (float)Math.pow(1. + gam2*VCr, gamR) - 1F;
		float Den = (float)Math.pow(1. + gam2*M*M, gamR) - 1F;
		
		float delta = Num/Den;
		
		return delta;
	}

}


