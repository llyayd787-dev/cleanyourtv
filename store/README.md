# متجر النبضات / Pulse store

My TV يقرأ `store/index.json`. لفتح متجر خاص بك: أنشئ مستودعاً عاماً على GitHub، وضع فيه مجلد `store` بنفس البنية،
ثم يضيفه المستخدم من: متجر النبضات ← متاجر المطورين ← `user/repo`.

```json
{"format": 1, "name": "My store", "developer": "me", "items": [
  {"id": "me.water", "file": "water.pulse", "image": "water.png", "version": "1.0",
   "name": {"ar": "الماء", "en": "Water"}, "description": {"ar": "...", "en": "..."}, "category": {"ar": "الصحة", "en": "Health"}}
]}
```
- `id` و`version` يطابقان ما في `manifest.json`. عند رفع `version` يظهر للمستخدم «تحديث».
- `file` و`image` أسماء ملفات بجانب `index.json` (بلا مجلدات).
- الحزمة: أضف `"ids": [...]` بمعرّفات نبضاتها.
