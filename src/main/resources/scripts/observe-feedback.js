window.__eduproFeedbackObserver?.disconnect();
window.__eduproFeedback = { success: false, error: false, text: "" };
const capture = () =>
  document.querySelectorAll(".swal2-popup").forEach((p) => {
    if (
      !p.getClientRects().length ||
      getComputedStyle(p).visibility === "hidden"
    )
      return;
    const success = p.classList.contains("swal2-icon-success"),
      error = p.classList.contains("swal2-icon-error");
    if (success || error) {
      const state = window.__eduproFeedback;
      state.success ||= success;
      state.error ||= error;
      state.text = p.textContent.trim();
    }
  });
window.__eduproFeedbackObserver = new MutationObserver(capture);
window.__eduproFeedbackObserver.observe(document.documentElement, {
  subtree: true,
  childList: true,
  attributes: true,
  characterData: true,
});
