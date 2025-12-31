function toggleCart() {
    const cart = document.getElementById("cart-sidebar");
    if (!cart) return;
    cart.classList.toggle("translate-x-full");
}
