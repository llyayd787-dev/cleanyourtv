import re, subprocess, sys, time
def adb(*a): return subprocess.run(['adb', *a], capture_output=True, text=True).stdout
want = sys.argv[1:]
for attempt in range(5):
    adb('shell', 'uiautomator', 'dump', '/sdcard/ui.xml')
    xml = adb('shell', 'cat', '/sdcard/ui.xml')
    for node in re.findall(r'<node [^>]*>', xml):
        t = re.search(r' text="([^"]*)"', node); b = re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', node)
        if t and b and t.group(1) in want:
            x1, y1, x2, y2 = map(int, b.groups())
            adb('shell', 'input', 'tap', str((x1 + x2) // 2), str((y1 + y2) // 2))
            print('tapped', t.group(1)); sys.exit(0)
    time.sleep(2)
print('NOT FOUND', want)
