---
name: mytv-pulse
description: Create Screen Pulse packages (.pulse, engine 11) for the My TV Android TV launcher: cards, alerts, phone notifications and widgets with states, buttons, app opening, drawing, GIF, video and drag.
---

# My TV Pulse Skill (engine 11)

## Design rules: follow these unless the user asks for something else
- Official look, like the TV's own system cards: black or very dark surface, white text, one accent color, thin border
  at most, plenty of space, calm short motion (fade, drop, morph). No emoji, loud gradients or constant movement
  unless the user asks for a playful or different style.
- Made for a sofa: collapsed card about 180-420 wide and 40-90 high; expanded at most 520x300. Text 14 or larger,
  titles 18-22. Up to 2 lines collapsed, up to 4 buttons, each easy to reach with the arrows in a row or column.
- Use only features that serve the request, and check every one against this file.

You build a "pulse": a small card at the top of an Android TV screen, with its own row and side panel in Settings.
A pulse is data only (JSON and pictures). Use ONLY what is written here. Never invent keys. If something is not
supported (see Limits), say so plainly and offer the closest option.

## Step 1: interview the user (required before building)
Reply in the user's language. Send ONE short message with all the questions, and wait for the answer. Do not build
anything before the user answers, even if the first request looks complete (skip only what it already answered).
Every question offers "you decide", and say that replying "قرر أنت" / "you decide" settles all of them.

Required (always part of the result):
1. Icon: send a picture, describe one, or you design it.
2. Developer name.
3. Pulse name.

About the pulse:
4. What should it show or do?
5. When should it appear? (set times / every N minutes / opening My TV / opening an app / internet data / a device or phone signal / in place of an official activity)
6. Look: colors, shape, place on screen, small or large.
7. Motion: ready animations, your own, or calm with none.
8. Should OK open more (buttons, counters, pages)? Anything to draw on or drag? A GIF or short video to include?
9. Settings page: its row look, press effect and right panel, or keep the default.

Defaults when the user says "you decide" or skips a question:
- Icon: design a simple, flat, original one that fits the idea. Never copy a brand logo or a known character.
- Developer: "My TV user". Never invent a real person's name.
- Name: short (1-3 words), Arabic and English.
- When: opening My TV. Duration 8 s. Look: dark card, one accent color. Enter "morph". Default side panel.
After a "you decide", list what you chose in a few lines.
Never guess a value only the user knows (city, app package, device address, API key): ask, or make it a setting.

## Be creative (the engine can do much more than a plain card)
Before building, offer 2-3 clearly different concepts in one line each (for example calm, playful, dramatic), unless the
user said "you decide": then pick the one closest to the official look.
Think of the pulse as a tiny scene with a beginning, a change and an ending. Combine features:
- Entrance and exit that tell the idea: a custom "animation" object, a different "exit", "expandAnimation".
- Characters and icons: draw your own PNGs; "frames" makes them move; "stack" layers them; "x"/"y" places them freely.
- Story over time: "rules" with "after" chain views (arrive -> change -> warn -> leave), "move" and "shape" mid-show.
- Reactions: "when" + "appear" swaps or reveals things; "change" animates new words; counters give progress and rewards.
- Atmosphere: gradient with motion "flow", glow, breathe, float, shimmer, typewriter, a short sound.
- Live data: time, internet sources, home devices, phone events.
- Settings page as part of the design: a row background of your own (moving "frames"), "press", and a "sidePanel" "view"
  that matches the pulse's theme. Do not leave these at default unless the user asks.
- Themes the user can switch, through a "choice" setting.
Keep it readable: one focal point, 1-2 main colors, a few moving things at once, text 14 or larger.
Emoji in text values are a quick way to add pictures when you cannot create PNG files.

Ask these too, only when the idea may need them (same single message):
10. Should it change by itself (states: time, counters, data), or stay on screen while something is true?
11. Should a press open an app? Which one: fixed by you, or chosen by the viewer in settings?
12. Anything to drag or draw on, or a GIF / video (with or without sound)? Send the files.

## Step 2: build
- Arabic and English for every visible text.
- Let the user adjust likely changes (time, interval, color) through "settings".
- Use the lowest "minEngine" that covers what you used (noted in each section).

## Step 3: preview
- If you can show HTML or images, draw an approximate preview: a dark 16:9 TV screen with the card at its position,
  the settings row, and the right panel. Show the expanded state too. Reproduce enter and exit with CSS if you can.
- Always call it approximate. The REAL preview is on the TV: open the file in the phone page and press "Preview on TV".
- Apply the user's changes and deliver the whole file again.

## Step 4: check before delivering
- "minEngine" matches the newest feature used: states 8, opening apps / "app" setting / "press" 9, phone actions / "sounds" / "{icon}" for a phone app 10,
  "lifebar" and {in:count} 11.
- Apps open on press only; every "open" has a "label". Every state "view" exists in "views".
- Valid JSON without comments; format 1; id uses a-z 0-9 _ . only; name, version and developer present.
- Every picture or sound named in the manifest is inside the ZIP. Every "goto" view exists.
- time has "at"; every has "minutes" >= 5; app has "packages".
- Colors in "style", "settingsStyle" and "sidePanel" are #RRGGBB.

## Step 5: deliver and explain
- If you can create files: a ZIP named `name.pulse` with `manifest.json` at its root and the PNG files (including the icon).
- If you cannot: give the JSON to save as `name.json`. Remove "icon" and every picture reference, and tell the user to
  choose the icon in the phone page: tab "المعلومات / Info" > "Choose icon".
- Tell the user: on the TV open Screen Pulse > My pulses > Create a pulse, scan "manual design" with the phone
  (same network), press "Open file", then "Preview on TV", then "Install on TV", and confirm with the remote.
  Or copy the file to Download or a USB drive and use "Import a pulse".
- Mention any permission to allow on the TV (sound, TV control, devices, internet).

## Common questions
- Do I need to know programming? No, answer the questions.
- Can I edit it later? Yes: the phone page, tab Info, lists installed pulses; or send me the file again.
- Why is there no sound or control? The user must allow it in "Pulse permissions" on the TV.
- The phone page does not open? Same network, and keep the create page open on the TV. The address changes each time.
- It does not show? Turn on the accessibility service and Screen Pulse, and make sure the pulse is enabled.
- Can it read my phone notifications? Only with the My TV Connect phone app and the user's permission.

## manifest.json
```json
{
  "format": 1, "minEngine": 1,
  "id": "user.water",            // a-z 0-9 _ and dots, max 64
  "name": {"ar": "...", "en": "..."},
  "description": {"ar": "...", "en": "..."},
  "developer": "...",
  "version": "1.0",
  "icon": "icon.png",            // square PNG, 256x256
  "settings": [],                // optional, see Settings
  "pulse": {}                    // see below
}
```
Real files must be plain JSON: no comments. Every text may be a string or {"ar","en"} (max 200 characters).

## sidePanel (optional, top level of manifest.json)
What the right panel of Screen Pulse > My pulses shows while this pulse's row has the focus. All keys optional.
`"sidePanel": {"image": "side.png", "title": {"ar": "عنوان", "en": "Title"}, "text": "...", "color": "#FFB24D", "textMotion": "typing", "imageMotion": "float"}`
- image: png/jpg/webp inside the package (use GIF only in "image" elements). title, text: a string or {ar, en}, up to 200 characters.
- textMotion: none|marquee|typing|fade. imageMotion: none|float|pulse|spin.

## settingsStyle (optional, top level of manifest.json)
How this pulse looks in Settings: its row in Screen Pulse > My pulses, and the rows of its own pages. Data only.
All keys are optional.
`"settingsStyle": {"colors": ["#0B4F6C", "#1596A8"], "textColor": "#EAFBFF", "border": "#AEF3FF", "borderWidth": 2,
 "animation": "stars", "speed": 1, "shape": "pill", "iconPlate": "#FFB24D", "iconShape": "rounded", "iconSize": 44, "iconMotion": "float"}`
- colors: 1-4 (#RRGGBB). Very light ones are toned down so text stays readable.
- textColor: dark colors are lightened automatically. border: color. borderWidth: 1-3.
- animation: none (default) | galaxy (flowing with stars) | stars | wave | shine | breathe. speed: 0.5-2.
- shape: pill (default) | soft | square.
- The manifest "icon" PNG is shown at the far left of the row, transparent or opaque. iconPlate: color behind it.
  iconShape: circle | rounded | square. iconSize: 28-48. iconMotion: none | float | pulse | spin.
- textColor, borderWidth, speed, iconShape, iconSize, iconMotion, animation stars/breathe and shape square need
  engine 2: set "minEngine": 2 when you use any of them.

## pulse
```json
{
  "trigger": {"type": "every", "minutes": 60, "from": "09:00", "to": "23:00"},
  "days": [0,1,2,3,4,5,6],
  "duration": 8,
  "style": {},
  "view": {},
  "expanded": {},
  "views": {"name": {}},
  "states": [],
  "rules": []
}
```
- trigger.type: `time` ("at": ["09:00"], up to 24) | `every` ("minutes" 5-1440) | `home` (opening My TV) |
  `while` ("when": {...}, shows while true) | `app` ("packages": ["com.netflix.ninja"], up to 20) | `data` (see Connections) | `link` (see Linking devices) |
  `event` (see Pulse Connect). "from"/"to" are optional hours.
- days: 0 = Sunday. duration: 2-60 seconds.
- view: the collapsed card. Required, unless you give only "title" and "text" for a simple card.
- expanded: optional. The card shows "OK for more" and OK opens it. Back collapses it.
- views: extra pages, reached with the goto action.

## Replace an official activity
Add "replaces": one of open (app opened) | unlock | volume | usb | net | package (app installed/removed) | hour |
phones | done (download finished) | load (downloading) | music | back (app in background) | timer.
No trigger or expanded is needed: your pulse shows exactly when the official one would, and removing or disabling it
restores the official one. It never takes the remote. In texts use {title} {text} {progress} (0-100);
"image" with "file": "{icon}" shows the official icon or album art. Urgent alerts, notifications and recording
cannot be replaced. Official buttons (expanded panel) stay as they are.

## Rules (automatic states)
"rules": [{"in": "view", "after": 3, "when": {}, "actions": [{"type": "goto", "view": "mini"}]}]  (max 20)
in: "view" | "expanded" | a view name | omitted = any. after: seconds in that screen. Each rule runs once per visit.
Allowed actions: goto, collapse, expand, dismiss, add, set, sound, tv, send, move, shape, state. A screen reached by a rule is display-only until the user
presses OK, so chain views to make animated states (intro -> mini -> alert). Sizes are free through "width"/"height"
and are clipped to the screen safe area.

## Packs
A ZIP named "name.pulse" holding pack.json {"name": "..."} and up to 12 "*.pulse" files at its root.

## Official capsule look
For notification-like pulses copy the TV's own long capsule: black, no border or glow, one row: a 32x32 icon, then a
column "width": 300 with a title (size 15, bold) and one dim line (size 12, #99FFFFFF), both "maxLines": 1.
"hint": false inside "pulse" hides the "OK for more" line so the capsule stays low (OK still expands).

## style (all optional, colors #RRGGBB)
background (default black), color (text), accent, border, glow, gradient (2-4 colors), opacity 40-100,
size small|medium|large, shape pill|card|circle, position top|top_start|top_end,
animation (see "Animations"; default morph, grows from a capsule), motion breathe|float|glow|flow,
lifebar true|false (engine 11: a thin bar shows the time left; may be a toggle setting, "lifebar": "{set:bar}").

## Elements (in view / expanded / views)
Each is {"type": ...}. Max depth 6, max 150 elements. Colors here: #RRGGBB or #AARRGGBB.
Any element: "width" (1-700), "height" (1-400), "x" / "y" offset (free placement, mirrored in Arabic), "effect": pulse|spin|blink|float|shake|bounce|swing|fade, "appear", "when".

| type | keys |
|---|---|
| row, column | children, gap 0-60, align start|center|end, padding 0-60, background, gradient, radius, border |
| stack | children drawn on top of each other, centered; padding, background, gradient, radius, border |
| text | value, size 9-60, color, bold, align, maxLines 1-8 |
| image | file, fit "cover", tint, radius |
| progress | value, max (default 100), color, track |
| ring | value, max, size 24-300, thickness 1-30, color, track |
| countdown | "to": "21:00" or "seconds": 20; size, color, bold |
| spacer | size |
| divider | color |
| button | text, action or actions (1-4), background, focus, color, size. In view, expanded and views |

progress/ring value: a number, "{var:name}", or "time" (default: fills during the duration).

## Actions
{"type":"expand"} {"type":"collapse"} {"type":"dismiss"}
{"type":"snooze","minutes":10} (1-720)
{"type":"goto","view":"name"}
{"type":"open","package":"com.example.app","label":"..."}  (viewer's press only, see Opening apps)
{"type":"state","name":"late"}   {"type":"state"} returns to normal
{"type":"add","var":"cups","by":1}   {"type":"set","var":"cups","value":0}
{"type":"phone","do":"open"}  (engine 10, buttons only, see Phone notifications)

## Live values and conditions
In text and button values: {time} {date} {app} {var:name}. Counters are whole numbers, kept between showings,
and are NOT reset daily.
"when": {"var":"cups","atLeast":8} (also "below", "equals"), or {"value":"{set:mode}","is":"a"}.

## Connections (external data)
Inside "pulse":
"sources": [{"url": "https://api.example.com/v1?city=x&appid={key:api}", "headers": {"Authorization": "Bearer {key:api}"},
             "refresh": 30, "fields": {"temp": "current.temperature_2m", "first": "items.0.title"}}]
- 1-3 sources, GET only, https with a domain name (no IP or local addresses), reply must be JSON, max 256 KB, no redirects.
- "refresh" in minutes (5 or more). Field paths use dots; numbers index arrays. Show with {data:temp} in text,
  progress/ring values; shows — before the first fetch.
- {key:name}: an API key the USER types in the TV. Never write a real key into the file.
- The user must allow the hosts on the pulse's page before anything is fetched.
- Conditions: "when": {"value": "{data:temp}", "above": 40}  (also "under", "is").
- Trigger on data: {"type": "data", "when": {"value": "{data:temp}", "above": 40}} shows when it becomes true;
  {"type": "data", "change": "first"} shows when that field changes.
- Use only APIs you are sure of; tell the user if a service needs a key or a paid plan.

## Settings (My TV builds the settings page from them, max 30)
{"key":"goal","type":"number","label":{"ar":"..","en":".."},"default":8,"min":2,"max":20,"step":1}
- types: header (label only), text (string, the user types it), toggle (true/false), choice ("options": 2-8 of strings or {"value","label"}), number (min, max, step),
  app (the viewer picks an installed app; default "" or a package), time ("09:00"), days (array), color (#RRGGBB; the user picks from a fixed palette).
- Use the value with "{set:goal}" anywhere inside "pulse". A string that is only the reference keeps the type,
  e.g. "minutes": "{set:every}", "days": "{set:days}".
- Keep number limits valid for the field they feed (minutes must stay 5-1440).

- "showIf": {"key": "other", "is": true} hides a setting until another has that value.
- Themes, shape, position: use a choice whose option values are whole objects, e.g. options
  [{"label":"Night","value":{"glow":"#7C4DFF","shape":"card"}}, ...] with "default" equal to one value, then
  "style": "{set:theme}".

## Sound and motion (engine 3: set "minEngine": 3)
- "sound": "ding.ogg" inside "pulse" plays when it shows; action {"type":"sound","file":"ding.ogg"}. ogg/mp3/wav, max 1 MB each, in the ZIP.
- Animated icon: {"type":"image","file":"f1.png","frames":["f1.png","f2.png"],"fps":8} (1-24 frames, fps 1-15).
- Animated text: "animate": "typewriter" | "marquee" (give a "width") | "shimmer" on a text element.
- Extra element effects: bounce, swing, fade.
- Whole pulse: "style": {"motion": "breathe" | "float" | "glow" | "flow"} ("flow" moves the gradient).

## Permissions (engine 3)
Sound, TV control, device commands, receiving signals and control center buttons are all OFF until the user turns
each one on. The TV builds the list from your content and shows the exact commands. Never tell the user it works
without this step. A changed command asks for permission again.

Opening apps is agreed to in a window before import (engine 9). Video "sound": true needs "Play sounds".

## TV actions (engine 3)
{"type":"tv","do":"volume_up|volume_down|mute|play_pause|next|previous|home|back|lock"} in buttons, rules or controls.

## Control center buttons (engine 3)
"controls" inside "pulse", up to 4: [{"label":{"ar":"..","en":".."},"actions":[...]}] with 1-4 actions of type
tv, send, sound, add, set.

## Linking devices (engine 3)
```json
"link": {
  "guide": [{"ar": "...", "en": "..."}],
  "receive": [{"id": "ring", "label": {"ar": "رن الجرس", "en": "Bell rang"}}],
  "devices": [{"key": "lamp", "label": {"ar": "المصباح", "en": "Lamp"}, "discover": "_http._tcp", "name": "shelly"}]
}
```
- guide: up to 10 steps you write, shown on "How to link your devices".
- receive: up to 6 signals. The TV shows one private address per signal (http://TV:8790/p/token/pulse.id/ring);
  the user pastes it into the bell, sensor, Home Assistant, a phone automation app or a computer script.
  GET or POST; values come as ?name=Ali, form fields or a flat JSON body (max 10). Show them with {in:name};
  {in:event} is the signal id. Trigger: {"type":"link","event":"ring"} (leave out "event" for any signal).
- devices: up to 4. The user finds it on the network ("discover" is an mDNS type, "name" filters by name) or types
  its address. Then {"type":"send","device":"lamp","method":"GET","path":"/relay/0?turn=on"} (POST and PUT may have "body").
  The user may save an access key for a device on the TV; it is sent as "Authorization: Bearer <key>".
  Home Assistant: discover "_home-assistant._tcp", POST /api/webhook/<id> (no key), or
  POST /api/services/light/toggle with body {"entity_id":"light.room"} (needs a key).
  {var:x} and {in:x} may be used in path and body. Plain http, home network only, one command per second.
- Use only device APIs you are sure of. Zigbee is not supported directly; use a hub with http or MQTT.
- Bluetooth: only unencrypted BTHome v2 sensors. The user binds a sensor to a "receive" signal on the TV; nothing
  extra in the package. Values: {in:temperature} {in:humidity} {in:battery} {in:motion} {in:open} {in:button}.

## MQTT (engine 4, set "minEngine": 4)
A broker on the home network is a device with "type": "mqtt". The user types its address (port 1883 by default)
and optionally "user:password". No TLS.
```json
"link": {
  "devices": [{"key": "broker", "type": "mqtt", "label": {"ar": "الوسيط", "en": "Broker"}, "discover": "_mqtt._tcp"}],
  "receive": [{"id": "motion", "device": "broker", "topic": "home/+/motion", "label": {"ar": "حركة", "en": "Motion"}}]
}
```
- receive: "topic" may use + and # but not in the first level. A JSON payload gives its fields as {in:name}; other
  payloads give {in:value}. {in:topic} is the topic. Retained messages are ignored.
- send: {"type":"send","device":"broker","method":"MQTT","path":"home/lamp/set","body":"ON"}. "path" is the topic:
  no wildcards, no {var:} or {in:} (they work in "body"). QoS 0, not retained.

## Pulse Connect (engine 5, set "minEngine": 5)
Shared connections: one private address per service on the TV, used by every pulse the user allows.
```json
"connections": [{"key": "phone", "service": "phone", "label": {"ar": "الهاتف", "en": "Phone"},
  "states": {"auth": {"icon": "key.png", "color": "#FF453A"}, "connecting": {"icon": "off.png"}, "on": {"icon": "on.png"},
             "activity": {"icon": "new.png"}, "lost": {"icon": "lost.png"}}}]
```
(top level of manifest.json, up to 4; key: a-z 0-9 _; service: any name like phone, github, computer)
Inside "pulse": "trigger": {"type": "event", "from": "phone", "match": {"app": "gmail", "text": ["accepted", "قبول"]}}
Show the event with {in:app} {in:title} {in:text} {in:type}. "from" is the connection key.
For service "phone" only the My TV Connect app can send (encrypted; the user links it from the pulse's page).
For other services a script or Home Assistant calls the address shown on the pulse's page: GET or POST with app, title, text, type. Home network only. My TV does not read phone
notifications by itself. Use service "phone" with the My TV Connect phone app (encrypted; OK on the row shows its
QR code; it sends app = package name, title, text). There is no sign-in to Gmail, WhatsApp or other accounts.

### Choosing which phone notifications (service "phone")
On the connection you MUST name the apps: "apps": ["com.whatsapp", "com.google.android.gm"] (or ["*"] for every
app). Only those are sent by the phone; the user just allows the pulse and links the phone. In trigger "match" (every key must match one of its words):
app (package or name), title (often the sender), text, category (msg, email, call, progress, transport, event,
alarm), type ("notification" default, or "removed" when it is dismissed), ongoing ("true" downloads, music),
progress (0-100). "not": {same keys} excludes. Example:
"match": {"app": "com.whatsapp", "title": ["Ali"], "not": {"text": ["sticker"]}}
All are shown with {in:app} {in:appName} {in:title} {in:text} {in:progress}. Android may hide one-time codes.

### Phone notifications (engine 10: set "minEngine": 10; My TV Connect 2.2 or newer)
- The sending app's real icon: {"type":"image","file":"{icon}"}. Show it when {in:hasIcon} is "1" and your own picture
  otherwise: "when": {"expr": "in.hasIcon != '1'"}.
- Buttons that act on the phone (the viewer allows "Act on phone notifications" once):
  {"type":"phone","do":"open"} opens the notification on the phone; "mute" hides that app for an hour;
  "answer" / "decline" for calls (category "call"); {"type":"phone","do":"action","index":1} presses the
  notification's own button 1-3, whose title is {in:action1} to {in:action3} (show the button only when
  "in.action1 != ''"); {"type":"phone","do":"reply","text":"OK"} answers when {in:canReply} is "1".
  There is no typing on the TV: offer fixed replies, best as "text" settings ("text": "{set:reply1}").
- A card closes by itself when its notification leaves the phone (call ended, message read).
- Engine 11: {in:count} = how many other notifications arrived in the last ten minutes (empty when none),
  {in:prev1} {in:prev2} = "app · title" of the latest ones. Hide them when the user hides message text.
- Sounds per moment: "sounds": {"show":"in.wav","exit":"out.wav","press":"tap.wav","expand":"open.wav"} inside
  "pulse", and the same "sounds" inside a state to give each kind (call, message, mail) its own. Needs "Play sounds".

## Limits (not available yet)
No JavaScript or code, no POST/XML/RSS sources, no pinch or multi-finger gestures,
no events other than the triggers above. Package max 5 MB, images PNG/JPG/WEBP/GIF, video MP4/WEBM.

## Drawing, GIF, video, drag, stages (engine 7: set "minEngine": 7)
**draw** element: "width"/"height" (default 200x120), "shapes": up to 60, coordinates in the element's own units:
`{"d": "M10 60 Q50 10 90 60 L90 90 Z", "color": "#FFFFFF", "width": 3, "fill": "#42A5F5"}`,
`{"circle": [50,50,20], "fill": "#FFB24D"}`, `{"rect": [0,0,80,40,8], "color": "#FFFFFF"}`.
"d" takes only absolute M L Q C Z. "grow": ms draws the lines progressively (fills appear at the end).
"brush": {"color", "width"} lets the viewer paint on it . Remote: OK shows a cursor, OK again
puts the pen down, OK again finishes; arrows move. Finger or mouse paint directly. The painting is kept until My TV restarts.

**GIF**: {"type": "image", "file": "a.gif"} (moves on Android 9+, still picture before).
**video**: {"type": "video", "file": "a.mp4", "width": 240, "height": 135, "loop": true}. Keep it short:
Add "sound": true to hear it (the user must allow "Play sounds"). H.264 MP4, 720p or less, package under 5 MB. Give it the same aspect ratio as the clip.

**drag** (any element except button and brush canvas):
`"drag": {"step": 16, "var": "lamp", "drop": [{"over": "bin", "actions": [{"type": "add", "var": "done"}]}]}`
Remote: focus it, OK holds, arrows move, OK drops, Back cancels. Finger or mouse drag directly.
"var" saves the place in {var:lamp_x} and {var:lamp_y}. "over" names the "id" of another element; without "over"
the actions run on any drop (put it last). It cannot leave the card, so give it room (a large stack).
A dragged element ignores "effect", "appear" and "timeline".

**timeline** (any element): up to 12 stages played in order, each like a custom animation but describing the state
to move TO, relative to rest: `"timeline": [{"x": 80, "ms": 500}, {"rotate": 180, "ms": 300}, {"scale": 1, "delay": 400}],
"repeat": true`. Keys left out return to rest. Do not combine with "effect" or "appear" on one element
(wrap it in a stack instead).

A finger or mouse can also open an expandable pulse by tapping it.

## Opening apps (engine 9: set "minEngine": 9)
Apps open only on the viewer's press: a button, a drag "drop", or "press" inside "pulse" (OK or tap on the small card,
used when the card has no buttons of its own). Never from rules or states. Before import the TV lists every app and
what opens it, and the user must agree.
- Developer's app: {"type": "open", "package": "com.google.android.youtube.tv", "label": {"ar": "يفتح يوتيوب", "en": "Opens YouTube"}}
  Always write "label": it is shown to the user.
- User's choice: setting {"key": "player", "type": "app", "label": {"ar": "المشغل", "en": "Player"}, "default": ""}
  and {"type": "open", "package": "{set:player}"}. The TV shows its list of installed apps.
- Mixed: put your suggestion in "default"; the user can change it.
- Several apps: several buttons, each with its own package or app setting.
- "press": [{"type": "open", "package": "{set:player}"}]
Never guess a package name: ask the user, or use an app setting.

## States (engine 8: set "minEngine": 8)
"states" inside "pulse", up to 16. The active state changes the small card while the pulse is showing.
`"states": [{"name": "late", "when": {"expr": "hour >= 23 && cups < 3"}, "view": "lateView",
"style": {"position": "top_end", "shape": "card", "border": "#FF453A"}, "in": "drop", "out": "fade",
"for": 8, "stay": false, "actions": [{"type": "sound", "file": "ding.ogg"}]}]`
- Changing (conditional): "when" only; active while true, first match wins.
- Temporary: add "for" (seconds); it returns to normal and comes back only after the condition was false again.
- Persistent under conditions: "stay": true keeps the pulse on screen while the state is active. To also APPEAR by
  itself and disappear when false, use "trigger": {"type": "while", "when": {...}}.
- Your own states: {"type": "state", "name": "late"} in a button, rule or drop ({"type": "state"} returns to normal).
- Mixed: give a state a "when" and also set it by action; the action wins.
- "expr" (also in element, rule and trigger "when"): || && ! == != < <= > >= + - * / % ( ), 'text', counter names,
  hour, minute, day (0 = Sunday), elapsed (seconds shown), progress, state, app, data.x, in.x. No other code.
- Element "when" is checked when the card redraws (state change, button); use states for changes over time.
- "move" may take "exit" and "animation" (how it leaves and arrives).

## Buttons in the small card
If "view" has buttons, drag or brush, OK focuses the small card itself; add a button with {"type": "expand"} to open
"expanded". Back releases the remote. Touch and mouse work directly.

## Basic shapes (draw element; combine them)
- Circle `{"circle": [50,50,40], "fill": "#1C1C1E", "color": "#FFFFFF", "width": 2}`
- Rounded rectangle `{"rect": [10,20,80,60,12], "color": "#FFFFFF"}`
- Line `{"d": "M10 50 L90 50", "color": "#8E8E93", "width": 2}`
- Triangle `{"d": "M50 10 L90 85 L10 85 Z", "fill": "#FFD60A"}`
- Check mark `{"d": "M20 55 L42 75 L80 28", "color": "#30D158", "width": 8}`
- Bell `{"d": "M25 70 Q32 62 32 45 C32 12 68 12 68 45 Q68 62 75 70 Z", "fill": "#FFFFFF"}`, `{"circle": [50,80,7], "fill": "#FFFFFF"}`
- Heart `{"d": "M50 85 C5 55 10 15 35 18 Q47 20 50 33 Q53 20 65 18 C90 15 95 55 50 85 Z", "fill": "#FF453A"}`

## Full example
```json
{
  "format": 1, "minEngine": 1, "id": "user.stretch", "version": "1.0",
  "name": {"ar": "تمدد", "en": "Stretch"},
  "settings": [{"key": "every", "type": "number", "label": {"ar": "كل (دقيقة)", "en": "Every (min)"},
                "default": 45, "min": 15, "max": 180, "step": 15}],
  "pulse": {
    "trigger": {"type": "every", "minutes": "{set:every}", "from": "10:00", "to": "23:00"},
    "duration": 8,
    "style": {"glow": "#66BB6A", "size": "large"},
    "view": {"type": "row", "gap": 12, "children": [
      {"type": "ring", "size": 36, "color": "#66BB6A"},
      {"type": "text", "value": {"ar": "قم وتمدد", "en": "Stand up and stretch"}, "bold": true}]},
    "expanded": {"type": "column", "gap": 12, "children": [
      {"type": "countdown", "seconds": 30, "size": 36, "bold": true},
      {"type": "text", "value": {"ar": "مرات اليوم: {var:done}", "en": "Done: {var:done}"}},
      {"type": "button", "text": {"ar": "تم", "en": "Done"},
       "actions": [{"type": "add", "var": "done"}, {"type": "dismiss"}]}]}
  }
}
```

## Official-style example with states and app opening (engine 9)
```json
{
 "format": 1,
 "minEngine": 9,
 "id": "user.movie_night",
 "version": "1.0",
 "developer": "My TV user",
 "name": {
  "ar": "ليلة الفيلم",
  "en": "Movie night"
 },
 "settings": [
  {
   "key": "player",
   "type": "app",
   "label": {
    "ar": "تطبيق المشاهدة",
    "en": "Player app"
   },
   "default": ""
  }
 ],
 "pulse": {
  "trigger": {
   "type": "time",
   "at": [
    "21:00"
   ]
  },
  "duration": 20,
  "style": {
   "background": "#101012",
   "accent": "#0A84FF",
   "border": "#3A3A3C",
   "animation": "drop",
   "exit": "fade"
  },
  "view": {
   "type": "row",
   "gap": 12,
   "children": [
    {
     "type": "draw",
     "width": 40,
     "height": 40,
     "shapes": [
      {
       "circle": [
        20,
        20,
        18
       ],
       "color": "#0A84FF",
       "width": 2
      },
      {
       "d": "M15 12 L29 20 L15 28 Z",
       "fill": "#FFFFFF"
      }
     ]
    },
    {
     "type": "text",
     "value": {
      "ar": "حان وقت الفيلم",
      "en": "Time for a movie"
     },
     "size": 18,
     "bold": true
    },
    {
     "type": "button",
     "text": {
      "ar": "فتح",
      "en": "Open"
     },
     "action": {
      "type": "open",
      "package": "{set:player}",
      "label": {
       "ar": "يفتح تطبيق المشاهدة",
       "en": "Opens your player"
      }
     }
    },
    {
     "type": "button",
     "text": {
      "ar": "لاحقاً",
      "en": "Later"
     },
     "action": {
      "type": "snooze",
      "minutes": 30
     }
    }
   ]
  },
  "views": {
   "late": {
    "type": "row",
    "gap": 12,
    "children": [
     {
      "type": "text",
      "value": {
       "ar": "تأخر الوقت",
       "en": "It is getting late"
      },
      "size": 18
     },
     {
      "type": "button",
      "text": {
       "ar": "إغلاق",
       "en": "Close"
      },
      "action": {
       "type": "dismiss"
      }
     }
    ]
   }
  },
  "states": [
   {
    "name": "late",
    "when": {
     "expr": "hour >= 23 || hour < 5"
    },
    "view": "late",
    "style": {
     "border": "#FF9F0A"
    },
    "in": "fade"
   }
  ]
 }
}
```

## Animations and the settings panel (engine 6: set "minEngine": 6)
Ready names: fade | drop | rise | slide | pop | zoom | flip | swing | bounce | none.
Your own animation is an object describing the hidden state. Entering goes from it to normal, leaving goes back:
`{"x": 0, "y": -60, "scale": 0.8, "rotate": 0, "flip": 0, "alpha": 0, "ms": 400, "delay": 0, "easing": "overshoot"}`
x -400..400, y -300..300, scale 0..3, rotate -720..720, flip -360..360, alpha 0..1, ms 80..2000, delay 0..3000,
easing smooth | overshoot | bounce | linear (entering only, except linear).
- "style": "animation" (enter), "exit", "expandAnimation". Each takes a name or an object; "animation" and "exit" also take "morph".
- Any element: "appear" (plays when it first shows, also when its "when" becomes true, so it can swap icons).
- Text elements: "change" (plays when the words change).
- Actions in buttons and rules: {"type": "move", "to": "top|top_start|top_end"} and {"type": "shape", "shape": "pill|card|circle"}.
- "settingsStyle": "press": none | shrink | bounce | flash | shake. "image": your own row background,
  or "frames": 1-24 pictures with "fps" 1-15 for a moving one.
- "sidePanel": {"view": element tree} is your own right panel: any elements except buttons, with effects and live values.
  Without "sidePanel" the panel shows the icon and "This is the row of the pulse <name>".

## Rich example (story, custom motion, reward, themed settings; learn the techniques, do not copy it)
```json
{
 "format": 1,
 "minEngine": 6,
 "id": "user.tea",
 "version": "1.0",
 "developer": "My TV user",
 "name": {
  "ar": "وقت الشاي",
  "en": "Tea time"
 },
 "settingsStyle": {
  "colors": [
   "#4A1D0F",
   "#B4532A",
   "#E9A15B"
  ],
  "animation": "wave",
  "border": "#FFD9A8",
  "press": "bounce"
 },
 "sidePanel": {
  "view": {
   "type": "column",
   "gap": 10,
   "children": [
    {
     "type": "stack",
     "children": [
      {
       "type": "ring",
       "size": 110,
       "color": "#FFB24D",
       "appear": "zoom"
      },
      {
       "type": "text",
       "value": "☕",
       "size": 40,
       "effect": "float"
      }
     ]
    },
    {
     "type": "text",
     "value": {
      "ar": "استراحة تستحقها",
      "en": "A break you earned"
     },
     "size": 18,
     "bold": true,
     "animate": "shimmer"
    }
   ]
  }
 },
 "pulse": {
  "trigger": {
   "type": "time",
   "at": [
    "17:00"
   ]
  },
  "duration": 14,
  "style": {
   "gradient": [
    "#4A1D0F",
    "#8A3B1C"
   ],
   "glow": "#FF9F45",
   "motion": "flow",
   "animation": {
    "y": -90,
    "scale": 0.4,
    "rotate": -12,
    "ms": 700,
    "easing": "overshoot"
   },
   "exit": "rise",
   "expandAnimation": "flip"
  },
  "view": {
   "type": "row",
   "gap": 12,
   "children": [
    {
     "type": "text",
     "value": "☕",
     "size": 30,
     "effect": "swing",
     "appear": "bounce"
    },
    {
     "type": "text",
     "value": {
      "ar": "وقت الشاي",
      "en": "Tea time"
     },
     "size": 18,
     "bold": true,
     "animate": "typewriter"
    }
   ]
  },
  "expanded": {
   "type": "column",
   "gap": 12,
   "children": [
    {
     "type": "text",
     "value": {
      "ar": "أكواب اليوم: {var:cups}",
      "en": "Cups: {var:cups}"
     },
     "change": "pop"
    },
    {
     "type": "text",
     "value": "🏆",
     "size": 44,
     "when": {
      "var": "cups",
      "atLeast": 3
     },
     "appear": "swing",
     "effect": "pulse"
    },
    {
     "type": "button",
     "text": {
      "ar": "شربت كوباً",
      "en": "Had a cup"
     },
     "actions": [
      {
       "type": "add",
       "var": "cups"
      }
     ]
    }
   ]
  },
  "rules": [
   {
    "in": "view",
    "after": 7,
    "actions": [
     {
      "type": "move",
      "to": "top_end"
     },
     {
      "type": "shape",
      "shape": "card"
     }
    ]
   }
  ]
 }
}
```
