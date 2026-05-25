package com.codeval.automation.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LogHelper {

    private final Logger log;

    public LogHelper(Class<?> clazz) {
        this.log = LoggerFactory.getLogger(clazz);
    }

    public void info(String message, Object... args) { log.info(message, args); }
    public void debug(String message, Object... args) { log.debug(message, args); }
    public void warn(String message, Object... args) { log.warn(message, args); }
    public void error(String message, Object... args) { log.error(message, args); }
}

