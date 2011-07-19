/*
*   RePerLfn_rho_VT_mu -- Calculates Reynolds number as a function of rho, VT & mu.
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
import jahuwaldt.tools.units.*;


/**
*  Calculates Reynolds number per unit length as a function of
*  static density, true airspeed, and dynamic viscosity.
*
*  @author   Joseph A. Huwaldt   Date:  February 1, 1999
*  @version  April 11, 2001
**/
public class RePerLfn_rho_VT_mu extends ParamMethod {
	
	/**
	*  Constructor for this method.
	*
	*  @param  rho  Label for the "static density" parameter.
	*  @param  VT   Label for the "true airspeed" parameter.
	*  @param  mu   Label for the "dynamic viscosity" parameter.
	**/
	public RePerLfn_rho_VT_mu(String rho, String VT, String mu) {
		inputLabels = new String[3];
		inputLabels[0] = rho;
		inputLabels[1] = VT;
		inputLabels[2] = mu;
	}
	
	
	/**
	*  Calculates Reynolds number per unit length as a function of
	*  static density, true airspeed, and dynamic viscosity.
	*  Method:  Re/l = rho*VT/mu
	*
	*  @param  inputs  Array of input parameters.
	*                  [0=static density at altitude (rho),
	*                   1=true airspeed (VT),
	*                   2=dynamic viscosity (mu)].
	*  @return  Reynolds number per meter length.
	**/
	public float calc(float[] inputs) {
		float rho = inputs[0];				//	In kg/L (or g/cm^3)
		float VT = inputs[1];				//	In m/sec
		float mu = inputs[2];				//	In poise
		
		//	Convert to compatible units.
		Unit aUnit = KilogramsPerMeter3.getInstance();
		rho = (float)aUnit.convertFromRef(rho);	//	Convert from kg/L to kg/m^3
		
		aUnit = KilogramsPerMeterSecond.getInstance();
		mu = (float)aUnit.convertFromRef(mu);	//	Convert from poise to kg/m-sec
		
		float RePerL = rho*VT/mu;
		
		return RePerL;
	}

}


