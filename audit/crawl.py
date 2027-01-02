import subprocess, sys, time, os, re
def adb(*a, t=40):
    try: return subprocess.run(['adb', *a], capture_output=True, timeout=t).stdout.decode('utf-8', 'replace')
    except subprocess.TimeoutExpired: return ''
def shot(name):
    try:
        png = subprocess.run(['adb', 'exec-out', 'screencap', '-p'], capture_output=True, timeout=40).stdout
    except subprocess.TimeoutExpired: png = b''
    if len(png) > 1000: open(f'out/{name}.png', 'wb').write(png)
def hook(**kw):
    a = ['shell', 'am', 'broadcast', '-n', 'com.gathin.tvhome/.AuditHook']
    for k, v in kw.items():
        a += ['--ei', k, str(v)] if k == 'lang' else ['--ez', k, 'true' if v else 'false'] if k == 'done' else ['--es', k, str(v)]
    adb(*a)
def issues():
    return [l for l in adb('logcat', '-d', '-v', 'raw', '-s', 'AUDIT:*').splitlines() if '\t' in l or 'failed' in l]
def alive():
    return 'device' in adb('get-state')
def walk(tag, keys):
    shot(tag)
    n, shots = len(issues()), 0
    for i, k in enumerate(keys):
        adb('shell', 'input', 'keyevent', 'KEYCODE_' + k)
        time.sleep(0.5)
        now = len(issues())
        if now > n: open('out/issues.tsv', 'w').write('\n'.join(issues()) + '\n')
        if (now > n and shots < 4) or i in (2, 7):
            time.sleep(0.4); shot(f'{tag}-{i:02d}'); shots += now > n
        n = now
        if not alive(): sys.exit('emulator gone at ' + tag)

D, U, R, L = 'DPAD_DOWN', 'DPAD_UP', 'DPAD_RIGHT', 'DPAD_LEFT'
KEYS = [D, D, D, R, R, D, D, L, D, D, D, R, D, D, D, U]
lang, group = int(sys.argv[1]), sys.argv[2]
os.makedirs('out', exist_ok=True)
hook(do='prefs', lang=lang, done=True)
time.sleep(1)
GROUPS = {
    'home': ['HomeActivity', 'LibraryActivity', 'RecentsActivity', 'NotificationCenterActivity', 'DecorActivity'],
    'settings': ['HomeSettingsActivity', 'LauncherSettingsActivity', 'InterfaceSettingsActivity', 'QuickSettingsActivity',
                 'MyControlSettingsActivity', 'PrivacyActivity', 'TvProfilesActivity', 'UpdateActivity', 'WhatsNewActivity', 'SuggestSourcesActivity'],
    'media': ['MediaStudioActivity', 'FileManagerActivity', 'PhoneBrowseActivity', 'ExpandedMusicActivity', 'ExpandedStatusActivity',
              'StoreActivity', 'ClockActivity', 'DeveloperActivity', 'WatchActivity', 'MenuShortcutActivity'],
    'halo': ['HaloActivity', 'HaloAppsActivity', 'HaloMomentsActivity', 'HaloUnwindActivity', 'HaloBrowseActivity?mode=0',
             'HaloBrowseActivity?mode=1', 'HaloPanelActivity?page=0', 'HaloPanelActivity?page=1', 'HaloPanelActivity?page=2', 'HaloPanelActivity?page=3'],
    'island': ['DynamicIslandActivity?page=%d' % p for p in (0, 1, 2, 3, 4, 5, 6, 7)],
    'island2': ['DynamicIslandActivity?page=%d' % p for p in (8, 9, 10, 11, 12, 14, 16, 18)],
}
if group == 'home':
    # the very first screens people see
    hook(do='prefs', lang=lang, done=False)
    hook(do='open', cls='HomeActivity', screen='Welcome')
    time.sleep(6); walk('00-welcome', [D, D, 'DPAD_CENTER', D, D, 'DPAD_CENTER', D, D, 'DPAD_CENTER', D, D, 'DPAD_CENTER'])
    hook(do='prefs', lang=lang, done=True)
for i, item in enumerate(GROUPS[group]):
    cls, _, extra = item.partition('?')
    kw = dict([extra.split('=')]) if extra else {}
    tag = f'{i:02d}-{cls.replace("Activity", "")}{"-" + extra.split("=")[1] if extra else ""}'
    adb('shell', 'input', 'keyevent', 'KEYCODE_HOME'); time.sleep(1)
    hook(do='open', cls=cls, screen=tag, **kw)
    time.sleep(3.5)
    walk(tag, KEYS)
    open('out/issues.tsv', 'w').write('\n'.join(issues()) + '\n')
    if cls == 'HomeActivity':
        # along the dock and the rows, then the long-press menu and the quick controls
        walk(tag + '-row', [R, R, R, R, R, R, R, L, U, U, U, R, R, R, D, D])
        adb('shell', 'input', 'keyevent', '--longpress', 'KEYCODE_DPAD_CENTER'); time.sleep(2); walk(tag + '-menu', [D, D, D, D, D])
        adb('shell', 'input', 'keyevent', 'KEYCODE_BACK'); time.sleep(1)
        adb('shell', 'input', 'keyevent', 'KEYCODE_MENU'); time.sleep(2.5); walk(tag + '-quick', [R, R, D, R, D, D, L, D, D, D])
    if not alive(): break
open('out/issues.tsv', 'w').write('\n'.join(issues()) + '\n')
