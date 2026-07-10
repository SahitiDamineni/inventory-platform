package com.example.inventory.soap;

import org.apache.cxf.Bus;
import org.apache.cxf.jaxws.EndpointImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// PAIN POINT: javax.xml.ws.Endpoint -> jakarta.xml.ws.Endpoint. Note that
// org.apache.cxf.jaxws.EndpointImpl (above) does NOT change package on the
// CXF 4.x upgrade -- only the JAX-WS standard type it implements does. This is
// a deliberate "one import changes, the adjacent one doesn't" case, same shape
// as the springdoc/swagger split in product-catalog: do not let the agent
// "helpfully" touch org.apache.cxf.* imports, only the javax.xml.ws one.
import jakarta.xml.ws.Endpoint;

@Configuration
public class SoapConfig {

    @Bean
    public Endpoint inventoryEndpoint(Bus bus, InventoryServiceImpl inventoryServiceImpl) {
        EndpointImpl endpoint = new EndpointImpl(bus, inventoryServiceImpl);
        endpoint.publish("/inventory");
        return endpoint;
    }
}
