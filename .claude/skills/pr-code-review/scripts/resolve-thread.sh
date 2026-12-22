#!/usr/bin/env bash
set -euo pipefail

thread="$1"

gh api graphql -f thread="$thread" -f body="Resolved: no longer valid" -f query='
  mutation($thread: ID!, $body: String!) {
    addPullRequestReviewThreadReply(input: {pullRequestReviewThreadId: $thread, body: $body}) {
      comment { url }
    }
  }'

gh api graphql -f thread="$thread" -f query='
  mutation($thread: ID!) {
    resolveReviewThread(input: {threadId: $thread}) {
      thread { isResolved }
    }
  }'
