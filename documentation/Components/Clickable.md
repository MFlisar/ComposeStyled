# Clickable

`StyledClickable` makes custom content act as a button while retaining the
active theme's click feedback. It applies the theme's button shape and content
padding by default, but does not impose a minimum width, so short labels stay
compact in places such as breadcrumbs. `onClick` is required; an optional
`onLongClick` adds a long-press action alongside it.

```kotlin
StyledClickable(onClick = { navigateBack() }) {
    StyledText("Settings")
}
```

The content is rendered in a `RowScope` and keeps its inherited text and content
colors; `StyledClickable` does not provide custom content colors or text styles.
Its `shape`, `contentPadding` and `minHeight` can be overridden per instance.
The default minimum height comes from the active theme; `minHeight` changes the
layout minimum, not the touch-target expansion behavior of a native Material 3
component. The active theme also supplies click feedback and keyboard
activation. It uses button semantics, and both actions share the same
interaction state. Set `enabled = false` to disable both actions, or pass an
`interactionSource` to observe the interaction state.

```kotlin
StyledClickable(
    onClick = { navigateBack() },
    minHeight = 64.dp,
) {
    StyledText("Taller clickable row")
}
```

Use `StyledButton` when the action needs a button variant or button-specific
color customization. Use `StyledClickable` when the caller provides the
complete content and only needs the theme's click treatment.
