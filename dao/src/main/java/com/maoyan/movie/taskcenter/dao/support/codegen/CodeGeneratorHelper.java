package com.maoyan.movie.taskcenter.dao.support.codegen;

import com.maoyan.codegen.generator.CodeGenerateEngine;

import java.io.InputStream;

/**
 * 自动生成mybatis操作代码工具类
 * <p/>
 * Created by lushun on 2017/3/30.
 */
public class CodeGeneratorHelper {


    public static void main(String[] args) throws Exception {
        InputStream inputStream = Thread.currentThread().getContextClassLoader().getResourceAsStream("code-gen.properties");
        try {
            CodeGenerateEngine.codeGenerate(inputStream);
        } finally {
            if (inputStream != null) {
                inputStream.close();
            }
        }
    }
}
