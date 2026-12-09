# jThaiSmartCard

[![CI](https://github.com/somprasongd/jThaiSmartCard/actions/workflows/ci.yml/badge.svg)](https://github.com/somprasongd/jThaiSmartCard/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

Java library for reading personal and NHSO (health insurance) data from a Thai national ID card, over PC/SC with
`javax.smartcardio`. No dependencies.

- Java 8 or newer
- Reads: citizen ID, Thai and English name, birth date, sex, address, issue and expiry date, photo (JPEG), laser ID,
  and the NHSO rights and hospitals
- Works without a card reader in your tests: the card logic runs against a fake card

## Other versions

- [Go](https://github.com/somprasongd/go-thai-smartcard)
- [Node.js](https://github.com/somprasongd/thai-smartcard-nodejs)

## Install

The artifact is not published to Maven Central yet. Build it and install it into your local repository:

```bash
mvn install
```

```xml
<dependency>
  <groupId>com.github.somprasongd</groupId>
  <artifactId>jthaismartcard</artifactId>
  <version>2.0.0-SNAPSHOT</version>
</dependency>
```

You need a PC/SC service and a reader: it is built into macOS and Windows; on Linux install `pcscd` and `libpcsclite`.

## Usage

```java
ThaiIdCardReader reader = new ThaiIdCardReader();

try {
    PersonalInfo info = reader.read();

    System.out.println(info.getPid());
    System.out.println(info.getThaiName());          // นายสมชาย ใจดี
    System.out.println(info.getEngName());           // Mr. Somchai Jaidee
    System.out.println(info.getFormattedBod());      // 15 มกราคม 2540
    System.out.println(info.getAgeYear());
    System.out.println(info.getAddress());
    System.out.println(info.getFormattedDateOfExpiry());   // ตลอดชีพ for a lifetime card
    System.out.println(info.getLaserId());
    if (info.getNhsoInfo() != null) {
        System.out.println(info.getNhsoInfo().getMainHospitalsName());
    }
} catch (NoCardException e) {
    // no reader, or no card in it
} catch (CardReadException e) {
    // the reader failed, or the card answered with an error
}
```

### Choosing what to read

The photo alone takes 26 card commands; skip what you do not need.

```java
PersonalInfo info = reader.read(ReadOptions.defaults()
        .withPicture(false)
        .withNhso(false)
        .withLaserId(false));
```

### Choosing a reader

```java
List<String> readers = reader.getTerminalNames();     // readers that hold a card come first
PersonalInfo info = reader.read("ACS ACR39U 0", ReadOptions.defaults());
```

### The photo

`getFacesImage()` returns the JPEG bytes. Scale or decode it with `PhotoScaler`:

```java
BufferedImage thumbnail = PhotoScaler.scale(info.getFacesImage(), 120, 160);   // null if there is no photo
```

### Dates and ages

The card stores dates as `yyyyMMdd` in the Buddhist Era, and sometimes only partly (`25400100` means January 2540)
or as `99999999` (lifetime). `getBod()`, `getDateOfIssue()` and `getDateOfExpiry()` return the stored text; use
`getBirthDate()` (a `ThaiDate`) or the `getFormatted...` methods:

```java
ThaiDate birth = info.getBirthDate();       // null if missing or invalid
birth.getGregorianYear();                   // 1997
birth.toLocalDate();                        // null unless year, month and day are all known
info.getAgeYear(LocalDate.of(2024, 3, 10)); // 27
```

### Testing your own code

`ThaiIdCardReader` reads through a `TerminalSource`, an interface you can fake. Nothing in this repository's tests
needs a reader or a real card.

```java
ThaiIdCardReader reader = new ThaiIdCardReader(myFakeTerminalSource);
```

### Command-line demo

```bash
mvn package
java -cp target/jthaismartcard-2.0.0-SNAPSHOT.jar com.github.somprasongd.jthaismartcard.demo.Main
```

It prints personal data to the console: run it only with your own card.

## Privacy

An ID card holds personal data, and in Thailand it is protected by the Personal Data Protection Act (PDPA).
The library never logs data read from the card and never sends it anywhere. What your application does with it is
your responsibility: ask for it only when you need it, tell people why, store it only as long as necessary, and do
not put it in logs. Do not commit data from a real card to a repository, including in test fixtures.

## Migrating from 1.x

`jThaiSmartcard` and the `model` classes still work, but are deprecated or changed. See the [changelog](CHANGELOG.md)
for the full list.

| 1.x | 2.0 |
| --- | --- |
| `new jThaiSmartcard().read()` returns `null` on any failure | `new ThaiIdCardReader().read()` throws `NoCardException` / `CardReadException` |
| `read(withPicture, withNhso)` | `read(ReadOptions.defaults().withPicture(..).withNhso(..))` |
| `getPresentTerminalName()` | `getFirstTerminalNameWithCard()` (returns `null` if no reader holds a card) |
| `info.getFacesImage(w, h)` (an AWT `Image`) | `PhotoScaler.scale(info.getFacesImage(), w, h)` |
| `DateUtils`, `ByteUtils`, `CardUtils`, `ImageUtils`, `converter.*` | removed; see `ThaiDate`, `codec.Hex`, `ThaiIdCardReader`, `PhotoScaler` |
| `com.github.somprasongd.jthaismartcard.Main` | `com.github.somprasongd.jthaismartcard.demo.Main` |
| `NhsoInfo.getFormattedDateOfExpirey()` | `getFormattedDateOfExpiry()` |
| source files in TIS-620 | UTF-8 |

Behaviour that changed on purpose: dates that cannot be real are shown as the empty string instead of another date,
a failed read throws instead of returning `null` or partial data, and old (ST DP66-B) cards are now detected. If you
see a problem with the last one, `ReadOptions.defaults().withLegacyCardDetection(false)` reads every card the way 1.x did.

## Development

```bash
mvn verify      # build and run the tests (Java 8+)
```

### Releasing

Pushing a tag `vMAJOR.MINOR.PATCH` (a suffix such as `-rc.1` makes it a pre-release) runs
[`release.yml`](.github/workflows/release.yml). It takes the version from the tag, runs the tests, and
publishes `jthaismartcard-<version>.jar`, the `-sources.jar`, the `-javadoc.jar` and `SHA256SUMS.txt`
on a GitHub Release.

```bash
git tag v2.0.0 && git push origin v2.0.0
```

See [CONTRIBUTING.md](CONTRIBUTING.md). The structure:

| Package | Contents |
| --- | --- |
| `com.github.somprasongd.jthaismartcard` | `ThaiIdCardReader`, `ReadOptions`, the exceptions, the card layout tables, and the deprecated `jThaiSmartcard` |
| `...transport` | the seam over `javax.smartcardio`: `ReaderTerminal`, `CardSession`, `TerminalSource`, `PcscTerminalSource` |
| `...codec` | decoding of card bytes: TIS-620, names, addresses, JPEG, hex |
| `...format` | `ThaiDate`, `PhotoScaler` |
| `...model` | `PersonalInfo`, `NhsoInfo`, `Name`, `Address` |
| `...demo` | the command-line demo |

## License

[MIT](LICENSE)
