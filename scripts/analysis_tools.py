# Copyright (c) 2026 EIDO AUTOMATION S.L.
# All rights reserved.
# Purpose: Pin the shared Kotlin analysis artifacts and their trusted digests.
# Responsibility: Keep parser and static-analysis tooling on the same verified versions.

"""Shared tool metadata; importing this module performs no download or execution."""

CATALOG = [
    (
        "ktlint-1.8.0.jar",
        "https://github.com/ktlint/ktlint/releases/download/1.8.0/ktlint",
        "a3fd620207d5c40da6ca789b95e7f823c54e854b7fade7f613e91096a3706d75",
    ),
    (
        "detekt-2.0.0-alpha.7.jar",
        "https://github.com/detekt/detekt/releases/download/v2.0.0-alpha.7/detekt-cli-2.0.0-alpha.7-all.jar",
        "c28467b0cfb164007dbc8427f5246fc557b5c84e6e99b20a9831503144580ac6",
    ),
]
