# Sousse Palace platformer example

Run `mvn -pl sample-games/game-sousse-palace -am package`, then launch `net.thevpc.gaming.atom.examples.palace.SoussePalaceGame` with the engine and Palace JARs on the classpath.

- Left/Right: accelerate and walk, including on the ramp between the lower and middle platforms.
- Space: jump once from a supported surface; steer in the air with Left/Right.
- Up/Down near the ladder: climb or descend. Left/Right at a landing leaves the ladder.
- Walk into the jar to push it. Jump to pass over it.

The level demonstrates separate horizontal and vertical collision resolution, center-foot edge support, pushable props, a stair surface, and a ladder crossing solid platforms. The platformer movement is implemented in `PrinceMovementTask`; the jar has its own gravity task. These are example mechanics, not automatic behaviors of the general engine collision manager.
