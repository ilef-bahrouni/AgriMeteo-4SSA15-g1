package com.agrimeteo.gateway.config;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.loadbalancer.core.RandomLoadBalancer;
import org.springframework.cloud.loadbalancer.core.ReactorLoadBalancer;
import org.springframework.cloud.loadbalancer.core.RoundRobinLoadBalancer;
import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;
import org.springframework.cloud.loadbalancer.support.LoadBalancerClientFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

/**
 * Atelier 6, question 3 : algorithme choisi pour Field Management uniquement
 * (agrimeteo.loadbalancer.algorithm = round-robin ou random).
 * Volontairement sans @Configuration, sinon l'algorithme s'appliquerait a tous les services.
 */
public class RandomLoadBalancerConfig {

    @Bean
    public ReactorLoadBalancer<ServiceInstance> customLoadBalancer(Environment environment,
                                                                   LoadBalancerClientFactory factory) {
        String name = environment.getProperty(LoadBalancerClientFactory.PROPERTY_NAME);
        String algorithm = environment.getProperty("agrimeteo.loadbalancer.algorithm", "round-robin");
        var instances = factory.getLazyProvider(name, ServiceInstanceListSupplier.class);
        return "random".equalsIgnoreCase(algorithm)
                ? new RandomLoadBalancer(instances, name)
                : new RoundRobinLoadBalancer(instances, name);
    }
}
