/*
*  Knots - The speed unit "nautical miles per hour".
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
*  <p>  The British speed unit: nautical mile per hour (knots).
*       Definition: knots (nmi/hr)/(m/s) =  1./1852. nmi/m * 3600 s/hr  </p>
*
*  <p>  Is Exact?:  Yes  </p>
*
*  <p>  Modified by:  Joseph A. Huwaldt  </p>
*
*  @author   Joseph A. Huwaldt   Date:  October 13, 1998
*  @version  November 19, 1999
**/
public final class Knots extends SpeedUnit {
	private static Knots example = new Knots();

	private Knots() {
		name = "nautical miles per hour";
		abv = "knots";
		exact = true;
	}

	//	Returns the number of knots in a meter/second.
	static final double theFactor = 3600./1852.;
	protected double factor() { return theFactor; }


	/**
	*  Return a reference to the one and only instance of this class.
	**/
	public static Knots getInstance() {
		return example;
	}

}


