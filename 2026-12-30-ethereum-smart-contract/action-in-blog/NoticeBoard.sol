// SPDX-License-Identifier: MIT
pragma solidity >=0.8.0;

contract NoticeBoard {
    address public owner;   // 게시판 주인의 계정 주소
    string public message;  // 블록체인에 저장되는 값

    // 배포할 때 한 번 실행된다. 배포한 계정이 주인이 된다.
    constructor(string memory initialMessage) {
        owner = msg.sender;
        message = initialMessage;
    }

    // 주인만 메시지를 바꿀 수 있다.
    function setMessage(string memory newMessage) public {
        require(msg.sender == owner, "only owner");
        message = newMessage;
    }
}
