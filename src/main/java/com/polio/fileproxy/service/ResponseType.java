package com.polio.fileproxy.service;

public enum ResponseType {
    KEY,       // S3 key만 반환 (비공개)
    PUBLIC_URL // 공개 URL 반환
}