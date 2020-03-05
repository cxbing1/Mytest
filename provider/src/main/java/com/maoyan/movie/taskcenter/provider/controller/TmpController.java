package com.maoyan.movie.taskcenter.provider.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.lang.reflect.Method;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping(value = "/api/tmp/taskcenter/")
public class TmpController implements BeanFactoryAware {

    private BeanFactory beanFactory;


    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        this.beanFactory = beanFactory;
    }

    @RequestMapping("testApi")
    public Object test(@RequestParam String className, @RequestParam String methodName, @RequestParam String types, @RequestParam String params) throws Exception {
        try {
            Class[] typeClassList = new Class[0];
            Class cl = Class.forName(className);
            Object[] objects = new Object[0];
            if (StringUtils.hasText(types)){
                String[] types1 = types.split(",");
                String[] params1 = params.split(",,");
                typeClassList = new Class[types1.length];
                objects = new Object[types1.length];
                for (int i = 0; i < types1.length; i++){
                    boolean isBase = false;
                    if (types1[i].equals("int")) {
                        types1[i] = "java.lang.Integer";
                        isBase = true;
                    }
                    if (types1[i].equals("float")) {
                        types1[i] = "java.lang.Float";
                        isBase = true;
                    }
                    if (types1[i].equals("double")) {
                        types1[i] = "java.lang.Double";
                        isBase = true;
                    }
                    if (types1[i].equals("boolean")) {
                        types1[i] = "java.lang.Boolean";
                        isBase = true;
                    }
                    if (types1[i].equals("long")) {
                        types1[i] = "java.lang.Long";
                        isBase = true;
                    }
                    if (types1[i].equals("short")) {
                        types1[i] = "java.lang.Short";
                        isBase = true;
                    }
                    if (types1[i].equals("String")) {
                        types1[i] = "java.lang.String";
                        isBase = true;
                    }
                    if (types1[i].equals("char")) {
                        types1[i] = "java.lang.Character";
                        isBase = true;
                    }
                    boolean isBaseClass = false;
                    try {
                        typeClassList[i] = Class.forName(types1[i]);
                        isBaseClass = ((Class)typeClassList[i].getField("TYPE").get(null)).isPrimitive();
                    } catch (Exception e){
                        isBaseClass = false;
                    }
                    if(isBaseClass){
                        if (types1[i].equals("char")) {
                            objects[i] =  params1[i].charAt(0);
                        } else {
                            Method method_valueof = typeClassList[i].getDeclaredMethod("valueOf", String.class);
                            objects[i] = method_valueof.invoke(null, params1[i]);
                        }
                        if (isBase){
                            typeClassList[i] = (Class) typeClassList[i].getField("TYPE").get(null);
                        }
                    } else if (types1[i].equals("java.lang.String")) {
                        objects[i] = params1[i];
                    } else  if (types1[i].equals("java.util.Date")){
                        objects[i] = new Date(Long.parseLong(params1[i]));
                    } else if (types1[i].contains("java.util.List")) {
                        String objectType = types1[i].replace("java.util.List(","").replace(")", "");
                        Class objectClass = Class.forName(objectType);
                        typeClassList[i] = List.class;
                        objects[i] = JSONArray.parseArray(params1[i], objectClass);
                    } else if (types1[i].contains("java.util.Set")) {
                        String objectType = types1[i].replace("java.util.Set(", "").replace(")", "");
                        Class objectClass = Class.forName(objectType);
                        typeClassList[i] = Set.class;
                        List list= JSONArray.parseArray(params1[i], objectClass);
                        objects[i] = new HashSet(list);
                    }else {
                        objects[i] = JSONObject.parseObject(params1[i], typeClassList[i]);
                    }

                }
            }
            Object bean = beanFactory.getBean(cl);
            Method method1 = cl.getDeclaredMethod(methodName, typeClassList);
            method1.setAccessible(true);
            Object result = method1.invoke(bean, objects);
            return result;
        } catch (Exception e) {
            throw  e;
        }
    }
}


