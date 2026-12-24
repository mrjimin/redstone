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

## 아직 지원하지 않는 것

필드 주입, prototype 스코프, 실행 중 설정 다시 읽기.
