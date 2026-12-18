# Expandable section

`StyledExpandableSection` displays a clickable heading and animated content.
Use the `MutableState<Boolean>` overload for a saveable expanded state, or the
`Boolean` / `onToggle` overload to manage expansion externally.

Customize the heading's insets with `headerPadding` in either style factory; it
defaults to `StyledTheme.padding.medium` on every side. The gap beside the expand
icon uses the same theme spacing and is only added when the icon is visible.

For a plain section without a shared shape, border, or colors, use
`rememberPlainExpandableSectionStyle`. It keeps the same layout options as the
styled factory, including `iconPlacement`, `hideIconIfNotExpandable`,
`contentPadding`, and `headerPadding`; their padding defaults also use
`StyledTheme.padding.medium`.

```kotlin
StyledExpandableSection(
    title = { StyledText("Advanced options") },
    style = rememberPlainExpandableSectionStyle(
        iconPlacement = StyledExpandableSection.IconPlacement.Right,
    ),
) {
    StyledText("Section content")
}
```

Scrolling is independent of the section. In the controlled overload,
`onExpansionAnimationFinished` reports the settled expanded state after an
expansion or collapse, including changes made externally. Use it to request
scrolling after the section has reached its final size. It does not fire for
the initial state. See [Scroll to top](ScrollToTop.md) for examples with regular
and lazy vertical lists.
