# Start here

Read [the project handoff](docs/handoff.md) before changing Bolo. Check the working tree, recent commits and latest published release. Treat the handoff as a snapshot and reconcile it with the code and the user's latest instructions. Follow [dictation tests](docs/dictation-tests.md) for speech changes and [purple release instructions](docs/purple-release.md) for delivery.

The maintainer prefers Pakistani Urdu with English product names and 0–9 digits. Start mixed sentences in Urdu for readable right-to-left layout. Give one action at a time for phone setup. Respect a change of language or an explicit request for more detail.

Keep Samsung Keyboard, Google Voice Typing and phone security settings intact. Do not remove either installed Bolo app. Preserve the existing dictionary, engine choices and signing identity on updates.

Update the linked notes in the same commit when decisions, implementation, tests or release steps change. Record what was actually tested, outstanding questions and the next useful check. Distinguish device reports, desktop experiments and automated checks. Never paste chat logs, account details, real dictation or private screenshots into this public repo.

# Delivery

Sync every completed update to GitHub promptly. Review the diff, test, commit only the intended project changes and push. Publish installable updates via the versioned release workflow and verify the published asset. Never commit signing material, credentials, personal recordings or private test data.
