# SattaPatta Button UI Theme

## Core Classes

* `flex-c-m` center content
* `stext-106` small text
* `cl6` muted text
* `size-105` base size
* `bor4` border
* `pointer` clickable
* `hov-btn3` neutral hover
* `trans-04` transition

## Variants

Neutral:

```html
class="flex-c-m stext-106 cl6 size-105 bor4 pointer hov-btn3 trans-04"
```

Primary:

```html
class="flex-c-m stext-101 cl0 size-101 bg1 bor1 hov-btn1 p-lr-15 trans-04"
```

## Layout Add-on

```css
.invoice-action-btn {
  width: auto;
  min-width: 170px;
  padding: 0 18px;
  background: #fff;
}
```

## Rules

* reuse existing classes
* `hov-btn3` = neutral
* `hov-btn1 + bg1` = primary
* no new colors
* custom CSS = layout only
