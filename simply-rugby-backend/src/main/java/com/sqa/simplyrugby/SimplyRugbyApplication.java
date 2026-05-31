package com.sqa.simplyrugby;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 后端创建功能模块的时候对应的步骤
 * 1、先创建数据库表
 * 2、在entity下创建实体类
 * 3、在mapper下创建mapper援口类(interface)
 * 4、在service下创建service的接回类(interface)
 * 5、在service下的impl中创建service接口类的实现类
 * 6、service接口类中，创建好所有的方法声明(interface)
 * 7、在service接口的实现类中实现所有的方法
 * 8、最后再创建controller
 *
 * 命名规范:
 * 1、包名用英文，全部小写
 * 2、类名用英文，驼峰命名法，第一个字母永远都要大写，举例UserController
 * 3、方法名、变量名、对象名，驼峰命名法，第一个字母永远都要小写，举例userService
 * 4、枚举类中的名称，要全部大写，单词与单词间用下划线连接，参照ResultCode类
 * 5、所有常量名称，要全部大写，单词与单词间用下划线连接
 * */

@SpringBootApplication
public class SimplyRugbyApplication {

    public static void main(String[] args) {
        SpringApplication.run(SimplyRugbyApplication.class, args);
    }

}
