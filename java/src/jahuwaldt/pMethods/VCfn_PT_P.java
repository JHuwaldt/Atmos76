/*
*   VCfn_PT_P -- Calculates calibrated airspeed as a function of PT and P.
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
*  Calculates calibrated airspeed based on total pressure
*  and static pressure.
*
*  <p>  Modified by:  Joseph A. Huwaldt    </p>
*
*	@author		Joseph A. Huwaldt	Date:	October 18, 1998
*	@version	April 10, 2001
**/
public class VCfn_PT_P extends ParamMethod implements AtmosSharedData {
	
	/**
	*  Constructor for this method.
	*
	*  @param   PT  Label for the "total pressure" parameter.
	*  @param   P   Label for the "static pressure" parameter.
	**/
	public VCfn_PT_P(String PT, String P) {
		inputLabels = new String[2];
		inputLabels[0] = PT;
		inputLabels[1] = P;
	}
	
	
	/**
	*  Calculates calibrated airspeed based on total pressure and static pressure.
	*  Method:  VC = sqrt( 2*a0^2/(gam-1)*(((PT-P)/P0 + 1)^((gam-1)/gam) - 1) )
	*
	*  @param   inputs  Array of input parameters.
	*                   [0=total pressure (PT), 1=static pressure at altitude (P)].
	*  @return  Calibrated airspeed (VC) in m/s.
	**/
	public float calc(float[] inputs) {
		float PT = inputs[0];				//	Is in N/m^2
		float P = inputs[1];				//	Is in N/m^2
		double a0 = atmosModel.a0();		//	Is in m/s.
		double P0 = atmosModel.P0();		//	Is in N/m^2
		double gam = GAMMA;
		
		double temp = (PT - P)/P0 + 1.;
		temp = Math.pow(temp, (gam-1.)/gam);
		
		float VC = (float)Math.sqrt( 2.*a0*a0/(gam-1)*(temp - 1.) );
		
		return VC;
	}

}


