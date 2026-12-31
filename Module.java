package dih;

public enum Module {
    KILL_AURA("Kill Aura"), FULL_BOX("Full Box ESP"), TRACERS("Tracers"),
    FLY("Fly"), SPRINT("Auto Sprint"), NO_FALL("No Fall"), FULLBRIGHT("Fullbright");

    public final String label;
    public boolean on;

    Module(String label) { this.label = label; }
}
