# Extended Doors

Client-only Forge mod that extends Create and Train Utilities door models inside train carriages according to signed commands at the end of each train's name.

## Requirements

- Minecraft 1.20.1
- Forge 47.4.10
- Java 17
- Create 0.5.1.j
- Create Train Utilities 2.3.1
- The compatible Architectury version required by Train Utilities

The extension itself is client-only. The server does not install this mod, and this mod sends no packets. Create already synchronizes its railway train data, including each train's name and carriage identities, to the client. The extension reads that local data while rendering the matching carriage.

## Train-name command

Append a signed number or a comma-separated pair of signed numbers to the end of a train's name. Values are in Blockbench model units (16 units per Minecraft block). Positive values extend upward; negative values extend downward. A pair can extend both ends independently.

| Train name | Door extension |
| --- | ---: |
| `Regional Express -8` | 8 model units down (half a block) |
| `Metro -4` | 4 model units down |
| `Freight -12` | 12 model units down |
| `Metro +6` | 6 model units up |
| `Regional Express +0.5` | 0.5 model unit up |
| `Regional Express -0.5` | 0.5 model unit down |
| `Regional Express -4,+4` | 4 model units down and 4 up |
| `Metro` | None |
| `Metro Line 8` | None |
| `Regional -8 Express` | None |

Only one signed numeric token or a pair with opposite signs at the end is read. Spaces around the comma and after the token are allowed; a number elsewhere in the name is ignored. Every carriage in the named train uses the same extension, and trains are handled independently.

## Install

Put `build/libs/extended-doors-1.0.0.jar` in the client's `mods` folder with the required Create/Train Utilities mods, then launch Forge. There is no global extension config.

## Supported doors

All five base Create doors are supported: `andesite_door`, `brass_door`, `copper_door`, `framed_glass_door`, and `train_door`. Create trapdoors are not included.

Every `trainutilities:door_*` blockstate is supported. The verified Train Utilities 2.3.1 inventory is:

`door_andesite_alloy`, `door_andesite_alloy_window`, `door_caf_urbos_3`, `door_cis_amendorf_1`, `door_cis_amendorf_2`, `door_elev_glass`, `door_elev_metal`, `door_flirt`, `door_flirt_vias`, `door_goahead_desiro`, `door_ic`, `door_ic2`, `door_ice`, `door_ice_modern`, `door_ice_modern_top`, `door_ice_top`, `door_industrial_iron`, `door_industrial_iron_window`, `door_iron_clean`, `door_iron_rusty`, `door_london_1973_stock`, `door_london_el`, `door_london_overground`, `door_london_s7_stock`, `door_pkp_ic_blue`, `door_pkp_ic_white`, `door_railjet`, `door_rrx`, `door_sbahn_cologne`, `door_sbahn_vrr`, `door_stripped_spruce`, `door_sw_nyc`, `door_talent1`, `door_talent2`, `door_talent3`, `door_ungarian_flirt`, `door_warsaw_tram`.

The client uses Create's `CarriageContraptionEntity` to associate rendered carriage geometry with the synchronized `Train` and its name. Ordinary placed doors are not stretched. The extension changes only client-rendered model vertices, never block state, collision, selection, interaction, or server behavior.

## Rendering note

Create and Train Utilities render sliding doors through animated block-entity renderers, not only the cached contraption mesh. The client mixins carry the owning train's command into those renderers and scale each two-block door model at the outer end; the baked-model hook remains for static carriage geometry. The transform is scoped to the current carriage and does not change door animation, block state, collision, interaction, or server behavior.
