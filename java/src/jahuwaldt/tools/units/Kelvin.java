/*
*  Kelvin - The SI temperature unit "Kelvin".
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
*  <p>  The temperature unit: Kelvin (formerly known as degrees Kelvin).
*       This is the base unit for the TemperatureUnit unit type.  </p>
*
*  <p>  Modified by:  Joseph A. Huwaldt  </p>
*
*  @author   Joseph A. Huwaldt   Date:  December 18, 1997
*  @version  November 19, 1999
**/
public final class Kelvin extends TemperatureUnit {
	private static Kelvin example = new Kelvin();

	private Kelvin() {
		name = "kelvin";
		abv = "K";
		exact = true;
	}

	//	Reference Unit!
	static final double theFactor = 1.0;
	protected double factor() { return theFactor; }
	protected double offset() { return 0.0; }


	/**
	*  Return a reference to the one and only instance of this class.
	**/
	public static Kelvin getInstance() {
		return example;
	}

}


