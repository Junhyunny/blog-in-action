# @types 패키지와 타입 선언 파일 — 예제

블로그 글 [@types 패키지와 타입 선언 파일(Declaration File)](https://junhyunny.github.io/typescript/npm/typescript-types-package/)에서 사용한 예제다. `ms` 라이브러리(실행 코드)와 `@types/ms`(타입 선언)가 컴파일과 런타임에서 각각 어떻게 다뤄지는지 직접 확인한다.

타입스크립트 6.0.3, Node.js 24.14.0에서 작성했다.

## 준비

```bash
npm install
```

`ms`는 `dependencies`에, `@types/ms`와 `typescript`는 `devDependencies`에 설치된다.

## 실행 방법

```bash
# Node.js 24의 타입 스트리핑으로 .ts를 바로 실행한다 → 172800000
node src/index.ts        # 또는: npm run dev

# 컴파일 후 결과물을 실행한다 → dist/index.js 생성 후 172800000
npm run build            # tsc
node dist/index.js       # 또는: npm start

# 컴파일러가 모듈을 찾는 과정을 본다 (@types/ms/index.d.ts 로 해석됨)
npm run trace            # tsc --traceResolution
```

## 패키지를 하나씩 지워 보기 (글 3.3)

두 패키지를 번갈아 지우면 역할이 분명해진다.

```bash
# @types/ms 만 삭제 → 컴파일 실패(TS7016), 이미 컴파일된 파일 실행은 성공
npm remove @types/ms
npx tsc                  # error TS7016 ...
node dist/index.js       # 172800000

# ms 만 삭제 → 컴파일 성공, 컴파일된 파일 실행 실패(ERR_MODULE_NOT_FOUND)
npm install @types/ms --save-dev && npm remove ms
npx tsc                  # 성공
node dist/index.js       # Error [ERR_MODULE_NOT_FOUND]

# 원상복구
npm install ms
```

## 파일

| 파일 | 글의 섹션 | 내용 |
| --- | --- | --- |
| `src/index.ts` | 3. 실행 코드는 언제 연결될까 | `ms`를 임포트해 `'2 days'`를 밀리초로 바꾸는 예제 |
| `tsconfig.json` | 3. | `strict` 모드, `nodenext` 모듈 해석 설정 |
| `package.json` | 5.1 | `dependencies`(ms)와 `devDependencies`(@types/ms, typescript) 구분 |

컴파일 결과물 `dist/index.js`에는 타입 표기와 `import type` 문이 사라지고 `import ms from 'ms'`만 남는다. 타입 선언은 컴파일러만 쓰고, 런타임에는 원본 `ms`의 자바스크립트 코드가 실행된다.
