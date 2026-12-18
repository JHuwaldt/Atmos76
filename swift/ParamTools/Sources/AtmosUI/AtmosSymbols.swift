import ParamToolsUI

/// Text versions of the symbol images the Java app shows beside each field. Edit this table to
/// change the notation.
public enum AtmosSymbols {
    public static let table: ParamSymbolTable = [
        "altitude": ParamSymbol("h"),
        "theta":    ParamSymbol("θ"),
        "delta":    ParamSymbol("δ"),
        "sigma":    ParamSymbol("σ"),
        "rho":      ParamSymbol("ρ"),
        "P":        ParamSymbol("P"),
        "T":        ParamSymbol("T"),
        "a":        ParamSymbol("a"),
        "M":        ParamSymbol("M"),
        "VT":       ParamSymbol("V", "T"),
        "VE":       ParamSymbol("V", "E"),
        "VC":       ParamSymbol("V", "C"),
        "qbar":     ParamSymbol("q\u{0304}"),
        "PT":       ParamSymbol("P", "T"),
        "TT":       ParamSymbol("T", "T"),
        "rhoT":     ParamSymbol("ρ", "T"),
        "mu":       ParamSymbol("μ"),
        "Re/l":     ParamSymbol("R", "e", suffix: "/l"),
    ]
}
