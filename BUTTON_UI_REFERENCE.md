# SattaPatta Button UI Theme

## Standard Button

Use the same button style as the `Collect` button in the listing page `Collect Promo Code` section.

```html
class="flex-c-m stext-106 cl6 size-105 bor4 pointer hov-btn3 trans-04"
```

## Core Classes

* `flex-c-m` centers content
* `stext-106` button text sizing
* `cl6` muted text color
* `size-105` shared button sizing
* `bor4` standard border
* `pointer` clickable cursor
* `hov-btn3` neutral hover behavior
* `trans-04` transition

## When To Use

Use this for:

* promo actions
* homepage card CTAs
* collect/login/listing navigation actions
* admin secondary actions when matching storefront-style buttons is desired

## Layout Add-On

Only add custom CSS for layout and sizing adjustments. Do not redefine colors.

```css
.custom-action-btn {
  width: auto;
  min-width: 170px;
  padding: 0 18px;
}
```

## Rules

* reuse existing classes
* this neutral button is the default reference
* no new colors
* custom CSS = layout only
