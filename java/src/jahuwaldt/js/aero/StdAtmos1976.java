/*
*   StdAtmos1976 -- Properties of the ICAO 1976 Standard Atmosphere
*   
*   Copyright (C) 1998-2011 by Joseph A. Huwaldt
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
*   Lesser General Public License for more details.
*
*   You should have received a copy of the GNU Lesser General Public License
*   along with this program; if not, write to the Free Software
*   Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
*   Or visit:  http://www.gnu.org/licenses/lgpl.html
**/
package jahuwaldt.js.aero;

import javax.measure.quantity.Length;
import javax.measure.quantity.Velocity;
import javax.measure.quantity.Pressure;
import javax.measure.quantity.Temperature;
import javax.measure.quantity.VolumetricDensity;
import javax.measure.quantity.Dimensionless;
import javax.measure.unit.SI;
import javax.measure.unit.NonSI;

import javolution.context.ObjectFactory;
import javolution.xml.XMLFormat;
import javolution.xml.stream.XMLStreamException;
import javolution.xml.XMLSerializable;

import jahuwaldt.js.param.Parameter;


/**
*  This class provides methods for calculating the atmospheric
*  properties of the ICAO 1976 Standard Atmosphere to
*  an altitude of 86,000 meters (53.4 miles).
*
*  <p>  Modified by:  Joseph A. Huwaldt  </p>
*
*  @author  Joseph A. Huwaldt  Date:	September 27, 1998
*  @version July 24, 2011
**/
public class StdAtmos1976 extends StdAtmos {

	//	Gas constant in m/deg. K.
	private static final double R = 29.27;

	//	Standard gravitational acceleration m/s^2.
	private static final double g0 = 9.80665;

	//	Ratio of specific heats of air.
	private static final double GAMMA = 1.4;

	//	Standard sea level pressure in Newtons/m^2.
	private static final Parameter<Pressure> kP0 = Parameter.valueOf(101327.52, SI.PASCAL);

	//	Standard sea level temperature in deg. Kelvin.
	private static final Parameter<Temperature> kT0 = Parameter.valueOf(288.16, SI.KELVIN);

	//	Standard sea level density in kg/L (g/cm^3).
	private static final Parameter<VolumetricDensity> kRHO0 = Parameter.valueOf(0.001225054, SI.KILOGRAM.divide(NonSI.LITER)).asType(VolumetricDensity.class);

	//	Standard sea level speed of sound (m/s).
	private static final Parameter<Velocity> ka0 = Parameter.valueOf(340.29396, SI.METERS_PER_SECOND);

	//	Radius of the Earth (meters).
	private static final double REARTH = 6369000;

	//	Gas constant.
	private static final double GMR = 0.034163195;

	//	1976 Standard Atmosphere tables.
	private static final double[] htab = {   0, 11000, 20000, 32000,
						                    47000, 51000, 71000, 84852 };

	private static final double[] ttab = {   288.15, 216.65, 216.65, 228.65,
						                    270.65, 270.65, 214.65, 186.946 };

	private static final double[] ptab = {   1, 2.233611E-1, 5.403295E-2, 8.5666784E-3,
						                    1.0945601E-3, 6.6063531E-4, 3.9046834E-5, 3.68501E-6 };

	private static final double[] gtab = {   -0.0065, 0, 0.0010, 0.0028,
						                    0, -0.0028, -0.0020, 0 };
	
	private static final Parameter<Length> MINALT = Parameter.ZERO_LENGTH;
	private static final Parameter<Length> MAXALT = Parameter.valueOf(86, SI.KILOMETER);
	
	
	//-----------------------------------------------------------------------------------
	/**
	*  Returns an instance of a 1976 Standard Atmosphere model with the altitude initially set to zero.
	**/
	public static StdAtmos1976 newInstance() {
		StdAtmos1976 o = FACTORY.object();
		o._alt = Parameter.ZERO_LENGTH;
		o._theta = Parameter.ONE;
		o._delta = Parameter.ONE;
		o._sigma = Parameter.ONE;
		return o;
	}

	/**
	*  Returns an instance of a 1976 Standard Atmosphere model with the altitude initially
	*  set to the specified value.
	*
	*  @param  altitude Geometric altitude at which standard atmosphere is to be calculated.
	**/
	public static StdAtmos1976 newInstance(Parameter<Length> altitude) {
		StdAtmos1976 o = FACTORY.object();
		o.setAltitude(altitude);
		return o;
	}

	//-----------------------------------------------------------------------------------
	/**
	*  Returns the standard sea level temperature for this
	*  atmosphere model.
	*
	*  @return Returns the standard sea level temperature.
	**/
	public final Parameter<Temperature> T0() {
		return kT0;
	}

	/**
	*  Returns the standard sea level pressure for this
	*  atmosphere model.
	*
	*  @return Returns the standard sea level pressure.
	**/
	public final Parameter<Pressure> P0() {
		return kP0;
	}

	/**
	*  Returns the standard sea level density for this
	*  atmosphere model.
	*
	*  @return Returns the standard sea level density.
	**/
	public final Parameter<VolumetricDensity> RHO0() {
		return kRHO0;
	}

	/**
	*  Returns the standard sea level speed of sound for this
	*  atmosphere model.
	*
	*  @return Returns the standard sea level speed of sound.
	**/
	public final Parameter<Velocity> a0() {
		return ka0;
	}

	/**
	*  Returns the minimum altitude supported by this
	*  atmosphere model.
	*
	*  @return Returns the minimum altitude supported by this
	*          atmosphere model.
	**/
	public Parameter<Length> minAltitude() {
		return MINALT;
	}

	/**
	*  Returns the maximum altitude supported by this
	*  atmosphere model.
	*
	*  @return Returns the maximum altitude supported by this
	*          atmosphere model.
	**/
	public Parameter<Length> maxAltitude() {
		return MAXALT;
	}

	/**
	*  Sets the geometric altitude where the standard atmosphere
	*  is to be calculated.
	*
	*  @param  altitude Geometric altitude at which standard atmosphere is to be
	*          calculated.
	**/
	public void setAltitude( Parameter<Length> altitude ) throws IllegalArgumentException {
		//	Set the altitude (if out of range, throw exception).
		if ( altitude.isLessThan(MINALT) )
			throw new IllegalArgumentException( "Altitude can not be less than " + MINALT + "." );
		
		else {
			if ( altitude.isGreaterThan(MAXALT) )
				throw new IllegalArgumentException( "Altitude can not be greater than " + MAXALT + "." );
			
			else {
				//	Reset the altitude only if it has changed.

				if ( !_alt.equals(altitude) ) {
					_alt = altitude;
					
					//	Go off and calculate the standard atmosphere parameters.
					calculate();
				}
			}
		}
	}

	/**
	* Returns a copy of this StdAtmos1976 object 
	* {@link javolution.context.AllocatorContext allocated} 
	* by the calling thread (possibly on the stack).
	*	
	* @return an identical and independant copy of this StdAtmos1976.
	*/
	public StdAtmos1976 copy() {
		return copyOf(this);
	}
	
	/**
	*  Calculates the properties of the 1976 IACO Standard Atmosphere.
	**/
	protected void calculate() {
		//	Temperature gradient and base temp of this layer.
		double tgrad, tbase;
		
		//	Local temperature.
		double tlocal;
		
		//	Height above base of this layer.
		double deltah;
		
		//	Convert geometric to geopotential altitude (km).
		double altv = _alt.doubleValue(SI.METER);
		double h = altv*REARTH/(altv + REARTH);

		
		//	Find atmosphere layer containing specified altitude.
		int i = 0;
		int j = htab.length - 1;
		do {
			int k = (i + j)/2;
			if ( h < htab[k] )
				j = k;
			else
				i = k;
			
		} while ( j > i + 1 );

		
		//	i will be in range 0...htab.length-2
		tgrad = gtab[i];
		tbase = ttab[i];
		deltah = h - htab[i];
		tlocal = tbase + tgrad*deltah;
		
		//	Temperature ratio
		double theta = tlocal/ttab[0];
		double delta;
		if ( tgrad == 0 )
			//	Pressure ratio
			delta = ptab[i]*Math.exp( -GMR*deltah/tbase );
		else
			delta = ptab[i]*Math.pow( tbase/tlocal, GMR/tgrad );
		
		// Density ratio.
		double sigma = delta/theta;
		
		//	Store results.
		_theta = Parameter.valueOf(theta, Dimensionless.UNIT);
		_delta = Parameter.valueOf(delta, Dimensionless.UNIT);
		_sigma = Parameter.valueOf(sigma, Dimensionless.UNIT);
	}
	
	
	/**
 	* Holds the default XML representation. For example:
 	* <pre>
 	*    &lt;StdAtmos1976&gt;
	*       &lt;Altitude value="10" unit="m"&lt;/Altitude&gt;
	*    &lt;/StdAtmos1976&gt;
	* </pre>
 	*/
	protected static final XMLFormat<StdAtmos1976> XML = new XMLFormat<StdAtmos1976>(StdAtmos1976.class) {

		@Override
		public StdAtmos1976 newInstance(Class<StdAtmos1976> cls, InputElement xml) throws XMLStreamException {
		
			StdAtmos1976 o = StdAtmos1976.newInstance();
			Parameter h = xml.get("Altitude", Parameter.class);
			o.setAltitude(h);
				
			if (xml.hasNext()) 
				throw new XMLStreamException("Too many elements");
			
			return o;
		}

		@SuppressWarnings("unchecked")
		@Override
		public void read(InputElement xml, StdAtmos1976 o) throws XMLStreamException {
			//	Nothing to do.
		}

		@Override
		public void write(StdAtmos1976 o, OutputElement xml) throws XMLStreamException {
				
			xml.add(o._alt, "Altitude", Parameter.class);
		}
	};
	
	
	//////////////////////
	// Factory Creation //
	//////////////////////
	
	@SuppressWarnings("unchecked")
	private static StdAtmos1976 copyOf(StdAtmos1976 original) {
		StdAtmos1976 o = FACTORY.object();
		o._alt = original._alt;
		o._sigma = original._sigma.copy();
		o._delta = original._delta.copy();
		o._theta = original._theta.copy();
		return o;
	}

	@SuppressWarnings("unchecked")
	private static final ObjectFactory<StdAtmos1976> FACTORY = new ObjectFactory<StdAtmos1976>() {
		@Override
		protected StdAtmos1976 create() {
			return new StdAtmos1976();
		}
	};

	private StdAtmos1976() {}
	
	
	
	/**
	*  A simple method to test the 1976 standard atmosphere.
	**/
	public static void main(String args[]) {
	
		System.out.println("\nTesting StdAtmos1976 class:");
		
		Parameter<Length> h = Parameter.ZERO_LENGTH;
		StdAtmos atmos = StdAtmos1976.newInstance(h);
		System.out.println("    minAltitude = " + atmos.minAltitude() + ", maxAltitude = " + atmos.maxAltitude() +
								".");
		System.out.println("    h = " + h + ", delta = " + atmos.getPressureRatio() + ", sigma = " +
									atmos.getDensityRatio() + ", theta = " + atmos.getTemperatureRatio() + ".");
		h = Parameter.valueOf(20000, NonSI.FOOT);
		atmos = StdAtmos1976.newInstance(h);
		System.out.println("    h = " + h + ", delta = " + atmos.getPressureRatio() + ", sigma = " +
									atmos.getDensityRatio() + ", theta = " + atmos.getTemperatureRatio() + ".");
		System.out.println("    h = " + h + ", P = " + atmos.getPressure() + ", density = " +
									atmos.getDensity() + ", T = " + atmos.getTemperature() + ".");
		System.out.println("    h = " + h + ", speed of sound = " + atmos.getSpeedOfSound() + ".");
		
		System.out.println("Done!");
	}

}


