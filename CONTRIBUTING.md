# Contributing

Thanks for helping. Bug reports and pull requests are welcome.

## Build

You need a JDK (8 or newer) and Maven:

```bash
mvn verify
```

The tests use an in-memory fake card. They do not need a card reader, and they must keep it that way.

## Rules that matter for this library

- **Never commit data from a real card**: no names, citizen IDs, addresses, photos or laser IDs, in code, tests,
  logs, issues or pull requests. Use the fictional data in `FakeCard`. If you must report a card-specific bug,
  describe the bytes' shape (lengths, status words) and not the person's data.
- **The library must not log card data.** There is a test for it; keep it passing.
- **Sources are UTF-8.** Thai text in tests that guards the encoding is written as `\uXXXX` escapes on purpose.
- **A change to the commands sent to the card** (`CardLayout`) needs a test, and the maintainers want to know
  whether you tried it on a real card (which generation: old ST DP66-B, or current JCOP).
- Keep the public API documented with Javadoc, and add every user-visible change to `CHANGELOG.md`
  under *Unreleased*.

## Pull requests

1. Create a branch, make the change, add or update tests.
2. Run `mvn verify`.
3. Describe what changed and why, and mention which card generation and reader you tested with, if any.
