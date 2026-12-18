import Foundation
import ParamTools

/// Checks on values the user types: a port of the Java `*Verifier` classes. Like the Java ones,
/// they keep a value inside what the atmosphere model covers, or put it back in order with the
/// other airspeeds. A verifier returns the value to use and, where the Java showed a dialog, a
/// message to show. The ratios and the speed of sound are corrected without a message.
public enum AtmosVerifiers {

    private static let format = GeneralNumberFormat()

    /// "30000 ft", with the number as the user sees numbers.
    private static func describe(_ pascalsOrSI: Double, as unit: Dimension, from base: Dimension) -> String {
        let value = Quantity(value: pascalsOrSI, unit: base).value(in: unit)
        return "\(format.string(from: value)) \(unit.symbol)"
    }

    // MARK: Limits of the model

    private static let tMin = 186.946                                   // Kelvins, at 84.852 km.
    private static let thetaMin = 216.65 / 288.15
    private static let rhoMin = StdAtmos1976.rho0 * StdAtmos1976.atMaxAltitude.sigma
    private static let pMin = StdAtmos1976.P0 * StdAtmos1976.atMaxAltitude.delta
    private static let aMin = StdAtmos1976.a0 * StdAtmos1976.atMaxAltitude.speedOfSoundRatio

    // MARK: Altitude

    public static let altitude: ParamVerifier = { q in
        let h = q.value(in: UnitLength.meters)
        let lo = StdAtmos1976.minAltitude, hi = StdAtmos1976.maxAltitude
        guard h < lo || h > hi else { return .valid }
        let limit = h < lo ? lo : hi
        let (lowText, highText) = (describe(lo, as: q.unit, from: UnitLength.meters),
                                   describe(hi, as: q.unit, from: UnitLength.meters))
        return .corrected(Quantity(value: Quantity(value: limit, unit: UnitLength.meters).value(in: q.unit), unit: q.unit),
                          message: "Altitude must be at least \(lowText) and at most \(highText).")
    }

    // MARK: Ratios (corrected without a message)

    public static let theta: ParamVerifier = ratio(min: thetaMin)
    public static let delta: ParamVerifier = ratio(min: StdAtmos1976.atMaxAltitude.delta)
    public static let sigma: ParamVerifier = ratio(min: StdAtmos1976.atMaxAltitude.sigma)

    /// A ratio to sea level can't exceed 1 or fall below the value at 1000 km.
    private static func ratio(min: Double) -> ParamVerifier {
        { q in
            let x = q.value(in: UnitRatio.unity)
            if x < min { return .corrected(.ratio(min), message: nil) }
            if x > 1 { return .corrected(.ratio(1), message: nil) }
            return .valid
        }
    }

    // MARK: Density, pressure, temperature, speed of sound

    public static let density: ParamVerifier = { q in
        let rho = q.value(in: UnitDensity.kilogramsPerCubicMeter)
        if rho > StdAtmos1976.rho0 {
            return .corrected(limit(StdAtmos1976.rho0, in: q.unit, from: UnitDensity.kilogramsPerCubicMeter),
                              message: "Density can not be greater than \(describe(StdAtmos1976.rho0, as: q.unit, from: UnitDensity.kilogramsPerCubicMeter)).")
        }
        if rho < rhoMin {
            return .corrected(limit(rhoMin, in: q.unit, from: UnitDensity.kilogramsPerCubicMeter),
                              message: "Density can not be less than \(describe(rhoMin, as: q.unit, from: UnitDensity.kilogramsPerCubicMeter)).")
        }
        return .valid
    }

    public static let pressure: ParamVerifier = { q in
        let p = q.value(in: UnitPressure.newtonsPerMetersSquared)
        if p > StdAtmos1976.P0 {
            return .corrected(limit(StdAtmos1976.P0, in: q.unit, from: UnitPressure.newtonsPerMetersSquared),
                              message: "Static pressure can not be greater than \(describe(StdAtmos1976.P0, as: q.unit, from: UnitPressure.newtonsPerMetersSquared)).")
        }
        if p < pMin {
            return .corrected(limit(pMin, in: q.unit, from: UnitPressure.newtonsPerMetersSquared),
                              message: "Static pressure can not be less than \(describe(pMin, as: q.unit, from: UnitPressure.newtonsPerMetersSquared)).")
        }
        return .valid
    }

    public static let temperature: ParamVerifier = { q in
        let t = q.value(in: UnitTemperature.kelvin)
        if t > StdAtmos1976.T0 {
            return .corrected(limit(StdAtmos1976.T0, in: q.unit, from: UnitTemperature.kelvin),
                              message: "Temperature can not be higher than \(describe(StdAtmos1976.T0, as: q.unit, from: UnitTemperature.kelvin)).")
        }
        if t < tMin {
            return .corrected(limit(tMin, in: q.unit, from: UnitTemperature.kelvin),
                              message: "Temperature can not be less than \(describe(tMin, as: q.unit, from: UnitTemperature.kelvin)).")
        }
        return .valid
    }

    public static let speedOfSound: ParamVerifier = { q in
        let a = q.value(in: UnitSpeed.metersPerSecond)
        if a > StdAtmos1976.a0 { return .corrected(limit(StdAtmos1976.a0, in: q.unit, from: UnitSpeed.metersPerSecond), message: nil) }
        if a < aMin { return .corrected(limit(aMin, in: q.unit, from: UnitSpeed.metersPerSecond), message: nil) }
        return .valid
    }

    /// `value`, given in `base`, as a quantity in `unit`.
    private static func limit(_ value: Double, in unit: Dimension, from base: Dimension) -> Quantity {
        Quantity(value: Quantity(value: value, unit: base).value(in: unit), unit: unit)
    }

    // MARK: Airspeeds: true >= calibrated, true >= equivalent, and the like

    /// A speed another parameter holds, if the user typed it. (Java: `pdb.get(label)`, then `isManuallyInput`.)
    private static func typed(_ label: String, in db: ParamDatabase) -> Quantity? {
        guard let p = db[label], p.isManuallyInput else { return nil }
        return p.quantity
    }

    private static func speed(_ q: Quantity) -> Double { q.value(in: UnitSpeed.metersPerSecond) }

    /// True airspeed: not negative, and not less than the calibrated or equivalent airspeed typed.
    public static func trueAirspeed(_ db: ParamDatabase, VC: String, VE: String) -> ParamVerifier {
        { q in
            if q.value < 0 {
                return .corrected(Quantity(value: 0, unit: q.unit), message: "True airspeed can not be negative.")
            }
            if let vc = typed(VC, in: db), speed(q) < speed(vc) {
                return .corrected(vc, message: "True airspeed can not be less than calibrated airspeed.")
            }
            if let ve = typed(VE, in: db), speed(q) < speed(ve) {
                return .corrected(ve, message: "True airspeed can not be less than equivalent airspeed.")
            }
            return .valid
        }
    }

    /// Equivalent airspeed: not negative, and not more than the calibrated or true airspeed typed.
    public static func equivalentAirspeed(_ db: ParamDatabase, VC: String, VT: String) -> ParamVerifier {
        { q in
            if q.value < 0 {
                return .corrected(Quantity(value: 0, unit: q.unit), message: "Equivalent airspeed can not be negative.")
            }
            if let vc = typed(VC, in: db), speed(q) > speed(vc) {
                return .corrected(vc, message: "Equivalent airspeed can not be greater than calibrated airspeed.")
            }
            if let vt = typed(VT, in: db), speed(q) > speed(vt) {
                return .corrected(vt, message: "Equivalent airspeed can not be greater than true airspeed.")
            }
            return .valid
        }
    }

    /// Calibrated airspeed: not negative, not more than the true airspeed typed, not less than
    /// the equivalent airspeed typed.
    public static func calibratedAirspeed(_ db: ParamDatabase, VE: String, VT: String) -> ParamVerifier {
        { q in
            if q.value < 0 {
                return .corrected(Quantity(value: 0, unit: q.unit), message: "Calibrated airspeed can not be negative.")
            }
            if let vt = typed(VT, in: db), speed(q) > speed(vt) {
                return .corrected(vt, message: "Calibrated airspeed can not be greater than true airspeed.")
            }
            if let ve = typed(VE, in: db), speed(q) < speed(ve) {
                return .corrected(ve, message: "Calibrated airspeed can not be less than equivalent airspeed.")
            }
            return .valid
        }
    }
}
