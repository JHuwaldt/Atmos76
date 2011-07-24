/*
*   thetafn_a -- Calculates temperature ratio as a function of a.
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
import javax.measure.quantity.Velocity;

import jahuwaldt.js.param.Parameter;
import jahuwaldt.js.ParamTools.*;


/**
*  Calculates the temperature ratio based on speed of sound.
*
*  <p>  Modified by:  Joseph A. Huwaldt   </p>
*
*  @author  Joseph A. Huwaldt   Date: October 13, 1998
*  @version July 23, 2011
**/
public class thetafn_a extends AbstractParamMethod<Dimensionless> implements AtmosSharedData {
	
	/**
	*  Constructor for this method.
	*
	*  @param  a  Label for the "speed of sound" parameter.
	**/
	public thetafn_a(String a) {
		_inputLabels = new String[1];
		_inputLabels[0] = a;
	}
	
	
	/**
	*  Calculates the temperature ratio based on speed of sound.
	*  Method:  theta = (a/a0)^2
	*
	*  @param   inputs  Array of input parameters.
	*                   [0=speed of sound at altitude (a)].
	*  @return  Temperature ratio (T/To).
	**/
	public Parameter<Dimensionless> calc(Parameter[] inputs) {
		double a = inputs[0].doubleValue(Velocity.UNIT);
		
		double temp = a/atmosModel.a0();
		double theta = temp*temp;
		
		return Parameter.valueOf(theta, Dimensionless.UNIT);
	}

}
