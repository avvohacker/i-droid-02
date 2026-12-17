p = "tools/build_source_marks.py"
lines = open(p).readlines()
for i, line in enumerate(lines):
    if "senza fonte(?=" in line:
        lines[i] = '    r"|\\s+senza fonte(?=[\\s.;,:)\\"\\"]|$)"\n'
        print("Fixed line", i+1, ":", lines[i].strip())
open(p, "w").writelines(lines)
