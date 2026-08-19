package com.example.mall.product.service.impl;

import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.example.mall.api.product.dto.CategoryDTO;
import com.example.mall.common.util.JsonUtils;
import com.example.mall.product.domain.entity.Category;
import com.example.mall.product.mapper.CategoryMapper;
import com.example.mall.product.service.ICategoryService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 商品类目 服务实现类
 * </p>
 *
 * @author zhangsan
 * @since 2026-06-11
 */
@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements ICategoryService {

    /**
     * 获取一级类目   parent_id is null;
     * @return
     */
    @Override
    public List<CategoryDTO> listLevelOne() {
        // 创建条件构造器
        LambdaQueryChainWrapper<Category> query = new LambdaQueryChainWrapper<>(this.baseMapper);
        // 查询条件: 父级ID为空
        List<Category> list = query.isNull(Category::getParentId)
                .select(Category::getId, Category::getName)
                .list();
        // 转换为DTO
        List<CategoryDTO> listDTO = JsonUtils.toList(list, CategoryDTO.class);
        return listDTO;
    }

    /**
     * 获取 对应parent_id的子集
     * @param parentId 上一级商品类目ID
     * @return
     */
    @Override
    public List<CategoryDTO> listChildren(Integer parentId) {
        // 创建条件构造器
        LambdaQueryChainWrapper<Category> query = new LambdaQueryChainWrapper<>(this.baseMapper);
        // 查询条件: 类别父级ID=parentId
        List<Category> list = query.eq(Category::getParentId, parentId)
                .select(Category::getId, Category::getName)
                .list();
        // 转换为DTO
        List<CategoryDTO> listDTO = JsonUtils.toList(list, CategoryDTO.class);
        return listDTO;
    }

    @Override
    public List<CategoryDTO> listAll() {
        // 获取一级类目
        List<CategoryDTO> listLevelOne = listLevelOne();
        //categoryDTO 一级类目中的每一个元素
        for (CategoryDTO categoryDTO : listLevelOne) {
            // 获取二级类目 集合 id =2
            List<CategoryDTO> listChildren = listChildren(categoryDTO.getId());
            // 设置二级类目
            categoryDTO.setChildren(listChildren);
            // 获取三级类目   children 二级类目中每一个元素  id  =  13
            for (CategoryDTO children : listChildren) {
                // 获取三级类目
                List<CategoryDTO> listLastChildren = listChildren(children.getId());
                // 设置三级类目
                children.setChildren(listLastChildren);
            }
        }
        return listLevelOne;
    }
}
