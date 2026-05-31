package com.example.observability.common;

public final class XTraceIdContext {
    public static final String HEADER_NAME = "X-Trace-Id";
    public static final String MDC_KEY = "xTraceId";

    private static final ThreadLocal<String> CURRENT = new ThreadLocal<>();

    private XTraceIdContext() {
    }

    public static void set(String traceId) {
        CURRENT.set(traceId);
    }

    public static String get() {
        return CURRENT.get();
    }

    public static void clear() {
        CURRENT.remove();
    }
}

