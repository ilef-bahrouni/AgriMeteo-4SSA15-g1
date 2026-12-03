package com.agrimeteo.gateway.config;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.loadbalancer.core.RandomLoadBalancer;
import org.springframework.cloud.loadbalancer.core.RoundRobinLoadBalancer;
import org.springframework.cloud.loadbalancer.core.ReactorLoadBalancer;
import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;
import org.springframework.cloud.loadbalancer.support.LoadBalancerClientFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

public class RandomLoadBalancerConfig {

    @Bean
    public ReactorLoadBalancer<ServiceInstance> customLoadBalancer(
            Environment environment,
            LoadBalancerClientFactory factory) {

        String name = environment.getProperty(
                LoadBalancerClientFactory.PROPERTY_NAME);

        String algorithm = environment.getProperty(
                "agrimeteo.loadbalancer.algorithm",
                "round-robin");

        if ("random".equalsIgnoreCase(algorithm)) {

            System.out.println(
                    "RANDOM LOAD BALANCER ACTIVATED FOR: " + name);

            return new RandomLoadBalancer(
                    factory.getLazyProvider(
                            name, ServiceInstanceListSupplier.class),
                    name);
        }

        System.out.println(
                "ROUND ROBIN LOAD BALANCER ACTIVATED FOR: " + name);

        return new RoundRobinLoadBalancer(
                factory.getLazyProvider(
                        name, ServiceInstanceListSupplier.class),
                name);
    }
}