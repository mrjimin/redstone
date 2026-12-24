---
sidebar_position: 2
title: 문제 해결
---

# 문제 해결

## 설정 파일이 생기지 않아요

jar에 들어 있는 파일만 복사해요. `src/main/resources/`에 두세요.

## "No bean found" 오류

클래스에 컴포넌트 어노테이션이 있는지, 스캔 대상 패키지 안에 있는지 확인하세요.

## `NoClassDefFoundError: kotlin/...`

Redstone Gradle 플러그인이 자동으로 내려받게 해 줘요. `paper-plugin.yml`을 직접 작성했다면 `loader` 줄이 있는지 확인하세요.

## 데이터베이스 테이블이 코드와 달라요

Redstone은 없는 컬럼을 추가하지만 기존 컬럼은 바꾸거나 지우지 않아요. SQLite에서 기본 키를 새로 추가할 때처럼 반영할 수 없는 변경이 있으면 시작이 중단돼요. 데이터를 백업한 뒤 테이블 이름을 바꾸거나 삭제하세요. SQLite를 쓰는 테스트 서버라면 데이터베이스 파일을 옮겨도 돼요.

## 다시 불러와도 설정이 안 바뀌어요

`@ConfigurationProperties` 빈의 `var` 프로퍼티만 갱신돼요. [설정](../core/configuration.md#reload) 문서를 참고하세요.

## 아직 지원하지 않는 것

필드 주입, prototype 스코프, Folia.
