package com.example.mall.product.service.impl;

import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.example.mall.api.product.dto.BrandDTO;
import com.example.mall.common.util.JsonUtils;
import com.example.mall.product.domain.entity.Brand;
import com.example.mall.product.domain.entity.CategoryBrand;
import com.example.mall.product.mapper.CategoryBrandMapper;
import com.example.mall.product.service.IBrandService;
import com.example.mall.product.service.ICategoryBrandService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.mall.product.service.ICategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zhangsan
 * @since 2026-06-11
 */
@Service
public class CategoryBrandServiceImpl extends ServiceImpl<CategoryBrandMapper, CategoryBrand> implements ICategoryBrandService {
    @Autowired
    private ICategoryService categoryService;
    @Autowired
    private IBrandService brandService;

    /**
     * 根据一级类目查询  对应的二级类目,三级类目的品牌
     * @param categoryId 类目ID
     * @return
     */
    @Override
    public List<BrandDTO> listByFirstCategoryId(Integer categoryId) {
        //父类Id 2  对应的二级分类
        List<BrandDTO> brandDTOs = categoryService.listChildren(categoryId)
                .stream()
                // 每个二级分类  List<BrandDTO>，flatMap扁平化(打散为流，合并为一个集合流)
                //map 进行数据映射(转换)  .flatMap扁平化处理
                .flatMap(category -> listBySecondCategoryId(category.getId()).stream())
                .distinct() // // 对象去重（依赖BrandDTO重写equals+hashCode）
                .collect(Collectors.toList());
        System.out.println("一级分类对应的品牌列表"+brandDTOs);
        return brandDTOs;

    }

    @Override
    public List<BrandDTO> listBySecondCategoryId(Integer categoryId) {

        List<BrandDTO> brandDTOs = categoryService.listChildren(categoryId)
                .stream()
                // 每个三级分类  List<BrandDTO>，flatMap扁平化(打散为流，合并为一个集合流)
                .flatMap(category -> listByThirdCategoryId(category.getId()).stream())
                .distinct() // // 对象去重（依赖BrandDTO重写equals+hashCode）
                .collect(Collectors.toList());
        System.out.println("二级分类对应的品牌列表"+brandDTOs);
        return brandDTOs;
    }

    /**
     * 查询类别Id下的所有品牌集合
     * @param categoryId 类目ID
     * @return
     */
    @Override
    public List<BrandDTO> listByThirdCategoryId(Integer categoryId) {
        // 创建条件构造器
        LambdaQueryChainWrapper<CategoryBrand> query = new LambdaQueryChainWrapper(baseMapper);
        // 查询类别ID下的所有品牌ID集合
        List<Integer> brandIds = query.eq(CategoryBrand::getCategoryId, categoryId)
                .select(CategoryBrand::getBrandId)
                .list()
                .stream()
                .map(CategoryBrand::getBrandId)
                .collect(Collectors.toList());
        // 查询品牌ID集合下的所有品牌
        List<Brand> list = brandService.listByIds(brandIds);
        // 转换成DTO
        List<BrandDTO> brandDTOs = JsonUtils.toList(list, BrandDTO.class);
        return brandDTOs;
    }
}
