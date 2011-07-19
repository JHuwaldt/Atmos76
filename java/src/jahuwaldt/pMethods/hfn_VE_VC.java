/*
*   hfn_VE_VC -- Calculates altitude as a function of VE and VC.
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
*  Calculates the geometric altitude based on equivelent airspeed & calibrated airspeed.
*
*  @author   Joseph A. Huwaldt   Date:  October 28, 1998
*  @version  October 10, 2001
**/
public class hfn_VE_VC extends ParamMethod {
	private static DeltaDeltafnVEVC deltaDelta = new DeltaDeltafnVEVC();
	
	/**
	*  Constructor for this method.
	*
	*  @param   VE  Label for the "equivalent airspeed" parameter.
	*  @param   VC  Label for the "calibrated airspeed" parameter.
	**/
	public hfn_VE_VC(String VE, String VC) {
		inputLabels = new String[2];
		inputLabels[0] = VE;
		inputLabels[1] = VC;
	}
	
	
	/**
	*  Calculates the geometric altitude based on equivelent airspeed & calibrated airspeed.
	*  Method:  Iterates on altitude until the given function delta = fn(VE, VC, delta)
	*  is calculated.
	*
	*  @param   inputs  Array of input parameters.
	*                   [0=equivalent airspeed (VE), 1=calibrated airspeed (VC)].
	*  @return  Geometric altitude in base units of length.
	*  @throws  RootException if there is a problem with the root solver.
	**/
	public float calc(float[] inputs) throws Exception {
		float VE = inputs[0];
		float VC = inputs[1];
		float h;
		
		deltaDelta.VE = VE;
		deltaDelta.VC = VC;
		h = (float)Roots.findRoot1D( deltaDelta, 0., 86000., 0.33);
		
		return h;
	}

    /**
    *  Calculates the delta "delta funtion" based on a guess
    *  at altitude.  This class' methods are called from the
    *  altitude root-finder.
    **/
    private static class DeltaDeltafnVEVC extends Evaluatable1D implements AtmosSharedData {
        double	VE;
        double	VC;
	
        /**
        *  Calculates the difference between the initial delta function
        *  and the delta function at a particular delta.
        *
        *  @param   h  Guess at altitude that satisfies delta equation.
        *  @return  The delta function at delta1 - delta1.
        **/
        public double function(double h) {
	
            double	gam = GAMMA;
            double	gamR = gam/(gam - 1.);
            double	a02 = atmosModel.a0();
            a02 *= a02;
            a02 = 0.5/a02;							//	= 1/(2*a0^2)
		
            atmosModel.setAltitude((float)h);
            double delta1 = atmosModel.getPressureRatio();
		
            double temp = 1. + (gam - 1.)*a02*VC*VC;
            temp = ( Math.pow(temp, gamR) - 1.)/delta1 + 1.;
            temp = Math.pow(temp, 1./gamR) - 1.;
		
            double delta2 = VE*VE*(gam-1.)*a02/temp;
		
            double del = delta2 - delta1;
		
            return del;
        }
	
    }

}


