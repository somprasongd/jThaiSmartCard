# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project
adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased] - 2.0.1

### Fixed

- **No card reader was found on macOS with Java 8.** Java 8 cannot locate the PC/SC framework on macOS 11
  and later, falls back to a factory that has no readers, and the library reported "no card reader".
  The library now sets `sun.security.smartcardio.library` to the system framework on macOS when the
  application has not set it, before the first reader lookup. A value that the application set is
  left alone. (1.x had the same problem; it reported the failure as an exception.)
- When Java has no PC/SC at all (no library, or no `pcscd` on Linux), listing the readers now fails with a
  `CardReadException` that says what to do, instead of returning an empty list.

## [2.0.0] - 2026-12-09

Version 2.0.0 is a rewrite of the internals and has breaking changes. Existing code that only uses
`jThaiSmartcard` and the `model` classes keeps compiling, with deprecation warnings; see
[Migrating from 1.x](README.md#migrating-from-1x).

> **Needs a check on real hardware.** Everything below is covered by tests that use an in-memory
> fake card; nothing was run against a physical reader or card. In particular, old-card (ST DP66-B)
> detection is active for the first time in this release (see *Fixed*): if a card is read wrongly,
> `ReadOptions.defaults().withLegacyCardDetection(false)` restores the 1.x behaviour.

### Added

- Maven build (`pom.xml`), Java 8 or newer. CI builds on Java 8, 11, 17 and 21.
- Release workflow: pushing a `v*` tag builds the jars (binary, sources, javadoc) and publishes them with
  checksums on a GitHub Release.
- MIT `LICENSE`, `CHANGELOG.md`, `CONTRIBUTING.md`, `.gitignore`, `.gitattributes`, `.editorconfig`.
- `ThaiIdCardReader`: the new entry point. It reports failures with `CardReadException` and
  `NoCardException` instead of returning `null`, and never returns a half-filled object.
- `ReadOptions` to choose what is read: photo, NHSO data, laser ID, old-card detection.
- `ThaiIdCardReader.readFrom(ReaderTerminal, ReadOptions)` to read from a reader object. It has its own
  name, so that `read(null, options)` is not ambiguous between a reader name and a reader object.
- `transport` package: `ReaderTerminal`, `CardSession` and `TerminalSource` separate the library
  from `javax.smartcardio`, so the card logic can be tested with a fake card (and used with other
  backends). `PcscTerminalSource` is the PC/SC implementation.
- `ThaiDate`: a value type for the card's `yyyyMMdd` Buddhist Era dates. It represents partial dates
  (`25400100` is January 2540, `25400000` is 2540) and the lifetime expiry date `99999999`
  (`ตลอดชีพ`), and calculates ages.
- `PersonalInfo.getBirthDate()`, `getIssueDate()`, `getExpiryDate()`, and `getAgeYear(LocalDate)`,
  `getAgeMonth(LocalDate)` for reproducible age calculations.
- `Address.getAlley()` for the alley (ตรอก).
- `PhotoScaler` (decode and scale the JPEG photo), replacing `PersonalInfo.getFacesImage(int, int)`.
- 126 unit tests, using only fictional data, including a test that proves the new typed field
  tables send exactly the same commands as the 1.x `field.properties`.

### Changed

- **Breaking:** the sources are UTF-8 (they were TIS-620, which depended on the build setting).
- **Breaking:** the package `converter` (reflection and `field.properties`) is replaced by typed,
  immutable field tables; the packages `converter` and `util` are removed. Use `ThaiDate`,
  `PhotoScaler` and the `codec` package instead.
- **Breaking:** `Main` moved to `com.github.somprasongd.jthaismartcard.demo.Main`.
- **Breaking:** `model` no longer depends on `java.awt`. `PersonalInfo.getFacesImage(int, int)` is
  removed: use `PhotoScaler.scale(info.getFacesImage(), width, height)`.
- **Breaking:** `PersonalInfo`: the nine properties that were never filled (`version`,
  `cardNumberOrRequest`, `cardOwner`, `issuerCode`, `cardTtype`, `facesImageId`,
  `officerSignatureImage`, `cid`, `atr`) are removed, and `NhsoInfo.version` too. The constants
  `CARD_UNKNOWN`, `CARD_ST_DP66_B` and `CARD_JCOP_31` are now `static`.
- `Name` and `Address` never hold `null`: a missing part is the empty string.
- `PersonalInfo.getFacesImage()` returns a copy of the photo.
- Card text is decoded by the library's own TIS-620 decoder, so it works in runtime images that
  lack the `jdk.charsets` module and does not depend on the default charset.
- The card is taken exclusively while it is read, so that other applications cannot interleave
  commands, and it is always released.
- `jThaiSmartcard`, `OldPersonalInfo` and `NhsoInfo.getFormattedDateOfExpirey()` are deprecated.
  They will be removed in 3.0.0.

### Fixed

- **Old cards were never detected.** The 1.x code compared the status word with the decimal number
  `9000` instead of `0x9000`, so the old-card branch was dead code. The comparison is now correct.
  Cards that do not have the old applet answer the selection with an error and are read as before.
- **The card was not released when a read failed**, and unexpected exceptions escaped half-way
  through. The card is now released in every case, and failures are reported by exceptions.
- **Card status words were never checked**: an error answer was read as empty data. Every read now
  requires `90 00` (after following `61 xx` with GET RESPONSE) and fails with a message naming the
  field and the status.
- `Main` threw a `NullPointerException` when no card was read.
- `getPresentTerminalName()` returned the name of a reader without a card when no card was present,
  and reader order was reversed. Readers that hold a card now come first, in system order, and the
  method returns `null` if none does. A reader that cannot be queried no longer hides the others.
- `getFormattedBod()`, `getFormattedDateOfIssue()` and `getFormattedDateOfExpiry()` threw an
  exception, or silently turned an invalid or partial date into another date, because the date
  parser was lenient. Dates are validated; invalid text formats as the empty string.
- Partial dates such as `25400100` were shown 543 years too late (`มกราคม 3083`): they were parsed
  as Gregorian and formatted as Buddhist Era.
- The lifetime expiry date `99999999` is shown as `ตลอดชีพ` instead of a made-up date.
- `getAgeMonth()` ignored the day of the month and, in the month of the birthday, returned the
  month number instead of 11. `getAgeYear()` and `getAgeMonth()` no longer throw for a birth date
  in the future; they return 0.
- Thai names lost entirely (all fields `null`) when the card's name had a trailing empty part or
  other than four parts. `Name.toString()` threw when the middle name was `null`.
- Addresses lost the house number when it was not made of digits and slashes (`99/9-10`, `12ก`).
  Bangkok keeps working, and the alley (ตรอก) is now parsed.
- English names are written `Mr. Somchai Jaidee` instead of `Mr.Somchai Jaidee`.
- `getSexDesc()` and `PersonalInfo.toString()` threw when the data was missing.
- The photo: scanning the card's photo area could throw when the last byte was `FF`; a photo with an
  embedded thumbnail was cut at the thumbnail; a card with no photo made later scaling fail. The
  photo is now the first start marker up to the last end marker, or an empty array if there is none.
- One-byte codes (sex, NHSO paid type) were trimmed as padding when the card stored a binary 1 or 2
  instead of the ASCII digit; both forms are now read as the digit.
- The singleton that held the field table was not thread-safe; the tables are now immutable.
- Reads no longer overflow a fixed 256-byte buffer, and photo chunks are no longer limited to 5120 bytes.
- Image scaling no longer leaks the graphics context and no longer fails on an undecodable image.
- The library no longer logs through `Main`'s logger, and never logs data read from the card.
- The project no longer ships `nbproject/private` (a developer's local paths).

### Removed

- The NetBeans/Ant build (`build.xml`, `nbproject/`, `manifest.mf`).
- `util.ByteUtils`, `util.CardUtils`, `util.DateUtils`, `util.ImageUtils` and the `converter` package.
  Their working parts live on in `codec.Hex`, `transport`, `ThaiDate` and `PhotoScaler`.

### Known limitations

- The old-card field table (`02 01 xx` commands) is carried over unchanged from 1.x and has never
  been checked against a real old card by the maintainers. In particular, the English name is
  requested with `02 00 64` while all other fields use `02 01 xx`.

## [1.x] - 2021

Releases before this changelog existed. See the git history.
