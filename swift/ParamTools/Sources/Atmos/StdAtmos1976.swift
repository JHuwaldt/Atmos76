import Foundation

/// Why an altitude can't be used.
public struct AltitudeOutOfRange: Error, LocalizedError {
    public let meters: Double
    public var errorDescription: String? {
        meters < StdAtmos1976.minAltitude
            ? "Altitude can not be less than 0 m."
            : "Altitude can not be greater than 1000 km."
    }
}

/// The 1976 U.S. Standard Atmosphere, from sea level to 1000 km (Java: `StdAtmos1976`).
///
/// Below 86 km it is the usual layered model; above, it interpolates the Standard Atmosphere's
/// density table. Every number here is the same as in the Java version, which is a line-by-line
/// translation of the original FORTRAN. The model is a plain value: make one for each altitude.
public struct StdAtmos1976 {

    // MARK: Sea-level reference values (English units, as the Java version has them)

    /// Sea-level temperature, in degrees Rankine.
    public static let T0Rankine = 0.51866997527360945242e03
    /// Sea-level pressure, in pounds force per square foot.
    public static let P0PSF = 0.21162383956248054346e04
    /// Sea-level density, in slugs per cubic foot.
    public static let rho0SlugPerFt3 = 0.23768927474626480034e-02
    /// Sea-level speed of sound, in feet per second.
    public static let a0FeetPerSecond = 0.11164500056016072449e04

    /// The lowest altitude the model accepts, in meters.
    public static let minAltitude = 0.0
    /// The highest altitude the model accepts, in meters.
    public static let maxAltitude = 1_000_000.0

    // MARK: Results

    /// Altitude, in meters.
    public let altitude: Double
    /// Temperature ratio, T/T0.
    public let theta: Double
    /// Pressure ratio, P/P0.
    public let delta: Double
    /// Density ratio, rho/rho0.
    public let sigma: Double
    /// Speed of sound ratio, a/a0.
    public let speedOfSoundRatio: Double

    /// The atmosphere at `altitude` meters. Throws if that is below sea level or above 1000 km.
    public init(altitude: Double) throws {
        guard altitude >= Self.minAltitude && altitude <= Self.maxAltitude else {
            throw AltitudeOutOfRange(meters: altitude)
        }
        self.altitude = altitude
        (theta, delta, sigma, speedOfSoundRatio) = Self.calculate(z: altitude)
    }

    /// Sea level.
    public init() {
        altitude = 0
        (theta, delta, sigma, speedOfSoundRatio) = Self.calculate(z: 0)
    }

    // MARK: Constants of the model

    private static let conv1 = 0.3048                       // Feet to meters.
    private static let conv2 = 2.7845242330956
    private static let conv3 = 0.19403203353829e-02         // Slug/ft^3 to kg/m^3.
    private static let conv4 = 0.75006168270417e-02
    private static let gm = 9.80665
    private static let r0 = 6.356766e6
    private static let emo = 28.964425
    private static let emor = 0.00348368
    private static let gam = 1.4
    private static let a = -76.3232
    private static let b = -19.9429
    private static let elambda = 0.01875
    private static let elk9 = 12.0
    private static let rgas = 8.31432e03
    private static let t10 = 360.0
    private static let t9 = 240.0
    private static let tc = 263.1905
    private static let tinf = 1000.0
    private static let z10 = 120.0
    private static let z8 = 91.0
    private static let z9 = 110.0
    private static let densr = StdAtmos1976.rho0SlugPerFt3
    private static let presr = StdAtmos1976.P0PSF
    private static let tempr = StdAtmos1976.T0Rankine
    private static let csr = StdAtmos1976.a0FeetPerSecond

    private typealias T = StdAtmos1976Tables

    // MARK: The model

    private static func calculate(z: Double) -> (theta: Double, delta: Double, sigma: Double, cs: Double) {
        var cs = 0.0

        // At 1000 km and above, the last values in the table.
        if z >= 1_000_000 {
            return (T.anshgh[2] * 1.8 / tempr, T.anshgh[1] / presr, T.anshgh[0] / densr, T.anshgh[3] / csr)
        }

        var p = 0.0
        var rho: Double
        var t = 0.0

        if z <= 86000 {
            // Geopotential altitude, in meters.
            let hh = (r0 * z) / (r0 + z)

            // Molecular weight ratio (between 80 and 86 km, it falls off from 1).
            let index = Int((z - 80000.0) / 500.0)
            let em: Double
            let smoi: Double
            if index <= 0 {
                em = 28.964425
                smoi = 1
            } else {
                em = T.smo[index - 1] * emo
                smoi = T.smo[index - 1]
            }

            // Find the layer, then the temperature and pressure in it.
            var found = false
            var tm = 0.0
            for n in 1..<8 {
                let hdif = hh - T.hbtab[n]
                if hdif < 0 {
                    let j = n - 1
                    let hb = T.hbtab[j]
                    let elm = T.elmtab[j]
                    let tmb = T.tmbtab[j]
                    tm = tmb + elm * (hh - hb)
                    let aq = hh - T.hbtab[j]
                    if elm != 0 {
                        // Gradient layer.
                        let tgo = gm
                        let ts = tgo * emor
                        let q = ts / T.elmtab[j]
                        let f = T.elmtab[j] * aq
                        let den = T.tmbtab[j] + f
                        let u = T.tmbtab[j] / den
                        let vv = pow(u, q)
                        p = T.pbtab[j] * vv
                    } else {
                        // Isothermal layer.
                        let bq = -gm * emor * aq
                        let c = bq / T.tmbtab[j]
                        let d = exp(c)
                        let e = T.pbtab[j] * d
                        p = e
                    }
                    found = true
                    break
                } else if hdif == 0 {
                    p = T.pbtab[n]
                    tm = T.tmbtab[n]
                    found = true
                    break
                }
            }
            if !found {
                // At 84.852 km geopotential and above.
                let j = 7
                let hb = T.hbtab[j]
                let elm = T.elmtab[j - 1]
                tm = T.tmbtab[j] + elm * (hh - hb)
                p = T.pbtab[j]
            }

            if z >= 80000 && z <= 86000 {
                tm = tm * smoi
                rho = ((p * em) / (rgas * tm)) * smoi
            } else {
                rho = (p * em) / (rgas * tm)
            }
            cs = ((gam * tm * rgas) / emo).squareRoot()
            t = tm

        } else {
            // Above 86 km: temperature from formulas, density from the table, pressure from the gas law.
            let z1 = z / 1000
            if z1 >= 86 && z1 < 91 {
                t = 186.8673
            } else if z1 >= 91 && z1 < 110 {
                t = tc + a * (1 - pow((z1 - z8) / b, 2)).squareRoot()
            } else if z1 >= 110 && z1 < 120 {
                t = t9 + elk9 * (z1 - z9)
            }
            let r0km = r0 / 1000
            let c = ((z1 - z10) * (r0km + z10)) / (r0km + z1)
            if z1 >= 120 {
                t = tinf - (tinf - t10) * exp(-elambda * c)
            }

            if z1 < 100 {
                let i = Int((z1 - 86.0) / 0.5 + 1.0) - 1
                let zout = T.vd[i] + (T.vd[i + 1] - T.vd[i]) / (T.sd[i + 1] - T.sd[i]) * (z1 - T.sd[i])
                rho = exp(zout)
            } else if z1 < 300 {
                let i = Int((z1 - 100.0) + 1.0) - 1
                let zout = T.vaa[i] + (T.vaa[i + 1] - T.vaa[i]) / (T.sa[i + 1] - T.sa[i]) * (z1 - T.sa[i])
                rho = exp(zout)
            } else if z1 < 500 {
                let i = Int((z1 - 300) / 2.0 + 1.0) - 1
                let zout = T.vbb[i] + (T.vbb[i + 1] - T.vbb[i]) / (T.sb[i + 1] - T.sb[i]) * (z1 - T.sb[i])
                rho = exp(zout)
            } else if z1 >= 999.99999 {
                rho = 3.5610e-15
            } else {
                let i = Int((z1 - 500.0) / 5.0 + 1.0) - 1
                let zout = T.vc[i] + (T.vc[i + 1] - T.vc[i]) / (T.sc[i + 1] - T.sc[i]) * (z1 - T.sc[i])
                rho = exp(zout)
            }

            // Correction to the gas law, by second order interpolation in the qg/tt table.
            let y0 = interpolate(x: T.qg, y: T.tt, at: z)
            p = (rho * rgas * t) / y0
        }

        // Convert to the English-unit ratios.
        let pin = p * conv2 * conv4
        rho = rho * conv3
        let zft = z / conv1
        if zft <= 282000 {
            cs = cs / conv1
        } else {
            cs = 899.2658       // Speed of sound at 86 km, ft/s.
        }

        let theta = t * 1.8 / tempr
        let delta = pin / presr
        let sigma = rho / densr
        return (theta, delta, sigma, cs / csr)
    }

    /// Second order interpolation in a table with increasing `x` (Java: `iuni`, from the
    /// FORTRAN library the original code came from). The Java version remembers where the last
    /// search ended; this one always starts at the beginning, which finds the same interval.
    private static func interpolate(x X: [Double], y Y: [Double], at x0: Double) -> Double {
        let n = X.count
        let nm1 = n - 1
        precondition(Y.count == n && n >= 3, "StdAtmos1976: bad interpolation table")
        let eps = Double.ulpOfOne

        let delx = X[1] - X[0]
        var ipt = 0
        var step = 1
        if delx * (x0 - X[ipt]) < 0 { step = -1 }

        // Walk to the interval holding x0.
        while true {
            let p = X[ipt] - x0
            let tmp = p * (X[ipt + 1] - x0)
            if abs(tmp) <= eps {                // x0 is at a table point.
                if p != 0 { ipt += 1 }
                return Y[ipt]
            }
            if tmp < 0 { break }
            ipt += step
            if ipt <= -1 || ipt >= nm1 {        // Outside the table: extrapolate from the end.
                ipt -= step
                break
            }
        }

        var l = ipt
        if ipt > 0 && (ipt == nm1 - 1 || delx * (x0 - X[ipt - 1]) < delx * (X[ipt + 2] - x0)) {
            l -= 1
        }
        let v1 = X[l] - x0
        let v2 = X[l + 1] - x0
        let v3 = X[l + 2] - x0
        let yy1 = (Y[l] * v2 - Y[l + 1] * v1) / (X[l + 1] - X[l])
        let yy2 = (Y[l + 1] * v3 - Y[l + 2] * v2) / (X[l + 2] - X[l + 1])
        return (yy1 * v3 - yy2 * v1) / (X[l + 2] - X[l])
    }
}
