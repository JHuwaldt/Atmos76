import Foundation
import ParamTools

/// Builds the atmosphere parameter database: a port of the Java `Atmos76.initParams`.
///
/// Everything here is copied from the Java: labels (also the keys in saved files, so don't rename
/// them), default units, the order of each pop-up menu's units, which verifier guards which
/// parameter, and the ORDER of each parameter's methods (the first usable method wins).
public enum AtmosDatabase {

    /// Parameter labels in the order the Java creates them.
    public static let labels = [
        "altitude", "theta", "delta", "sigma", "rho", "P", "T", "a", "M", "VT", "VE", "VC",
        "qbar", "PT", "TT", "rhoT", "mu", "Re/l",
    ]

    /// The parameters as the window shows them, three to a row (Java: the `pLabels` list in `Atmos76`).
    public static let rows: [[String]] = [
        ["altitude", "rho", "P"],
        ["T", "a", "M"],
        ["VT", "VE", "VC"],
        ["qbar", "rhoT", "PT"],
        ["TT", "mu", "Re/l"],
        ["sigma", "delta", "theta"],
    ]

    /// Creates a fresh, empty (all undefined) parameter database, fully linked.
    public static func make() throws -> ParamDatabase {
        typealias M = AtmosMethods
        typealias V = AtmosVerifiers
        typealias U = AtmosUnits
        let db = ParamDatabase()

        /// `units == nil` means a single fixed unit (shown as plain text, not a pop-up menu).
        /// `help` is the HTML help page.
        func add(_ label: String, _ unit: Dimension, units: [Dimension]? = nil,
                 tooltip: String, help: String,
                 verifier: ParamVerifier? = nil, methods: [any ParamMethod]) {
            let p = Param(label: label, unit: unit, availableUnits: units, methods: methods, in: db)
            p.summary = tooltip
            p.helpPage = help
            p.verifier = verifier
        }

        add("altitude", U.feet, units: U.lengthUnits,
            tooltip: "Geometric altitude above the Mean Sea Level.", help: "altitude.html",
            verifier: V.altitude,
            methods: [
                M.hfn_delta("delta"),
                M.hfn_theta("theta"),
                M.hfn_sigma("sigma"),
                M.hfn_VE_M("VE", "M"),
                M.hfn_VE_VC("VE", "VC"),
            ])

        add("theta", UnitRatio.unity,
            tooltip: "Ratio of static temperature at altitude to that at sea level.", help: "theta.html",
            verifier: V.theta,
            methods: [
                M.thetafn_h("altitude"),
                M.thetafn_T("T"),
                M.thetafn_a("a"),
            ])

        add("delta", UnitRatio.unity,
            tooltip: "Ratio of static pressure at altitude to that at sea level.", help: "delta.html",
            verifier: V.delta,
            methods: [
                M.deltafn_h("altitude"),
                M.deltafn_P("P"),
                M.deltafn_VC_M("VC", "M"),
            ])

        add("sigma", UnitRatio.unity,
            tooltip: "Ratio of static density at altitude to that at sea level.", help: "sigma.html",
            verifier: V.sigma,
            methods: [
                M.sigmafn_h("altitude"),
                M.sigmafn_rho("rho"),
                M.sigmafn_VE_VT("VE", "VT"),
            ])

        add("rho", U.slugsPerCubicFoot, units: U.densityUnits,
            tooltip: "Local static air density.", help: "rho.html",
            verifier: V.density,
            methods: [
                M.rhofn_sigma("sigma"),
                M.rhofn_M_rhoT("M", "rhoT"),
            ])

        add("P", U.poundsForcePerSquareFoot, units: U.pressureUnits,
            tooltip: "Local static air pressure.", help: "P.html",
            verifier: V.pressure,
            methods: [
                M.Pfn_delta("delta"),
                M.Pfn_PT_M("PT", "M"),
            ])

        add("T", U.fahrenheit, units: U.temperatureUnits,
            tooltip: "Local static air temperature.", help: "T.html",
            verifier: V.temperature,
            methods: [
                M.Tfn_theta("theta"),
                M.Tfn_M_TT("M", "TT"),
            ])

        add("a", U.knots, units: U.speedUnits,
            tooltip: "Local speed of sound.", help: "a.html",
            verifier: V.speedOfSound,
            methods: [
                M.afn_theta("theta"),
                M.afn_VT_M("VT", "M"),
            ])

        add("M", UnitRatio.unity,
            tooltip: "Mach number (ratio of true airspeed to local speed of sound).", help: "Mach.html",
            methods: [
                M.Mfn_VT_a("VT", "a"),
                M.Mfn_PT_P("PT", "P"),
                M.Mfn_TT_T("TT", "T"),
                M.Mfn_rhoT_rho("rhoT", "rho"),
                M.Mfn_VC_delta("VC", "delta"),
            ])

        add("VT", U.knots, units: U.speedUnits,
            tooltip: "True airspeed (speed of air molecules past vehicle).", help: "VT.html",
            verifier: V.trueAirspeed(db, VC: "VC", VE: "VE"),
            methods: [
                M.VTfn_M_a("M", "a"),
                M.VTfn_VE_sigma("VE", "sigma"),
            ])

        add("VE", U.knots, units: U.speedUnits,
            tooltip: "Equivalent airspeed (speed at sea level to get the same dynamic pressure).", help: "VE.html",
            verifier: V.equivalentAirspeed(db, VC: "VC", VT: "VT"),
            methods: [
                M.VEfn_VT_sigma("VT", "sigma"),
                M.VEfn_qbar("qbar"),
            ])

        add("VC", U.knots, units: U.speedUnits,
            tooltip: "Calibrated airspeed (as would be measured from a pitot tube airspeed sensor).", help: "VC.html",
            verifier: V.calibratedAirspeed(db, VE: "VE", VT: "VT"),
            methods: [
                M.VCfn_PT_P("PT", "P"),
            ])

        add("qbar", U.poundsForcePerSquareFoot, units: U.pressureUnits,
            tooltip: "Dynamic pressure.", help: "qbar.html",
            methods: [
                M.qbarfn_VE("VE"),
            ])

        add("PT", U.poundsForcePerSquareFoot, units: U.pressureUnits,
            tooltip: "Total or stagnation pressure.", help: "PT.html",
            methods: [
                M.PTfn_M_P("M", "P"),
            ])

        add("TT", U.fahrenheit, units: U.temperatureUnits,
            tooltip: "Total or stagnation temperature.", help: "TT.html",
            methods: [
                M.TTfn_M_T("M", "T"),
            ])

        add("rhoT", U.slugsPerCubicFoot, units: U.densityUnits,
            tooltip: "Total or stagnation density.", help: "rhoT.html",
            methods: [
                M.rhoTfn_M_rho("M", "rho"),
            ])

        add("mu", U.poundsPerFootSecond, units: U.viscosityUnits,
            tooltip: "Dynamic viscosity of the air.", help: "mu.html",
            methods: [
                M.mufn_theta("theta"),
            ])

        add("Re/l", U.perFoot, units: U.inverseLengthUnits,
            tooltip: "Reynolds number per unit length.", help: "Repl.html",
            methods: [
                M.RePerLfn_rho_VT_mu("rho", "VT", "mu"),
            ])

        try db.linkAll()
        return db
    }
}
