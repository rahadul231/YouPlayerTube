# Documentation PR19 reconciliation

Original19 head: `85ccd766299180db2561ce9a88820a2cd9e9057d`. Owner approved merging20 then21 into main, but expressly withheld approval to merge19. Refreshing19 with the actual integrated main preserves its original commit and the newly integrated history; no squash, rebase, force push, cherry-pick or main mutation is used for this refresh. Its final reviewed head is supplied in the PR body/approval request, avoiding a self-referential hash in the commit.

Main after the two approved merges is `213991af4160142a41e4be160638e11a73ffda01`. The local branch refresh produced exactly the four expected documentation conflicts:

| Path | Resolution |
|---|---|
| README.md | Preserve v17/main feature scope and owner acceptance; add current integration/report pointers and retain old integration links. Do not restore15 as the current version. |
| docs/release-readiness-matrix.md | Preserve newer PiP/playlist/owner acceptance rows, all requirement IDs and unfinished work. Historical CI82 evidence remains linked from the reports. |
| docs/testing-and-support.md | Preserve current test commands and playlist-focused workflow option; retain the original CI82 diagnosis explicitly as a historical checkpoint, followed by the later demonstrated ownership correction and remaining codec uncertainty. |
| docs/versions.md | Preserve16/17 milestone evidence; retain19's CI81/82 checkpoint under a historical heading and add actual20/21 integration status. |

The cleanly combined developer handover/progress/release-readiness-plan/pr17-pr18-merge-plan were also reviewed: update live baseline pointers, distinguish old pending statements from later completed work, and keep publication gates independent. No old failure, unrun check, raw result or source receipt is erased. [All113 original evidence files](historical-preservation.json) are byte-identical to85ccd766. Source/test/workflow/package/schema/signing/artwork equality against main is checked separately before commit; the PR's difference from current main is documentation only.

CI89 and CI90 are new executions of their exact main merge commits, not relabelled CI85/88 candidate runs. A final docs-only19 commit does not execute new app tests; original failures remain retained in their historical reports. The owner-reported v17 checklist and encrypted key-backup restoration remain separate from automated results. No key/private-data operation, APK replacement, branch deletion or Play publication.19 remains OPEN and requires approval of its revised head before any merge into main.
