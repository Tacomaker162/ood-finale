/* RoastCraft UI interaction helpers */
document.addEventListener("DOMContentLoaded", () => {
    initConfirmModal();
    initVariantSelector();
    initCheckoutAddressSync();
});

function initConfirmModal() {
    const backdrop = document.getElementById("confirmModal");
    const messageEl = document.getElementById("confirmMessage");
    const confirmBtn = document.getElementById("confirmProceedBtn");
    const cancelBtn = document.getElementById("confirmCancelBtn");
    if (!backdrop) return;

    let pendingForm = null;

    document.querySelectorAll("form[data-confirm]").forEach((form) => {
        form.addEventListener("submit", (e) => {
            if (form.dataset.confirmed === "true") {
                return;
            }
            e.preventDefault();
            pendingForm = form;
            messageEl.textContent = form.getAttribute("data-confirm");
            backdrop.classList.add("open");
        });
    });

    confirmBtn.addEventListener("click", () => {
        if (pendingForm) {
            pendingForm.dataset.confirmed = "true";
            pendingForm.submit();
        }
        backdrop.classList.remove("open");
    });

    cancelBtn.addEventListener("click", () => {
        pendingForm = null;
        backdrop.classList.remove("open");
    });

    backdrop.addEventListener("click", (e) => {
        if (e.target === backdrop) {
            pendingForm = null;
            backdrop.classList.remove("open");
        }
    });
}

function initVariantSelector() {
    const options = document.querySelectorAll(".variant-option[data-variant-id]");
    const hiddenInput = document.getElementById("selectedVariantId");
    const qtyInput = document.getElementById("addQtyInput");
    const priceLabel = document.getElementById("selectedVariantPrice");
    const skuLabel = document.getElementById("selectedVariantSku");
    const submitBtn = document.getElementById("addToCartBtn");

    if (!options.length || !hiddenInput) return;

    const selectOption = (el) => {
        if (el.classList.contains("disabled")) return;
        options.forEach((opt) => opt.classList.remove("selected"));
        el.classList.add("selected");
        hiddenInput.value = el.dataset.variantId;
        if (priceLabel) priceLabel.textContent = "RM " + el.dataset.price;
        if (skuLabel) skuLabel.textContent = el.dataset.sku;
        if (qtyInput) {
            qtyInput.max = el.dataset.stock;
            if (parseInt(qtyInput.value || "1", 10) > parseInt(el.dataset.stock, 10)) {
                qtyInput.value = el.dataset.stock;
            }
        }
        if (submitBtn) submitBtn.disabled = false;
    };

    options.forEach((opt) => {
        opt.addEventListener("click", () => selectOption(opt));
    });

    const firstAvailable = Array.from(options).find((o) => !o.classList.contains("disabled"));
    if (firstAvailable) {
        selectOption(firstAvailable);
    }
}

function initCheckoutAddressSync() {
    const customerSelect = document.getElementById("checkoutCustomerId");
    const addressInput = document.getElementById("checkoutShippingAddress");
    if (!customerSelect || !addressInput) return;

    customerSelect.addEventListener("change", () => {
        const selected = customerSelect.options[customerSelect.selectedIndex];
        const addr = selected ? selected.getAttribute("data-address") : "";
        if (addr) {
            addressInput.value = addr;
        }
    });
}
