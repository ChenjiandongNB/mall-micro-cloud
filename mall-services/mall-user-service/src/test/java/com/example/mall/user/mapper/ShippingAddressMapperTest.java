package com.example.mall.user.mapper;

import com.example.mall.user.domain.entity.ShippingAddress;
import org.junit.jupiter.api.Test;  // ⬅️ 改这里：用 JUnit 5
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class ShippingAddressMapperTest {

    @Autowired
    private ShippingAddressMapper shippingAddressMapper;

    @Test
    public void testInsert() {  // 方法名改一下，更清晰
        ShippingAddress shippingAddress = new ShippingAddress();
        shippingAddress.setUserId("1");
        shippingAddress.setName("张三");  // ⬅️ 改这里
        shippingAddress.setPhoneNumber("13888888888");
        shippingAddress.setDefaultStatus(1);
        shippingAddress.setPostCode("123456");
        shippingAddress.setProvince("广东省");
        shippingAddress.setCity("广州市");
        shippingAddress.setRegion("海珠区");
        shippingAddress.setDetailAddress("花园路101号世纪大厦908室");  // ⬅️ 改这里

        shippingAddressMapper.insert(shippingAddress);
        System.out.println("插入成功，ID: " + shippingAddress.getId());
    }
    @Test
    public void testSelectById() {
        // 到数据库去复制刚才插入数据的 id
        ShippingAddress shippingAddress = shippingAddressMapper.selectById(2079484819976265730L);
        // 查询后的数据，查看是否解密
        System.out.println(shippingAddress.getDetailAddress());
    }
}