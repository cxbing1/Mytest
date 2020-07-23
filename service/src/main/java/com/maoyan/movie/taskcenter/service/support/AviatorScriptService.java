package com.maoyan.movie.taskcenter.service.support;

import org.assertj.core.util.Lists;

import javax.script.*;
import java.util.List;

/**
 * @author yangying14
 * @since 2020-07-17
 */
public class AviatorScriptService {

    public static void main(final String[] args) throws ScriptException, NoSuchMethodException {
//        ScriptEngineManager manager = new ScriptEngineManager();
//        List<ScriptEngineFactory> factories = manager.getEngineFactories();
//        for (ScriptEngineFactory f : factories) {
//            System.out.println(
//                    "egine name:"+f.getEngineName()+
//                            ",engine version:"+f.getEngineVersion()+
//                            ",language name:"+f.getLanguageName()+
//                            ",language version:"+f.getLanguageVersion()+
//                            ",names:"+f.getNames()+
//                            ",mime:"+f.getMimeTypes()+
//                            ",extension:"+f.getExtensions());
//        }

        final ScriptEngineManager sem = new ScriptEngineManager();
        ScriptEngine engine = sem.getEngineByName("AviatorScript");

//        Compilable compilable = (Compilable) engine;
//        CompiledScript script = compilable.compile("a + b");
//
//        final Bindings bindings = engine.createBindings();
//        bindings.put("a", 99);
//        bindings.put("b", 1);
//        System.out.println(script.eval(bindings));

//        // AviatorScript code in a String
//        String script = "fn hello(name) { print('Hello, ' + name); }";
//        // evaluate script
//        engine.eval(script);
//
//        // javax.script.Invocable is an optional interface.
//        // Check whether your script engine implements or not!
//        // Note that the AviatorScript engine implements Invocable interface.
//        Invocable inv = (Invocable) engine;
//
//        // invoke the global function named "hello"
//        inv.invokeFunction("hello", "Scripting!!" );

//        // AviatorScript code in a String
//        String script = "fn run() { println('run called'); }";
//
//        // evaluate script
//        engine.eval(script);
//
//        Invocable inv = (Invocable) engine;
//
//        // get Runnable interface object from engine. This interface methods
//        // are implemented by script functions with the matching name.
//        Runnable r = inv.getInterface(Runnable.class);
//
//        // start a new thread that runs the script implemented
//        // runnable interface
//        Thread th = new Thread(r);
//        th.start();

        engine.put("x", "hello");
        // print global variable "x"
        engine.eval("println(x);");
        // the above line prints "hello"

        // Now, pass a different script context
        ScriptContext newContext = new SimpleScriptContext();
        Bindings engineScope = newContext.getBindings(ScriptContext.ENGINE_SCOPE);

        long s = System.currentTimeMillis();
        for (int i = 0; i < 1000000; i++) {
            // add new variable "x" to the new engineScope
            engineScope.put("x", "world");

            // execute the same script - but this time pass a different script context
            Boolean b = (Boolean) engine.eval("x == 'world'", newContext);
        }
        System.out.println(System.currentTimeMillis() - s);
        // the above line prints "world"
    }


}
