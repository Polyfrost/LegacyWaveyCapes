# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Changed

- Raised the minimum Fabric Loader version to 0.19.5
- Declared the Fabric Language Kotlin dependency the mod already needed

## [1.1.1] - 2026-12-24

### Changed

- Drawing a cape does a third of the vertex position math it did before, or less

### Fixed

- Fixed the cape sinking into the back while sneaking with the 1.7 sneak animation from OverflowAnimations

## [1.1.0] - 2026-12-15

### Added

- Added ranges to Gravity and Height Multiplier and readable names for Cape Style, Wind and Cape Movement

### Changed

- The on/off switch is now on the mod card in OneConfig, shared with modern WaveyCapes, and replaces the Enabled option
- Improved cape rendering performance

### Fixed

- Fixed the cape going inside the chestplate while sneaking
- Saving `waveycapes.json` no longer drops keys this mod doesn't use, such as modern WaveyCapes' `computeGravityVector`

## [1.0.3] - 2026-12-02

### Added

- Added OneConfig mod toggle support

## [1.0.2] - 2026-11-24

### Fixed

- Fixed cape lighting on tilted faces

## [1.0.1] - 2026-10-15

### Added

- Added support for enabling / disabling

## [1.0.0] - 2026-09-10

### Added

- Initial release
