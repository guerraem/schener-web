package it.schener.engine.game;

/** Thrown when an action is not allowed by the rules. The match is left unchanged. */
public class RuleViolation extends RuntimeException {

    /** Reasons, so that a user interface can translate them. */
    public enum Reason {
        GAME_OVER, NOT_YOUR_TURN, DECISION_PENDING, NO_SUCH_DECISION, ALREADY_MOVED, MUST_MOVE_FIRST,
        UNREACHABLE, NOT_BLOCKED, ROAD_ALREADY_CHANGED, CHANGE_NOT_ALLOWED, NO_CARGO_HERE,
        NOTHING_TO_DELIVER, SPECIAL_ALREADY_PLAYED, CARD_NOT_IN_HAND, INVALID_TARGET, INVALID_CHOICE
    }

    private static final long serialVersionUID = 1L;

    private final Reason reason;

    public RuleViolation(Reason reason) {
        super(reason.name());
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }
}
