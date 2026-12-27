# Changelog

## 0.1.0
- Initial client-only Fabric 1.21.1 prototype.
- Touch HUD capture, keyboard capture, undo, and reset.
- Least-squares triangulation from two or more view-bearing measurements.
- Session-only measurement storage and movement/dimension safeguards.

## 0.2.0
- Touch panel with large buttons (G or /ns) replaces the untappable HUD buttons.
- HUD moved off the status effect icons, hidden with F1 and F3, side selectable.
- Measurements clear on disconnect.
- Fixed wrong message for parallel lines; added narrow angle warning.
- Indonesian and English text.

## 0.3.0
- Automatic mode reads the Eye's flight direction; manual aiming is still available.
- Ranked candidates with probabilities and Nether coordinates.
- Draggable, resizable HUD saved between sessions.

## 0.3.1
- Auto mode reads synced Eye positions with a tighter tolerance, and ranking now accounts for the Eye pointing to the nearest stronghold.

## 0.4.0
- Faster ranking, mainly in manual mode.
- Distance is correct in the Nether; added turn direction.
- Chance is rounded down and never shown as 100%.
- Feedback after each throw, and a throw log for calibration.
- Session reset on disconnect runs on the client thread.

## 0.4.1
- Auto mode tolerance set to 0.001 degrees from measured in-game throws.
- 99.9% and above is shown as 100%.

## 0.5.0
- When the thrown Eye drops as an item, its position is replayed against candidates to confirm the target.
- Drop readings are logged to neyystronghold-drops.csv.
