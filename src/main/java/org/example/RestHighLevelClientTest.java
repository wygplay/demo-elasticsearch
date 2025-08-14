package org.example;

import org.elasticsearch.action.search.MultiSearchRequest;
import org.elasticsearch.action.search.MultiSearchResponse;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;

public class RestHighLevelClientTest {
    private static final Logger logger = LoggerFactory.getLogger(RestHighLevelClientTest.class);

    public static void main(String[] args) throws Exception {
        // 1. 创建客户端
        try (RestHighLevelClient client = new RestHighLevelClient(
                RestClient.builder(
                        new org.apache.http.HttpHost("localhost", 9200, "http")
                )
        )) {

            // 2. 创建 MultiSearchRequest
            MultiSearchRequest multiRequest = new MultiSearchRequest();

            // ---- 第一个搜索请求 ----
            SearchRequest searchRequest1 = new SearchRequest("kibana_sample_data_logs");
            SearchSourceBuilder sourceBuilder1 = new SearchSourceBuilder();
            sourceBuilder1.size(2);

            BoolQueryBuilder boolQuery1 = QueryBuilders.boolQuery()
                    .filter(QueryBuilders.rangeQuery("timestamp")
                            .from("now-10h")
                            .to("now"));
            sourceBuilder1.query(boolQuery1);
            searchRequest1.source(sourceBuilder1);
            multiRequest.add(searchRequest1);

            // ---- 第二个搜索请求 ----
            SearchRequest searchRequest2 = new SearchRequest("kibana_sample_data_logs");
            SearchSourceBuilder sourceBuilder2 = new SearchSourceBuilder();
            sourceBuilder2.size(1);

            BoolQueryBuilder boolQuery2 = QueryBuilders.boolQuery()
                    .filter(QueryBuilders.rangeQuery("timestamp")
                            .from("now-10h")
                            .to("now"));
            sourceBuilder2.query(boolQuery2);
            searchRequest2.source(sourceBuilder2);
            multiRequest.add(searchRequest2);

            multiRequest.requests().forEach(req -> {
                logger.info(req.source().toString());
            });

            // 3. 执行 MultiSearch
            MultiSearchResponse multiResponse = client.msearch(multiRequest, RequestOptions.DEFAULT);

            // 4. 遍历每个响应
            for (MultiSearchResponse.Item item : multiResponse.getResponses()) {
                SearchResponse response = item.getResponse();
                System.out.println("Total Hits: " + response.getHits().getTotalHits().value);
                Arrays.stream(response.getHits().getHits()).forEach(hit -> {
                    System.out.println(hit.getSourceAsString());
                });
            }
        }
    }
}