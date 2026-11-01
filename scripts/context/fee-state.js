const vue=document.querySelector('#app').__vue__, s=vue.$store.state;
const profile=s.auth.profile, branch=s.app.currentBranch;
const normalized = values => JSON.stringify(values || []);
const stored=JSON.parse(localStorage.getItem('@USER_PROFILE'));
const menu=!!document.querySelector('a[href="#/deservedFees/"]');
const rows=[...document.querySelectorAll('table tbody tr')].filter(r=>r.querySelectorAll('td:not([colspan])').length>1);
return {branch:document.querySelector('nav li.dropdown-language a.dropdown-toggle').textContent.trim(), storeBranchName:branch.arabicName, id:String(branch.id), storedId:localStorage.getItem('@BRANCH_ID'),
    year:JSON.parse(localStorage.getItem('@CURRENT_YEAR')).year.toString(),
    filter:document.querySelector('.filter-section #studentName')?.value||'',
    screen:location.hash, menu, admin:profile.isAdmin, permissionsMatch:normalized(profile.permissions)===normalized(stored.permissions),
    permissionCount:Object.keys(profile.permissions||{}).length,
    actions:[...new Set([...document.querySelectorAll('[data-action-type]')].map(e=>e.dataset.actionType))].sort(),
    rows:rows.map(r=>r.textContent.trim()), feeBalanceEnabled:branch.isStudentBalanceBasedOnFeesActivated,
    actionsVisible:[...new Set([...document.querySelectorAll('[data-action-type]')].filter(e=>e.getClientRects().length).map(e=>e.dataset.actionType))].sort()};
