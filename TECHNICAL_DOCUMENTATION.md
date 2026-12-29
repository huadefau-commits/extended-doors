# Technical Documentation

## Client-only lifecycle

The mod registers no blocks, items, block entities, packets, or server handlers. Client initialization is distribution-gated. The Create-specific tracker is registered only when Create is loaded, and the optional client mixin uses a string target with `@Pseudo` so absence of Create does not make the common mod entrypoint depend on Create classes.

## Verified Create 0.5.1.j APIs

- Client railway data is exposed as `CreateClient.RAILWAYS`; `GlobalRailwayManager.sided(level).trains` contains trains keyed by UUID.
- `Train` exposes its synchronized `Component name` and `List<Carriage> carriages`.
- `CarriageContraptionEntity` carries `trainId` and `carriageIndex`, resolves/holds its `Carriage`, and that carriage points back to its owning `Train`.
- Each `Carriage` exposes a dimension-specific `DimensionalCarriageEntity`, whose weak entity reference points to the rendered `CarriageContraptionEntity`.
- Create builds cached static contraption geometry in `ContraptionRenderDispatcher.buildStructureBuffer`, using `WorldModelBuilder` and rendered block states. Train Utilities sliding doors also render through `TrainSlidingDoorBlockRenderer`, a custom block-entity renderer that builds cached `SuperByteBuffer` models.

The tracker enumerates client-side trains and carriages, resolves each carriage's entity in the active dimension, and associates its `Contraption` object with the parsed train-name command. No train name or identity is sent by this mod; it consumes Create's existing client state.

## Command parsing

`TrainNameExtension` accepts a signed decimal token or two opposite-signed decimal tokens separated by a comma at end-of-string, with optional whitespace around the comma and after the suffix. In a pair, the negative amount extends below and the positive amount extends above. Values are in model units (16 units per block); no match or invalid/non-finite value resolves to zero.

## Rendering and cache invalidation

`DoorModelBaking` wraps baked models for supported `trainutilities:door_*` blocks and the five base Create door IDs. During a Create contraption mesh build, `ContraptionModelBuildMixin` pushes the owning contraption's command into a thread-local scoped context. The wrapper transforms only matching door quads:

- Positive/upper amount and `half=upper`: scale Y by `1 + amount/16`, anchored at the bottom of the upper block.
- Negative/lower amount and `half=lower`: scale Y by `1 + amount/16`, offset downward to anchor the top of the lower block.
- Other blocks, halves, and renders outside that scoped build return original quads.

Create and Train Utilities' custom door renderers do not use Create's contraption mesh builder for their visible animated doors. A second scoped context surrounds `ContraptionRenderDispatcher.renderBlockEntities`; `DoorRendererMixin` applies the command to either renderer's `PoseStack`, avoiding mutation of Create's shared cached buffers. Since the renderers draw the complete two-block door, the scale is `1 + (below + above)/32`, translated down by `below/16`. This anchors the bottom extension at the top of the lower end and the upper extension at the bottom of the upper end.

`TrainDoorExtensionTracker` refreshes the contraption-to-command association at client tick end. When a train's parsed value changes, it calls Create's `ContraptionRenderDispatcher.invalidate` for affected carriage contraptions so cached geometry is rebuilt. Values are isolated per contraption/train.

## Supported inventory and behavior

The Train Utilities 2.3.1 reference JAR contains 37 `door_*` blockstates; all are selected by namespace and path prefix. The base Create 0.5.1.j JAR contains five supported door IDs: `andesite_door`, `brass_door`, `copper_door`, `framed_glass_door`, and `train_door`. Trapdoors, poles, and wires are excluded. Original block states, collision, outline, interactions, server behavior, and door animation are not modified.
