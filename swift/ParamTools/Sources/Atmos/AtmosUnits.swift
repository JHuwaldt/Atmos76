import Foundation
import ParamTools

// Units the atmosphere calculator needs and Foundation lacks, plus the pop-up menu lists the Java
// version offers (same units, same order, same symbols). Every value is the exact definition the
// Java units library uses, so results agree with the Java version.

/// Mass per volume. The base unit is kg/m³.
public class UnitDensity: Dimension, @unchecked Sendable {
    public static let kilogramsPerCubicMeter = UnitDensity(symbol: "kg/m³", converter: UnitConverterLinear(coefficient: 1))
    public override class func baseUnit() -> Self { kilogramsPerCubicMeter as! Self }
}

/// Dynamic viscosity. The base unit is kg/(m·s), the same as Pa·s.
public class UnitDynamicViscosity: Dimension, @unchecked Sendable {
    public static let kilogramsPerMeterSecond = UnitDynamicViscosity(symbol: "kg/(m·s)", converter: UnitConverterLinear(coefficient: 1))
    public override class func baseUnit() -> Self { kilogramsPerMeterSecond as! Self }
}

/// One over a length (Reynolds number per unit length). The base unit is 1/m.
public class UnitInverseLength: Dimension, @unchecked Sendable {
    public static let perMeter = UnitInverseLength(symbol: "1/m", converter: UnitConverterLinear(coefficient: 1))
    public override class func baseUnit() -> Self { perMeter as! Self }
}

public enum AtmosUnits {

    // MARK: Exact definitions (SI values)

    static let foot = 0.3048
    static let inch = 0.0254
    static let mile = 1609.344
    static let nauticalMile = 1852.0
    static let pound = 0.45359237                   // kg
    static let poundForce = 4.4482216152605         // N, = pound × standard gravity
    static let slug = poundForce / foot             // kg
    static let hour = 3600.0

    /// lbf/ft², in pascals.
    static let psf = poundForce / (foot * foot)

    // MARK: Lengths

    public static let inches = UnitLength(symbol: "in", converter: UnitConverterLinear(coefficient: inch))
    public static let feet = UnitLength(symbol: "ft", converter: UnitConverterLinear(coefficient: foot))
    public static let miles = UnitLength(symbol: "mi", converter: UnitConverterLinear(coefficient: mile))
    public static let centimeters = UnitLength(symbol: "cm", converter: UnitConverterLinear(coefficient: 0.01))
    public static let meters = UnitLength.meters
    public static let kilometers = UnitLength(symbol: "km", converter: UnitConverterLinear(coefficient: 1000))

    public static let lengthUnits: [Dimension] = [inches, feet, miles, centimeters, meters, kilometers]

    // MARK: Densities

    public static let gramsPerCubicCentimeter = UnitDensity(symbol: "g/cm³", converter: UnitConverterLinear(coefficient: 1000))
    public static let kilogramsPerCubicMeter = UnitDensity.kilogramsPerCubicMeter
    public static let slugsPerCubicFoot = UnitDensity(symbol: "slug/ft³",
                                                      converter: UnitConverterLinear(coefficient: slug / (foot * foot * foot)))
    public static let poundsPerCubicInch = UnitDensity(symbol: "lb/in³",
                                                       converter: UnitConverterLinear(coefficient: pound / (inch * inch * inch)))
    public static let poundsPerCubicFoot = UnitDensity(symbol: "lb/ft³",
                                                       converter: UnitConverterLinear(coefficient: pound / (foot * foot * foot)))

    public static let densityUnits: [Dimension] = [gramsPerCubicCentimeter, kilogramsPerCubicMeter, slugsPerCubicFoot,
                                                   poundsPerCubicInch, poundsPerCubicFoot]

    // MARK: Pressures

    public static let newtonsPerSquareCentimeter = UnitPressure(symbol: "N/cm²", converter: UnitConverterLinear(coefficient: 1e4))
    public static let newtonsPerSquareMeter = UnitPressure.newtonsPerMetersSquared
    public static let bars = UnitPressure(symbol: "bar", converter: UnitConverterLinear(coefficient: 1e5))
    public static let poundsForcePerSquareFoot = UnitPressure(symbol: "psf", converter: UnitConverterLinear(coefficient: psf))
    public static let poundsForcePerSquareInch = UnitPressure(symbol: "psi",
                                                              converter: UnitConverterLinear(coefficient: poundForce / (inch * inch)))
    public static let atmospheres = UnitPressure(symbol: "atm", converter: UnitConverterLinear(coefficient: 101325))
    public static let millimetersOfMercury = UnitPressure(symbol: "mmHg", converter: UnitConverterLinear(coefficient: 133.322))
    public static let inchesOfMercury = UnitPressure(symbol: "inHg", converter: UnitConverterLinear(coefficient: 3386.388))

    public static let pressureUnits: [Dimension] = [newtonsPerSquareCentimeter, newtonsPerSquareMeter, bars,
                                                    poundsForcePerSquareFoot, poundsForcePerSquareInch, atmospheres,
                                                    millimetersOfMercury, inchesOfMercury]

    // MARK: Temperatures

    public static let kelvin = UnitTemperature.kelvin
    public static let celsius = UnitTemperature(symbol: "℃", converter: UnitConverterLinear(coefficient: 1, constant: 273.15))
    public static let rankine = UnitTemperature(symbol: "°R", converter: UnitConverterLinear(coefficient: 5.0 / 9.0))
    public static let fahrenheit = UnitTemperature(symbol: "°F",
                                                   converter: UnitConverterLinear(coefficient: 5.0 / 9.0,
                                                                                  constant: 459.67 * 5.0 / 9.0))

    public static let temperatureUnits: [Dimension] = [kelvin, celsius, rankine, fahrenheit]

    // MARK: Speeds

    public static let metersPerSecond = UnitSpeed.metersPerSecond
    public static let kilometersPerHour = UnitSpeed(symbol: "km/hr", converter: UnitConverterLinear(coefficient: 1000 / hour))
    public static let feetPerSecond = UnitSpeed(symbol: "fps", converter: UnitConverterLinear(coefficient: foot))
    public static let knots = UnitSpeed(symbol: "kn", converter: UnitConverterLinear(coefficient: nauticalMile / hour))
    public static let milesPerHour = UnitSpeed(symbol: "mph", converter: UnitConverterLinear(coefficient: mile / hour))

    public static let speedUnits: [Dimension] = [metersPerSecond, kilometersPerHour, feetPerSecond, knots, milesPerHour]

    // MARK: Dynamic viscosities

    public static let poise = UnitDynamicViscosity(symbol: "g/(cm·s)", converter: UnitConverterLinear(coefficient: 0.1))
    public static let kilogramsPerMeterSecond = UnitDynamicViscosity.kilogramsPerMeterSecond
    public static let poundsPerFootSecond = UnitDynamicViscosity(symbol: "lb/(ft·s)",
                                                                 converter: UnitConverterLinear(coefficient: pound / foot))
    public static let poundSecondsForcePerSquareFoot = UnitDynamicViscosity(symbol: "lbf·s/ft²",
                                                                            converter: UnitConverterLinear(coefficient: psf))

    public static let viscosityUnits: [Dimension] = [poise, kilogramsPerMeterSecond, poundsPerFootSecond,
                                                     poundSecondsForcePerSquareFoot]

    // MARK: Inverse lengths

    public static let perCentimeter = UnitInverseLength(symbol: "1/cm", converter: UnitConverterLinear(coefficient: 100))
    public static let perMeter = UnitInverseLength.perMeter
    public static let perInch = UnitInverseLength(symbol: "1/in", converter: UnitConverterLinear(coefficient: 1 / inch))
    public static let perFoot = UnitInverseLength(symbol: "1/ft", converter: UnitConverterLinear(coefficient: 1 / foot))

    public static let inverseLengthUnits: [Dimension] = [perCentimeter, perMeter, perInch, perFoot]

    /// Every unit the app can show, for reading saved files (Java wrote `Unit.toString()`).
    public static let allUnits: [Dimension] =
        lengthUnits + densityUnits + pressureUnits + temperatureUnits + speedUnits + viscosityUnits + inverseLengthUnits
}

// MARK: - Reading and building values in SI

public extension Measurement where UnitType == Dimension {

    // Readers: use these inside `calc` closures (put one `try` at the front of the expression).
    var pascals: Double { get throws { try checked(UnitPressure.newtonsPerMetersSquared) } }
    var kelvins: Double { get throws { try checked(UnitTemperature.kelvin) } }
    var metersPerSecond: Double { get throws { try checked(UnitSpeed.metersPerSecond) } }
    var kilogramsPerCubicMeter: Double { get throws { try checked(UnitDensity.kilogramsPerCubicMeter) } }
    var pascalSeconds: Double { get throws { try checked(UnitDynamicViscosity.kilogramsPerMeterSecond) } }
    var perMeter: Double { get throws { try checked(UnitInverseLength.perMeter) } }

    // Builders for a method's result.
    static func pressure(_ pascals: Double) -> Quantity { Quantity(value: pascals, unit: UnitPressure.newtonsPerMetersSquared) }
    static func temperature(_ kelvins: Double) -> Quantity { Quantity(value: kelvins, unit: UnitTemperature.kelvin) }
    static func speed(_ metersPerSecond: Double) -> Quantity { Quantity(value: metersPerSecond, unit: UnitSpeed.metersPerSecond) }
    static func density(_ kilogramsPerCubicMeter: Double) -> Quantity {
        Quantity(value: kilogramsPerCubicMeter, unit: UnitDensity.kilogramsPerCubicMeter)
    }
    static func viscosity(_ pascalSeconds: Double) -> Quantity {
        Quantity(value: pascalSeconds, unit: UnitDynamicViscosity.kilogramsPerMeterSecond)
    }
    static func inverseLength(_ perMeter: Double) -> Quantity { Quantity(value: perMeter, unit: UnitInverseLength.perMeter) }
}

// MARK: - The atmosphere's sea-level values in SI

public extension StdAtmos1976 {
    /// Sea-level temperature, in kelvins.
    static let T0 = T0Rankine * 5.0 / 9.0
    /// Sea-level pressure, in pascals.
    static let P0 = P0PSF * AtmosUnits.psf
    /// Sea-level density, in kilograms per cubic meter.
    static let rho0 = rho0SlugPerFt3 * AtmosUnits.slug / (AtmosUnits.foot * AtmosUnits.foot * AtmosUnits.foot)
    /// Sea-level speed of sound, in meters per second.
    static let a0 = a0FeetPerSecond * AtmosUnits.foot
}
