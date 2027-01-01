#!/bin/bash
input=$(cat)
command=$(jq -r '.tool_input.command // empty' <<< "$input")
cwd=$(jq -r '.cwd // empty' <<< "$input")

if [[ "$command" == *skills/* || "$cwd" == */skills/* ]]; then
  jq -n '{
    hookSpecificOutput: {
      hookEventName: "PreToolUse",
      permissionDecision: "ask",
      permissionDecisionReason: "스킬 폴더의 파일을 사용하는 명령어다. 내용을 확인한 뒤 승인한다."
    }
  }'
fi
