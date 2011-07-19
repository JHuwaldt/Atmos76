/*
*  PoundsForcePerSqInch - The pressure unit "pounds force per square inch".
*
*  Copyright (C) 1998 - 2002 by Joseph A. Huwaldt <jhuwaldt@knology.net>.  
*  All rights reserved.
*
*  This library is free software; you can redistribute it and/or
*  modify it under the terms of the GNU Library General Public
*  License as published by the Free Software Foundation; either
*  version 2 of the License, or (at your option) any later version.
*
*  This library is distributed in the hope that it will be useful,
*  but WITHOUT ANY WARRANTY; without even the implied warranty of
*  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
*  Library General Public License for more details.
**/
package jahuwaldt.tools.units;


/**
*  <p>  The British pressure unit: pounds-force per square inch.
*       Definition: (lbf/in^2)/(lbf/ft^2) = 1/144  </p>
*
*  <p>  Is Exact?:  No   </p>
*
*  <p>  Modified by:  Joseph A. Huwaldt  </p>
*
*  @author   Joseph A. Huwaldt   Date:  October 12, 1998
*  @version  November 19, 1999
**/
public final class PoundsForcePerSqInch extends PressureUnit {
	private static PoundsForcePerSqInch example = new PoundsForcePerSqInch();

	private PoundsForcePerSqInch() {
		name = "pounds-force per in\u00B2";
		abv = "psi";
	}

	//	Returns the number of lb/in^2 in a N/m^2.
	static final double theFactor = PoundsForcePerSqFoot.theFactor/144.;
	protected double factor() { return theFactor; }


	/**
	*  Return a reference to the one and only instance of this class.
	**/
	public static PoundsForcePerSqInch getInstance() {
		return example;
	}

}


