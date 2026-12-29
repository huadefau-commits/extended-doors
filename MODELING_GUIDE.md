# Per-train door extension

The signed suffix in a Create train name is the only extension input. It is measured in Blockbench model units, with 16 units per Minecraft block:

- Positive `+N`: stretch the upper half of each two-block door upward by N units.
- Negative `-N`: stretch the lower half downward by the absolute value of N units.
- No signed numeric suffix: no stretch.

The upper half is anchored at its lower edge and the lower half at its upper edge. Other geometry in the carriage is unchanged. Door model textures, UV coordinates, facing/open/hinge state, and original block/entity behavior remain owned by Create and Train Utilities.

## Name parsing

The accepted suffix is a signed decimal numeric token or a pair of opposite-signed tokens at the very end of the name, for example `-8`, `+6`, `+0.5`, `-.5`, or `-4,+4`. In a pair, the negative value extends below and the positive value extends above. A bare number or a number followed by more name text is ignored. This avoids treating route numbers and other train-name text as commands.

## Train association and cached meshes

Create 0.5.1.j exposes synchronized client railway data through `CreateClient.RAILWAYS`. Each client `CarriageContraptionEntity` is associated with a `Carriage`, whose `train` points to the owner train. The client tracker resolves each carriage's dimensional entity and maps its contraption to that train's parsed command.

Create renders its own and Train Utilities sliding doors with custom block-entity renderers as well as cached contraption geometry. The supported base Create registry paths are `andesite_door`, `brass_door`, `copper_door`, `framed_glass_door`, and `train_door`; trapdoors remain excluded. `ContraptionModelBuildMixin` scopes both the mesh build and block-entity render pass to the current contraption's command. `DoorRendererMixin` applies the signed extension to supported two-block doors without modifying shared cached buffers. The tracker invalidates a contraption's cached mesh when its train's parsed command changes, and placed doors outside carriages remain unchanged.
