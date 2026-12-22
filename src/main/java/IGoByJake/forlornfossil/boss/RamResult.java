package IGoByJake.forlornfossil.boss;

public enum RamResult {
    /** Not touching anything. */
    MISS,
    /** Touched, but nothing gives: the Gear Top bounces off. */
    CLANG,
    /** A real hit on the weak point. */
    HIT
}
