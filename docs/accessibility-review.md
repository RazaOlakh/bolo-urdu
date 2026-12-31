# Bolo Urdu accessibility review

**Status — development prototype.** Bolo 1.19 is a general dictation app. This branch does not claim Google verification or change Android's security decisions. No Play application has been submitted. An open-source release does not confer accessibility status.

## Eligibility decision

Google names voice input for people with motor impairments as an example. The primary purpose must genuinely be supporting people with disabilities. A general convenience feature, a larger button or a different listing alone cannot establish that purpose. Keep the tool designation unset while this is unresolved.

| Review question | Evidence and remaining work |
| --- | --- |
| Who needs the feature? | Test with consenting Urdu speakers who find precise tapping, long presses or repeated keyboard actions difficult. Learn which barriers matter before deciding the product direction. No user study has been completed. |
| What does direct typing do? | A user starts and stops speech from a movable bubble. The service requests insertion of the draft into the original editor without pressing Send. The user keeps the existing keyboard. See [CursorService](../src/CursorService.java) and [Bubble](../src/Bubble.java). |
| Can a narrower interface meet the need? | Clipboard mode adds a paste action. Append requires a selection. Compare them with direct entry in a blank field and document results. Reassess narrower APIs before submission. |
| What access is used? | The service requests the accessibility input method, with window-content retrieval disabled. It temporarily holds editor metadata and checks the field type and editor identity. No app needs permission to send messages. Review clipboard history risks and test fields with missing input metadata. |
| What changed in this branch? | Optional 72 dp bubble alongside the 48 dp default. A separate bilingual explanation and consent before using editor access. Users can decline or stop direct typing and use Paste. Android service permission remains a separate system decision. |
| What is missing? | Real device and user testing, accurate public privacy policy linked in the app and listing, Data safety responses, store description, declaration and review video. |

## Try the prototype

Open **Bubble controls** near the microphone. Keep the keyboard and device protection settings you already use. The following settings are optional and off by default.

| If this is difficult | Try this |
| --- | --- |
| Reaching the bubble or dragging it accurately | **Choose position** offers nine screen locations. Choose a spot near the hand you use. Position can be changed even when locked. **Reset bubble position** restores the original position. |
| Hitting a small target | **Larger bubble** changes the touch area from 48 to 72 dp. |
| Moving the bubble accidentally | **Lock position** prevents dragging and tolerates movement up to half the bubble width from the initial touch. Sliding farther cancels the tap. |
| Accidentally stopping immediately | **Ignore a second tap** ignores Stop during the first 450 milliseconds after Start. Tap again after that interval to finish. |
| Seeing when to start speaking | **Vibrate when ready** requests touch feedback from Android. Hardware and system haptic settings affect whether it is felt. The phone speech service may restart during a long pause. |

These settings do not grant editor access. The bubble exposes a button role with starting, recording and finishing labels. Check that spoken feedback does not enter the transcript on the test phone. The in-app **Voice and privacy** summary is not a full Play privacy policy.

### اردو میں آزمائش

مائیک کے نیچے **Bubble controls** دبائیں۔ **Choose position** سے ببل کو اپنی انگلی کے قریب رکھیں۔ اگر ہاتھ ہلنے سے ببل کھسک جاتا ہے تو **Lock position** آن کریں۔ بڑے بٹن کے لیے **Larger bubble** منتخب کریں۔ اگر ریکارڈنگ غلطی سے فوراً بند ہو جاتی ہے تو فوری دوسرا ٹچ نظر انداز کرنے والا آپشن آن کریں۔ پھر روکنے کے لیے تقریباً آدھے سیکنڈ بعد دوبارہ دبائیں۔

### Usability test plan

Invite people who have difficulty with precise touches to try a blank note using their preferred hand and keyboard. Obtain consent, allow breaks and stop on request. Compare ordinary and adapted controls in alternating order. Use the same fictional sentence, such as “کل مجھے 5 بجے فون کریں۔” Try positioning without dragging, starting and stopping once, correcting a mistake, then disabling the bubble. Record only anonymous task outcomes, unintentional stops, assistance needed and preferences. Record clipboard and direct insertion separately. Treat missing editor access as a limitation, not a successful insertion. No participant results have been collected.

## Play submission checklist

- Decide honestly whether disability support is the primary purpose. If it is not, use the general-app declaration and retain prominent disclosure and affirmative consent. Document accessibility use in the listing either way.
- For a qualifying tool, describe the core feature, supported disability category and target users. Prepare a short video showing launch, enabling the service on a supported test device and actual use. Add captions or narration if needed. For the general-app route also show the full disclosure, refusal, retry and acceptance.
- Document offline processing, the phone speech provider, transmission of audio and optional text to Groq, sample tests, encrypted credentials, temporary comparison, dictionary, clipboard and retention. Verify provider practices before making retention claims. Keep the privacy policy, Data safety answers and product behaviour consistent.
- Submit the AccessibilityService declaration in Play Console and await review. Test the actual approved distribution on a protected device. Approval alone is not evidence that a specific phone permits insertion.

## Manual acceptance checks

Use a test note and fictional text. Do not change Advanced Protection or the default keyboard.

1. Decline consent. Verify Paste still works and Bolo never requests editor details. Enable the service separately if allowed and verify consent is still required.
2. On a permitted device grant consent, enable the service and dictate into an empty note. Verify one insertion, no automatic send and no clipboard overwrite. Repeat in the middle of a sentence.
3. Switch fields or apps while processing. Verify no insertion into another field. Check recognised password fields, lock screen, hidden keyboard and interrupted recording. Do not use real credentials.
4. Stop direct typing and restart Bolo. Verify the app stays in clipboard mode until consent is granted again. On a restricted device verify that clipboard mode remains available.
5. Compare both bubble sizes with large system fonts, TalkBack and reduced dexterity. Test dragging, rotation, edge placement, returning from settings and resetting position. Record unintended taps and whether users can finish without help. Do not store recordings or personal messages.

## Primary references

- [Google Play accessibility eligibility, consent and review videos](https://support.google.com/googleplay/android-developer/answer/10964491?hl=en)
- [Google Play developer policies](https://support.google.com/googleplay/android-developer/answer/18977446?hl=en)
- [Google Play user data requirements](https://support.google.com/googleplay/android-developer/answer/10144311?hl=en)
- [Advanced Protection restrictions](https://support.google.com/android/answer/16339980?hl=en)
- [Android touch target recommendations](https://developer.android.com/guide/topics/ui/accessibility/apps)
