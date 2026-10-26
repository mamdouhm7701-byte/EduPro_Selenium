return JSON.stringify(
  Array.from(
    document.querySelectorAll(".content-body input,.content-body textarea"),
  ).map((e) => ({
    tag: e.tagName,
    id: e.id,
    name: e.name,
    placeholder: e.placeholder,
    readonly: e.readOnly,
    disabled: e.disabled,
    shown: !!e.getClientRects().length,
  })),
);
