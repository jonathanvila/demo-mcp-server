# Ready4AI automation

Label a GitHub issue with **Ready4AI** and the [`ready4ai`](workflows/ready4ai.yml)
workflow starts an OpenCode agent that implements the issue, verifies the build,
pushes a branch and opens a pull request.

## What happens

1. A maintainer (write access or better) applies the `Ready4AI` label to an open issue.
2. The workflow checks out the default branch and installs Java 21 and OpenCode.
3. `opencode run` gets the issue title and body plus a set of autonomy rules, and edits the repository.
4. The runner executes `./mvnw -B -q verify`.
5. If the build passes and files changed, the workflow commits to `ai/issue-<number>`,
   pushes it and opens a PR whose body contains `Closes #<number>`.
6. The issue gets a comment with the PR link and the `ai-pr-open` label. On failure it gets
   an `ai-failed` label and the relevant log tail.

## One-time setup

1. Create an OpenCode API key at <https://opencode.ai/auth>.
2. Store it as a repository secret named `OPENCODE_API_KEY`:

   ```bash
   gh secret set OPENCODE_API_KEY --repo jonathanvila/demo-mcp-server
   ```

   In the UI: **Settings → Secrets and variables → Actions → New repository secret**.

3. Optionally choose the model with a repository **variable** named `READY4AI_MODEL`
   (default `opencode/big-pickle`):

   ```bash
   gh variable set READY4AI_MODEL --repo jonathanvila/demo-mcp-server --body opencode/deepseek-v4.1-flash-free
   ```

4. Make sure the labels exist (the workflow creates the run labels on demand, but
   `Ready4AI` itself must exist):

   ```bash
   gh label create Ready4AI --color 0e8a16 --description "Let the AI agent implement this issue"
   ```

The workflow only runs when it is present on the default branch.

## Labels

| Label            | Meaning                                                       |
| ---------------- | ------------------------------------------------------------- |
| `Ready4AI`       | Trigger. Apply to an open issue to start a run.               |
| `ai-in-progress` | A run is active. Re-labeling while this is present is a no-op. |
| `ai-pr-open`     | A pull request already exists for the issue.                  |
| `ai-failed`      | The last run failed. Remove it (or the Ready4AI label) to retry. |

## Retrying

The workflow removes `Ready4AI` only when the key is missing. In every other case
remove `ai-failed` / `ai-in-progress`, then remove and re-apply `Ready4AI`.

## Security notes

- Only users with `write`, `maintain` or `admin` permission can start a run.
- The job has `contents: write`, `pull-requests: write` and `issues: write` for `GITHUB_TOKEN`.
- Issue text is untrusted input to the model. Keep the workflow in the default branch
  protected: review every agent PR before merging, and never give the runner
  long-lived cloud credentials beyond `OPENCODE_API_KEY`.
- The agent is instructed not to touch `.github/workflows/`, but that is a prompt-level
  guard. Branch protection plus review is the real control.
