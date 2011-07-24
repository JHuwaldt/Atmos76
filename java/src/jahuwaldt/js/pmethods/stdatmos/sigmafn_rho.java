/*
*   sigmafn_rho -- Calculates density ratio as a function of rho.
*   
*   Copyright (C) 1999 - 2011 by Joseph A. Huwaldt
*   All rights reserved.
*   
*   This library is free software; you can redistribute it and/or
*   modify it under the terms of the GNU Lesser General Public
*   License as published by the Free Software Foundation; either
*   version 2.1 of the License, or (at your option) any later version.
*   
*   This library is distributed in the hope that it will be useful,
*   but WITHOUT ANY WARRANTY; without even the implied warranty of
*   MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
*   Library General Public License for more details.
*
*  You should have received a copy of the GNU Lesser General Public License
*  along with this program; if not, write to the Free Software
*  Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
*  Or visit:  http://www.gnu.org/licenses/lgpl.html
**/
package jahuwaldt.js.pmethods.stdatmos;

import javax.measure.quantity.Dimensionless;
import javax.measure.quantity.VolumetricDensity;

import jahuwaldt.js.param.Parameter;
import jahuwaldt.js.ParamTools.*;


/**
*  Calculates the density ratio based on air density
*  at altitude.
*
*  <p>  Modified by:  Joseph A. Huwaldt   </p>
*
*  @author   Joseph A. Huwaldt  Date: October 13, 1998
*  @version  July 23, 2011
**/
public class sigmafn_rho extends AbstractParamMethod<Dimensionless> implements AtmosSharedData {
	
	/**
	*  Constructor for this method.
	*
	*  @param   rho  Label for the "static density" parameter.
	**/
	public sigmafn_rho(String rho) {
		_inputLabels = new String[1];
		_inputLabels[0] = rho;
	}
	
	
	/**
	*  Calculates the density ratio based on geometric altitude.
	*  Method:  sigma = rho/RHO0
	*
	*  @param   inputs  Array of input parameters.
	*                   [0=air density at altitude (rho)].
	*  @return  Density ratio (rho/rho_o).
	**/
	public Parameter<Dimensionless> calc(Parameter[] inputs) {
		double rho = inputs[0].doubleValue(VolumetricDensity.UNIT);
		
		double sigma = rho/atmosModel.RHO0();
		
		return Parameter.valueOf(sigma, Dimensionless.UNIT);
	}

}
