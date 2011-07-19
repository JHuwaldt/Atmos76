/*
*   hfn_sigma -- Calculates altitude as a function of sigma.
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
*  Calculates the geometric altitude based on the density ratio (sigma).
*
*  <p>  Modified by:  Joseph A. Huwaldt  </p>
*
*  @author   Joseph A. Huwaldt   Date:  October 12, 1998
*  @version  October 10, 2001
**/
public class hfn_sigma extends ParamMethod {
	private static DeltaSigmaEval deltaSigma = new DeltaSigmaEval();
	
	/**
	*  Constructor for this method.
	*
	*  @param   sigma  Label for the "density ratio" parameter.
	**/
	public hfn_sigma(String sigma) {
		inputLabels = new String[1];
		inputLabels[0] = sigma;
	}
	
	
	/**
	*  Calculates the geometric altitude based on the density ratio.
	*  Method:  Iterates on altitude until the given sigma is calculated.
	*
	*  @param   inputs  Array of input parameters.
	*                   [0=density ratio (sigma)].
	*  @return  Geometric altitude in base units of length.
	*  @throws  RootException if there is a problem with the root solver.
	**/
	public float calc(float[] inputs) throws Exception {
		float sigma = inputs[0];
		float h;
		
		if (sigma > 5.67774e-06F) {
			deltaSigma.setInitialValue(sigma);	//	The target value we are trying to find.
			h = (float)Roots.findRoot1D( deltaSigma, 0., 86000.0, 0.33);
		} else
			h = 86000.0F;	
		
		return h;
	}

    /**
    *  Calculates the delta-density ratio based on geometric altitude.
    *  This class' methods are called from the altitude root-finder.
    **/
    private static class DeltaSigmaEval extends Evaluatable1D implements AtmosSharedData {
	
        /**
        *  Calculates the difference between the initial sigma
        *				and the sigma at a particular altitude (target sigma).
        *
        *  @param   h	Geometric altitude in meters.
        *  @return  The density ratio with altitude (sigma) - target density ratio.
        **/
        public double function(double h) {
        
            atmosModel.setAltitude((float)h);		//	Set altitude in meters.
            double delta = atmosModel.getDensityRatio() - getInitialValue();
            return delta;
        }	
    }

}

