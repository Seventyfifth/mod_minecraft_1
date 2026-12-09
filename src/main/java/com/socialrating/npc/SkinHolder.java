package com.socialrating.npc;

/** Entities rendered with a player-style skin from textures/entity/npc/&lt;skin&gt;.png. */
public interface SkinHolder {
    String skinName();

    boolean slimSkin();

    /** Render scale (bosses are bigger). */
    default float renderScale() { return 1.0f; }
}
