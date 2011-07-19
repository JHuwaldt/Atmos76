/*
*   hfn_VE_M -- Calculates altitude as a function of VE and M.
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

import jahuwaldt.tools.ParamTools.ParamMethod;
import jahuwaldt.tools.math.*;
import jahuwaldt.aero.*;


/**
*  Calculates the geometric altitude based on equivalant
*  airspeed and Mach number.
*
*  <p>  Modified by:  Joseph A. Huwaldt   </p>
*
*  @author   Joseph A. Huwaldt  Date: October 24, 1998
*  @version  October 10, 2001
**/
public class hfn_VE_M extends ParamMethod implements AtmosSharedData {
	private static DeltaSigmaTheta deltaSigTheta = new DeltaSigmaTheta();
	
	/**
	*  Constructor for this method.
	*
	*  @param  VE  Label for the "equivalent airspeed" parameter.
	*  @param  M   Label for the "Mach number" parameter.
	**/
	public hfn_VE_M(String VE, String M) {
		inputLabels = new String[2];
		inputLabels[0] = VE;
		inputLabels[1] = M;
	}
	
	
	/**
	*  Calculates the geometric altitude based on equivalent airspeed and Mach number.
	*  Method:  Iterates on altitude until the given sigma*theta = (VE/M/a0)^2 factor
	*  is calculated.
	*
	*  @param   inputs  Array of input parameters.
	*                   [0=equivalent airspeed (VE), 1=Mach number (M)].
	*  @return  Geometric altitude in base units of length.
	*  @throws  RootException if there is a problem with the root solver.
	**/
	public float calc(float[] inputs) throws Exception {
		float VE = inputs[0];
		float M = inputs[1];
		float h;
		
		float sigTheta0 = VE/M/atmosModel.a0();
		sigTheta0 *= sigTheta0;		//	sigma*theta = (VE/M/a0)^2
		
		if (sigTheta0 > 5.67774e-06F*0.648765F ) {
			deltaSigTheta.setInitialValue(sigTheta0);	//	The target value we're trying to find.
			h = (float)Roots.findRoot1D( deltaSigTheta, 0., 86000.0, 0.33);
		} else
			h = 86000.0F;
			
		return h;
	}

    /**
    *  Calculates the delta sigma-theta factor based on geometric altitude.
    *  This class' methods are called from the altitude root-finder.
    **/
    private static class DeltaSigmaTheta extends Evaluatable1D implements AtmosSharedData {
	
        /**
        *  Calculates the difference between the initial sigma*theta
        *  and sigma*theta at a particular altitude (target sigma-theta factor).
        *
        *  @param   h  Geometric altitude in meters.
        *  @return  The sigma-theta factor at altitude - target sigma-theta factor.
        **/
        public double function(double h) {
	
            atmosModel.setAltitude((float)h);		//	Set altitude in meters.
            double sigma = atmosModel.getDensityRatio();
            double theta = atmosModel.getTemperatureRatio();
            double del = sigma*theta - getInitialValue();
		
            return del;
        }
    }

}

