# 이더리움 스마트 컨트랙트 — 예제 코드

블로그 글 [이더리움 스마트 컨트랙트(Ethereum Smart Contract)](https://junhyunny.github.io/blockchain/ethereum/ethereum-smart-contract/)의 예제 코드다. 로컬 블록체인(Hardhat)에서 실행하므로 지갑이나 이더가 필요 없다.

## 실행 방법

```bash
npm install
npx hardhat node   # 터미널 1: 로컬 블록체인
node run.mjs       # 터미널 2: 배포, 읽기, 쓰기
```

로컬 블록체인을 다시 시작하지 않고 `run.mjs`를 여러 번 실행하면 블록 번호와 컨트랙트 주소가 글의 결과와 달라진다.
