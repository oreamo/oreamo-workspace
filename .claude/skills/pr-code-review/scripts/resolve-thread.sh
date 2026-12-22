#!/usr/bin/env bash
set -euo pipefail

thread="$1"
reason="$2"

gh api graphql -f thread="$thread" -f body="Resolved: $reason" -f query='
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
