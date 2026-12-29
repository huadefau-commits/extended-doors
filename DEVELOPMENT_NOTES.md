# Development Notes

## Verified target versions

- Minecraft 1.20.1
- Forge 47.4.10
- Java 17
- Create 0.5.1.j
- Create Train Utilities 2.3.1
- Architectury 9.2.14

## Investigation findings

The staged Train Utilities JAR contains 37 door blockstates using `half=upper/lower` and facing/open/hinge variants. Create 0.5.1.j exposes client railway state through `CreateClient.RAILWAYS`; train names, carriages, and per-dimension carriage entities are available on the client. `CarriageContraptionEntity` is linked to a `Carriage`, which refers to its owning train. Create builds static carriage geometry through `ContraptionRenderDispatcher.buildStructureBuffer` and renders Train Utilities' animated sliding doors through `TrainSlidingDoorBlockRenderer`.

## Implementation

- Parses a signed decimal suffix or an opposite-signed pair such as `-4,+4` from each synchronized train name; negative extends downward and positive upward, in model units (16 units per Minecraft block).
- Maps each client carriage contraption to its own train extension and scopes both cached mesh and block-entity rendering to that command.
- Scales Train Utilities' complete two-block sliding-door model at the chosen outer end without changing its animation or shared cached buffers.
- Invalidates cached meshes when the command changes.
- Restricts transformation to the 37 `trainutilities:door_*` variants and five base Create door IDs; ordinary placed doors and unrelated carriage blocks remain unchanged.
- Uses only client-side Create APIs and a client-only optional mixin; no custom packets or server logic.
- Existing dev-only refmap remapping task remains for the target mod's Mixin compatibility.

## Validation

The current implementation passes `gradlew build --no-daemon`; 13 parser cases cover scalar and paired suffixes, decimals, malformed pairs, and non-suffix text. The Forge dev launch loaded Create 0.5.1.j and Train Utilities 2.3.1, registered `modelextension.mixins.json`, and applied `ContraptionModelBuildMixin` plus `DoorRendererMixin` to both Create's `SlidingDoorRenderer` and Train Utilities' subclass without an injection error. Existing scalar door extension behavior was visually confirmed by the user. The `-4,+4` pair was compiled and parser-verified, but has not yet been visually checked on a named train in-world.
