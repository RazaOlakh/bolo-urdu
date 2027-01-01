# Bolo 1.25 native interface review

**Scope** — single-context review of the Java Views, prior screen captures, and offline checks. The main task is to dictate Urdu with English names, stop manually and use the draft. The review does not certify WCAG conformance or Google accessibility-tool eligibility. No screenshots of the new build or TalkBack results are available.

## Design assessment

Bolo is most recognizable in its waveform, lavender controls and Urdu guidance. The keyboard bubble preserves the user's keyboard and the record-once comparison is explicitly opt-in. The old screen gave the mic, bubble and unrelated settings similar visual weight. A new user had to work out whether enabling the bubble was necessary to dictate. The new recording surface contains the primary action, preview and status. Separate groups cover keyboard use, voice and words, and tools.

Heuristic estimates for the previous screen use 0 for absent and 4 for strong.

| Status | Language | Control | Consistency | Prevention | Recognition | Efficiency | Simplicity | Recovery | Help |
|---|---|---|---|---|---|---|---|---|---|
| 2 | 3 | 3 | 2 | 2 | 2 | 3 | 2 | 2 | 3 |

## Evidence and response

| Priority | Observed risk | Change and remaining check |
|---|---|---|
| P1 | The equal-width action row in Panel and fixed pixel padding in Append could leave too little room for enlarged labels. | Ui.Actions measures actual text and stacks controls in reading order. Both activities use inset-aware gutters. Test large Urdu fonts with the keyboard open. |
| P1 | Panel replaced native button backgrounds with a solid drawable. Keyboard focus and unavailable actions were hard to distinguish. | Ui.style adds a focus stroke, pressed ripple and disabled state. Verify with a physical keyboard. |
| P1 | The old three-line preview could compete with the parent scroll view. Clear during a recording discarded the existing draft. | Read full text opens a scrollable native message. Cancel during recording restores the previous draft. Stop ends the cancellation window. Check interrupted audio and the ten-minute limit. |
| P2 | History and dictionary errors required closing and reopening. A short empty state could be confused with a search miss. | Loading and error text, Reload or Retry, and distinct empty states. Dictionary fields now have explicit label associations. Verify storage errors and successful retry. |
| P2 | The recording graphic animated continuously. Repeated download buttons lacked model names for screen readers. | The orb respects disabled animations and hides from accessibility when invisible. Model actions include names, with announcements on state transitions rather than every progress tick. Test with TalkBack. |

## Native design system

Use [Ui.java](../src/Ui.java) and [LayoutRules.java](../src/LayoutRules.java) with framework controls. Retain the dark purple palette and Material 3 hierarchy. No additional UI dependency. Body and button labels use sp. Keep a minimum 48 dp control target, 12 dp compact gutters, 24 dp gutters from 600 dp and a centered 680 dp maximum content width. Apply 24 dp corners to the recording surface, filled lavender to Mic or Stop, and tonal surfaces to supporting actions. Keep the primary status textual and politely announced. Use the native dialog actions for confirmation. Never announce the entire dictation as a live region.

The [contrast test](../test/contrast.py) computes WCAG relative luminance from the Java role constants. Primary ink on lavender measured 8.97 to 1, muted text on the recording card 10.12 to 1, error text 9.55 to 1 and the secondary focus ring 8.86 to 1. All eight role pairs passed. These checks do not model vendor themes or actual rendering.

## Device checks before publication

1. At 320, 360 and 600 dp, in landscape and split screen, check default and 200% font settings. Ensure Stop remains reachable and Urdu marks and long English model names are legible.
2. With TalkBack and a hardware keyboard, check traversal from Mic through the bubble controls and voice groups. Verify activation, collapsed state, dialog focus return and Back. Test the overlay with the keyboard visible and hidden, including reduced motion.
3. Dictate twice. Cancel the second take before Stop. Confirm the first draft remains and there is no second history entry. Verify a long mixed-language draft using Read full text and Copy.
4. Exercise denied microphone and overlay permissions, no speech, offline mode, missing models, a failed download, low storage and an interrupted comparison. Verify each recovery action without weakening device protection.
5. Check empty, populated and filtered dictionaries and both History states with large text. Confirm local data survives an in-place update.

Open usability question — after testing large text, would earlier access to voice selection reduce scrolling for people who switch engines often? Keep the current group order until there is device evidence.
