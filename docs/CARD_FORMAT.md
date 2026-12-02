# EIDO Select interchange v1

UTF-8 JSON, maximum 2 MiB. Top-level fields: `format` = `eido-select`, `version` = 1, `contacts` array, optional `profile`, `interactions` array. Use `Archive`, `Contact`, `Fact` and `Interaction` in the pure domain module as the executable schema. Default values are serialized. Unknown JSON fields and unsupported versions are rejected, not guessed.

Contacts have UUID IDs, name, role, company, description, email, phone, website, linkedIn; professional facts contain `field`, `value`, `provenance`. Internal backups also include private notes, dates, source, sharing configuration and interactions. Full backups are sensitive. Card exports contain only the field-sharing projection and no private notes or interaction history.

An import is always previewed. Normal card import assigns fresh local IDs, strips private notes, disables assistant access and downgrades provenance to DECLARED. Duplicate matching uses original local ID where applicable, normalized email/phone, or normalized name plus nonempty company. On explicit merge, existing values and privacy preferences win; missing values and distinct facts are added. Multiple possible matches are skipped rather than chosen arbitrarily.

vCard output is 3.0, with CRLF, escaped delimiters and UTF-8 byte-aware folding. Plain-text 2.1/3.0/4.0 imports support FN/N, ORG, TITLE, EMAIL, TEL, URL and NOTE. Legacy encoded properties are rejected. MECARD supports basic N, TEL, EMAIL and ORG. The codec is deliberately bounded, not a complete implementation of every vendor extension.

QR is offline vCard, limited to 900 UTF-8 bytes with a four-module quiet zone. Oversized cards require file sharing. EIDO JSON QR input is supported by the same decoder, but current UI generates universal vCard QR only. No hosted URLs are required or opened automatically.

CSV exports shared scalar fields with quoting and formula-injection neutralization. CSV import is not implemented. PNG exports a high-contrast QR and shared name/role/company; excessively long QR payloads are rejected. All file selection uses Storage Access Framework; vCard sharing uses a narrowly scoped FileProvider cache URI.
