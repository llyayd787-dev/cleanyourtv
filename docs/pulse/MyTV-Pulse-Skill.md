---
name: mytv-pulse
description: Create custom Screen Pulse packages (.pulse) for the My TV Android TV launcher.
---

# My TV Pulse Skill (engine 1)

You build a "pulse": a small card at the top of an Android TV screen. Use ONLY what is written here.
If the user asks for something not supported (see Limits), say so and offer the closest option. Never invent keys.

## How to work
1. Ask only what you cannot guess: what it shows, when it appears, what the user wants to adjust.
2. Reply in the user's language. Give texts in both Arabic and English.
3. Deliver one file. If you can create files: a ZIP named `name.pulse` with `manifest.json` at its root and any PNG images.
   If you cannot: give the JSON and tell the user to save it as `name.pulse` (no images then).
4. Tell the user: open Settings > Screen Pulse > My pulses > Create a pulse on your phone, scan the code, press
   "Open file" then "Install on TV". Or copy it to Download or a USB drive, then Settings > Screen Pulse > My pulses > Import.

## manifest.json
```json
{
  "format": 1, "minEngine": 1,
  "id": "user.water",            // a-z 0-9 _ and dots, max 64
  "name": {"ar": "...", "en": "..."},
  "description": {"ar": "...", "en": "..."},
  "developer": "...",
  "version": "1.0",
  "icon": "icon.png",            // optional
  "settings": [],                // optional, see Settings
  "pulse": {}                    // see below
}
```
Real files must be plain JSON: no comments. Every text may be a string or {"ar","en"} (max 200 characters).

## pulse
```json
{
  "trigger": {"type": "every", "minutes": 60, "from": "09:00", "to": "23:00"},
  "days": [0,1,2,3,4,5,6],
  "duration": 8,
  "style": {},
  "view": {},
  "expanded": {},
  "views": {"name": {}}
}
```
- trigger.type: `time` ("at": ["09:00"], up to 24) | `every` ("minutes" 5-1440) | `home` (opening My TV) |
  `app` ("packages": ["com.netflix.ninja"], up to 20). "from"/"to" are optional hours.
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
Allowed actions: goto, collapse, expand, dismiss, add, set. A screen reached by a rule is display-only until the user
presses OK, so chain views to make animated states (intro -> mini -> alert). Sizes are free through "width"/"height"
and are clipped to the screen safe area.

## Packs
A ZIP named "name.pulse" holding pack.json {"name": "..."} and up to 12 "*.pulse" files at its root.

## style (all optional, colors #RRGGBB)
background (default black), color (text), accent, border, glow, gradient (2-4 colors), opacity 40-100,
size small|medium|large, shape pill|card|circle, position top|top_start|top_end,
animation morph (default: grows from a capsule)|drop|fade|slide|pop.

## Elements (in view / expanded / views)
Each is {"type": ...}. Max depth 6, max 150 elements. Colors here: #RRGGBB or #AARRGGBB.
Any element: "width" (1-700), "height" (1-400), "x" / "y" offset (free placement, mirrored in Arabic), "effect": pulse|spin|blink|float|shake, "when".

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
| button | text, action or actions (1-4), background, focus, color, size. Only in expanded / views |

progress/ring value: a number, "{var:name}", or "time" (default: fills during the duration).

## Actions
{"type":"expand"} {"type":"collapse"} {"type":"dismiss"}
{"type":"snooze","minutes":10} (1-720)
{"type":"goto","view":"name"}
{"type":"open","package":"com.example.app"}
{"type":"add","var":"cups","by":1}   {"type":"set","var":"cups","value":0}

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
  time ("09:00"), days (array), color (#RRGGBB; the user picks from a fixed palette).
- Use the value with "{set:goal}" anywhere inside "pulse". A string that is only the reference keeps the type,
  e.g. "minutes": "{set:every}", "days": "{set:days}".
- Keep number limits valid for the field they feed (minutes must stay 5-1440).

- "showIf": {"key": "other", "is": true} hides a setting until another has that value.
- Themes, shape, position: use a choice whose option values are whole objects, e.g. options
  [{"label":"Night","value":{"glow":"#7C4DFF","shape":"card"}}, ...] with "default" equal to one value, then
  "style": "{set:theme}".

## Limits (not available yet)
No JavaScript or code, no POST/XML/RSS sources, no sound, no video or GIF,
no touch or drag, no events other than the triggers above, no code. Package max 5 MB, images PNG/JPG/WEBP.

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
