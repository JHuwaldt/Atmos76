/*
*  PoundsForceSecPerSqFeet - Dynamic viscosity unit "pounds force-second per square feet".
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
*  <p>  The dynamic viscosity unit: pounds force-second/feet^2.
*       Definition: (lbf-sec/ft^2)/poise = 2.089E-3  </p>
*
*  <p>  Is Exact?:  No  </p>
*
*  <p>  Modified by:  Joseph A. Huwaldt  </p>
*
*  @author   Joseph A. Huwaldt   Date:  January 31, 1999
*  @version  December 3, 1999
**/
public final class PoundsForceSecPerSqFeet extends DynViscosityUnit {

	private static PoundsForceSecPerSqFeet example = new PoundsForceSecPerSqFeet();

	//	Abreviation of this unit.
	private PoundsForceSecPerSqFeet() {
		name = "pounds force-second per square foot";
		abv = "lbf-sec/ft\u00B2";
	}

	//	Returns the number of lbf-sec/ft^2 in a poise.
	static final double theFactor = 2.089E-3;

	protected double factor() {
		return theFactor;
	}

	/**
	*  Return a reference to the one and only instance of this class.
	**/
	public static PoundsForceSecPerSqFeet getInstance() {
		return example;
	}


}


