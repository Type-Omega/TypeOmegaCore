package com.typeomega.core.mega.common;

/**
 * What the client effect and structure renderers read from a megastructure: a formed machine in the world, or a
 * fixed stand-in such as the title screen scene.
 */
public interface MegaFxSource {

    /** Name of the data folder under {@code typeomega_mega/}. */
    String shapeName();

    int phases();

    boolean isRunning();

    /** Strength of a render effect of the shape's {@code fx.json}; 0 hides it. */
    float fxLevel(String effect);

    /** Temperature (K) of a star effect, or 0 for the one in {@code fx.json}. */
    float fxTemperature(String effect);

    /** Size factor of an effect. */
    float fxScale(String effect);
}
