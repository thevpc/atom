package net.thevpc.gaming.atom.examples.soussecraft.main.business;

import net.thevpc.gaming.atom.annotations.AtomSceneEngine;

/** Runs the authoritative strategy simulation without opening a network port. */
@AtomSceneEngine(id = "mainLocal")
public class MainEngineLocal extends MainEngineServer {
    public MainEngineLocal() {
        super(false);
    }
}
