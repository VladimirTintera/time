# time

Agent roles for maintenance and releases are described in [DEVELOPER_AGENTS.md](DEVELOPER_AGENTS.md) and
[.agents/](.agents/).

## Pull requests

Release notes are generated from merged pull requests (`.github/release.yml`), so:

- **Title**: what changes for someone who uses the library, not how it was done.
- **Label**: exactly one of `breaking`, `enhancement`, `bug`, `dependencies`, `internal`, added when the PR is
  opened (`gh pr create --label …`). `internal` is for anything library users do not see: tests, CI, docs, the web
  demo, refactoring. A PR without one fails the `Release notes label` check.
