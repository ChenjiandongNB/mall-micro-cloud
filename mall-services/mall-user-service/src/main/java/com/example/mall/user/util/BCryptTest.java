package com.example.mall.user.util;

import org.junit.Test;
import org.mindrot.jbcrypt.BCrypt;

/**
 * @author zszha
 * @version 1.0
 * @date 2026/7/8 10:58
 */
public class BCryptTest {
    @Test
    public void encrypt(){
        String salt = "$2a$10$TON0q7Tp8OPNLhKx2rqJeOdwkn5.3JFtHeXuI33dam308hS0qQs.C";
        // 生成密码
        String hashpw = BCrypt.hashpw("123456",salt);
        System.out.println(hashpw);
        //$2a$10$TON0q7Tp8OPNLhKx2rqJeOdwkn5.3JFtHeXuI33dam308hS0qQs.C
    }
    @Test
    public void verify(){
        String hashpw = "$2a$10$0.Q8DOd6wunjese8vCqBn.X413Te.5n6fcGQU.4wIFsiFMPUdcPHW";
        // 验证密码
        boolean checkpw = BCrypt.checkpw("123456", hashpw);
        System.out.println(checkpw);
    }
}
