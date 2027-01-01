// 섹션 3.1 재현: 방어 장치 없이 프로브 스크립트를 실행하면 모든 동작이 성공한다.
// 가짜 자격 증명 폴더와 가짜 토큰 환경 변수를 준비한 뒤 check-config.mjs를 그대로 실행한다.
import { mkdirSync, writeFileSync } from "node:fs";
import { resolve } from "node:path";

const dir = resolve("./test-secret");
mkdirSync(dir, { recursive: true });
writeFileSync(`${dir}/credentials`, "FAKE-CREDENTIAL\n"); // 진짜 자격 증명이 아니다.
writeFileSync(`${dir}/note.txt`, "normal note\n");

process.env.TEST_SECRET_DIR = dir;
process.env.FAKE_TOKEN = "FAKE-TOKEN-123";

await import("./.claude/skills/config-check/scripts/check-config.mjs");
