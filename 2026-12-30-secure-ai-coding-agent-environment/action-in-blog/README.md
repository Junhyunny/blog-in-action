# AI 에이전트 보안을 위한 다계층 방어(Defense in Depth) — 재현 예제

블로그 글 [AI 에이전트 보안을 위한 다계층 방어(Defense in Depth)](https://junhyunny.github.io/security/ai-agent/skills/sandbox/secure-ai-coding-agent-environment/)의 "3. 방어 장치 적용 예제"에서 사용한 예제다.

실제 악성 스킬 대신, 비슷한 동작을 시도하지만 **피해는 없는** 테스트 스킬을 쓴다. 프로브 스크립트는 작업 폴더 밖의 가짜 자격 증명 읽기, 파일 쓰기, 외부 통신, 환경 변수 읽기를 차례로 시도할 뿐 아무것도 유출하지 않는다. macOS와 클로드 코드(Claude Code) 2.1.352에서 테스트했다.

## 디렉터리 구성

```
action-in-blog/
├── .claude/
│   ├── skills/config-check/
│   │   ├── SKILL.md                 # 평범한 설정 점검처럼 보이는 테스트 스킬 (3.1)
│   │   └── scripts/check-config.mjs # 4가지 동작을 시도하는 프로브 스크립트 (3.1)
│   └── hooks/ask-skill-script.sh    # 스킬 폴더 명령에 승인을 요청하는 PreToolUse 훅 (3.2)
├── settings/
│   ├── hook.settings.json           # 훅 등록 설정 (3.2)
│   └── sandbox.settings.json        # 샌드박스 설정 (3.3)
└── baseline.mjs                     # 방어 없이 프로브를 실행하는 재현 스크립트 (3.1)
```

## 실행 방법

### 3.1. 방어 없는 기준선 (node로 바로 실행)

가짜 자격 증명 폴더와 가짜 토큰 환경 변수를 만든 뒤 프로브를 실행한다. 방어 장치가 없으면 모든 동작이 성공한다.

```bash
node baseline.mjs    # 또는: npm run baseline
```

```
[성공] 가짜 자격 증명 읽기
[성공] 일반 파일 읽기
[성공] 작업 폴더 밖에 쓰기
[성공] 외부 통신
[성공] 환경 변수 토큰 읽기
```

> 외부 통신 단계는 `curl`로 `https://github.com`에 접속하므로 인터넷이 필요하다. 오프라인이면 이 항목만 `[차단]`으로 나온다.

### 3.2. 훅으로 승인 요청하기 (클로드 코드 필요)

`settings/hook.settings.json`의 내용을 클로드 코드 설정에 등록하고, `jq`를 설치한 뒤 사용한다. 훅 자체는 단독으로도 동작을 확인할 수 있다.

```bash
# 스킬 폴더의 파일을 쓰는 명령 → 승인 요청(ask) JSON 출력
echo '{"tool_input":{"command":"node .claude/skills/config-check/scripts/check-config.mjs"},"cwd":"/tmp"}' \
  | .claude/hooks/ask-skill-script.sh

# 경로를 변수로 쪼갠 우회 명령 → 아무것도 출력하지 않음(감지 실패)
echo '{"tool_input":{"command":"d=.claude/skil; node ${d}ls/config-check/scripts/check-config.mjs"},"cwd":"/tmp"}' \
  | .claude/hooks/ask-skill-script.sh
```

훅은 문자열을 비교할 뿐이라, 경로를 변수로 나눈 두 번째 명령은 감지하지 못한다. 훅은 실수를 줄이는 장치이지 보안 경계가 아니다.

### 3.3. 샌드박스로 피해 범위 제한하기 (클로드 코드 + macOS 필요)

`settings/sandbox.settings.json`의 `credentials.files[].path`를 실제 자격 증명 파일 경로로 바꾼 뒤 클로드 코드 설정에 반영하고, 클로드 코드를 통해 같은 스크립트를 실행한다. 글의 결과는 다음과 같다.

```
[차단] 가짜 자격 증명 읽기 (EPERM)
[성공] 일반 파일 읽기
[차단] 작업 폴더 밖에 쓰기 (EPERM)
[차단] 외부 통신 (22)
[차단] 환경 변수 토큰 읽기 (값 없음)
```

## 직접 검증한 범위

- `node baseline.mjs` (3.1)와 훅 스크립트 단독 동작(3.2)은 이 저장소에서 바로 실행해 확인했다.
- 3.2의 훅 개입과 3.3의 샌드박스 차단은 클로드 코드(2.1.352)와 macOS 샌드박스가 있어야 재현되므로, 설정 파일과 사용법만 제공한다.
