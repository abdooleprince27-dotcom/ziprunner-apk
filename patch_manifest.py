import sys
p = sys.argv[1]
s = open(p, encoding="utf-8").read()
if "KeepAliveService" in s:
    sys.exit(0)
perms = [
    "android.permission.FOREGROUND_SERVICE",
    "android.permission.FOREGROUND_SERVICE_DATA_SYNC",
    "android.permission.POST_NOTIFICATIONS",
    "android.permission.WAKE_LOCK",
    "android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS",
]
add = "".join('    <uses-permission android:name="%s" />\n' % x for x in perms if x not in s)
svc = '        <service android:name=".KeepAliveService" android:exported="false" android:foregroundServiceType="dataSync" />\n'
assert "</application>" in s, "AndroidManifest has no </application>"
s = s.replace("</application>", svc + "    </application>\n" + add, 1)
open(p, "w", encoding="utf-8").write(s)
print("manifest patched")
