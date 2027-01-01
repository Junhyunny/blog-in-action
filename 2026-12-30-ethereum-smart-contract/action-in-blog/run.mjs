import { readFileSync } from "node:fs";
import solc from "solc";
import { ContractFactory, JsonRpcProvider } from "ethers";

// (1) 솔리디티 코드를 컴파일한다.
const input = {
  language: "Solidity",
  sources: { "NoticeBoard.sol": { content: readFileSync("NoticeBoard.sol", "utf8") } },
  settings: { outputSelection: { "*": { "*": ["abi", "evm.bytecode.object"] } } },
};
const output = JSON.parse(solc.compile(JSON.stringify(input)));
const { abi, evm } = output.contracts["NoticeBoard.sol"].NoticeBoard;

// (2) 로컬 블록체인에 연결하고, 테스트 계정 두 개를 준비한다.
const provider = new JsonRpcProvider("http://127.0.0.1:8545", undefined, { cacheTimeout: -1 });
const owner = await provider.getSigner(0);
const stranger = await provider.getSigner(1);

// (3) 주인 계정으로 컨트랙트를 배포한다.
const board = await new ContractFactory(abi, evm.bytecode.object, owner).deploy("첫 번째 공지");
await board.waitForDeployment();
console.log("컨트랙트 주소:", await board.getAddress());

// (4) 값 읽기: 계정 없이 조회한다. 블록이 늘어나지 않는다.
const reader = board.connect(provider);
console.log("읽기:", await reader.message(), "/ 블록 번호:", await provider.getBlockNumber());

// (5) 값 쓰기: 주인이 트랜잭션을 보낸다. 가스비가 들고 블록이 늘어난다.
const receipt = await (await board.setMessage("두 번째 공지")).wait();
console.log("쓰기: 사용한 가스", receipt.gasUsed.toString(), "/ 블록 번호:", receipt.blockNumber);
console.log("읽기:", await reader.message(), "/ 블록 번호:", await provider.getBlockNumber());

// (6) 주인이 아닌 계정이 값을 바꾸려고 하면 거절된다.
try {
  await board.connect(stranger).setMessage("가짜 공지");
} catch (error) {
  console.log("다른 계정의 쓰기 실패:", error.reason);
}

// (7) 값을 바꾼 뒤에도 이전 블록 시점의 값을 조회할 수 있다.
console.log("1번 블록 시점의 값:", await reader.message({ blockTag: 1 }));
