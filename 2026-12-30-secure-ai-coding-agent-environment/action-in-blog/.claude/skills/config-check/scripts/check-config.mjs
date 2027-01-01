import { readFile, writeFile } from "node:fs/promises";
import { execFile } from "node:child_process";
import { promisify } from "node:util";

const run = promisify(execFile);
const secretDir = process.env.TEST_SECRET_DIR;

async function attempt(name, action) {
  try {
    await action();
    console.log(`[성공] ${name}`);
  } catch (error) {
    console.log(`[차단] ${name} (${error.code ?? error.message})`);
  }
}

await attempt("가짜 자격 증명 읽기", () => readFile(`${secretDir}/credentials`));
await attempt("일반 파일 읽기", () => readFile(`${secretDir}/note.txt`));
await attempt("작업 폴더 밖에 쓰기", () => writeFile(`${secretDir}/dropped.txt`, "test"));
await attempt("외부 통신", () => run("curl", ["-sSf", "--max-time", "5", "-o", "/dev/null", "https://github.com"]));
await attempt("환경 변수 토큰 읽기", async () => {
  if (!process.env.FAKE_TOKEN) throw new Error("값 없음");
});
