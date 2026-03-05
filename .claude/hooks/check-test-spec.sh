#!/bin/bash
# PreToolUse hook: blocks Edit/Write on *Test.java files unless the
# corresponding test-specs/*.md file was modified MORE RECENTLY than
# the test file's last edit in this session.
# Enforces the spec-first testing workflow defined in CLAUDE.md.

INPUT=$(cat)
SESSION_ID=$(echo "$INPUT" | jq -r '.session_id')
FILE_PATH=$(echo "$INPUT" | jq -r '.tool_input.file_path // empty')
STATE_DIR="/tmp/claude-test-specs-$SESSION_ID"

# Only gate *Test.java files
if [[ "$FILE_PATH" != *Test.java ]]; then
  exit 0
fi

BASENAME=$(basename "$FILE_PATH")
SPEC_FILENAME="${BASENAME%.java}.md"

SPEC_TS_FILE="$STATE_DIR/spec/$SPEC_FILENAME"
TEST_TS_FILE="$STATE_DIR/test/$BASENAME"

# Spec must have been touched at least once
if [ ! -f "$SPEC_TS_FILE" ]; then
  echo "BLOCKED: Spec-first testing required. Update test-specs/$SPEC_FILENAME before modifying $BASENAME. See CLAUDE.md 'Writing Tests'." >&2
  exit 2
fi

# If the test was previously edited, the spec must have been touched more recently
if [ -f "$TEST_TS_FILE" ]; then
  SPEC_TS=$(cat "$SPEC_TS_FILE")
  TEST_TS=$(cat "$TEST_TS_FILE")
  if [ "$SPEC_TS" -lt "$TEST_TS" ]; then
    echo "BLOCKED: test-specs/$SPEC_FILENAME must be updated before making further changes to $BASENAME. The spec must stay in sync with the tests. See CLAUDE.md 'Writing Tests'." >&2
    exit 2
  fi
fi

exit 0
