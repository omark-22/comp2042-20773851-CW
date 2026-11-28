package com.comp2042.model;

/**
 * Represents the discrete lifecycle states of a Snake game session.
 */
public enum GameState {
    /** Waiting on first directional input or freshly reset. */
    READY,
    /** Active gameplay loop running. */
    PLAYING,
    /** Gameplay paused by the player. */
    PAUSED,
    /** Current level target score achieved; awaiting transition to next level. */
    LEVEL_COMPLETE,
    /** Player won the full campaign or filled the board. */
    GAME_WON,
    /** Snake collided with a hazard and died. */
    GAME_OVER
}
