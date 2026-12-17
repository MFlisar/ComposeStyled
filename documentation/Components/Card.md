`StyledCard` accepts `Auto`, `Filled` and `Outlined` variants. `Auto` is the
default and maps to the filled Material 3 card; platform renderers can adapt its
appearance to their conventions. `StyledOutlinedCard` fixes the variant to
`Outlined`, while `StyledCard(variant = ...)` can select any variant directly.

Cards dispatch through `StyledCard.Key` and add
`StyledCardDefaults.contentPadding` as `PaddingValues` by default (16 dp on all
sides for Material 3 and Cupertino Flat, 18 dp for Cupertino Liquid, 12 dp for
Fluent 2). Change the theme
default with
`StyledTheme(customization = { update(StyledCard.DefaultsKey) { copy(contentPadding = ...) } })`.
Override `contentPadding`, for example with
`PaddingValues(horizontal = 20.dp, vertical = 12.dp)`, per card or use
`applyContentPadding = false` for caller-managed padding. Card padding is not
part of `StyledPadding`.

All variants support `shape` and optional
`StyledCardDefaults.customize(colors, border, elevation, borderThickness)`.
The `colors` argument is optional, so border and/or elevation can be customized
without overriding colors. A customized border defaults to `1.dp`; override it
with `borderThickness`. Optional `onClick` and `onLongClick` callbacks make a
card interactive; either callback can be used on its own, or both can be
supplied. `enabled = false` disables both actions. Interactive cards apply the
active theme's minimum interactive height to the visible card surface. When
only `onLongClick` is supplied, tapping does nothing and the long-click action
remains available to accessibility services. The content slot is a
`ColumnScope`, so children are arranged vertically and can use column-scoped
modifiers such as `Modifier.align`. Interactive cards center their content when
there is extra vertical space; non-interactive cards keep the default top
alignment. Filled styles use `CustomColors.filledBackground` and
`CustomColors.filledForeground`; outlined styles use `textForeground` and the
optional border color. Material 3 also applies a supplied
`CustomColors.filledBackground` to outlined cards, while retaining the native
outlined-card background when no override is supplied. Elevation is part of
customization because it is style-specific: Material 3 uses a supplied
elevation for filled cards and otherwise retains its native default. Cupertino
cards use no shadow by default. Fluent 2 uses 2 dp for standard cards and 0 dp
for alternative cards by default; a supplied elevation overrides either
default.
Material 3 maps filled cards to `Card` and outlined cards to `OutlinedCard`.
Cupertino and Fluent 2 adapt the same variants to their card appearance and
share Foundation rendering. Replace a theme's component mapping or renderer
through `StyledTheme(customization = ...)`.
