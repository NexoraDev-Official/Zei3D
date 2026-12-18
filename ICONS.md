# Zei3D Icon Pack

Zei3D uses local Android VectorDrawable resources for editor icons. They are bundled in the APK, do not require an internet connection, and scale cleanly across Android display densities.

## Location

`app/src/main/res/drawable/`

## Included icons

| Resource | Registry name | Purpose |
|---|---|---|
| `ic_arrow_left.xml` | `arrow-left` | Back navigation |
| `ic_blueprint.xml` | `blueprint` | Blueprint workspace |
| `ic_camera.xml` | `camera` | Camera object |
| `ic_cube.xml` | `cube` | Mesh / object |
| `ic_cursor.xml` | `cursor` | Select tool |
| `ic_extrude.xml` | `extrude` | Extrude modeling tool |
| `ic_folder_open.xml` | `folder-open` | Open project |
| `ic_grid.xml` | `grid` | Grid display |
| `ic_layers.xml` | `layers` | Scene collections |
| `ic_lightbulb.xml` | `lightbulb` | Light object |
| `ic_moon.xml` | `moon` | Dark-mode indicator |
| `ic_move.xml` | `move` | Move tool |
| `ic_plus.xml` | `plus` | Create / add |
| `ic_redo.xml` | `redo` | Redo |
| `ic_rotate.xml` | `rotate` | Rotate tool |
| `ic_save.xml` | `save` | Save |
| `ic_scale.xml` | `scale` | Scale tool |
| `ic_search.xml` | `search` | Search |
| `ic_settings.xml` | `settings` | Settings |
| `ic_sun.xml` | `sun` | Light-mode indicator |
| `ic_undo.xml` | `undo` | Undo |

## Compose usage

Use the shared registry in `ZeiIcon.kt`:

```kotlin
ZeiIcon(
    name = "move",
    tint = Color(0xFFF57900),
    size = 20.dp
)
```

The icon can be tinted at runtime. The editor accent is Blender-inspired orange `#F57900`; neutral icons use light grey on dark panels. No additional icon dependency is required.

## Scope

This is the first integrated icon set for controls and panels present in the current Zei3D app shell. Icons for future modeling, animation, materials, modifier, and node-editor features should be added alongside those features rather than shipping unused placeholders.
