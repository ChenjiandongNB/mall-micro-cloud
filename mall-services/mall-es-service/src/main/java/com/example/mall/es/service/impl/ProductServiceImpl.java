package com.example.mall.es.service.impl;

import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.json.JsonData;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.mall.api.product.dto.ProductDTO;
import com.example.mall.api.product.dto.ProductQueryDTO;
import com.example.mall.common.util.JsonUtils;
import com.example.mall.es.domain.entity.SkuInfo;
import com.example.mall.es.mapper.SkuInfoMapper;
import com.example.mall.es.service.IProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.client.elc.NativeQueryBuilder;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.FetchSourceFilter;
import org.springframework.data.elasticsearch.core.query.HighlightQuery;
import org.springframework.data.elasticsearch.core.query.highlight.Highlight;
import org.springframework.data.elasticsearch.core.query.highlight.HighlightField;
import org.springframework.data.elasticsearch.core.query.highlight.HighlightFieldParameters;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements IProductService {
    @Autowired
    private ElasticsearchTemplate elasticsearchTemplate;

    @Autowired
    private SkuInfoMapper skuInfoMapper;
    @Override
    public IPage page(ProductQueryDTO queryDTO) {
        // 1. 拼接筛选条件
        // 用于封装多条件
        List<Query> queryList = new ArrayList<>();
        // 1.1 商品名称：模糊查询（支持分词匹配）
        if (queryDTO.getProductName() != null) {
            Query query = buildMatchQuery("sku_name", queryDTO.getProductName());
            queryList.add(query);
        }
        // 1.2 三级分类：精确匹配一级、二级、三级类目ID (只构建三级分类，一级二级分类自行构建)
        if (queryDTO.getThirdCategoryId() != null) {
            Query query = buildTermQuery("category_id", queryDTO.getThirdCategoryId());
            queryList.add(query);
        }
        // 1.3 品牌：精确匹配品牌ID
        if (queryDTO.getBrandId() != null) {
            Query query = buildTermQuery("brand_id", queryDTO.getBrandId());
            queryList.add(query);
        }
        // 1.4 价格区间：范围查询
        if(queryDTO.getMinPrice() != null && queryDTO.getMaxPrice() != null){
            Query query = buildRangeQuery("price", queryDTO.getMinPrice(), queryDTO.getMaxPrice());
            queryList.add(query);
        }
        // 1.5 构建分页（注意：Elasticsearch 从第 0 页开始）
        int pageNum = queryDTO.getPageNum().intValue() - 1;
        int pageSize = queryDTO.getPageSize().intValue();
        Pageable pageable = PageRequest.of(pageNum, pageSize);
        // 1.6 构建高亮查询
        HighlightQuery highlightQuery = new HighlightQuery(buildHighlightQuery("sku_name"),SkuInfo.class);
        // 2. 创建条件构建器
        NativeQueryBuilder queryBuilder = NativeQuery.builder();
        queryBuilder
                .withQuery(b -> b.bool(m -> m.must(queryList)))
                .withPageable(pageable)
                .withHighlightQuery(highlightQuery)
                .withSourceFilter(new FetchSourceFilter(
                        new String[]{
                                "id",
                                "spuId",
                                "skuName",
                                "num",
                                "price",
                                "skuDefaultImg",
                                "images",
                                "skuAttribute",
                                "htmlUrl"
                        }, null)
                );
        // 3. 执行查询
        SearchHits<SkuInfo> searchHits = elasticsearchTemplate.search(queryBuilder.build(), SkuInfo.class);

        // 4. 转换为 IPage 对象
        // 4.1 转换为 ProductDTO 对象
        List<ProductDTO> records = searchHits.stream()
                .map(e -> {
                    // 提取高亮片段,
                    Map<String, List<String>> highlights = e.getHighlightFields();
                    // 替换掉高亮片段
                    String skuName = highlights.get("skuName") != null ?
                            highlights.get("skuName").get(0) :
                            e.getContent().getSkuName();
                    ProductDTO obj = JsonUtils.toObj(e.getContent(), ProductDTO.class);
                    obj.setSkuName(skuName);
                    return obj;
                })
                .collect(Collectors.toList());
        // 4.2 使用 MyBatis-Plus 的 Page 实现类
        Page<ProductDTO> pageResult = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        pageResult.setRecords(records);
        pageResult.setTotal(searchHits.getTotalHits());

        return pageResult;
    }
    /**
     * 构建模糊查询条件
     * @param fieldName
     * @param value
     * @return
     */
    private Query buildMatchQuery(String fieldName, Object value) {
        return Query.of(builder ->
                builder.match(
                        match -> match.field(fieldName).query(value.toString())
                )
        );
    }
    /**
     * 构建精确查询条件
     * @param fieldName
     * @param value
     * @return
     */
    private Query buildTermQuery(String fieldName, Object value) {
        return Query.of(builder ->
                builder.term(term ->
                        term.field(fieldName).value(value.toString())
                )
        );
    }
    /**
     * 构建范围查询条件
     * @param fieldName
     * @param minValue
     * @param maxValue
     * @return
     */
    private Query buildRangeQuery(String fieldName, Object minValue, Object maxValue) {
        return Query.of(builder ->
                builder.range(range ->
                       range.field(fieldName)
                               .gte(JsonData.of(minValue))
                              .lte(JsonData.of(maxValue))
                )
        );
    }
    /**
     * 创建高亮查询条件
     * @param fieldName
     */
    private Highlight buildHighlightQuery(String fieldName) {
        // 配置高亮参数
        HighlightFieldParameters parameters = HighlightFieldParameters.builder()
                .withNumberOfFragments(1)
                .withFragmentSize(100)
                .withPreTags("<strong style=\"color:red;font-size:16px;\">")
                .withPostTags("</strong>")
                .withRequireFieldMatch( true)
                .build();
        // 配置高亮字段
        HighlightField highlightField = new HighlightField(fieldName, parameters);
        return new Highlight(List.of(highlightField));
    }
}