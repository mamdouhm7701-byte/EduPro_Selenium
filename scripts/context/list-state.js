const cells = [...document.querySelectorAll('table tbody tr')].filter(e=>e.getClientRects().length);
const actions=[...document.querySelectorAll('[data-action-type]')].filter(e=>e.getClientRects().length);
const active=document.querySelector('#app').__vue__.$store.state.app.currentBranch;
return {route:location.hash, branch:active.arabicName.trim(), stored:String(localStorage.getItem('@BRANCH_ID')),
    id:String(active.id), year:JSON.parse(localStorage.getItem('@CURRENT_YEAR')).year.toString(),
    filterClear:![...document.querySelectorAll('input')].some(i=>i.value===arguments[0]),
    columns:document.querySelector('table thead')?.textContent.trim()||'',
    rows:cells.map(e=>e.textContent.trim()), actions:[...new Set(actions.map(e=>e.dataset.actionType))].sort()};
