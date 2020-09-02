package com.maoyan.movie.monitor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * monitor记录日志的统一入口，依赖slf4j
 */
public class LOG {
    private static Logger logger = LoggerFactory.getLogger("monitor");

    private LOG() {
    }

    public static boolean isDebugEnabled(){
        return logger.isDebugEnabled();
    }

    public static void debug(String msg){
        logger.debug(msg);
    }

    public static void error(String msg) {
        logger.error(msg);
    }

    public static void error(String msg,Exception e) {
        logger.error(msg,e);
    }

    public static void info(String msg) {
        logger.info(msg);
    }

    public static void warn(String msg,Exception e) {
        logger.warn(msg,e);
    }

}
