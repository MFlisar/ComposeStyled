# Tag

`StyledTag` displays non-interactive, tag-like content. Unlike `StyledChip`, it
does not add click behavior or selection semantics. Use it for labels such as
categories, keywords or statuses; use a chip when the user can activate or
select the item.

```kotlin
StyledTag {
    StyledText("Kotlin")
}
```

The content is a `RowScope` slot, so tags can include text, icons or other
composables. The default appearance uses the theme's `surfaceVariant` and
`onSurfaceVariant` colors, compact `labelSmall` typography, a fully rounded
shape and tight padding (the theme's small horizontal spacing and 2 dp
vertically). `StyledTagDefaults` exposes these defaults. Override
`containerColor`, `contentColor`, `shape`, `contentPadding` or `textStyle` for a
different appearance:

```kotlin
StyledTag(
    containerColor = StyledTheme.colorScheme.primarySurface,
    contentColor = StyledTheme.colorScheme.onPrimarySurface,
) {
    StyledText("Compose")
}
```
