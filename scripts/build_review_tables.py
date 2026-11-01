"""Build review tables from tracked sources, catalog entries and one run's Allure results."""
import argparse
import collections
import hashlib
import json
import re
import subprocess
import zipfile
from pathlib import Path
from xml.etree import ElementTree

def read(path):
    return path.read_text(encoding="utf-8-sig")

def git(*args):
    return subprocess.check_output(["git", *args], text=True, encoding="utf-8")

def link(path):
    return f"[{path.name}](../{path.as_posix()})"

def table(path, title, intro, headers, rows):
    lines = [f"# {title}", "", intro, "", "| " + " | ".join(headers) + " |",
             "|" + "|".join("---" for _ in headers) + "|"]
    for row in rows:
        lines.append("| " + " | ".join(str(value).replace("|", "&#124;").replace("\n", " ") for value in row) + " |")
    path.write_text("\n".join(lines) + "\n", encoding="utf-8")

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("run", type=Path)
    run = parser.parse_args().run
    source = json.loads(read(run / "source-manifest.json"))["baseCommit"]
    files = [Path(name) for name in git("ls-files", "--cached", "--others", "--exclude-standard").splitlines() if not name.startswith("docs/AUDIT_")]
    texts = {p:read(p) for p in files if p.suffix != ".xlsx"}
    java = {p:t for p,t in texts.items() if p.suffix==".java"}
    symbols = {p.stem:p for p in java}
    references = collections.defaultdict(set)
    for p,t in java.items():
        for word in set(re.findall(r"\b[A-Za-z_$][\w$]*\b",t)) & symbols.keys():
            if symbols[word] != p:
                references[symbols[word]].add(p)
    results = []
    for f in (run/"allure-results").glob("*-result.json"):
        r = json.loads(read(f))
        if r.get("fullName","").startswith("EduPro.Tests."):
            results.append((r,f))
    catalog = collections.defaultdict(list)
    for resource in ["expanded-master-cases","expanded-document-cases","advanced-master-filters","document-filter-cases"]:
        for c in json.loads(read(Path("src/test/resources",resource+".json"))):
            catalog[(c["module"],c["kind"])].append(c)
    screen_rows=[]
    assigned=set()
    for (module,kind),cases in sorted(catalog.items()):
        page=Path(f"src/main/java/EduPro/System_Modules/{module}/{kind}Page.java")
        suite=Path(f"src/test/java/EduPro/Tests/{module}/{kind}Test.java")
        assert page.exists() and suite.exists(),kind
        ids={c["id"] for c in cases}
        screen_runs=[(r,f) for r,f in results if r["name"].split(" — ")[0] in ids or
                     r["fullName"].startswith(f"EduPro.Tests.{module}.{kind}Test.") or
                     (kind=="DeservedFee" and re.search(r"\.DeservedFee(Conversion|Filters)Test\.",r["fullName"]))]
        operations=sorted({c.get("operation") or c.get("field") or c.get("mode") or c["id"] for c in cases})
        tally=collections.Counter(r["status"] for r,_ in screen_runs)
        assigned.update(f for _,f in screen_runs)
        screen_rows.append((cases[0]["screen"],link(page),link(suite),cases[0]["endpoint"],", ".join(operations),
                            ", ".join(f"{s} {n}" for s,n in sorted(tally.items())) or "لم تصل نتيجة",
                            ", ".join(r["name"].split(" — ")[0] for r,_ in screen_runs if r["status"]!="passed") or "—"))
    for screen, kind, test_path, page_path, endpoint, steps, selector in [
        ("اختيار سياق العمل", "SessionContextTest", "SessionContextTest", "Login/SessionContextPage", "حالة الجلسة", "اختيار الفرع وأحدث سنة وإعادة التحميل", lambda r: True),
        ("احتساب الرواتب", "PayrollOverviewTest", "EmployeeMovements/PayrollOverviewTest", "EmployeeMovements/PayrollOverviewPage", "عرض فقط", "نطاق الموظف وفترة الاحتساب", lambda r: r['fullName'].endswith('.calculationExposesEmployeeAndPeriodScopes')),
        ("مسير الرواتب", "PayrollOverviewTest", "EmployeeMovements/PayrollOverviewTest", "EmployeeMovements/PayrollOverviewPage", "CalculateSaleries", "أعمدة المسير والبحث والمسح", lambda r: not r['fullName'].endswith('.calculationExposesEmployeeAndPeriodScopes')),
    ]:
        cases=[(r,f) for r,f in results if ('.'+kind+'.') in r['fullName'] and selector(r)]
        assigned.update(f for _,f in cases)
        tally=collections.Counter(r['status'] for r,_ in cases)
        screen_rows.append((screen,link(Path('src/main/java/EduPro/System_Modules',page_path+'.java')),link(Path('src/test/java/EduPro/Tests',test_path+'.java')),endpoint,steps,str(dict(tally)),', '.join(r['name'].split(' — ')[0] for r,_ in cases if r['status']!='passed') or '—'))
    for r,f in results:
        if f not in assigned:
            screen_rows.append(('تحتاج إسنادًا يدويًا', '—',r['fullName'],'—',r['name'],r['status'],f.name))
    intro=f"نسخة التشغيل `{source}`، مجلد الدليل `{run.name}`. الحالات ذات البيانات المتعددة تُحسب بتكراراتها الفعلية. يمكن مراجعة الدليل الأصلي بمطابقة معرّف الحالة وطريقة الاختبار في ملفات Allure الخاصة بهذه الجولة."
    table(Path("docs/AUDIT_SCREENS_AR.md"),"تتبّع الشاشات",intro,["الشاشة","صفحة POM","اختبار الأساس","نقطة API","عمليات وحقول الكتالوج","نتيجة التشغيل","حالات تحتاج مراجعة"],screen_rows)
    rows=[]
    for p in files:
        digest=hashlib.sha256(p.read_bytes()).hexdigest()[:12]
        t=texts.get(p,"")
        if p in java:
            methods=re.findall(r"\b(?:public|protected|private)\s+(?:(?:static|final|synchronized|abstract)\s+)*(?:[\w.<>,?\[\] ]+\s+)?(\w+)\s*\(",t)
            related=sorted(references[p])
            fullclass=".".join(p.with_suffix("").parts[3:]) if p.parts[:3]==("src","test","java") else ""
            counts=collections.Counter(r["status"] for r,_ in results if r["fullName"].rsplit(".",1)[0]==fullclass)
            note="، ".join(dict.fromkeys(methods)) or p.stem
            evidence=", ".join(f"{s} {n}" for s,n in counts.items()) or ", ".join(link(x) for x in related[:4]) or "تحميل انعكاسي أو فحص بناء"
        elif p.suffix==".json":
            obj=json.loads(t); note=f"تحليل JSON، {len(obj)} مدخل"; evidence="فحص البنية ومفاتيح الكتالوج"
        elif p.suffix==".xml":
            root=ElementTree.fromstring(t); note=f"عنصر الجذر {root.tag.split('}')[-1]}"; evidence=", ".join(e.get("name") or e.get("path") for e in root.iter() if e.tag in ("class","suite-file")) or "بنية XML"
        elif p.suffix==".xlsx":
            with zipfile.ZipFile(p) as z: note=f"فحص سلامة الحزمة، {len(z.namelist())} جزء"; assert z.testzip() is None
            evidence="سلامة ملف المانويل فقط"
        else:
            note=next((line.strip()[:130] for line in t.splitlines() if line.strip()),"فارغ")
            evidence=", ".join(link(x) for x in [x for x,v in texts.items() if x!=p and p.name in v][:4]) or "فحص محتوى الملف"
        if any(k in p.parts for k in ("Inventory","Purchases","Stores")): evidence="مؤجل خارج نطاق التنفيذ"
        rows.append((link(p),digest,note,evidence))
    table(Path("docs/AUDIT_FILES_AR.md"),"تتبّع ملفات المشروع",f"نسخة كود الاختبارات `{source}`. لكل ملف بصمة SHA-256 مختصرة ودليل مستقل بحسب نوعه. جدول الإحالات يوثق فحص البنية والاستخدام، ونتائج التنفيذ معروضة فقط عند وجود نتيجة فعلية للكلاس في الجولة. ملفات التقرير نفسها مستثناة.",["الملف","بصمة","الواجهة أو فحص المحتوى","إحالات أو نتيجة فعلية"],rows)

if __name__=="__main__":
    main()
