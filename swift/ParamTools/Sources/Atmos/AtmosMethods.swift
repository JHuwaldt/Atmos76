import Foundation
import ParamTools

/// The atmosphere calculation methods: a port of the Java `jahuwaldt.js.pmethods.stdatmos` package.
///
/// Each function replaces one Java `ParamMethod` class (same name, so the two are easy to
/// compare) and takes the *labels* of the parameters it reads, in the same order as the Java
/// constructors. Inside each formula, inputs are converted to SI (m, Pa, K, m/s, kg/m³), so the
/// user's choice of display units never matters. Java's `Parameter` arithmetic did that
/// bookkeeping for you. Temperatures are always absolute here: the Java version failed with
/// "°F is non-linear" when a temperature was typed, because it divided a Fahrenheit value by the
/// sea-level temperature.
///
/// Write `try` once at the front of an expression: it covers every unit-checked read inside it.
public enum AtmosMethods {

    /// The ratio of specific heats of air (Java: `AtmosSharedData.GAMMA`).
    public static let gamma = 1.4

    private typealias A = StdAtmos1976

    // MARK: Altitude (in meters)

    /// h from the pressure ratio, by finding where the model's delta equals the one given.
    public static func hfn_delta(_ delta: String) -> ClosureParamMethod {
        let minDelta = StdAtmos1976.atMaxAltitude.delta
        return ClosureParamMethod(inputs: [delta]) { q in
            let target = try q[0].dimensionless
            var h = StdAtmos1976.maxAltitude
            if target > minDelta {
                let hMin = StdAtmos1976.minAltitude
                if try StdAtmos1976(altitude: hMin).delta - target <= 0 {
                    h = hMin                                // At or beyond the sea-level value.
                } else {
                    h = try Roots.findRoot(x1: hMin, x2: h, tolerance: 0.1) { try StdAtmos1976(altitude: $0).delta - target }
                }
            }
            return .length(h)
        }
    }

    /// h from the temperature ratio (between sea level and the tropopause).
    public static func hfn_theta(_ theta: String) -> ClosureParamMethod {
        let tropopause = 11019.1
        return ClosureParamMethod(inputs: [theta]) { q in
            let target = try q[0].dimensionless
            var h = tropopause                              // Minimum temperature, at the tropopause.
            if target > 0.75186534790908 {
                let hMin = StdAtmos1976.minAltitude
                if try StdAtmos1976(altitude: hMin).theta - target <= 0 {
                    h = hMin
                } else {
                    h = try Roots.findRoot(x1: hMin, x2: tropopause, tolerance: 0.1) { try StdAtmos1976(altitude: $0).theta - target }
                }
            }
            return .length(h)
        }
    }

    /// h from the density ratio.
    public static func hfn_sigma(_ sigma: String) -> ClosureParamMethod {
        let minSigma = StdAtmos1976.atMaxAltitude.sigma
        return ClosureParamMethod(inputs: [sigma]) { q in
            let target = try q[0].dimensionless
            var h = StdAtmos1976.maxAltitude
            if target > minSigma {
                let hMin = StdAtmos1976.minAltitude
                if try StdAtmos1976(altitude: hMin).sigma - target <= 0 {
                    h = hMin
                } else {
                    h = try Roots.findRoot(x1: hMin, x2: h, tolerance: 0.1) { try StdAtmos1976(altitude: $0).sigma - target }
                }
            }
            return .length(h)
        }
    }

    /// h from equivalent airspeed and Mach number: σ·θ = (VE / (M·a0))².
    public static func hfn_VE_M(_ VE: String, _ M: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [VE, M]) { q in
            let ve = try q[0].metersPerSecond
            let mach = try q[1].dimensionless
            var h = StdAtmos1976.maxAltitude
            var sigTheta0 = ve / mach / StdAtmos1976.a0
            sigTheta0 *= sigTheta0
            if sigTheta0 > 2.90694e-15 * 3.47041 {
                let hMin = StdAtmos1976.minAltitude
                func f(_ h: Double) throws -> Double {
                    let atmos = try StdAtmos1976(altitude: h)
                    return atmos.sigma * atmos.theta - sigTheta0
                }
                if try f(hMin) <= 0 {
                    h = hMin
                } else {
                    h = try Roots.findRoot(x1: hMin, x2: h, tolerance: 0.0001, f)
                }
            }
            return .length(h)
        }
    }

    /// h from equivalent and calibrated airspeed.
    public static func hfn_VE_VC(_ VE: String, _ VC: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [VE, VC]) { q in
            let ve = try q[0].metersPerSecond
            let vc = try q[1].metersPerSecond
            let hMin = StdAtmos1976.minAltitude
            let hMax = StdAtmos1976.maxAltitude
            let gamR = gamma / (gamma - 1)
            let a02 = 0.5 / (StdAtmos1976.a0 * StdAtmos1976.a0)         // = 1/(2·a0²)
            func f(_ h: Double) throws -> Double {
                let delta1 = try StdAtmos1976(altitude: h).delta
                var temp = 1 + (gamma - 1) * a02 * vc * vc
                temp = (pow(temp, gamR) - 1) / delta1 + 1
                temp = pow(temp, 1 / gamR) - 1
                let delta2 = ve * ve * (gamma - 1) * a02 / temp
                return delta2 - delta1
            }
            let h: Double
            if try f(hMin) >= 0 {
                h = hMin                                                // At or beyond the sea-level value.
            } else {
                h = try Roots.findRoot(x1: hMin, x2: hMax, tolerance: 0.1, f)
            }
            return .length(h)
        }
    }

    // MARK: Temperature ratio (theta)

    public static func thetafn_h(_ h: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [h]) { q in .ratio(try StdAtmos1976(altitude: q[0].meters).theta) }
    }

    /// θ = T / T0
    public static func thetafn_T(_ T: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [T]) { q in .ratio(try q[0].kelvins / StdAtmos1976.T0) }
    }

    /// θ = (a / a0)²
    public static func thetafn_a(_ a: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [a]) { q in
            let r = try q[0].metersPerSecond / StdAtmos1976.a0
            return .ratio(r * r)
        }
    }

    // MARK: Pressure ratio (delta)

    public static func deltafn_h(_ h: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [h]) { q in .ratio(try StdAtmos1976(altitude: q[0].meters).delta) }
    }

    /// δ = P / P0
    public static func deltafn_P(_ P: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [P]) { q in .ratio(try q[0].pascals / StdAtmos1976.P0) }
    }

    /// δ from calibrated airspeed and Mach number.
    public static func deltafn_VC_M(_ VC: String, _ M: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [VC, M]) { q in
            let vc = try q[0].metersPerSecond
            let mach = try q[1].dimensionless
            var vcr = vc / StdAtmos1976.a0
            vcr *= vcr                                                  // (VC/a0)²
            let gamR = gamma / (gamma - 1)
            let gam2 = 0.5 * (gamma - 1)
            let num = pow(1 + gam2 * vcr, gamR) - 1
            let den = pow(1 + gam2 * mach * mach, gamR) - 1
            return .ratio(num / den)
        }
    }

    // MARK: Density ratio (sigma)

    public static func sigmafn_h(_ h: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [h]) { q in .ratio(try StdAtmos1976(altitude: q[0].meters).sigma) }
    }

    /// σ = ρ / ρ0
    public static func sigmafn_rho(_ rho: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [rho]) { q in .ratio(try q[0].kilogramsPerCubicMeter / StdAtmos1976.rho0) }
    }

    /// σ = (VE / VT)²
    public static func sigmafn_VE_VT(_ VE: String, _ VT: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [VE, VT]) { q in
            let r = try q[0].metersPerSecond / q[1].metersPerSecond
            return .ratio(r * r)
        }
    }

    // MARK: Density (rho, rhoT)

    /// ρ = ρ0 · σ
    public static func rhofn_sigma(_ sigma: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [sigma]) { q in .density(try StdAtmos1976.rho0 * q[0].dimensionless) }
    }

    /// ρ = ρT / (1 + (γ−1)/2 · M²)^(1/(γ−1))
    public static func rhofn_M_rhoT(_ M: String, _ rhoT: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [M, rhoT]) { q in
            let mach = try q[0].dimensionless
            let temp = pow(1 + 0.5 * (gamma - 1) * mach * mach, 1 / (gamma - 1))
            return .density(try q[1].kilogramsPerCubicMeter / temp)
        }
    }

    /// ρT = ρ · (1 + (γ−1)/2 · M²)^(1/(γ−1))
    public static func rhoTfn_M_rho(_ M: String, _ rho: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [M, rho]) { q in
            let mach = try q[0].dimensionless
            let temp = pow(1 + 0.5 * (gamma - 1) * mach * mach, 1 / (gamma - 1))
            return .density(try q[1].kilogramsPerCubicMeter * temp)
        }
    }

    // MARK: Pressure (P, PT, qbar)

    /// P = P0 · δ
    public static func Pfn_delta(_ delta: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [delta]) { q in .pressure(try StdAtmos1976.P0 * q[0].dimensionless) }
    }

    /// P = PT / (1 + (γ−1)/2 · M²)^(γ/(γ−1))
    public static func Pfn_PT_M(_ PT: String, _ M: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [PT, M]) { q in
            let mach = try q[1].dimensionless
            let temp = pow(1 + (gamma - 1) / 2 * mach * mach, gamma / (gamma - 1))
            return .pressure(try q[0].pascals / temp)
        }
    }

    /// PT = P · (1 + (γ−1)/2 · M²)^(γ/(γ−1))
    public static func PTfn_M_P(_ M: String, _ P: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [M, P]) { q in
            let mach = try q[0].dimensionless
            let temp = pow(1 + 0.5 * (gamma - 1) * mach * mach, gamma / (gamma - 1))
            return .pressure(try q[1].pascals * temp)
        }
    }

    /// q̄ = ρ0 · VE² / 2
    public static func qbarfn_VE(_ VE: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [VE]) { q in
            let ve = try q[0].metersPerSecond
            return .pressure(StdAtmos1976.rho0 * ve * ve / 2)
        }
    }

    // MARK: Temperature (T, TT)

    /// T = T0 · θ
    public static func Tfn_theta(_ theta: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [theta]) { q in .temperature(try StdAtmos1976.T0 * q[0].dimensionless) }
    }

    /// T = TT / (1 + (γ−1)/2 · M²)
    public static func Tfn_M_TT(_ M: String, _ TT: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [M, TT]) { q in
            let mach = try q[0].dimensionless
            return .temperature(try q[1].kelvins / (1 + 0.5 * (gamma - 1) * mach * mach))
        }
    }

    /// TT = T · (1 + (γ−1)/2 · M²)
    public static func TTfn_M_T(_ M: String, _ T: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [M, T]) { q in
            let mach = try q[0].dimensionless
            return .temperature(try q[1].kelvins * (1 + 0.5 * (gamma - 1) * mach * mach))
        }
    }

    // MARK: Speed of sound (a)

    /// a = a0 · √θ
    public static func afn_theta(_ theta: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [theta]) { q in .speed(try StdAtmos1976.a0 * q[0].dimensionless.squareRoot()) }
    }

    /// a = VT / M
    public static func afn_VT_M(_ VT: String, _ M: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [VT, M]) { q in .speed(try q[0].metersPerSecond / q[1].dimensionless) }
    }

    // MARK: Mach number (M)

    /// M = VT / a
    public static func Mfn_VT_a(_ VT: String, _ a: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [VT, a]) { q in .ratio(try q[0].metersPerSecond / q[1].metersPerSecond) }
    }

    /// M from total and static pressure.
    public static func Mfn_PT_P(_ PT: String, _ P: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [PT, P]) { q in
            let temp = try pow(q[0].pascals / q[1].pascals, (gamma - 1) / gamma)
            return .ratio((2 / (gamma - 1) * (temp - 1)).squareRoot())
        }
    }

    /// M from total and static temperature.
    public static func Mfn_TT_T(_ TT: String, _ T: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [TT, T]) { q in
            .ratio(try (2 / (gamma - 1) * (q[0].kelvins / q[1].kelvins - 1)).squareRoot())
        }
    }

    /// M from total and static density.
    public static func Mfn_rhoT_rho(_ rhoT: String, _ rho: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [rhoT, rho]) { q in
            let gam1 = gamma - 1
            return .ratio(try (2 / gam1 * (pow(q[0].kilogramsPerCubicMeter / q[1].kilogramsPerCubicMeter, gam1) - 1)).squareRoot())
        }
    }

    /// M from calibrated airspeed and the pressure ratio.
    public static func Mfn_VC_delta(_ VC: String, _ delta: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [VC, delta]) { q in
            let vc = try q[0].metersPerSecond
            let d = try q[1].dimensionless
            let gamR = gamma / (gamma - 1)
            let a0 = StdAtmos1976.a0
            var temp = 1 + (gamma - 1) * 0.5 / (a0 * a0) * vc * vc
            temp = (pow(temp, gamR) - 1) / d + 1
            temp = pow(temp, 1 / gamR) - 1
            return .ratio((2 / (gamma - 1) * temp).squareRoot())
        }
    }

    // MARK: Airspeeds (VT, VE, VC)

    /// VT = M · a
    public static func VTfn_M_a(_ M: String, _ a: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [M, a]) { q in .speed(try q[0].dimensionless * q[1].metersPerSecond) }
    }

    /// VT = VE / √σ
    public static func VTfn_VE_sigma(_ VE: String, _ sigma: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [VE, sigma]) { q in .speed(try q[0].metersPerSecond / q[1].dimensionless.squareRoot()) }
    }

    /// VE = VT · √σ
    public static func VEfn_VT_sigma(_ VT: String, _ sigma: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [VT, sigma]) { q in .speed(try q[0].metersPerSecond * q[1].dimensionless.squareRoot()) }
    }

    /// VE = √(2·q̄ / ρ0)
    public static func VEfn_qbar(_ qbar: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [qbar]) { q in .speed(try (2 * q[0].pascals / StdAtmos1976.rho0).squareRoot()) }
    }

    /// VC from total and static pressure.
    public static func VCfn_PT_P(_ PT: String, _ P: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [PT, P]) { q in
            let a0 = StdAtmos1976.a0
            var temp = try (q[0].pascals - q[1].pascals) / StdAtmos1976.P0 + 1
            temp = pow(temp, (gamma - 1) / gamma)
            return .speed((2 * a0 * a0 / (gamma - 1) * (temp - 1)).squareRoot())
        }
    }

    // MARK: Viscosity (mu) and Reynolds number per length (Re/l)

    /// μ from the temperature ratio (Sutherland's law, in lbf·s/ft²).
    public static func mufn_theta(_ theta: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [theta]) { q in
            let t = try q[0].dimensionless
            let mu = 5.3041e-7 * pow(t, 1.5) / (t + 0.41644)
            return .viscosity(mu * AtmosUnits.psf)
        }
    }

    /// Re/l = ρ · VT / μ
    public static func RePerLfn_rho_VT_mu(_ rho: String, _ VT: String, _ mu: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [rho, VT, mu]) { q in
            .inverseLength(try q[0].kilogramsPerCubicMeter * q[1].metersPerSecond / q[2].pascalSeconds)
        }
    }
}

extension StdAtmos1976 {
    /// The atmosphere at the highest altitude the model has.
    static let atMaxAltitude: StdAtmos1976 = try! StdAtmos1976(altitude: maxAltitude)   // The limit itself is always valid.
}
