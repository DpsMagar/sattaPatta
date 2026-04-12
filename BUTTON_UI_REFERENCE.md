# Button UI Reference

Use this file as the reference for buttons that should match the current SattaPatta storefront theme.

## Source Style

The button theme is based on the controls used in:

`Backend/src/main/resources/templates/index.html`

Primary reference examples:

```html
<div class="flex-c-m stext-106 cl6 size-105 bor4 pointer hov-btn3 trans-04">
    <i class="icon-search cl2 m-r-6 fs-15 trans-04 zmdi zmdi-search"></i>
    Search
</div>
```

```html
<a href="/product" class="flex-c-m stext-101 cl0 size-101 bg1 bor1 hov-btn1 p-lr-15 trans-04">
    Shop Now
</a>
```

## Receipt Action Button

For receipt page actions such as `Download PDF` and `Continue Shopping`, use the search-control style:

```html
<button type="button"
        class="flex-c-m stext-106 cl6 size-105 bor4 pointer hov-btn3 trans-04 invoice-action-btn">
    <i class="zmdi zmdi-download m-r-6"></i>
    Download PDF
</button>
```

```html
<a href="/product"
   class="flex-c-m stext-106 cl6 size-105 bor4 pointer hov-btn3 trans-04 invoice-action-btn">
    Continue Shopping
</a>
```

## Class Meaning

- `flex-c-m`: centers content horizontally and vertically.
- `stext-106`: applies the storefront small button text style.
- `cl6`: uses the standard muted storefront text color.
- `size-105`: gives the button the same height and base width as the search button.
- `bor4`: applies the standard thin border.
- `pointer`: shows clickability.
- `hov-btn3`: applies the storefront hover treatment.
- `trans-04`: applies the shared transition timing.

## Theme Rules

- Prefer existing storefront utility classes before adding custom button CSS.
- Use `hov-btn3` for neutral action buttons that should look like search/filter controls.
- Use `hov-btn1` with `bg1` for stronger call-to-action buttons like `Shop Now`.
- Keep custom CSS limited to layout-only adjustments such as width, spacing, or alignment.
- Do not create a separate color palette for receipt buttons; they should inherit the storefront theme.

## Receipt Page Layout Add-On

The receipt page adds this class only for sizing and spacing:

```css
.invoice-action-btn {
    width: auto;
    min-width: 170px;
    padding-left: 18px;
    padding-right: 18px;
    background: #ffffff;
}
```

This keeps the button aligned with the invoice layout while preserving the storefront hover, border, text, and transition theme.
