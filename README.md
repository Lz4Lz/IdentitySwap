# IdentitySwap

Client-side identity swapper for Minecraft. Fetches the skin of a chosen IGN or a fallback default, and replaces all occurrences of your own IGN with the selected name. 

## Requirements

- Minecraft Java Edition 1.21.11 or 26.2
- Fabric

Version 1.21.11 is deprecated and has not been updated past initial release.

## Features

- Client-side name swapping
- Client-side skin & cape swapping

## Usage

### Change Identity

```
/identity <player>
```

Example:

```
/identity _Lollis
```

If your IGN is `L4z` and you run the command above:

On your client:
- Your displayed name becomes `_Lollis`
- Your skin updates to `_Lollis`'s skin
- You receive `_Lollis`'s cape (if available)

Other players will still see `L4z`.

---

### Revert Identity

```
/identity off
```

Restores your original name and skin.
