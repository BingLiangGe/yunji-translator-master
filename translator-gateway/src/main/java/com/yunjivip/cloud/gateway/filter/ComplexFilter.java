package com.yunjivip.cloud.gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;

/**
 * @author snh
 * @description: TODO
 * @date 2022/3/3
 */
public interface ComplexFilter extends GatewayFilter, GlobalFilter, Ordered {

}
