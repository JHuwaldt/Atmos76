/*
*   hfn_theta -- Calculates altitude as a function of theta.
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
*  <p>  Calculates the geometric altitude based on the temperature ratio.
*       There are generally two solutions to altitude for a given temperature
*       ratio.  The lowest altitude solution is always returned by this
*       routine.
*  </p>
*
*  <p>  Modified by:  Joseph A. Huwaldt  </p>
*
*  @author   Joseph A. Huwaldt   Date:  September 29, 1998
*  @version  October 10, 2001
**/
public class hfn_theta extends ParamMethod {
	private static DeltaThetaEval deltaTheta = new DeltaThetaEval();
	
	/**
	*  Constructor for this method.
	*
	*  @param  theta  Label for the "temperature ratio" parameter.
	**/
	public hfn_theta(String theta) {
		inputLabels = new String[1];
		inputLabels[0] = theta;
	}
	
	
	/**
	*  Calculates the geometric altitude based on the temperature ratio.
	*  Method:  Iterates on altitude until the given theta is calculated.
	*
	*  @param   inputs  Array of input parameters.
	*                   [0=temperature ratio (theta)].
	*  @return  Geometric altitude in base units of length.
	*  @throws  RootException if there is a problem with the root solver.
	**/
	public float calc(float[] inputs) throws Exception {
		float theta = inputs[0];
		float h;
		
		if ( theta > 0.75186534790908F ) {
		
			deltaTheta.setInitialValue(theta);	//	The target value we are trying to find.
			h = (float)Roots.findRoot1D( deltaTheta, 0., 11000.0, 0.33);
			
		} else
			h = 11000F;
		
		return h;
	}

    /**
    *  Calculates the delta-temperature ratio based on geometric altitude.
    *  This class' methods are called from the altitude root-finder.
    **/
    private static class DeltaThetaEval extends Evaluatable1D implements AtmosSharedData {
	
        /**
        *  Calculates the difference between the initial theta
        *  and the theta at a particular altitude (target theta).
        *
        *  @param   h	Geometric altitude in meters.
        *  @return  The temperature ratio with altitude (theta) - target temperature ratio.
        **/
        public double function(double h) {
	
            atmosModel.setAltitude((float)h);		//	Set altitude in meters.
            double delta = atmosModel.getTemperatureRatio() - getInitialValue();
            return delta;
        }
	
    }

}


