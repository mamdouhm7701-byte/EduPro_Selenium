// Inspected Vuex app module: expose only the branch id and supported feature flag.
for (const node of document.querySelectorAll("*")) {
  const branch = node.__vue__?.$store?.state?.app?.currentBranch;
  if (branch && Number(branch.id) > 0) {
    return {
      id: Number(branch.id),
      enabled: branch.isStudentBalanceBasedOnFeesActivated,
    };
  }
}
return null;
